package io.github.ar3ac.c4rds.utils

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import io.github.ar3ac.c4rds.MainActivity
import io.github.ar3ac.c4rds.R
import io.github.ar3ac.c4rds.data.model.CardEntity

object ShortcutHelper {

    private fun createShortcutIcon(context: Context, cardName: String, brandInfo: BrandInfo): IconCompat {
        val size = 192 // Dimensione standard per icone adattive
        val bitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)

        if (brandInfo.iconResId != null || brandInfo.localFilePath != null) {
            // Sfondo bianco
            paint.color = android.graphics.Color.WHITE
            canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)
            
            val drawable = if (brandInfo.iconResId != null) {
                androidx.core.content.ContextCompat.getDrawable(context, brandInfo.iconResId)
            } else if (brandInfo.localFilePath != null) {
                val file = java.io.File(brandInfo.localFilePath)
                if (file.exists()) {
                    android.graphics.drawable.BitmapDrawable(context.resources, android.graphics.BitmapFactory.decodeFile(file.absolutePath))
                } else null
            } else null
            
            if (drawable != null) {
                val dWidth = drawable.intrinsicWidth.toFloat()
                val dHeight = drawable.intrinsicHeight.toFloat()
                val padding = 48f // Maggior padding per restare nella safe zone circolare
                val availableSize = size - padding * 2
                
                val scale = if (dWidth > 0 && dHeight > 0) {
                    kotlin.math.min(availableSize / dWidth, availableSize / dHeight)
                } else {
                    1f
                }
                
                val sWidth = dWidth * scale
                val sHeight = dHeight * scale
                val left = (size - sWidth) / 2f
                val top = (size - sHeight) / 2f
                
                drawable.setBounds(left.toInt(), top.toInt(), (left + sWidth).toInt(), (top + sHeight).toInt())
                drawable.draw(canvas)
            }
        } else {
            // Colori stile avatar
            val colors = listOf(
                android.graphics.Color.parseColor("#E53935"), // Red
                android.graphics.Color.parseColor("#8E24AA"), // Purple
                android.graphics.Color.parseColor("#3949AB"), // Indigo
                android.graphics.Color.parseColor("#039BE5"), // Light Blue
                android.graphics.Color.parseColor("#00897B"), // Teal
                android.graphics.Color.parseColor("#43A047"), // Green
                android.graphics.Color.parseColor("#F4511E")  // Deep Orange
            )
            val index = kotlin.math.abs(cardName.hashCode()) % colors.size
            paint.color = colors[index]
            canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)

            val initial = if (cardName.isNotBlank()) cardName.trim().take(1).uppercase() else "?"
            val textPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                this.color = android.graphics.Color.WHITE
                this.textSize = size * 0.5f
                this.typeface = android.graphics.Typeface.DEFAULT_BOLD
                this.textAlign = android.graphics.Paint.Align.CENTER
            }
            val xPos = (canvas.width / 2).toFloat()
            val yPos = (canvas.height / 2 - (textPaint.descent() + textPaint.ascent()) / 2)
            canvas.drawText(initial, xPos, yPos, textPaint)
        }

        return IconCompat.createWithAdaptiveBitmap(bitmap)
    }

    fun createCardShortcut(context: Context, card: CardEntity) {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            Toast.makeText(context, context.getString(R.string.shortcut_not_supported), Toast.LENGTH_SHORT).show()
            return
        }

        val brandInfo = BrandHelper.getBrandInfo(card.name, card.customLogoPath)
        val icon = createShortcutIcon(context, card.name, brandInfo)

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("mycards://card/${card.id}"), context, MainActivity::class.java).apply {
            putExtra("cardId", card.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val shortcutLabel = if (card.owner.isNotBlank()) "${card.name} (${card.owner})" else card.name

        val shortcutInfo = ShortcutInfoCompat.Builder(context, "card_shortcut_${card.id}")
            .setShortLabel(shortcutLabel)
            .setLongLabel(shortcutLabel)
            .setIcon(icon)
            .setIntent(intent)
            .build()

        // The launcher sends this only after the user confirms: nothing is shown if they cancel
        val pinnedCallback = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, ShortcutPinnedReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        ShortcutManagerCompat.requestPinShortcut(context, shortcutInfo, pinnedCallback.intentSender)
    }

    /** Favorites first, then the other cards, both in list order. */
    internal fun selectShortcutCards(cards: List<CardEntity>): List<CardEntity> =
        cards.sortedByDescending { it.favorite }.take(4)

    fun updateDynamicShortcuts(context: Context, cards: List<CardEntity>) {
        val shortcuts = selectShortcutCards(cards).map { card ->
            val brandInfo = BrandHelper.getBrandInfo(card.name, card.customLogoPath)
            val icon = createShortcutIcon(context, card.name, brandInfo)

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("mycards://card/${card.id}"), context, MainActivity::class.java).apply {
                putExtra("cardId", card.id)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

            val shortcutLabel = if (card.owner.isNotBlank()) "${card.name} (${card.owner})" else card.name

            ShortcutInfoCompat.Builder(context, "dynamic_card_${card.id}")
                .setShortLabel(shortcutLabel)
                .setLongLabel(shortcutLabel)
                .setIcon(icon)
                .setIntent(intent)
                .build()
        }

        try {
            // Replace the whole set, so that shortcuts of deleted cards do not linger
            ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun removeCardShortcuts(context: Context, cardId: Long) {
        try {
            ShortcutManagerCompat.removeDynamicShortcuts(context, listOf("dynamic_card_$cardId"))
            ShortcutManagerCompat.disableShortcuts(
                context,
                listOf("card_shortcut_$cardId", "dynamic_card_$cardId"),
                context.getString(R.string.shortcut_card_removed)
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearAllShortcuts(context: Context) {
        try {
            ShortcutManagerCompat.removeAllDynamicShortcuts(context)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N_MR1) {
                val shortcutManager = context.getSystemService(android.content.pm.ShortcutManager::class.java)
                val pinnedShortcuts = shortcutManager?.pinnedShortcuts?.map { it.id } ?: emptyList()
                if (pinnedShortcuts.isNotEmpty()) {
                    shortcutManager?.disableShortcuts(pinnedShortcuts, context.getString(R.string.shortcut_card_removed))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
