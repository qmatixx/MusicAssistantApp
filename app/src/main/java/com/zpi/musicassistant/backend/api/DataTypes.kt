package com.zpi.musicassistant.backend.api

//TODO Add data types (for request and response data)
// data class ...
data class RateRequest(val userID: String,val songId: String, val rating: Int)

data class EventHistory(val userId: String,val events: List<Event>)

data class Event(val songId: String, val eventType: String, val timestamp: String)

data class Song(val id: String)
