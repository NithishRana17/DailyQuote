package com.example.dailyquote.data.model

/**
 * Quote data model used throughout the app
 */
data class Quote(
    val id: Long,
    val text: String,
    val author: String,
    val category: String = ""
) {
    companion object {
        fun empty() = Quote(
            id = 0L,
            text = "",
            author = ""
        )
    }
}
