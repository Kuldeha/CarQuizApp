package ru.example.carquizapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class QuizActivity : AppCompatActivity() {

    private val questionList = mutableListOf<Question>()
    private var currentIndex = 0
    private var score = 0

    private lateinit var tvCounter: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var optionButtons: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        tvCounter = findViewById(R.id.tvQuestionCounter)
        tvQuestion = findViewById(R.id.tvQuestionText)
        optionButtons = listOf(
            findViewById(R.id.btnOption1),
            findViewById(R.id.btnOption2),
            findViewById(R.id.btnOption3),
            findViewById(R.id.btnOption4)
        )

        loadQuestionsFromAssets()

        if (questionList.isNotEmpty()) {
            showQuestion()
            optionButtons.forEachIndexed { index, button ->
                button.setOnClickListener {
                    checkAnswer(index)
                }
            }
        } else {
            tvCounter.text = "Ошибка"
            tvQuestion.text = "Не удалось загрузить вопросы из assets/questions.txt"
            optionButtons.forEach { it.isEnabled = false }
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

    private fun showQuestion() {
        val question = questionList[currentIndex]
        tvCounter.text = "Вопрос ${currentIndex + 1} из ${questionList.size}"
        tvQuestion.text = question.questionText

        optionButtons.forEachIndexed { idx, button ->
            button.text = question.options.getOrElse(idx) { "" }
            button.isEnabled = true
        }
    }

    private fun checkAnswer(selectedIndex: Int) {
        val question = questionList[currentIndex]
        if (selectedIndex == question.correctIndex) {
            score++
            Toast.makeText(this, "Верно!", Toast.LENGTH_SHORT).show()
        } else {
            val rightAnswer = question.options.getOrElse(question.correctIndex) { "" }
            Toast.makeText(this, "Мимо! Правильно: $rightAnswer", Toast.LENGTH_SHORT).show()
        }

        currentIndex++
        if (currentIndex < questionList.size) {
            showQuestion()
        } else {
            tvCounter.text = "Готово!"
            tvQuestion.text = "Викторина завершена. Правильных ответов: $score из ${questionList.size}"
            optionButtons.forEach { it.isEnabled = false }
        }
    }
}