package ru.example.carquizapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class QuizActivity : AppCompatActivity() {

    private val questionList = mutableListOf<Question>()
    private var currentQuestionIndex = 0
    private var score = 0

    private lateinit var tvQuestionCount: TextView
    private lateinit var tvQuestionText: TextView
    private lateinit var btnOptions: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        tvQuestionCount = findViewById(R.id.tvQuestionCounter)
        tvQuestionText = findViewById(R.id.tvQuestionText)
        btnOptions = listOf(
            findViewById(R.id.btnOption1),
            findViewById(R.id.btnOption2),
            findViewById(R.id.btnOption3),
            findViewById(R.id.btnOption4)
        )

        loadQuestionsFromAssets()

        if (questionList.isEmpty()) {
            tvQuestionCount.text = "Ошибка"
            tvQuestionText.text = "Не удалось загрузить вопросы из assets/questions.txt"
            btnOptions.forEach { it.isEnabled = false }
            return
        }

        showNextQuestion()

        btnOptions.forEachIndexed { index, button ->
            button.setOnClickListener {
                checkAnswer(index)
            }
        }
    }

    private fun loadQuestionsFromAssets() {
        questionList.clear()
        BufferedReader(InputStreamReader(assets.open("questions.txt"))).use { reader ->
            var line = reader.readLine()
            while (line != null) {
                if (line.isNotBlank()) {
                    val parts = line.split("|")
                    if (parts.size == 6) {
                        val questionText = parts[0].trim()
                        val options = listOf(
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim()
                        )
                        val correctIndex = parts[5].trim().toIntOrNull() ?: 0
                        questionList.add(Question(questionText, options, correctIndex))
                    }
                }
                line = reader.readLine()
            }
        }
    }

    private fun showNextQuestion() {
        if (currentQuestionIndex >= questionList.size) {
            val intent = Intent(this, ResultActivity::class.java).apply {
                putExtra(ResultActivity.EXTRA_SCORE, score)
                putExtra(ResultActivity.EXTRA_TOTAL, questionList.size)
            }
            startActivity(intent)
            finish()
            return
        }

        val question = questionList[currentQuestionIndex]
        tvQuestionCount.text = "Вопрос ${currentQuestionIndex + 1} из ${questionList.size}"
        tvQuestionText.text = question.questionText

        btnOptions.forEachIndexed { index, button ->
            button.text = question.options.getOrElse(index) { "" }
            button.isEnabled = true
        }
    }

    private fun checkAnswer(selectedIndex: Int) {
        val question = questionList[currentQuestionIndex]
        if (selectedIndex == question.correctIndex) {
            score++
            Toast.makeText(this, "Верно!", Toast.LENGTH_SHORT).show()
        } else {
            val rightAnswer = question.options.getOrElse(question.correctIndex) { "" }
            Toast.makeText(this, "Мимо! Правильно: $rightAnswer", Toast.LENGTH_SHORT).show()
        }

        currentQuestionIndex++
        showNextQuestion()
    }
}