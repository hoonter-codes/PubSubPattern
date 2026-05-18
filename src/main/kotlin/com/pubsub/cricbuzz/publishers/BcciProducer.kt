package com.pubsub.cricbuzz.publishers

import com.pubsub.cricbuzz.contracts.Publisher
import com.pubsub.cricbuzz.contracts.Subscriber
import com.pubsub.cricbuzz.models.Innings
import com.pubsub.cricbuzz.models.Match
import com.pubsub.cricbuzz.models.Player

class BcciProducer(
    private val subscribers: MutableList<Subscriber>,
    override var match: Match
) : Publisher {

    override fun updateScore(innings: Innings) {
        match.updateScore(innings)
        dispatch()
    }

    override fun dispatch() {
        subscribers.forEach { subscriber ->
            subscriber.update(this)
        }
    }

    override fun subscribe(subscriber: Subscriber) {
        subscribers.add(subscriber)
    }

    override fun unsubscribe(subscriber: Subscriber) {
        subscribers.remove(subscriber)
    }
}