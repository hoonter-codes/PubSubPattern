package com.pubsub.cricbuzz.models

data class Player(
    val id: Int,
    val name: String,
    var currentScore: Int = 0,
    var currentWickets: Int = 0,
    var runsConceded: Int = 0,
    var batted: Boolean = false,
)