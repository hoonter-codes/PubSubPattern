package com.pubsub.cricbuzz.models

data class ScoreBoard (
    val runs: Int,
    val wickets: Int,
    val overs: Int,
    val balls: Int
) {
    override fun toString(): String {
        return "${this.runs}-${this.wickets} in ${this.overs}.${this.balls} overs"
    }
}