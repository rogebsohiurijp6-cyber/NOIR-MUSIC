package com.noirmusic

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private data class Track(
        val id: Long,
        val title: String,
        val artist: String,
        val album: String,
        val duration: Long,
        val uri: Uri
    )

    private val tracks = mutableListOf<Track>()
    private var currentIndex = -1
    private var player: MediaPlayer? = null

    private lateinit var artwork: ImageView
    private lateinit var titleLabel: TextView
    private lateinit var artistLabel: TextView
    private lateinit var playButton: Button
    private lateinit var libraryLabel: TextView
    private lateinit var trackList: LinearLayout
    private lateinit var searchField: EditText

    private val purple = Color.rgb(177, 92, 255)
    private val backgroundColor = Color.rgb(5, 5, 8)
    private val cardColor = Color.rgb(22, 20, 28)
    private val mutedColor = Color.rgb(165, 160, 175)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        buildScreen()

        if (hasAudioPermission()) {
            loadMusic()
        } else {
            requestAudioPermission()
        }
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(backgroundColor)
            isFillViewport = true
        }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22.dp(), 24.dp(), 22.dp(), 28.dp())
            setBackgroundColor(backgroundColor)
        }
        scroll.addView(
            page,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        setContentView(scroll)

        page.addView(label("NOIR MUSIC", 29f, Color.WHITE, true))
        page.addView(label("SUA MÚSICA. SEU UNIVERSO.", 12f, purple, true).apply {
            setPadding(0, 0, 0, 20.dp())
        })

        artwork = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = roundedBackground(cardColor, 24)
            setImageResource(android.R.drawable.ic_menu_gallery)
            clipToOutline = true
        }
        page.addView(artwork, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 245.dp()
        ).apply { bottomMargin = 20.dp() })

        titleLabel = label("Nenhuma música selecionada", 20f, Color.WHITE, true)
        page.addView(titleLabel)
        artistLabel = label("Escolha uma música da biblioteca", 14f, mutedColor, false)
        page.addView(artistLabel.apply { setPadding(0, 5.dp(), 0, 18.dp()) })

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val previousButton = controlButton("|◀|", false).apply {
            setOnClickListener { playPrevious() }
        }
        playButton = controlButton("▶", true).apply {
            setOnClickListener { togglePlayback() }
        }
        val nextButton = controlButton("|▶", false).apply {
            setOnClickListener { playNext() }
        }
        controls.addView(previousButton)
        controls.addView(playButton, LinearLayout.LayoutParams(82.dp(), 58.dp()).apply {
            leftMargin = 18.dp()
            rightMargin = 18.dp()
        })
        controls.addView(nextButton)
        page.addView(controls.apply { setPadding(0, 4.dp(), 0, 26.dp()) })

        page.addView(label("SUA BIBLIOTECA", 18f, Color.WHITE, true))
        libraryLabel = label("Procurando músicas...", 12f, mutedColor, false).apply {
            setPadding(0, 5.dp(), 0, 12.dp())
        }
        page.addView(libraryLabel)

        searchField = EditText(this).apply {
            hint = "Buscar música ou artista..."
            setHintTextColor(mutedColor)
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            setPadding(16.dp(), 10.dp(), 16.dp(), 10.dp())
            background = roundedBackground(cardColor, 16)
        }
        page.addView(searchField, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 52.dp()
        ).apply { bottomMargin = 14.dp() })

        trackList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        page.addView(trackList)

        searchField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderTrackList(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
    }

    private fun controlButton(value: String, primary: Boolean): Button {
        return Button(this).apply {
            text = value
            textSize = if (primary) 22f else 18f
            setTextColor(Color.WHITE)
            isAllCaps = false
            background = roundedBackground(if (primary) purple else cardColor, 18)
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            setPadding(12.dp(), 0, 12.dp(), 0)
            if (!primary) layoutParams = LinearLayout.LayoutParams(62.dp(), 52.dp())
        }
    }

    private fun roundedBackground(color: Int, radiusDp: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radiusDp.dp().toFloat()
        }
    }

    private fun hasAudioPermission(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestAudioPermission() {
        val permission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        requestPermissions(arrayOf(permission), 100)
    }

    @Deprecated("Deprecated in Android API; retained for compatibility with this Activity")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadMusic()
            } else {
                libraryLabel.text = "Permissão de áudio não concedida. Autorize para carregar suas músicas."
            }
        }
    }

    private fun loadMusic() {
        tracks.clear()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        try {
            contentResolver.query(
                collection,
                projection,
                selection,
                null,
                "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val title = cursor.getString(titleColumn) ?: "Música sem título"
                    val artist = cursor.getString(artistColumn) ?: "Artista desconhecido"
                    val album = cursor.getString(albumColumn) ?: "Álbum desconhecido"
                    val duration = cursor.getLong(durationColumn)
                    val songUri = ContentUris.withAppendedId(collection, id)
                    tracks.add(Track(id, title, artist, album, duration, songUri))
                }
            }
            libraryLabel.text = if (tracks.isEmpty()) {
                "Nenhuma música encontrada neste dispositivo."
            } else {
                "${tracks.size} música(s) encontrada(s)"
            }
            renderTrackList(searchField.text?.toString().orEmpty())
        } catch (exception: Exception) {
            libraryLabel.text = "Não foi possível carregar as músicas."
            Toast.makeText(this, "Erro ao ler a biblioteca de áudio.", Toast.LENGTH_LONG).show()
        }
    }

    private fun renderTrackList(query: String) {
        if (!::trackList.isInitialized) return
        trackList.removeAllViews()
        val cleanQuery = query.trim().lowercase()
        val visibleTracks = tracks.filter {
            it.title.lowercase().contains(cleanQuery) ||
                it.artist.lowercase().contains(cleanQuery) ||
                it.album.lowercase().contains(cleanQuery)
        }

        if (visibleTracks.isEmpty()) {
            trackList.addView(label("Nenhuma música corresponde à busca.", 14f, mutedColor, false).apply {
                setPadding(4.dp(), 14.dp(), 4.dp(), 14.dp())
            })
            return
        }

        visibleTracks.forEach { track ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(15.dp(), 12.dp(), 15.dp(), 12.dp())
                background = roundedBackground(cardColor, 15)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val index = tracks.indexOf(track)
                    if (index >= 0) playTrack(index)
                }
            }
            row.addView(label(track.title, 15f, Color.WHITE, true))
            row.addView(label("${track.artist}  •  ${track.album}", 12f, mutedColor, false).apply {
                setPadding(0, 4.dp(), 0, 0)
            })
            trackList.addView(row, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 9.dp() })
        }
    }

    private fun togglePlayback() {
        val activePlayer = player
        if (activePlayer != null) {
            if (activePlayer.isPlaying) {
                activePlayer.pause()
            } else {
                activePlayer.start()
            }
            updatePlaybackButton()
        } else if (tracks.isNotEmpty()) {
            playTrack(if (currentIndex >= 0) currentIndex else 0)
        } else {
            Toast.makeText(this, "Carregue músicas na biblioteca primeiro.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun playTrack(index: Int) {
        if (index !in tracks.indices) return
        releasePlayer()
        currentIndex = index
        val track = tracks[index]

        try {
            player = MediaPlayer.create(this, track.uri)
            if (player == null) {
                Toast.makeText(this, "Não foi possível abrir essa música.", Toast.LENGTH_SHORT).show()
                updatePlayerInfo(track)
                return
            }
            player?.setOnCompletionListener { playNext() }
            player?.setOnErrorListener { _, _, _ ->
                Toast.makeText(this, "Erro ao reproduzir essa música.", Toast.LENGTH_SHORT).show()
                releasePlayer()
                updatePlaybackButton()
                true
            }
            player?.start()
            updatePlayerInfo(track)
            updatePlaybackButton()
        } catch (exception: Exception) {
            releasePlayer()
            Toast.makeText(this, "Falha ao iniciar a reprodução.", Toast.LENGTH_LONG).show()
        }
    }

    private fun playNext() {
        if (tracks.isEmpty()) return
        val nextIndex = if (currentIndex < 0) 0 else (currentIndex + 1) % tracks.size
        playTrack(nextIndex)
    }

    private fun playPrevious() {
        if (tracks.isEmpty()) return
        val previousIndex = if (currentIndex <= 0) tracks.lastIndex else currentIndex - 1
        playTrack(previousIndex)
    }

    private fun updatePlayerInfo(track: Track) {
        titleLabel.text = track.title
        artistLabel.text = track.artist
        val bitmap = readEmbeddedArtwork(track.uri)
        if (bitmap != null) {
            artwork.setImageBitmap(bitmap)
        } else {
            artwork.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun readEmbeddedArtwork(uri: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(this, uri)
            val bytes = retriever.embeddedPicture
            if (bytes != null) BitmapFactory.decodeByteArray(bytes, 0, bytes.size) else null
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
                // Nothing else to release.
            }
        }
    }

    private fun updatePlaybackButton() {
        playButton.text = if (player?.isPlaying == true) "Ⅱ" else "▶"
    }

    private fun releasePlayer() {
        try {
            player?.stop()
        } catch (_: Exception) {
            // Player may already be stopped.
        }
        player?.release()
        player = null
        if (::playButton.isInitialized) updatePlaybackButton()
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()
}
