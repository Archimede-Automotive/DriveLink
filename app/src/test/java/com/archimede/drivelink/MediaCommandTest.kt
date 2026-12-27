package com.archimede.drivelink
import android.media.session.PlaybackState
import org.junit.Assert.*
import org.junit.Test

class MediaCommandTest {
    @Test fun onlyAdvertisedCommandsAreEnabled() {
        assertTrue(allowsMediaCommand(true, PlaybackState.STATE_PAUSED, PlaybackState.ACTION_PLAY, MediaCommand.PLAY))
        assertFalse(allowsMediaCommand(true, PlaybackState.STATE_PAUSED, PlaybackState.ACTION_PLAY, MediaCommand.NEXT))
        assertFalse(allowsMediaCommand(false, PlaybackState.STATE_PLAYING, PlaybackState.ACTION_PAUSE, MediaCommand.PAUSE))
        assertFalse(allowsMediaCommand(true, null, PlaybackState.ACTION_PLAY, MediaCommand.PLAY))
        assertFalse(allowsMediaCommand(true, PlaybackState.STATE_ERROR, PlaybackState.ACTION_PLAY, MediaCommand.PLAY))
        assertFalse(allowsMediaCommand(true, PlaybackState.STATE_NONE, PlaybackState.ACTION_PLAY, MediaCommand.PLAY))
    }
}
