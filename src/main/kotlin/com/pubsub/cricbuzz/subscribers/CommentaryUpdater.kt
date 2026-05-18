package com.pubsub.cricbuzz.subscribers

import com.pubsub.cricbuzz.contracts.Publisher
import com.pubsub.cricbuzz.contracts.Subscriber

class CommentaryUpdater(
    publishers: List<Publisher>
) : Subscriber {

    init {
        publishers.forEach { publisher ->
            publisher.subscribe(this)
        }
    }

    override fun update(publisher: Publisher) {
        publisher.match.getLatestCommentary().let { commentary ->
            println("Commentary: $commentary")
        }

    }
}