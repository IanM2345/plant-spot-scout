package com.iangachoki.plantspotscout.ui.theme

import androidx.compose.ui.unit.dp

/** Spacing scale from the design. Screens will switch to these in a later task. */
object Spacing {
    // General scale.
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    // Named uses of the scale.
    val screenPadding = 16.dp // left and right margin of every screen
    val headerPadding = screenPadding + xs // tab titles, subtitles and chips sit 4 dp inside the cards
    val cardPadding = 12.dp // inside cards
    val cardGap = 12.dp // between cards in a list
    val sectionGap = 24.dp // above a section title
    val buttonHeight = 48.dp
    val minTouchTarget = 48.dp // smallest tappable area for any icon button
    val photoButton = 48.dp // round button drawn over a photo
}
