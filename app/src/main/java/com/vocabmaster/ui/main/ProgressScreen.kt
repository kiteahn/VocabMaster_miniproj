package com.vocabmaster.ui.main

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocabmaster.core.ui.MauChinh
import com.vocabmaster.core.ui.MauChuPhu
import com.vocabmaster.core.ui.MauThePhu
import com.vocabmaster.core.ui.MauVang
import com.vocabmaster.core.ui.MauVien
import com.vocabmaster.core.ui.MauXanhDuong
import com.vocabmaster.core.ui.MauXanhLa
import com.vocabmaster.core.ui.TheThongKe
import com.vocabmaster.data.challenge.Challenge
import com.vocabmaster.data.quiz.QuizStats
import com.vocabmaster.data.vocab.LevelStat
import com.vocabmaster.data.vocab.WordStats

@Composable
fun ManHinhTienDo(
    stats: WordStats,
    levelStats: List<LevelStat>,
    quizStats: QuizStats,
    challenges: List<Challenge>,
    challengePoints: Int,
    onMoThuThach: () -> Unit,
    onKhoiPhuc: () -> Unit
) {
    val tongSo = stats.total
    val daHoc = stats.learned
    val chuaHoc = stats.unlearned
    val yeuThich = stats.favorite
    val phanTram = stats.learnedPercent
    val completedChallenges = challenges.count { it.isCompleted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Thống kê tiến độ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Theo dõi hành trình ghi nhớ và làm chủ từ vựng",
                color = MauChuPhu,
                fontSize = 13.sp
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MauVien),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Tỷ lệ hoàn thành", color = MauChuPhu, fontSize = 12.sp)
                        Text(
                            text = "$daHoc / $tongSo từ",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "$phanTram%",
                        color = MauChinh,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { if (tongSo == 0) 0f else daHoc.toFloat() / tongSo },
                    color = MauChinh,
                    trackColor = MauThePhu,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    Text(text = "Khởi đầu (0%)", color = MauChuPhu, fontSize = 11.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(text = "Mục tiêu 100%", color = MauChuPhu, fontSize = 11.sp)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TheThongKe("Tổng số từ", "$tongSo", "Từ trong từ điển", MauChuPhu, Color.White, Modifier.weight(1f))
            TheThongKe("Đã học", "$daHoc", "Chiếm $phanTram% tổng số", MauXanhLa, MauXanhLa, Modifier.weight(1f))
            TheThongKe("Chưa học", "$chuaHoc", "Cần ôn tập tiếp", MauChuPhu, Color.White, Modifier.weight(1f))
            TheThongKe("Yêu thích", "$yeuThich", "Từ được gắn dấu sao", MauVang, MauVang, Modifier.weight(1f))
        }

        // Tong quan Quiz & Challenge (tu QuizDatabase & ChallengeDatabase)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MauVien),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Thử thách & Kiểm tra",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TheThongKe(
                        tieuDe = "Điểm thử thách",
                        giaTri = "$challengePoints",
                        moTa = "$completedChallenges/${challenges.size} hoàn thành",
                        mauTieuDe = MauVang,
                        mauGiaTri = MauVang,
                        modifier = Modifier.weight(1f)
                    )
                    TheThongKe(
                        tieuDe = "Bài kiểm tra",
                        giaTri = "${quizStats.totalQuizzes}",
                        moTa = "TB ${quizStats.averagePercent}% • Max ${quizStats.bestScore}",
                        mauTieuDe = MauXanhDuong,
                        mauGiaTri = MauXanhDuong,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onMoThuThach,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Xem Thử thách & Lịch sử Quiz", fontWeight = FontWeight.Bold)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MauVien),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Phân loại theo cấp độ (Level)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = levelStats.joinToString(", ") { it.level },
                        color = MauChuPhu,
                        fontSize = 12.sp
                    )
                }
                levelStats.forEach { mucDo ->
                    val tongMucDo = mucDo.total
                    val hocMucDo = mucDo.learned
                    val ptMucDo = mucDo.percent
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .border(1.dp, MauXanhDuong, RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            // Sua loi hien thi object LevelStat -> mucDo.level
                            Text(
                                text = "Cấp ${mucDo.level}",
                                color = MauXanhDuong,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$hocMucDo/$tongMucDo từ đã học",
                            color = MauChuPhu,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$ptMucDo%",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { if (tongMucDo == 0) 0f else hocMucDo.toFloat() / tongMucDo },
                        color = MauXanhDuong,
                        trackColor = MauThePhu,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MauVien),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Mẹo học từ vựng hiệu quả:",
                    color = MauVang,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Học mỗi ngày 5–10 từ với Flashcard kết hợp làm bài kiểm tra trắc nghiệm giúp tăng khả năng ghi nhớ dài hạn lên tới 85%.",
                    color = MauChuPhu,
                    fontSize = 13.sp
                )
            }
        }

        OutlinedButton(
            onClick = onKhoiPhuc,
            border = BorderStroke(1.dp, MauVien),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Khôi phục dữ liệu mẫu ban đầu", fontWeight = FontWeight.SemiBold)
        }
    }
}
