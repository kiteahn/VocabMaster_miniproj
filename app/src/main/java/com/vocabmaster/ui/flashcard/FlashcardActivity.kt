package com.vocabmaster.ui.flashcard

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.graphicsLayer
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
import com.vocabmaster.core.ui.MauNen
import com.vocabmaster.core.ui.MauThePhu
import com.vocabmaster.core.ui.MauVang
import com.vocabmaster.core.ui.MauVien
import com.vocabmaster.core.ui.MauXanhDuong
import com.vocabmaster.core.ui.MauXanhLa
import com.vocabmaster.core.ui.VocabTheme

class FlashcardActivity : ComponentActivity() {

    private lateinit var speechService: SpeechService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        speechService = AppContainer.speechService(this)
        val userId = AppContainer.sessionStore(this).userId().coerceAtLeast(1L)
        val factory = ViewModelFactory {
            FlashcardViewModel(
                wordRepository = AppContainer.wordRepository(this),
                challengeRepository = AppContainer.challengeRepository(this),
                userId = userId
            )
        }

        setContent {
            val viewModel: FlashcardViewModel = viewModel(factory = factory)
            VocabTheme {
                FlashcardScreen(viewModel = viewModel, speechService = speechService)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        speechService.stop()
    }
}

@Composable
fun FlashcardScreen(
    viewModel: FlashcardViewModel,
    speechService: SpeechService
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val gocXoay by animateFloatAsState(
        targetValue = if (uiState.isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "latThe3D"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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

            when {
                uiState.isLoading -> {
                    Text(text = "Đang tải thẻ...", color = MauChuPhu)
                }

                uiState.words.isEmpty() -> {
                    Text(
                        text = "Chưa có từ nào để ôn tập. Hãy thêm từ ở màn hình chính trước.",
                        color = Color.White
                    )
                }

                else -> {
                    val word = uiState.currentWord ?: return@Column
                    val dangHienMatTruoc = gocXoay <= 90f

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Luyện Flashcard",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Lật thẻ ghi nhớ phản xạ từ vựng",
                                color = MauChuPhu,
                                fontSize = 13.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF2A2A5E), RoundedCornerShape(50))
                                .border(1.dp, MauChinh, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Thẻ ${uiState.currentIndex + 1}/${uiState.words.size}",
                                color = MauChinhNhat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (uiState.currentIndex + 1).toFloat() / uiState.words.size },
                        color = MauChinh,
                        trackColor = MauThePhu,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                            .graphicsLayer {
                                rotationY = gocXoay
                                cameraDistance = 12f * density
                            }
                            .clickable { viewModel.flipCard() },
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, if (!dangHienMatTruoc) MauChinh else MauVien),
                        colors = CardDefaults.cardColors(
                            containerColor = if (!dangHienMatTruoc) MauThePhu else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    rotationY = if (dangHienMatTruoc) 0f else 180f
                                }
                                .padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, MauXanhDuong, RoundedCornerShape(50))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = word.level,
                                        color = MauXanhDuong,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                if (word.learned) {
                                    Box(
                                        modifier = Modifier
                                            .background(MauXanhLa, RoundedCornerShape(50))
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "✓ Đã học",
                                            color = MauNen,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = if (word.favorite) "★" else "☆",
                                    fontSize = 22.sp,
                                    color = if (word.favorite) MauVang else MauChuPhu,
                                    modifier = Modifier.clickable { viewModel.toggleFavorite(word) }
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (dangHienMatTruoc) {
                                    Text(
                                        text = word.english,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = word.phonetic,
                                        fontSize = 18.sp,
                                        color = MauChuPhu,
                                        fontStyle = FontStyle.Italic
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = { speechService.speak(word.english) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text("🔊 Phát âm")
                                    }
                                } else {
                                    Text(
                                        text = "NGHĨA TIẾNG VIỆT",
                                        color = MauXanhDuong,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = word.vietnamese,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "CÂU VÍ DỤ",
                                        color = MauXanhDuong,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "\"${word.example}\"",
                                        color = MauChuPhu,
                                        fontStyle = FontStyle.Italic,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.flipCard() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Lật thẻ")
                        }
                        Button(
                            onClick = { speechService.speak(word.english) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(0.8f)
                        ) {
                            Text("Nghe")
                        }
                        Button(
                            onClick = { viewModel.nextCard() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MauChinh,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Text("Từ tiếp theo")
                        }
                    }
                    TextButton(
                        onClick = { viewModel.previousCard() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("< Quay lại từ trước", color = MauChuPhu)
                    }
                    Button(
                        onClick = { viewModel.markLearned(word) },
                        enabled = !word.learned,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MauXanhLa,
                            contentColor = MauNen
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (word.learned) "Đã thuộc" else "Đánh dấu đã thuộc",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { (context as Activity).finish() },
                border = BorderStroke(1.dp, MauVien),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Quay lại", color = Color.White)
            }
        }
    }
}
