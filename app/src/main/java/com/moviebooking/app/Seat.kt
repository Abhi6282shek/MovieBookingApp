package com.moviebooking.app

data class Seat(
    val id: String,
    val rowName: String,
    val number: Int,
    var status: Status = Status.AVAILABLE
) {
    enum class Status {
        AVAILABLE,
        SELECTED,
        BOOKED
    }
}
