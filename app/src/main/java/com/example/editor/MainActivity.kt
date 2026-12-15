package com.example.editor

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var editor: EditText
    private var currentUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        editor = EditText(this).apply {
            setBackgroundColor(0xFFFFFFFF.toInt())
            setTextColor(0xFF000000.toInt())
            setPadding(24, 24, 24, 24)
            gravity = Gravity.TOP or Gravity.START
            typeface = Typeface.MONOSPACE
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                    InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        }
        setContentView(editor)
        title = "Untitled"
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, MENU_NEW, 0, "Baru")
        menu.add(0, MENU_OPEN, 1, "Buka")
        menu.add(0, MENU_SAVE, 2, "Simpan")
        menu.add(0, MENU_SAVE_AS, 3, "Simpan sebagai")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            MENU_NEW -> {
                currentUri = null
                editor.setText("")
                title = "Untitled"
            }
            MENU_OPEN -> launch(Intent.ACTION_OPEN_DOCUMENT, REQ_OPEN, "*/*")
            MENU_SAVE -> currentUri?.let(::saveTo) ?: launch(Intent.ACTION_CREATE_DOCUMENT, REQ_SAVE, "text/plain")
            MENU_SAVE_AS -> launch(Intent.ACTION_CREATE_DOCUMENT, REQ_SAVE, "text/plain")
        }
        return true
    }

    private fun launch(action: String, request: Int, mime: String) {
        val intent = Intent(action)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType(mime)
        if (action == Intent.ACTION_CREATE_DOCUMENT) intent.putExtra(Intent.EXTRA_TITLE, "catatan.txt")
        startActivityForResult(intent, request)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data ?: return
        if (resultCode != RESULT_OK) return

        if (requestCode == REQ_OPEN) {
            try {
                contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                    editor.setText(it.readText())
                }
                currentUri = uri
                title = uri.lastPathSegment ?: "File"
            } catch (e: Exception) {
                toast("Gagal membuka: ${e.message}")
            }
        } else if (requestCode == REQ_SAVE) {
            currentUri = uri
            saveTo(uri)
        }
    }

    private fun saveTo(uri: Uri) {
        try {
            contentResolver.openOutputStream(uri, "wt")?.use {
                it.write(editor.text.toString().toByteArray())
            }
            toast("Tersimpan")
        } catch (e: Exception) {
            toast("Gagal menyimpan: ${e.message}")
        }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    companion object {
        private const val MENU_NEW = 1
        private const val MENU_OPEN = 2
        private const val MENU_SAVE = 3
        private const val MENU_SAVE_AS = 4
        private const val REQ_OPEN = 1
        private const val REQ_SAVE = 2
    }
}
