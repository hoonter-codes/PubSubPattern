package com.pubsub.cricbuzz

import com.pubsub.cricbuzz.contracts.Publisher
import com.pubsub.cricbuzz.models.Innings
import com.pubsub.cricbuzz.models.Match
import com.pubsub.cricbuzz.models.Player
import com.pubsub.cricbuzz.publishers.BcciProducer
import com.pubsub.cricbuzz.subscribers.CommentaryUpdater
import com.pubsub.cricbuzz.subscribers.ScoreBoardUpdater
import kotlin.random.Random


fun main() {

    val team1 = mutableListOf<Player>()
    team1.run {
        for (i in 0..10) {
            this.add(
                Player(
                    id = i,
                    name = "Player $i",
                    currentScore = 0,
                    currentWickets = 0,
                    runsConceded = 0
                )
            )
        }
    }

    val team2 = mutableListOf<Player>()
    team2.run {
        for (i in 0..10) {
            this.add(
                Player(
                    id = i + 10,
                    name = "Player $i",
                    currentScore = 0,
                    currentWickets = 0,
                    runsConceded = 0,
                    batted = false,
                )
            )
        }
    }

    val match = Match(
        matchId = 1,
        innings = mutableListOf(),
        team1Players = team1,
        team2Players = team2
    )

    val producer = BcciProducer(mutableListOf(), match)

    val scoreBoardUpdater = ScoreBoardUpdater(mutableListOf(producer))
    val commentaryUpdater = CommentaryUpdater(mutableListOf(producer))

    val target = cricketInningsBoilerplate(
        producer = producer,
        battingTeam = team1,
        bowlingTeam = team2,
        target = Int.MAX_VALUE
    )
    println()
    println()
    println()
    println("------Innings break------")
    println()
    println()
    println()
    if (cricketInningsBoilerplate(
        producer = producer,
        battingTeam = team2,
        bowlingTeam = team1,
        target = target + 1
    ) < target) {
        println("Team1 has won")
    } else println("Team2 has won")
}

private fun cricketInningsBoilerplate(producer: Publisher, battingTeam: List<Player>, bowlingTeam: List<Player>, target: Int): Int {
    val possibleScoresCommentary = mutableListOf(
        "scored a run",
        "scored 2 runs",
        "scored 3 runs",
        "scored 4 runs",
        "scored 5 runs",
        "scored 6 runs",
        "wide ball",
        "no-ball",
        "got a wicket",
    )

    var currentInnings = Innings(
        overs = 0,
        balls = 0,
        currentRuns = 0,
        currentWickets = 0,
        commentary = "",
        striker = battingTeam[0],
        nonStriker = battingTeam[1],
        bowler = bowlingTeam[Random.nextInt(11)],
    )

    battingTeam[0].batted = true
    battingTeam[1].batted = true

    for (over in 0..19) {
        var ball = 0
        while (ball < 6 && currentInnings.currentWickets < 10 && currentInnings.currentRuns < target) {
            val possibility = Random.nextInt(9)

            if (possibility in 0..5) {
                ball++
                currentInnings.striker.currentScore += (possibility + 1)
                currentInnings.bowler.runsConceded += (possibility + 1)

                if (possibility == 0 || possibility == 2) {
                    currentInnings = currentInnings.copy(
                        overs = over,
                        balls = ball,
                        currentRuns = currentInnings.currentRuns + possibility + 1,
                        currentWickets = currentInnings.currentWickets,
                        commentary = possibleScoresCommentary[possibility],
                        striker = currentInnings.nonStriker,
                        nonStriker = currentInnings.striker,
                        bowler = currentInnings.bowler
                    )
                } else {
                    currentInnings = currentInnings.copy(
                        overs = over,
                        balls = ball,
                        currentRuns = currentInnings.currentRuns + possibility + 1,
                        currentWickets = currentInnings.currentWickets,
                        commentary = possibleScoresCommentary[possibility],
                        striker = currentInnings.striker,
                        nonStriker = currentInnings.nonStriker,
                        bowler = currentInnings.bowler
                    )
                }
            } else if (possibility in 6..7) {
                currentInnings.bowler.runsConceded += (possibility + 1)
                currentInnings = currentInnings.copy(
                    overs = over,
                    balls = ball,
                    currentRuns = currentInnings.currentRuns + 1,
                    currentWickets = currentInnings.currentWickets,
                    commentary = possibleScoresCommentary[possibility],
                    striker = currentInnings.striker,
                    nonStriker = currentInnings.nonStriker,
                    bowler = currentInnings.bowler
                )
            } else {
                ball++
                currentInnings.bowler.currentWickets++
                val nextBatsman: Player? = battingTeam.find { player -> !player.batted }

                if (nextBatsman != null) {
                    nextBatsman.batted = true
                    currentInnings = currentInnings.copy(
                        overs = over,
                        balls = ball,
                        currentRuns = currentInnings.currentRuns,
                        currentWickets = currentInnings.currentWickets + 1,
                        commentary = possibleScoresCommentary[possibility],
                        striker = nextBatsman,
                        nonStriker = currentInnings.nonStriker,
                        bowler = currentInnings.bowler
                    )
                } else {
                    currentInnings = currentInnings.copy(
                        overs = over,
                        balls = ball,
                        currentRuns = currentInnings.currentRuns,
                        currentWickets = currentInnings.currentWickets + 1,
                        commentary = possibleScoresCommentary[possibility],
                        striker = currentInnings.striker,
                        nonStriker = currentInnings.nonStriker,
                        bowler = currentInnings.bowler
                    )
                }
            }

            if (ball == 6) {
                val nextBowler: Player = bowlingTeam[Random.nextInt(11)]
                currentInnings = currentInnings.copy(
                    overs = over + 1,
                    balls = 0,
                    currentRuns = currentInnings.currentRuns,
                    currentWickets = currentInnings.currentWickets,
                    commentary = currentInnings.commentary,
                    striker = currentInnings.nonStriker,
                    nonStriker = currentInnings.striker,
                    bowler = nextBowler
                )
            }

            producer.updateScore(currentInnings)

        }

        if (currentInnings.currentWickets == 10 || target <= currentInnings.currentRuns )
            return currentInnings.currentRuns
    }

    return currentInnings.currentRuns

}