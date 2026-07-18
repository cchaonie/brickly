package com.brickly.navigation

sealed class Route(val path: String) {
    object Onboarding : Route("onboarding")
    object Setup : Route("setup/{modelSlug?}") {
        fun createPath(modelSlug: String? = null) =
            if (modelSlug != null) "setup/$modelSlug" else "setup"
    }
    object DayView : Route("day")
    object Gallery : Route("gallery")
    data class GalleryDetail(val cycleId: Long) : Route("gallery/$cycleId") {
        companion object {
            const val ROUTE_PATTERN = "gallery/{cycleId}"
        }
    }
    object Preferences : Route("preferences")
    object ModelPreview : Route("preview/{modelSlug}") {
        fun createPath(modelSlug: String) = "preview/$modelSlug"
    }
}
