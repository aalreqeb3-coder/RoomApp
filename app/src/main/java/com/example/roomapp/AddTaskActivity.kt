package com.example.roomapp

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream

class AddTaskActivity : AppCompatActivity() {

    private var savedImagePath: String = ""
    private lateinit var ivPreview: ImageView

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                ivPreview.setImageURI(uri)
                savedImagePath = copyImageToInternalStorage(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "حدث خطأ أثناء تحميل الصورة", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        ivPreview = findViewById(R.id.ivPreview)
        val btnPickImage: Button = findViewById(R.id.btnPickImage)
        val etTitle: EditText = findViewById(R.id.etTitle)
        val etDescription: EditText = findViewById(R.id.etDescription)
        val btnSaveTask: Button = findViewById(R.id.btnSaveTask)

        btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnSaveTask.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDescription.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(this, "الرجاء إدخال عنوان المهمة", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val task = Task(title, desc, savedImagePath)
            AppDatabase.getDatabase(this).taskDao().insert(task)

            Toast.makeText(this, "تم الحفظ بنجاح", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun copyImageToInternalStorage(uri: Uri): String {
        val inputStream = contentResolver.openInputStream(uri) ?: return ""
        val file = File(filesDir, "task_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()
        return file.absolutePath
    }
}