package com.example.data

import android.util.Base64
import androidx.annotation.Keep
import com.example.game.LevelDef
import com.example.game.LevelsCatalog
import com.example.game.Vec2
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import org.json.JSONArray
import org.json.JSONObject

/**
 * Firestore document schema matching /community_levels/{levelId} in firestore.rules.
 */
@Keep
@IgnoreExtraProperties
data class CommunityLevelDoc(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "Chef",
    val title: String = "Custom Level",
    val env: String = "none",
    val par: Int = 3,
    val shapes: List<Map<String, Any>> = emptyList(),
    val portals: List<Map<String, Any>> = emptyList(),
    val likesCount: Int = 0,
    val playsCount: Int = 0,
    val published: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

/**
 * Decoded, UI-friendly representation of a shared community level.
 */
data class CommunityLevelUi(
    val id: String,
    val authorId: String,
    val authorName: String,
    val title: String,
    val env: String,
    val par: Int,
    val shapes: List<CreatorShape>,
    val portals: List<CreatorPortal>,
    val likesCount: Int,
    val playsCount: Int,
    val createdAtMs: Long
) {
    fun toPlayableLevelDef(): LevelDef =
        LevelsCatalog.buildCustomLevel(
            shapes = shapes,
            portals = portals,
            env = env,
            mat = "normal",
            title = title,
            par = par
        )
}

object CommunityMapper {

    fun shapeToFirestoreMap(s: CreatorShape): Map<String, Any> = mapOf(
        "type" to s.type,
        "mat" to s.mat,
        "aux" to s.aux.toDouble(),
        "poly" to s.poly.map { v ->
            mapOf("x" to v.x.toDouble(), "y" to v.y.toDouble())
        }
    )

    fun portalToFirestoreMap(p: CreatorPortal): Map<String, Any> = mapOf(
        "x1" to p.x1.toDouble(),
        "y1" to p.y1.toDouble(),
        "x2" to p.x2.toDouble(),
        "y2" to p.y2.toDouble()
    )

    fun parseShapes(raw: List<Map<String, Any>>): List<CreatorShape> {
        val out = mutableListOf<CreatorShape>()
        for (m in raw) {
            val type = (m["type"] as? String) ?: "block"
            val mat = (m["mat"] as? String) ?: "normal"
            val aux = (m["aux"] as? Number)?.toFloat() ?: 0f
            val polyRaw = m["poly"] as? List<*> ?: continue
            val pts = polyRaw.mapNotNull { item ->
                val pm = item as? Map<*, *> ?: return@mapNotNull null
                val x = (pm["x"] as? Number)?.toFloat() ?: return@mapNotNull null
                val y = (pm["y"] as? Number)?.toFloat() ?: return@mapNotNull null
                Vec2(x, y)
            }
            if (pts.size >= 3) {
                out.add(CreatorShape(type, pts, mat, aux))
            }
        }
        return out
    }

    fun parsePortals(raw: List<Map<String, Any>>): List<CreatorPortal> {
        val out = mutableListOf<CreatorPortal>()
        for (m in raw) {
            val x1 = (m["x1"] as? Number)?.toFloat() ?: continue
            val y1 = (m["y1"] as? Number)?.toFloat() ?: continue
            val x2 = (m["x2"] as? Number)?.toFloat() ?: continue
            val y2 = (m["y2"] as? Number)?.toFloat() ?: continue
            out.add(CreatorPortal(x1, y1, x2, y2))
        }
        return out
    }

    fun toUi(doc: CommunityLevelDoc): CommunityLevelUi = CommunityLevelUi(
        id = doc.id,
        authorId = doc.authorId,
        authorName = doc.authorName.ifBlank { "Chef" },
        title = doc.title.ifBlank { "Custom Level" },
        env = doc.env.ifBlank { "none" },
        par = doc.par.coerceIn(1, 12),
        shapes = parseShapes(doc.shapes),
        portals = parsePortals(doc.portals),
        likesCount = doc.likesCount.coerceAtLeast(0),
        playsCount = doc.playsCount.coerceAtLeast(0),
        createdAtMs = doc.createdAt?.toDate()?.time ?: 0L
    )
}

/**
 * Compact portable Share Code (`FLOP3:<base64>`) compatible between Android and Web (`/index.html`),
 * allowing offline / cross-platform level sharing even without signing in.
 */
object ShareCodeCodec {
    private const val PREFIX = "FLOP3:"

    data class DecodedShareLevel(
        val title: String,
        val env: String,
        val par: Int,
        val shapes: List<CreatorShape>,
        val portals: List<CreatorPortal>
    )

    fun encode(
        title: String,
        env: String,
        par: Int,
        shapes: List<CreatorShape>,
        portals: List<CreatorPortal>
    ): String {
        val root = JSONObject()
        root.put("t", title.trim().ifBlank { "Custom Level" }.take(48))
        root.put("e", env)
        root.put("p", par.coerceIn(1, 12))
        val sArr = JSONArray()
        for (s in shapes.take(45)) {
            val so = JSONObject()
            so.put("y", s.type)
            so.put("m", s.mat)
            if (s.aux != 0f) so.put("a", s.aux.toDouble())
            val pArr = JSONArray()
            for (pt in s.poly) {
                pArr.put(JSONArray().put(pt.x.toInt()).put(pt.y.toInt()))
            }
            so.put("g", pArr)
            sArr.put(so)
        }
        root.put("s", sArr)
        val poArr = JSONArray()
        for (p in portals.take(4)) {
            poArr.put(JSONArray().put(p.x1.toInt()).put(p.y1.toInt()).put(p.x2.toInt()).put(p.y2.toInt()))
        }
        root.put("o", poArr)
        val rawBytes = root.toString().toByteArray(Charsets.UTF_8)
        val b64 = Base64.encodeToString(rawBytes, Base64.NO_WRAP or Base64.URL_SAFE)
        return PREFIX + b64
    }

    fun decode(code: String): DecodedShareLevel? = runCatching {
        val trimmed = code.trim()
        val payload = if (trimmed.startsWith(PREFIX, ignoreCase = true)) {
            trimmed.substring(PREFIX.length)
        } else trimmed
        val bytes = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP)
        val root = JSONObject(String(bytes, Charsets.UTF_8))
        val title = root.optString("t", "Shared Level").take(48)
        val envRaw = root.optString("e", "none")
        val env = if (envRaw in setOf("none", "wind", "lowg", "heavyg", "updraft")) envRaw else "none"
        val par = root.optInt("p", 3).coerceIn(1, 12)
        val shapes = mutableListOf<CreatorShape>()
        val sArr = root.optJSONArray("s")
        if (sArr != null) {
            for (i in 0 until minOf(sArr.length(), 45)) {
                val so = sArr.optJSONObject(i) ?: continue
                val type = so.optString("y", "block")
                val mat = so.optString("m", "normal")
                val aux = so.optDouble("a", 0.0).toFloat()
                val pArr = so.optJSONArray("g") ?: continue
                val poly = mutableListOf<Vec2>()
                for (j in 0 until pArr.length()) {
                    val pair = pArr.optJSONArray(j) ?: continue
                    if (pair.length() >= 2) {
                        poly.add(Vec2(pair.optDouble(0).toFloat(), pair.optDouble(1).toFloat()))
                    }
                }
                if (poly.size >= 3) shapes.add(CreatorShape(type, poly, mat, aux))
            }
        }
        val portals = mutableListOf<CreatorPortal>()
        val poArr = root.optJSONArray("o")
        if (poArr != null) {
            for (i in 0 until minOf(poArr.length(), 4)) {
                val arr = poArr.optJSONArray(i) ?: continue
                if (arr.length() >= 4) {
                    portals.add(
                        CreatorPortal(
                            arr.optDouble(0).toFloat(),
                            arr.optDouble(1).toFloat(),
                            arr.optDouble(2).toFloat(),
                            arr.optDouble(3).toFloat()
                        )
                    )
                }
            }
        }
        if (shapes.isEmpty()) return null
        DecodedShareLevel(title, env, par, shapes, portals)
    }.getOrNull()
}
