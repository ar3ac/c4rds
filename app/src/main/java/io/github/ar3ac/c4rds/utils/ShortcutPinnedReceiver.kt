package io.github.ar3ac.c4rds.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import io.github.ar3ac.c4rds.R

/** Called by the system once the launcher has added the card shortcut to the home screen. */
class ShortcutPinnedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Toast.makeText(context, context.getString(R.string.shortcut_added), Toast.LENGTH_SHORT).show()
    }
}
