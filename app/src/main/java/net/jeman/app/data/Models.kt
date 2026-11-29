package net.jeman.app.data

data class AudioLecture(val id: String, val title: String, val category: String?, val date: String?, val url: String?, val views: Int)
data class VideoLesson(val id: String, val title: String, val date: String?, val thumbnail: String?, val url: String?, val views: Int)
data class Article(val id: String, val title: String, val brief: String?, val content: String?, val date: String?, val image: String?, val views: Int)
data class SocialLink(val title: String, val url: String)
