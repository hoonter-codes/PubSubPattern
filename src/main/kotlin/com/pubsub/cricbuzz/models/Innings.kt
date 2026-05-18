package com.pubsub.cricbuzz.models

data class Innings(
    val overs: Int,
    val balls: Int,
    val currentRuns: Int,
    val currentWickets: Int,
    val commentary: String,
    val striker: Player,
    val nonStriker: Player,
    val bowler: Player,
)
