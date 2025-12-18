package com.example.daftarmahasiswa

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.daftarmahasiswa.model.AppDatabase
import com.example.daftarmahasiswa.model.Student
import com.example.daftarmahasiswa.model.StudentAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var studentAdapter: StudentAdapter
    private var studentToUpdate: Student? = null
    // ... deklarasi variabel view binding/findViewById ...

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNama: EditText = findViewById(R.id.etNama)
        val etNim: EditText = findViewById(R.id.etNim)
        val btnSave: Button = findViewById(R.id.btnSave)
        val rvStudent: RecyclerView = findViewById(R.id.rvStudent)

        // 1. Inisialisasi Database
        db = AppDatabase.getDatabase(this)

        // 2. Setup RecyclerView & Adapter
        studentAdapter = StudentAdapter(arrayListOf(), {
            student ->
            lifecycleScope.launch {
                db.studentDao().deleteStudent(student)
                loadData()
            }
        }, {
            student ->
            studentToUpdate = student
            etNama.setText(student.nama)
            etNim.setText(student.nim)
            btnSave.text = "Update"
        })
        // ... set adapter ke recyclerview ...
        rvStudent.adapter = studentAdapter
        rvStudent.layoutManager = LinearLayoutManager(this)

        // 3. Load Data Awal
        loadData()

        // 4. Aksi Tombol Simpan
        btnSave.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()

            if (studentToUpdate == null) {
                val newStudent = Student(nama = nama, nim = nim)
                lifecycleScope.launch {
                    db.studentDao().insertStudent(newStudent)
                    loadData() // Refresh list setelah simpan
                    etNama.text.clear()
                    etNim.text.clear()
                }
            } else {
                val student = studentToUpdate!!
                student.nama = nama
                student.nim = nim
                lifecycleScope.launch {
                    db.studentDao().updateStudent(student)
                    loadData()
                    etNama.text.clear()
                    etNim.text.clear()
                    btnSave.text = "Simpan"
                    studentToUpdate = null
                }
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val students = db.studentDao().getAllStudents()
            studentAdapter.setData(students) // Pastikan ada fungsi setData di Adapter
            studentAdapter.notifyDataSetChanged()
        }
    }
}
