package com.vocabmaster.ui.challenge

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.vocabmaster.core.ui.enableDarkEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vocabmaster.AppContainer
import com.vocabmaster.core.base.ViewModelFactory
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
import com.vocabmaster.core.ui.TheThongKe
import com.vocabmaster.core.ui.VocabHeaderBar
import com.vocabmaster.core.ui.VocabTheme
import com.vocabmaster.data.challenge.Challenge
import com.vocabmaster.data.quiz.QuizResult
import com.vocabmaster.data.vocab.WordStats
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class ChallengeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableDarkEdgeToEdge()

        val userId = AppContainer.sessionStore(this).userId().coerceAtLeast(1L)
        val factory = ViewModelFactory {
            ChallengeViewModel(
                challengeRepository = AppContainer.challengeRepository(this),
                quizRepository = AppContainer.quizRepository(this),
                userId = userId
            )
        }

        setContent {
            val viewModel: ChallengeViewModel = viewModel(factory = factory)
            VocabTheme {
                ChallengeScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ChallengeScreen(viewModel: ChallengeViewModel) {
    val context = LocalContext.current
    val challenges by viewModel.challenges.collectAsState()
    val totalPoints by viewModel.totalPoints.collectAsState()
    val quizHistory by viewModel.quizHistory.collectAsState()
    val quizStats by viewModel.quizStats.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val sessionStore = remember { AppContainer.sessionStore(context) }
    val tenNguoiDung = remember { sessionStore.displayName().ifBlank { "bạn" } }
    val wordStats by remember { AppContainer.wordRepository(context).stats }.collectAsState(initial = WordStats())

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            VocabHeaderBar(
                subtitle = "Xin chào, $tenNguoiDung",
                streakCount = wordStats.learned,
                xpPoints = totalPoints
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Thử thách & Thành tích",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Lưu trữ độc lập trong Challenge & Quiz Database",
                        color = MauChuPhu,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .background(Color(0xFF2A2A5E), RoundedCornerShape(50))
                        .border(1.dp, MauVang, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$totalPoints điểm",
                        color = MauVang,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TheThongKe(
                        tieuDe = "Đã hoàn thành",
                        giaTri = "${challenges.count { it.isCompleted }}/${challenges.size}",
                        moTa = "Thử thách",
                        mauTieuDe = MauXanhLa,
                        mauGiaTri = MauXanhLa,
                        modifier = Modifier.weight(1f)
                    )
                    TheThongKe(
                        tieuDe = "Số lần Quiz",
                        giaTri = "${quizStats.totalQuizzes}",
                        moTa = "Cao nhất: ${quizStats.bestScore}",
                        mauTieuDe = MauXanhDuong,
                        mauGiaTri = MauXanhDuong,
                        modifier = Modifier.weight(1f)
                    )
                    TheThongKe(
                        tieuDe = "Trung bình",
                        giaTri = "${quizStats.averagePercent}%",
                        moTa = "Độ chính xác",
                        mauTieuDe = MauChinhNhat,
                        mauGiaTri = Color.White,
                        modifier = Modifier.weight(1f)
                    )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                item(key = "header_challenges") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Danh sách thử thách",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::resetChallenges) {
                            Text("Đặt lại", color = MauXanhDuong, fontSize = 12.sp)
                        }
                    }
                }

                items(challenges, key = { "c_${it.id}" }) { challenge ->
                    ChallengeCard(challenge)
                }

                item(key = "header_history") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Lịch sử làm bài Quiz",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        if (quizHistory.isNotEmpty()) {
                            TextButton(onClick = viewModel::clearQuizHistory) {
                                Text("Xóa lịch sử", color = MauDo, fontSize = 12.sp)
                            }
                        }
                    }
                }

                if (quizHistory.isEmpty()) {
                    item(key = "empty_history") {
                        Text(
                            text = "Chưa có lượt làm bài kiểm tra nào.",
                            color = MauChuPhu,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                } else {
                    items(quizHistory, key = { "q_${it.id}" }) { result ->
                        QuizHistoryCard(result)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = { (context as Activity).finish() },
                border = BorderStroke(1.dp, MauVien),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Quay lại")
            }
        }
    }
}

@Composable
private fun ChallengeCard(challenge: Challenge) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (challenge.isCompleted) MauXanhLa.copy(alpha = 0.6f) else MauVien),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = challenge.title,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .background(
                            if (challenge.isCompleted) MauXanhLa else MauThePhu,
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (challenge.isCompleted) "✓ +${challenge.rewardPoints}đ" else "+${challenge.rewardPoints}đ",
                        color = if (challenge.isCompleted) MauNen else MauVang,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = challenge.description, color = MauChuPhu, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { challenge.progressFraction },
                    color = if (challenge.isCompleted) MauXanhLa else MauChinh,
                    trackColor = MauThePhu,
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${challenge.currentCount}/${challenge.targetCount}",
                    color = MauChuPhu,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private val HISTORY_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter
    .ofPattern("dd/MM/yyyy HH:mm")
    .withZone(ZoneId.systemDefault())

@Composable
private fun QuizHistoryCard(result: QuizResult) {
    val timeText = remember(result.completedAt) {
        HISTORY_TIME_FORMATTER.format(Instant.ofEpochMilli(result.completedAt))
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MauVien),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Điểm: ${result.score} / ${result.totalQuestions}",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )
                Text(text = timeText, color = MauChuPhu, fontSize = 12.sp)
            }
            Text(
                text = result.rank,
                color = MauVang,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}
