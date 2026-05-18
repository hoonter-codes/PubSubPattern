package com.pubsub.cricbuzz.contracts

import com.pubsub.cricbuzz.models.Innings
import com.pubsub.cricbuzz.models.Match

interface Publisher {

    val match: Match

    fun updateScore(innings: Innings)

    fun dispatch()

    fun subscribe(subscriber: Subscriber)

    fun unsubscribe(subscriber: Subscriber)
}