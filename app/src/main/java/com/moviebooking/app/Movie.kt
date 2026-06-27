package com.moviebooking.app

import java.io.Serializable

data class Movie(
    var id: String = "",
    var title: String = "",
    var genre: String = "",
    var duration: String = "",
    var language: String = "",
    var rating: Double = 0.0,
    var description: String = "",
    var posterUrl: String = "",
    var cast: List<String> = emptyList()
) : Serializable
