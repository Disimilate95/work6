package com.example.victorina



import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Один вопрос: текст, варианты и индекс правильного ответа
data class Question(
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

// Вопросы хранятся в локальном списке
val quizQuestions = listOf(
    Question(
        "Какое ключевое слово объявляет неизменяемую переменную в Kotlin?",
        listOf("var", "val", "let", "const"), 1
    ),
    Question(
        "Как называется современный декларативный UI-фреймворк для Android?",
        listOf("Jetpack Compose", "Swing", "Flutter", "React"), 0
    ),
    Question(
        "Какая аннотация нужна функции, которая рисует интерфейс в Compose?",
        listOf("@Preview", "@UI", "@Composable", "@Screen"), 2
    ),
    Question(
        "Какой контейнер раскладывает элементы вертикально, друг под другом?",
        listOf("Row", "Box", "Column", "Grid"), 2
    ),
    Question(
        "Какой контейнер накладывает элементы друг на друга?",
        listOf("Box", "Row", "Column", "Lazy"), 0
    ),
    Question(
        "В каких единицах задаётся размер текста в Compose?",
        listOf("dp", "px", "mm", "sp"), 3
    ),
    Question(
        "Для чего нужен ViewModel?",
        listOf(
            "Для рисования кнопок",
            "Для хранения состояния экрана и логики",
            "Для подключения к интернету",
            "Для создания иконок"
        ), 1
    ),
    Question(
        "Что такое StateFlow?",
        listOf(
            "Тип картинки",
            "Менеджер файлов",
            "Поток данных, который хранит текущее состояние",
            "Вид анимации"
        ), 2
    ),
    Question(
        "Что делает аннотация @Preview?",
        listOf(
            "Запускает приложение на телефоне",
            "Показывает composable прямо в Android Studio",
            "Удаляет функцию",
            "Сохраняет данные"
        ), 1
    ),
    Question(
        "Что означает dp?",
        listOf(
            "Пиксели, не зависящие от плотности экрана",
            "Динамические пакеты",
            "Двойные пиксели",
            "Данные профиля"
        ), 0
    )
)

// Единое состояние экрана
data class QuizUiState(
    val questions: List<Question> = quizQuestions,
    val currentIndex: Int = 0,
    val selectedIndex: Int? = null, // null = ответ ещё не выбран
    val score: Int = 0,
    val isFinished: Boolean = false
) {
    val currentQuestion: Question get() = questions[currentIndex]
    val totalQuestions: Int get() = questions.size
    val isAnswered: Boolean get() = selectedIndex != null
    val isLastQuestion: Boolean get() = currentIndex == questions.lastIndex
}

// События (команды) от UI
sealed interface QuizEvent {
    data class SelectAnswer(val index: Int) : QuizEvent
    data object Next : QuizEvent
    data object Restart : QuizEvent
}

class QuizViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    fun onEvent(event: QuizEvent) {
        when (event) {
            is QuizEvent.SelectAnswer -> selectAnswer(event.index)
            QuizEvent.Next -> next()
            QuizEvent.Restart -> restart()
        }
    }

    private fun selectAnswer(index: Int) {
        _uiState.update { state ->
            if (state.isAnswered) return@update state // повторно отвечать нельзя
            val isCorrect = index == state.currentQuestion.correctIndex
            state.copy(
                selectedIndex = index,
                score = if (isCorrect) state.score + 1 else state.score
            )
        }
    }

    private fun next() {
        _uiState.update { state ->
            if (!state.isAnswered) return@update state // без ответа дальше нельзя
            if (state.isLastQuestion) {
                state.copy(isFinished = true)
            } else {
                state.copy(currentIndex = state.currentIndex + 1, selectedIndex = null)
            }
        }
    }

    private fun restart() {
        _uiState.value = QuizUiState()
    }
}