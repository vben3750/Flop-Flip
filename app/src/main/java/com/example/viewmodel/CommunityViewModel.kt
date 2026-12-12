package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthResult
import com.example.data.CommunityLevelUi
import com.example.data.CommunityRepository
import com.example.data.CreatorPortal
import com.example.data.CreatorShape
import com.example.data.GoogleAuthHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CommunityUiState(
    val user: FirebaseUser? = null,
    val isSigningIn: Boolean = false,
    val isLoadingFeed: Boolean = false,
    val isPublishing: Boolean = false,
    val levels: List<CommunityLevelUi> = emptyList(),
    val likedIds: Set<String> = emptySet(),
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class CommunityViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = CommunityRepository(application.applicationContext)
    private val auth = FirebaseAuth.getInstance()

    private val _state = MutableStateFlow(CommunityUiState(user = auth.currentUser))
    val state: StateFlow<CommunityUiState> = _state.asStateFlow()

    private var feedJob: Job? = null
    private var likesJob: Job? = null

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val u = firebaseAuth.currentUser
        _state.update { it.copy(user = u) }
        if (u == null) {
            stopListeners()
            _state.update { it.copy(levels = emptyList(), likedIds = emptySet(), isLoadingFeed = false) }
        }
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    fun startFeedForUser(uid: String) {
        stopListeners()
        _state.update { it.copy(isLoadingFeed = true, errorMessage = null) }
        feedJob = viewModelScope.launch {
            repo.observePublishedLevels().collect { res ->
                res.onSuccess { list ->
                    _state.update { it.copy(levels = list, isLoadingFeed = false, errorMessage = null) }
                }.onFailure { err ->
                    _state.update {
                        it.copy(
                            isLoadingFeed = false,
                            errorMessage = err.localizedMessage ?: "Could not load community levels."
                        )
                    }
                }
            }
        }
        likesJob = viewModelScope.launch {
            repo.observeLikedIds(uid).collect { res ->
                res.onSuccess { ids ->
                    _state.update { it.copy(likedIds = ids) }
                }
            }
        }
    }

    fun stopListeners() {
        feedJob?.cancel()
        feedJob = null
        likesJob?.cancel()
        likesJob = null
    }

    fun signInWithGoogle(activityContext: Context) {
        if (_state.value.isSigningIn) return
        _state.update { it.copy(isSigningIn = true, errorMessage = null, statusMessage = null) }
        viewModelScope.launch {
            when (val res = GoogleAuthHelper.signInWithGoogle(activityContext)) {
                is AuthResult.Success -> {
                    _state.update { it.copy(user = res.user, isSigningIn = false, statusMessage = "Signed in as ${res.user.displayName ?: "Chef"}") }
                }
                is AuthResult.Cancelled -> {
                    _state.update { it.copy(isSigningIn = false) }
                }
                is AuthResult.Error -> {
                    _state.update { it.copy(isSigningIn = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun signOut(context: Context) {
        stopListeners()
        viewModelScope.launch {
            GoogleAuthHelper.signOut(context)
            _state.update {
                it.copy(
                    user = null,
                    levels = emptyList(),
                    likedIds = emptySet(),
                    statusMessage = "Signed out.",
                    errorMessage = null
                )
            }
        }
    }

    fun publishCreatorLevel(
        title: String,
        env: String,
        par: Int,
        shapes: List<CreatorShape>,
        portals: List<CreatorPortal>,
        onPublished: () -> Unit
    ) {
        if (_state.value.isPublishing) return
        _state.update { it.copy(isPublishing = true, errorMessage = null, statusMessage = null) }
        viewModelScope.launch {
            val res = repo.publishLevel(title, env, par, shapes, portals)
            res.onSuccess {
                _state.update { it.copy(isPublishing = false, statusMessage = "Published \"$title\" to Community Hub!") }
                onPublished()
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isPublishing = false,
                        errorMessage = err.localizedMessage ?: "Failed to publish level."
                    )
                }
            }
        }
    }

    fun toggleLike(levelId: String) {
        val liked = levelId in _state.value.likedIds
        viewModelScope.launch {
            repo.toggleLike(levelId, liked).onFailure { err ->
                _state.update { it.copy(errorMessage = err.localizedMessage ?: "Could not update like.") }
            }
        }
    }

    fun recordPlay(levelId: String) {
        viewModelScope.launch {
            repo.incrementPlays(levelId)
        }
    }

    fun deleteOwnLevel(levelId: String) {
        viewModelScope.launch {
            repo.deleteOwnLevel(levelId).onSuccess {
                _state.update { it.copy(statusMessage = "Removed your level from Community Hub.") }
            }.onFailure { err ->
                _state.update { it.copy(errorMessage = err.localizedMessage ?: "Could not delete level.") }
            }
        }
    }

    fun clearBanner() {
        _state.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        stopListeners()
        auth.removeAuthStateListener(authListener)
    }
}
