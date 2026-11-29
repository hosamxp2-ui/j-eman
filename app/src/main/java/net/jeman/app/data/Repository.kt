package net.jeman.app.data

class Repository(private val api: ApiClient = ApiClient()) {
    suspend fun lectures() = api.lectures()
    suspend fun videos() = api.videos()
    suspend fun articles() = api.articles()
    suspend fun socials() = api.socials()
    suspend fun search(q: String) = api.search(q)
}
