package com.example.mymedialist.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Movie(
    val id: String = "",
    val title: String = "",
    val genre: List<String> = emptyList(),
    val description: String = "",
    val imageURL: String = "",
    val year: Int? = null,
    val rating: Float? = null,
    val personalReview: String? = null
) : Parcelable