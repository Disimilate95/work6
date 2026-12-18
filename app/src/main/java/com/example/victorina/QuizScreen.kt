package com.example.victorina



import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.victorina.ui.theme.CorrectColor
import com.example.victorina.ui.theme.QuizTheme
import com.example.victorina.ui.theme.WrongColor
import androidx.compose.foundation.layout.ColumnScope

@Composable
fun QuizScreen(
    state: QuizUiState,
    onEvent: (QuizEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        if (state.isFinished) {
            ResultContent(
                score = state.score,
                total = state.totalQuestions,
                onRestart = { onEvent(QuizEvent.Restart) }
            )
        } else {
            QuestionContent(state = state, onEvent = onEvent)
        }
    }
}

@Composable
private fun ColumnScope.QuestionContent(
    state: QuizUiState,
    onEvent: (QuizEvent) -> Unit
) {
    ProgressHeader(
        current = state.currentIndex + 1,
        total = state.totalQuestions
    )

    QuestionCard(
        text = state.currentQuestion.text,
        modifier = Modifier.padding(vertical = 24.dp)
    )

    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.currentQuestion.options.forEachIndexed { index, option ->
            AnswerOption(
                letter = ('A' + index).toString(),
                text = option,
                status = answerStatus(
                    index = index,
                    correctIndex = state.currentQuestion.correctIndex,
                    selectedIndex = state.selectedIndex
                ),
                onClick = { onEvent(QuizEvent.SelectAnswer(index)) }
            )
        }
    }

    // Состояние "ответ не выбран": кнопка неактивна, подсказка
    if (!state.isAnswered) {
        Text(
            text = "Выберите один из вариантов",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            textAlign = TextAlign.Center
        )
    }

    Button(
        onClick = { onEvent(QuizEvent.Next) },
        enabled = state.isAnswered,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (state.isLastQuestion) "Завершить" else "Дальше",
            fontSize = 18.sp,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}

@Composable
fun ProgressHeader(current: Int, total: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Вопрос $current из $total",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(
            progress = { current.toFloat() / total },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun QuestionCard(text: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Text(
            text = text,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(20.dp)
        )
    }
}

// Состояние варианта ответа
enum class AnswerStatus { Normal, Correct, Wrong }

private fun answerStatus(index: Int, correctIndex: Int, selectedIndex: Int?): AnswerStatus =
    when {
        selectedIndex == null -> AnswerStatus.Normal
        index == correctIndex -> AnswerStatus.Correct // правильный подсвечиваем всегда
        index == selectedIndex -> AnswerStatus.Wrong  // выбранный неверный
        else -> AnswerStatus.Normal
    }

@Composable
fun AnswerOption(
    letter: String,
    text: String,
    status: AnswerStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = when (status) {
        AnswerStatus.Normal -> MaterialTheme.colorScheme.surfaceVariant
        AnswerStatus.Correct -> CorrectColor
        AnswerStatus.Wrong -> WrongColor
    }
    val content = if (status == AnswerStatus.Normal) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        Color.White
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .then(Modifier),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = content
                )
            }
            Text(
                text = text,
                fontSize = 17.sp,
                color = content,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ResultContent(
    score: Int,
    total: Int,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val message = when {
        score == total -> "Отлично! Всё верно!"
        score >= total * 0.7 -> "Хороший результат!"
        score >= total * 0.4 -> "Неплохо, можно лучше"
        else -> "Стоит повторить материал"
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Результат",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "$score из $total",
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Text(
            text = message,
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        Button(onClick = onRestart) {
            Text(text = "Начать заново", fontSize = 18.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuestionPreview() {
    QuizTheme {
        QuizScreen(
            state = QuizUiState(currentIndex = 2, selectedIndex = 1, score = 2),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultPreview() {
    QuizTheme {
        QuizScreen(
            state = QuizUiState(score = 8, isFinished = true),
            onEvent = {}
        )
    }
}