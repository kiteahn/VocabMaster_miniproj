package com.vocabmaster.ui.main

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocabmaster.core.ui.LucideIcons
import com.vocabmaster.core.ui.MauChinh
import com.vocabmaster.core.ui.MauChuPhu
import com.vocabmaster.core.ui.MauHongDo
import com.vocabmaster.core.ui.MauHongNhat
import com.vocabmaster.core.ui.MauNen
import com.vocabmaster.core.ui.MauThe
import com.vocabmaster.core.ui.MauTheGradIndigo
import com.vocabmaster.core.ui.MauTimDam
import com.vocabmaster.core.ui.MauTimNhat
import com.vocabmaster.core.ui.MauTimViolet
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
    displayName: String,
    username: String,
    onMoThuThach: () -> Unit,
    onDangXuat: () -> Unit,
    onKhoiPhuc: () -> Unit
) {
    val tongSo = stats.total
    val daHoc = stats.learned
    val chuaHoc = stats.unlearned
    val yeuThich = stats.favorite
    val phanTram = stats.learnedPercent
    val completedChallenges = challenges.count { it.isCompleted }

    val animatedOverall by animateFloatAsState(
        targetValue = if (tongSo == 0) 0f else daHoc.toFloat() / tongSo,
        animationSpec = tween(700),
        label = "progressOverall"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Title + Streak / Active Pill
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Thống kê tiến độ học tập",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Hành trình ghi nhớ và nâng cao vốn từ",
                    color = MauChuPhu,
                    fontSize = 11.sp
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(MauVang.copy(alpha = 0.15f), RoundedCornerShape(50))
                    .border(1.dp, MauVang.copy(alpha = 0.30f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = LucideIcons.Flame,
                    contentDescription = null,
                    tint = MauVang,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$challengePoints điểm",
                    color = MauVang,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        // Main Overall Progress Banner (ProgressTab.tsx gradient style)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(MauThe, MauThe, MauTheGradIndigo)),
                    RoundedCornerShape(16.dp)
                )
                .border(1.dp, MauVien, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(MauChinh.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .border(1.dp, MauChinh.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = LucideIcons.Award,
                            contentDescription = null,
                            tint = MauChinh,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TỶ LỆ HOÀN THÀNH",
                            color = MauChuPhu,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "$daHoc / $tongSo từ đã thuộc",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "$phanTram%",
                        color = MauChinh,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Gradient Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(MauNen)
                        .border(1.dp, MauVien, CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedOverall.coerceIn(0f, 1f))
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(MauTimDam, MauChinh, MauXanhLa)))
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Bắt đầu (0%)", color = MauChuPhu, fontSize = 10.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "Mục tiêu 100%",
                        color = MauXanhLa,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // 2x2 KPI Grid matching ProgressTab.tsx & 04_tien_do.png
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TheThongKe(
                tieuDe = "Tổng số từ",
                giaTri = "$tongSo",
                moTa = "Từ trong bộ sưu tập",
                mauTieuDe = MauChuPhu,
                mauGiaTri = Color.White,
                icon = LucideIcons.BookOpen,
                iconBg = MauXanhDuong.copy(alpha = 0.12f),
                iconTint = MauXanhDuong,
                modifier = Modifier.weight(1f)
            )
            TheThongKe(
                tieuDe = "Đã học",
                giaTri = "$daHoc",
                moTa = "Chiếm $phanTram% tổng số",
                mauTieuDe = MauXanhLa,
                mauGiaTri = MauXanhLa,
                icon = LucideIcons.CheckCircle2,
                iconBg = MauXanhLa.copy(alpha = 0.15f),
                iconTint = MauXanhLa,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TheThongKe(
                tieuDe = "Chưa học",
                giaTri = "$chuaHoc",
                moTa = "Cần tiếp tục ôn tập",
                mauTieuDe = MauChuPhu,
                mauGiaTri = Color.White,
                icon = LucideIcons.Clock,
                iconBg = MauVien.copy(alpha = 0.4f),
                iconTint = MauChuPhu,
                modifier = Modifier.weight(1f)
            )
            TheThongKe(
                tieuDe = "Yêu thích",
                giaTri = "$yeuThich",
                moTa = "Được gắn dấu sao",
                mauTieuDe = MauVang,
                mauGiaTri = MauVang,
                icon = LucideIcons.StarFilled,
                iconBg = MauVang.copy(alpha = 0.15f),
                iconTint = MauVang,
                modifier = Modifier.weight(1f)
            )
        }

        // Level Breakdown by CEFR
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MauVien),
            colors = CardDefaults.cardColors(containerColor = MauThe)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = LucideIcons.BarChart3,
                        contentDescription = null,
                        tint = MauXanhDuong,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Phân loại theo cấp độ (CEFR)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = levelStats.joinToString(", ") { it.level },
                        color = MauChuPhu,
                        fontSize = 11.sp
                    )
                }

                levelStats.forEach { mucDo ->
                    val tongMucDo = mucDo.total
                    val hocMucDo = mucDo.learned
                    val ptMucDo = mucDo.percent
                    val animatedLevel by animateFloatAsState(
                        targetValue = if (tongMucDo == 0) 0f else hocMucDo.toFloat() / tongMucDo,
                        animationSpec = tween(500),
                        label = "lvl_${mucDo.level}"
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(MauXanhDuong.copy(alpha = 0.15f), RoundedCornerShape(50))
                                .border(1.dp, MauXanhDuong.copy(alpha = 0.30f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Cấp ${mucDo.level}",
                                color = MauXanhDuong,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$hocMucDo/$tongMucDo từ đã học",
                            color = MauChuPhu,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$ptMucDo%",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MauNen)
                            .border(1.dp, MauVien, CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedLevel.coerceIn(0f, 1f))
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(MauXanhDuong, MauChinh)))
                        )
                    }
                }
            }
        }

        // Challenge & Quiz Room Database Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MauVien),
            colors = CardDefaults.cardColors(containerColor = MauThe)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = LucideIcons.Trophy,
                        contentDescription = null,
                        tint = MauVang,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Thử thách & Kiểm tra",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TheThongKe(
                        tieuDe = "Điểm thử thách",
                        giaTri = "$challengePoints",
                        moTa = "$completedChallenges/${challenges.size} hoàn thành",
                        mauTieuDe = MauVang,
                        mauGiaTri = MauVang,
                        icon = LucideIcons.Zap,
                        modifier = Modifier.weight(1f)
                    )
                    TheThongKe(
                        tieuDe = "Bài kiểm tra",
                        giaTri = "${quizStats.totalQuizzes}",
                        moTa = "TB ${quizStats.averagePercent}% • Max ${quizStats.bestScore}",
                        mauTieuDe = MauXanhDuong,
                        mauGiaTri = MauXanhDuong,
                        icon = LucideIcons.HelpCircle,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(MauTimDam, MauChinh, MauTimViolet)))
                        .clickable(onClick = onMoThuThach),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Xem Thử thách & Lịch sử Quiz",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Weekly Activity Heatmap Card (matches ProgressTab.tsx)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MauVien),
            colors = CardDefaults.cardColors(containerColor = MauThe)
        ) {
            val activeCount = if (daHoc > 0 || quizStats.totalQuizzes > 0) 5 else 1
            val days = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = LucideIcons.TrendingUp,
                        contentDescription = null,
                        tint = MauXanhLa,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Hoạt động tuần này",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$activeCount/7 ngày",
                        color = MauXanhLa,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    days.forEachIndexed { idx, lbl ->
                        val active = idx < activeCount
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(
                                        if (active) MauXanhLa.copy(alpha = 0.2f) else MauNen,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (active) MauXanhLa else MauVien,
                                        RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (active) {
                                    Text(
                                        text = "✓",
                                        color = MauXanhLa,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = lbl,
                                color = MauChuPhu,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Motivational Tip Card
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .background(MauThe.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .border(1.dp, MauVien.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(MauVang.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LucideIcons.Sparkles,
                    contentDescription = null,
                    tint = MauVang,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Mẹo học từ vựng chuẩn mực:",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Học kết hợp phát âm to và làm bài trắc nghiệm ngay sau khi lật flashcard giúp củng cố vùng nhớ não bộ tăng gấp 3 lần so với chỉ đọc thụ động.",
                    color = MauChuPhu,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }

        // Account & Logout Card (matches 06_progress_logout.png)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(MauThe, RoundedCornerShape(16.dp))
                .border(1.dp, MauVien, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(MauChinh.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                    .border(1.dp, MauChinh.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LucideIcons.UserCheck,
                    contentDescription = null,
                    tint = MauTimNhat,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$username · Lưu cục bộ Room DB",
                    color = MauChuPhu,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MauHongDo.copy(alpha = 0.12f))
                    .border(1.dp, MauHongDo.copy(alpha = 0.30f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onDangXuat)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = LucideIcons.LogOut,
                    contentDescription = null,
                    tint = MauHongNhat,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Đăng xuất",
                    color = MauHongNhat,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
        }

        // Centered Reset Sample Data Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MauNen)
                    .border(1.dp, MauVien, RoundedCornerShape(12.dp))
                    .clickable(onClick = onKhoiPhuc)
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Icon(
                    imageVector = LucideIcons.RotateCcw,
                    contentDescription = null,
                    tint = MauChuPhu,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Khôi phục dữ liệu mẫu ban đầu",
                    color = MauChuPhu,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
