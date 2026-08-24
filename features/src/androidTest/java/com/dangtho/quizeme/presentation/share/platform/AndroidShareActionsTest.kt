package com.dangtho.quizeme.presentation.share.platform

import android.content.Intent
import android.net.Uri
import com.dangtho.quizeme.presentation.share.GeneratedShareCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidShareActionsTest {
    @Suppress("DEPRECATION")
    @Test
    fun sendIntent_containsPngTextStreamAndReadGrant() {
        val card = GeneratedShareCard(
            "content://com.example/share_images/card.png",
            "image/png",
            1080,
            1350,
        )

        val intent = createShareIntent(card, "Dynamic share text")

        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("image/png", intent.type)
        assertEquals("Dynamic share text", intent.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals(
            Uri.parse(card.contentUri),
            intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM),
        )
        assertNotNull(intent.clipData)
        assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
    }
}
