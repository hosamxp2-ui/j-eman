package net.jeman.app.data

import kotlinx.serialization.json.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

class ApiClient {
    private val client = OkHttpClient()
    private val base = "https://apis.j-eman.net"

    private fun get(path: String): JsonArray {
        val request = Request.Builder().url(base + path).build()
        val body = client.newCall(request).execute().use { it.body?.string() ?: "{}" }
        val root = Json.parseToJsonElement(body).jsonObject
        return root["data"]?.jsonArray ?: JsonArray(emptyList())
    }
    private fun JsonObject.s(key: String): String? = this[key]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
    private fun JsonObject.i(key: String): Int = this[key]?.jsonPrimitive?.intOrNull ?: 0
    private fun absolute(url: String?): String? = when { url.isNullOrBlank() -> null; url.startsWith("http") -> url; else -> base + if (url.startsWith("/")) url else "/$url" }
    private fun stripHtml(value: String?): String? = value?.replace(Regex("<[^>]*>"), " ")?.replace(Regex("\\s+"), " ")?.trim()?.takeIf { it.isNotBlank() }

    fun lectures(): List<AudioLecture> = get("/pgsounds/sciencelectures/0/20").map { o ->
        val x = o.jsonObject; AudioLecture(x.s("id") ?: x.s("slug") ?: "", x.s("title") ?: "محاضرة بدون عنوان", x.s("pgsoundcategories_title"), x.s("publish_date"), absolute(x.s("file_url") ?: x.s("sound_url")), x.i("views"))
    }
    fun videos(): List<VideoLesson> = get("/pgclips/visuallessons/0/20").map { o ->
        val x = o.jsonObject; val code = x.s("clip_code"); val clip = x.s("clip_url")
        val youtube = code?.let { "https://www.youtube.com/watch?v=$it" } ?: Regex("src=\\\"([^\\\"]+)\\\"").find(clip.orEmpty())?.groupValues?.getOrNull(1)
        VideoLesson(x.s("id") ?: "", x.s("title") ?: "درس مرئي", x.s("publish_date"), absolute(x.s("image_url")), youtube ?: x.s("url"), x.i("views"))
    }
    fun articles(): List<Article> = get("/pgarticles/news/0/20").map { o ->
        val x = o.jsonObject; Article(x.s("id") ?: "", x.s("title") ?: "مقال", stripHtml(x.s("brief")), stripHtml(x.s("content")), x.s("publish_date"), absolute(x.s("image_url")), x.i("views"))
    }
    fun socials(): List<SocialLink> = get("/pgarticles/social/0/0").mapNotNull { o -> o.jsonObject.let { x -> x.s("content")?.let { SocialLink(x.s("title") ?: "رابط", it) } } }
    fun search(query: String): List<Article> = articles().filter { it.title.contains(query, true) || it.brief.orEmpty().contains(query, true) }
}
