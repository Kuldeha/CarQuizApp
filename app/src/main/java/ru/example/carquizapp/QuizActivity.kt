package ru.example.carquizapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

data class CarQuestion(
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

class QuizActivity : AppCompatActivity() {

    private lateinit var tvCounter: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var optionButtons: List<Button>

    private val questions = listOf(
        CarQuestion(
            text = "Какой привод у классического BMW M3 (E46)?",
            options = listOf("Задний привод", "Передний привод", "Полный привод", "Подключаемый полный"),
            correctIndex = 0
        ),
        CarQuestion(
            text = "Какая марка выпускает модель Skyline GT-R?",
            options = listOf("Toyota", "Nissan", "Honda", "Subaru"),
            correctIndex = 1
        ),
        CarQuestion(
            text = "Что означает аббревиатура ABS в автомобиле?",
            options = listOf(
                "Система курсовой устойчивости",
                "Антиблокировочная система тормозов",
                "Автоматическая коробка передач",
                "Турбонаддув"
            ),
            correctIndex = 1
        ),
        CarQuestion(
            text = "Какая страна является родиной бренда Porsche?",
            options = listOf("Италия", "США", "Германия", "Франция"),
            correctIndex = 2
        ),
        CarQuestion(
            text = "Какой тип двигателя ставили на легендарную Mazda RX-7 (FD)?",
            options = listOf("Роторно-поршневой", "Дизельный V8", "Оппозитный 6-цилиндровый", "Гибридный"),
            correctIndex = 0
        )
    )

    private var currentIndex = 0
    private var score = 0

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

        showQuestion()

        optionButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                checkAnswer(index)
            }
        }
    }

    private fun showQuestion() {
        val question = questions[currentIndex]
        tvCounter.text = "Вопрос ${currentIndex + 1} из ${questions.size}"
        tvQuestion.text = question.text

        optionButtons.forEachIndexed { idx, button ->
            button.text = question.options[idx]
            button.isEnabled = true
        }
    }

    private fun checkAnswer(selectedIndex: Int) {
        val question = questions[currentIndex]
        if (selectedIndex == question.correctIndex) {
            score++
            Toast.makeText(this, "Верно!", Toast.LENGTH_SHORT).show()
        } else {
            val rightAnswer = question.options[question.correctIndex]
            Toast.makeText(this, "Мимо! Правильно: $rightAnswer", Toast.LENGTH_SHORT).show()
        }

        currentIndex++
        if (currentIndex < questions.size) {
            showQuestion()
        } else {
            tvCounter.text = "Готово!"
            tvQuestion.text = "Викторина завершена. Правильных ответов: $score из ${questions.size}"
            optionButtons.forEach { it.isEnabled = false }
        }
    }
}