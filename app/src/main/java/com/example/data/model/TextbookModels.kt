package com.example.data.model

data class TextbookChapter(
    val chapterNumber: Int,
    val titleBn: String,
    val titleEn: String,
    val startPage: Int,
    val endPage: Int,
    val summaryBn: String,
    val summaryEn: String,
    val pageContentsBn: List<String>,
    val pageContentsEn: List<String>
)

data class Textbook(
    val classGrade: Int,
    val subject: Subject,
    val titleBn: String,
    val titleEn: String,
    val authorOrBoardBn: String,
    val authorOrBoardEn: String,
    val totalPages: Int,
    val chapters: List<TextbookChapter>
)
