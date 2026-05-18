package com.pubsub.cricbuzz.contracts

interface Subscriber {

    fun update(publisher: Publisher)
}