
package com.noirmusic

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private fun cover(colors: IntArray): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            colors
        ).apply {
            cornerRadius = 24f
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 20)
            setBackgroundColor(Color.rgb(5, 5, 7))
        }

        fun text(value: String, size: Float, color: Int) =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
            }

        val purple = Color.rgb(177, 92, 255)
        val white = Color.WHITE
        val gray = Color.rgb(155, 155, 165)

        root.addView(text("NOIR MUSIC", 27f, purple).apply {
            typeface = Typeface.DEFAULT_BOLD
        })

        root.addView(text("SUA MÚSICA. SEU UNIVERSO.", 11f, gray))

        val space = Space(this)
        root.addView(space, LinearLayout.LayoutParams(1, 30))

        root.addView(text("Descobrir", 25f, white).apply {
            typeface = Typeface.DEFAULT_BOLD
        })

        root.addView(text("Uma experiência sonora diferente.", 14f, gray))

        root.addView(Space(this), LinearLayout.LayoutParams(1, 20))

        val cards = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val albums = listOf(
            Triple("NIGHT", "🌙", intArrayOf(
                Color.rgb(65, 20, 110),
                Color.BLACK
            )),
            Triple("DARK", "🖤", intArrayOf(
                Color.rgb(30, 30, 50),
                Color.BLACK
            )),
            Triple("VIBES", "🎧", intArrayOf(
                Color.rgb(120, 35, 120),
                Color.BLACK
            ))
        )

        albums.forEach { album ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = cover(album.third)
                setPadding(8, 12, 8, 12)
            }

            card.addView(text(album.second, 38f, white))
            card.addView(text(album.first, 12f, white))

            val params = LinearLayout.LayoutParams(
                0, 145, 1f
            ).apply {
                setMargins(4, 0, 4, 0)
            }

            cards.addView(card, params)
        }

        root.addView(cards)

        root.addView(Space(this), LinearLayout.LayoutParams(1, 30))

        root.addView(text("Sua biblioteca", 22f, white).apply {
            typeface = Typeface.DEFAULT_BOLD
        })

        root.addView(text(
            "Suas músicas estarão aqui.",
            14f, gray
        ))

        root.addView(Space(this), LinearLayout.LayoutParams(1, 25))

        val player = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = cover(intArrayOf(
                Color.rgb(35, 15, 55),
                Color.rgb(12, 12, 16)
            ))
            setPadding(15, 20, 15, 20)
        }

        player.addView(text("🎵", 35f, white))
        player.addView(text("Nenhuma música tocando", 16f, white))
        player.addView(text("Escolha uma música para começar", 12f, gray))

        player.addView(text("   ⏮       ▶       ⏭   ", 28f, purple))

        root.addView(player)

        root.addView(Space(this), LinearLayout.LayoutParams(1, 25))

        root.addView(text(
            "INÍCIO          BIBLIOTECA          BUSCAR",
            12f, purple
        ).apply {
            gravity = Gravity.CENTER
        })

        setContentView(root)
    }
}
