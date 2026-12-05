package com.nitin.musicwidget

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val pickAudio = 1001
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(android.graphics.Color.rgb(5, 5, 8))
        }
        root.addView(TextView(this).apply {
            text = "AMOLED MUSIC WIDGET"; textSize = 20f
            setTextColor(android.graphics.Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "Select MP3 files from your phone, then add the widget to your home screen."
            textSize = 14f; setTextColor(0xFFB8B1C5.toInt()); setPadding(0, 18, 0, 24)
        })
        root.addView(Button(this).apply {
            text = "CHOOSE MP3 FILES"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE); type = "audio/*"
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                }
                startActivityForResult(intent, pickAudio)
            }
        })
        setContentView(root)
    }

    @Deprecated("Deprecated API retained for broad compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != pickAudio || resultCode != Activity.RESULT_OK || data == null) return
        val uris = mutableListOf<Uri>()
        data.clipData?.let { clip -> for (i in 0 until clip.itemCount) uris.add(clip.getItemAt(i).uri) }
        data.data?.let { if (uris.isEmpty()) uris.add(it) }
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            }
            val strings = ArrayList(uris.map { it.toString() })
            getSharedPreferences("music", MODE_PRIVATE).edit().putString("playlist", strings.joinToString("|")).apply()
            val service = Intent(this, PlaybackService::class.java).apply {
                action = PlaybackService.ACTION_LOAD
                putStringArrayListExtra(PlaybackService.EXTRA_URIS, strings)
            }
            androidx.core.content.ContextCompat.startForegroundService(this, service)
            MusicWidgetProvider.refresh(this)
        }
    }
}
