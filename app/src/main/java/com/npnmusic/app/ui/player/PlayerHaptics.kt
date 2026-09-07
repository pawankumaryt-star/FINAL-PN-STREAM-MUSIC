package com.npnmusic.app.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.npnmusic.app.util.NpnMusicHaptics
import com.npnmusic.app.util.rememberNpnMusicHaptics

/**
 * Expressive haptics shared by every player style.
 *
 * Routes through [NpnMusicHaptics], so everything here honours the user's haptics
 * setting along with the rest of the app.
 */
class PlayerHaptics(private val npnMusic: NpnMusicHaptics) {

    /** A previous/next skip committed (button tap or swipe gesture). */
    fun skip() = npnMusic.confirm()

    /** Play/pause toggled; [nowPlaying] is the state being switched to. */
    fun playPause(nowPlaying: Boolean) = npnMusic.toggle(nowPlaying)
}

@Composable
fun rememberPlayerHaptics(): PlayerHaptics {
    val npnMusic = rememberNpnMusicHaptics()
    return remember(npnMusic) { PlayerHaptics(npnMusic) }
}
