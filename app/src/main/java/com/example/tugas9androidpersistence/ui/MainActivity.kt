package com.example.tugas9androidpersistence.ui

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.tugas9androidpersistence.PersistenceApplication
import com.example.tugas9androidpersistence.model.StudyNote
import com.example.tugas9androidpersistence.viewmodel.NoteViewModel
import com.example.tugas9androidpersistence.viewmodel.NoteViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val noteViewModel: NoteViewModel by viewModels {
        NoteViewModelFactory((application as PersistenceApplication).repository)
    }

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var saveButton: Button
    private lateinit var cancelEditButton: Button
    private lateinit var noteListContainer: LinearLayout

    private var selectedNote: StudyNote? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupContentView()
        setupActions()
        observeViewModel()
    }

    private fun setupContentView() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(0xFFF8FAFC.toInt())
        }

        val title = TextView(this).apply {
            text = "Tugas 9 Persistence"
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF111827.toInt())
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Simpan, tampilkan, ubah, dan hapus catatan menggunakan Room Database."
            textSize = 14f
            setTextColor(0xFF4B5563.toInt())
            setPadding(0, dp(6), 0, dp(16))
        }
        root.addView(subtitle, matchWrap())

        titleInput = EditText(this).apply {
            hint = "Judul catatan"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setSingleLine(true)
        }
        root.addView(titleInput, matchWrap())

        descriptionInput = EditText(this).apply {
            hint = "Isi catatan"
            minLines = 3
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }
        root.addView(descriptionInput, matchWrap())

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, dp(12))
        }

        saveButton = Button(this).apply {
            text = "Simpan"
        }
        actionRow.addView(saveButton, weightWrap(1f))

        cancelEditButton = Button(this).apply {
            text = "Batal Edit"
            visibility = View.GONE
        }
        actionRow.addView(cancelEditButton, weightWrap(1f))
        root.addView(actionRow, matchWrap())

        val listTitle = TextView(this).apply {
            text = "Data Catatan Lokal"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF111827.toInt())
            setPadding(0, dp(4), 0, dp(8))
        }
        root.addView(listTitle, matchWrap())

        val scrollView = ScrollView(this)
        noteListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scrollView.addView(noteListContainer, matchWrap())
        root.addView(scrollView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))

        setContentView(root)
    }

    private fun setupActions() {
        saveButton.setOnClickListener {
            val title = titleInput.text.toString()
            val description = descriptionInput.text.toString()

            if (title.isBlank() || description.isBlank()) {
                Toast.makeText(this, "Judul dan isi catatan wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentNote = selectedNote
            if (currentNote == null) {
                noteViewModel.addNote(title, description)
            } else {
                noteViewModel.updateNote(currentNote, title, description)
            }
            clearForm()
        }

        cancelEditButton.setOnClickListener {
            clearForm()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    noteViewModel.notes.collect { notes ->
                        renderNotes(notes)
                    }
                }

                launch {
                    noteViewModel.message.collect { message ->
                        message?.let {
                            Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                            noteViewModel.clearMessage()
                        }
                    }
                }
            }
        }
    }

    private fun renderNotes(notes: List<StudyNote>) {
        noteListContainer.removeAllViews()

        if (notes.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "Belum ada data. Tambahkan catatan pertama Anda."
                textSize = 14f
                setTextColor(0xFF6B7280.toInt())
                setPadding(0, dp(12), 0, dp(12))
            }
            noteListContainer.addView(emptyText, matchWrap())
            return
        }

        notes.forEach { note ->
            noteListContainer.addView(createNoteCard(note), cardParams())
        }
    }

    private fun createNoteCard(note: StudyNote): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = GradientDrawable().apply {
                setColor(0xFFFFFFFF.toInt())
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), 0xFFE5E7EB.toInt())
            }
        }

        val noteTitle = TextView(this).apply {
            text = note.title
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF111827.toInt())
        }
        card.addView(noteTitle, matchWrap())

        val noteDescription = TextView(this).apply {
            text = note.description
            textSize = 14f
            setTextColor(0xFF374151.toInt())
            setPadding(0, dp(6), 0, dp(8))
        }
        card.addView(noteDescription, matchWrap())

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val editButton = Button(this).apply {
            text = "Edit"
            setOnClickListener {
                selectedNote = note
                titleInput.setText(note.title)
                descriptionInput.setText(note.description)
                saveButton.text = "Update"
                cancelEditButton.visibility = View.VISIBLE
            }
        }
        buttonRow.addView(editButton, weightWrap(1f))

        val deleteButton = Button(this).apply {
            text = "Hapus"
            setOnClickListener {
                noteViewModel.deleteNote(note)
                if (selectedNote?.id == note.id) {
                    clearForm()
                }
            }
        }
        buttonRow.addView(deleteButton, weightWrap(1f))

        card.addView(buttonRow, matchWrap())
        return card
    }

    private fun clearForm() {
        selectedNote = null
        titleInput.text.clear()
        descriptionInput.text.clear()
        saveButton.text = "Simpan"
        cancelEditButton.visibility = View.GONE
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun matchWrap(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun weightWrap(weight: Float): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            0,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            weight
        ).apply {
            marginEnd = dp(6)
        }
    }

    private fun cardParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(10)
        }
    }
}
