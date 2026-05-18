package com.pubsub.cricbuzz.models

data class Match(
    val matchId: Long,
    val innings: MutableList<Innings>,
    val team1Players: MutableList<Player>,
    val team2Players: MutableList<Player>
) {
    fun updateScore(innings: Innings) {
        if (innings.overs != 0 && innings.balls != 1)
            this.innings.removeLast()
        this.innings.add(innings)
    }

    fun getScoreBoard(): ScoreBoard {
        this.innings.last().let { innings ->
            return ScoreBoard(
                innings.currentRuns,
                innings.currentWickets,
                innings.overs,
                innings.balls
            )
        }
    }

    fun getLatestCommentary() = this.innings.last().commentary
}
