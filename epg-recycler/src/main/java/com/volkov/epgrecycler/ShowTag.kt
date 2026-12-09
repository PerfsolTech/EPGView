package com.volkov.epgrecycler

/** Tag of a show cell's view: finds a show on screen without parsing ids out of a string. */
internal data class ShowTag(val channelId: String, val showId: String)
