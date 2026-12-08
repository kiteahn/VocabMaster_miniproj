package com.vocabmaster.ui.quiz

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vocabmaster.AppContainer
import com.vocabmaster.core.base.ViewModelFactory
import com.vocabmaster.core.speech.SpeechService
import com.vocabmaster.core.ui.DauTrang
import com.vocabmaster.core.ui.MauChinh
import com.vocabmaster.core.ui.MauChinhNhat
import com.vocabmaster.core.ui.MauChuPhu
import com.vocabmaster.core.ui.MauDo
import com.vocabmaster.core.ui.MauNen
import com.vocabmaster.core.ui.MauThePhu
import com.vocabmaster.core.ui.MauVang
import com.vocabmaster.core.ui.MauVien
import com.vocabmaster.core.ui.MauXanhDuong
import com.vocabmaster.core.ui.MauXanhLa
import com.vocabmaster.core.ui.VocabTheme
import com.vocabmaster.data.quiz.QuizLogic

class QuizActivity : ComponentActivity() {

    private lateinit var speechService: SpeechService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        speechService = AppContainer.speechService(this)
        val soCauHoi = intent.getIntExtra("SO_CAU_HOI", 5)
        val userId = AppContainer.sessionStore(this).userId().coerceAtLeast(1L)

        val factory = ViewModelFactory {
            QuizViewModel(
                wordRepository = AppContainer.wordRepository(this),
                quizRepository = AppContainer.quizRepository(this),
                challengeRepository = AppContainer.challengeRepository(this),
                userId = userId,
                questionCount = soCauHoi
            )
        }

        setContent {
            val viewModel: QuizViewModel = viewModel(factory = factory)
            VocabTheme {
                QuizScreen(viewModel = viewModel, speechService = speechService)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        speechService.stop()
    }
}

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    speechService: SpeechService
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            DauTrang()
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bài kiểm tra từ vựng",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Trắc nghiệm chọn nghĩa đúng",
                        color = MauChuPhu,
                        fontSize = 13.sp
                    )
                }
                if (!uiState.isLoading && uiState.questionWords.isNotEmpty() && !uiState.isCompleted) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF2A2A5E), RoundedCornerShape(50))
                            .border(1.dp, MauChinh, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Câu ${uiState.currentIndex + 1}/${uiState.questionWords.size}",
                            color = MauChinhNhat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (!uiState.isLoading && uiState.questionWords.isNotEmpty()) {
                LinearProgressIndicator(
                    progress = {
                        if (uiState.isCompleted) 1f
                        else (uiState.currentIndex + 1).toFloat() / uiState.questionWords.size
                    },
                    color = MauChinh,
                    trackColor = MauThePhu,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            when {
                uiState.isLoading -> {
                    Text(text = "Đang tải câu hỏi...", color = MauChuPhu)
                }

                uiState.questionWords.isEmpty() -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MauVien),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Chưa có từ nào để kiểm tra. Hãy thêm từ ở màn hình chính trước.",
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { (context as Activity).finish() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Quay lại")
                            }
                        }
                    }
                }

                uiState.isCompleted -> {
                    val total = uiState.questionWords.size
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MauVien),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Bạn đã hoàn thành bài kiểm tra!",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Điểm: ${uiState.score} / $total",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MauXanhLa
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Xếp loại: ${QuizLogic.rankScore(uiState.score, total)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MauVang
                            )
                            if (uiState.completedChallengeTitles.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "🎉 Hoàn thành thử thách: ${uiState.completedChallengeTitles.joinToString(", ")}",
                                    color = MauXanhDuong,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.startNewQuiz() },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Làm lại", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { (context as Activity).finish() },
                                    border = BorderStroke(1.dp, MauVien),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Quay lại", color = Color.White)
                                }
                            }
                        }
                    }
                }

                else -> {
                    val word = uiState.currentWord ?: return@Column
                    val chieuNguoc = uiState.isReverseDirection
                    val dapAnDung = uiState.correctAnswer

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MauVien),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = if (chieuNguoc) "TIẾNG VIỆT → TIẾNG ANH" else "TIẾNG ANH → TIẾNG VIỆT",
                                color = MauXanhDuong,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (chieuNguoc) {
                                        "\"${word.vietnamese}\" là nghĩa của từ nào?"
                                    } else {
                                        "Từ \"${word.english}\" có nghĩa là gì?"
                                    },
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!chieuNguoc) {
                                    IconButton(onClick = { speechService.speak(word.english) }) {
                                        Icon(
                                            Icons.Filled.PlayArrow,
                                            contentDescription = "Nghe phát âm",
                                            tint = MauXanhDuong
                                        )
                                    }
                                }
                            }
                            if (!chieuNguoc) {
                                Text(
                                    text = word.phonetic,
                                    color = MauChuPhu,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    uiState.currentChoices.chunked(2).forEachIndexed { hang, cacLuaChonHang ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            cacLuaChonHang.forEachIndexed { cot, luaChon ->
                                val chuCai = "ABCD"[hang * 2 + cot]
                                val laDapAnDung = uiState.hasAnswered && luaChon == dapAnDung
                                val laLuaChonSai = uiState.hasAnswered &&
                                    luaChon == uiState.selectedChoice &&
                                    luaChon != dapAnDung

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (!uiState.hasAnswered) {
                                                val correct = viewModel.submitAnswer(luaChon)
                                                if (!correct) {
                                                    Toast.makeText(
                                                        context,
                                                        "Sai rồi! Đáp án đúng: $dapAnDung",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = when {
                                            laDapAnDung -> MauXanhLa
                                            laLuaChonSai -> MauDo
                                            else -> MauVien
                                        }
                                    ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = when {
                                            laDapAnDung -> MauXanhLa
                                            laLuaChonSai -> Color(0xFF991B1B)
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.surfaceVariant,
                                                    RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$chuCai",
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = luaChon,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (laDapAnDung) MauNen else Color.White
                                        )
                                    }
                                }
                            }
                            if (cacLuaChonHang.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    if (uiState.hasAnswered) {
                        Button(
                            onClick = { viewModel.nextQuestion() },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (uiState.currentIndex == uiState.questionWords.size - 1) {
                                    "Xem kết quả"
                                } else {
                                    "Câu tiếp theo"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedButton(
                        onClick = { (context as Activity).finish() },
                        border = BorderStroke(1.dp, MauVien),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Quay lại", color = Color.White)
                    }
                }
            }
        }
    }
}
