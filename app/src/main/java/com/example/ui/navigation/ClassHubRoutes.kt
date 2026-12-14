package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
data class FeedRoute(val section: String)

@Serializable
data class SearchRoute(val query: String = "")

@Serializable
object AdminRoute

@Serializable
object SubjectsRoute

@Serializable
data class SubjectDetailRoute(val subjectId: String)

@Serializable
data class ChapterDetailRoute(val chapterId: String)

@Serializable
data class PostDetailRoute(val postId: String)

@Serializable
object ExamsRoute
