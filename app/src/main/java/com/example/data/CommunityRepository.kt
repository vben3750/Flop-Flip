package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await

private const val TAG = "CommunityRepository"
private const val LEVELS_COL = "community_levels"

class CommunityRepository(private val context: Context) {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }

    /**
     * Real-time stream of published community levels.
     * Always filters by `published == true` to match Firestore security rules.
     */
    fun observePublishedLevels(): Flow<Result<List<CommunityLevelUi>>> = callbackFlow {
        val query = db.collection(LEVELS_COL)
            .whereEqualTo("published", true)
            .limit(60)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "observePublishedLevels listener error", error)
                val wrapped = FirestoreErrorHandler.handleFirestoreError(error, OperationType.LIST, LEVELS_COL, auth)
                trySend(Result.failure(wrapped))
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { snap ->
                try {
                    val doc = snap.toObject(
                        CommunityLevelDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: return@mapNotNull null
                    CommunityMapper.toUi(doc)
                } catch (e: Exception) {
                    Log.w(TAG, "Skipping malformed community level ${snap.id}", e)
                    null
                }
            }.orEmpty().sortedByDescending { it.createdAtMs }
            trySend(Result.success(list))
        }
        awaitClose { registration.remove() }
    }.catch { e ->
        if (e is CancellationException) throw e
        Log.e(TAG, "Unexpected flow failure in observePublishedLevels", e)
        emit(Result.failure(e))
    }

    /**
     * Real-time stream of level IDs liked by the current authenticated user.
     */
    fun observeLikedIds(uid: String): Flow<Result<Set<String>>> = callbackFlow {
        val path = "users/$uid/liked_levels"
        val registration = db.collection("users")
            .document(uid)
            .collection("liked_levels")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "observeLikedIds listener error", error)
                    val wrapped = FirestoreErrorHandler.handleFirestoreError(error, OperationType.LIST, path, auth)
                    trySend(Result.failure(wrapped))
                    return@addSnapshotListener
                }
                val ids = snapshot?.documents?.map { it.id }?.toSet().orEmpty()
                trySend(Result.success(ids))
            }
        awaitClose { registration.remove() }
    }.catch { e ->
        if (e is CancellationException) throw e
        Log.e(TAG, "Unexpected flow failure in observeLikedIds", e)
        emit(Result.failure(e))
    }

    /**
     * Publishes a custom level to `/community_levels/{levelId}`.
     * Write payload strictly matches firestore.rules allowlist (no `id` key, server timestamps).
     */
    suspend fun publishLevel(
        title: String,
        env: String,
        par: Int,
        shapes: List<CreatorShape>,
        portals: List<CreatorPortal>
    ): Result<String> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in with Google to publish levels."))
        val safeTitle = title.trim().take(48)
        if (safeTitle.length < 2) {
            return Result.failure(IllegalArgumentException("Level title must be at least 2 characters."))
        }
        if (shapes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Draw at least 1 shape before publishing."))
        }
        val safeEnv = if (env in setOf("none", "wind", "lowg", "heavyg", "updraft")) env else "none"
        val authorName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Chef").take(40)

        return try {
            val docRef = db.collection(LEVELS_COL).document()
            val payload = hashMapOf<String, Any>(
                "authorId" to user.uid,
                "authorName" to authorName,
                "title" to safeTitle,
                "env" to safeEnv,
                "par" to par.coerceIn(1, 12),
                "shapes" to shapes.take(45).map { CommunityMapper.shapeToFirestoreMap(it) },
                "portals" to portals.take(4).map { CommunityMapper.portalToFirestoreMap(it) },
                "likesCount" to 0,
                "playsCount" to 0,
                "published" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(FirestoreErrorHandler.handleFirestoreError(e, OperationType.CREATE, LEVELS_COL, auth))
        }
    }

    /**
     * Toggles like on a community level using an atomic batch write
     * (updating `/users/{uid}/liked_levels/{levelId}` and incrementing/decrementing `likesCount`).
     */
    suspend fun toggleLike(levelId: String, currentlyLiked: Boolean): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in with Google to like levels."))
        val levelRef = db.collection(LEVELS_COL).document(levelId)
        val likeRef = db.collection("users").document(user.uid).collection("liked_levels").document(levelId)
        return try {
            val batch = db.batch()
            if (currentlyLiked) {
                batch.delete(likeRef)
                batch.update(
                    levelRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "levelId" to levelId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    levelRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(FirestoreErrorHandler.handleFirestoreError(e, OperationType.UPDATE, "$LEVELS_COL/$levelId", auth))
        }
    }

    suspend fun incrementPlays(levelId: String): Result<Unit> {
        if (auth.currentUser == null) return Result.success(Unit)
        val levelRef = db.collection(LEVELS_COL).document(levelId)
        return try {
            levelRef.update(
                mapOf(
                    "playsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Non-fatal incrementPlays error for $levelId", e)
            Result.failure(e)
        }
    }

    suspend fun deleteOwnLevel(levelId: String): Result<Unit> {
        if (auth.currentUser == null) {
            return Result.failure(IllegalStateException("Sign in required."))
        }
        val levelRef = db.collection(LEVELS_COL).document(levelId)
        return try {
            levelRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(FirestoreErrorHandler.handleFirestoreError(e, OperationType.DELETE, "$LEVELS_COL/$levelId", auth))
        }
    }
}
