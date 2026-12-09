package com.vocabmaster.core.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.vocabmaster.data.vocab.Word
import kotlinx.coroutines.delay

val AiStudioEase = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

/**
 * Thanh Header toan man hinh dung chung cho Main, Quiz, Flashcard, Challenge
 * (chieu cao gon gang, co padding status bar va duong ke duoi #2E3A5F).
 */
@Composable
fun VocabHeaderBar(
    subtitle: String = "Mini Project - Lập trình ứng dụng di động",
    streakCount: Int? = null,
    xpPoints: Int? = null,
    onStatsClick: (() -> Unit)? = null,
    onLogoutClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MauThe.copy(alpha = 0.96f))
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            DauTrang(
                subtitle = subtitle,
                streakCount = streakCount,
                xpPoints = xpPoints,
                onStatsClick = onStatsClick,
                onLogoutClick = onLogoutClick
            )
        }
        HorizontalDivider(color = MauVien)
    }
}

/**
 * Header chung dong bo 100% voi Header.tsx (logo V phat sang, VocabMaster PRO,
 * phu de/ten nguoi dung, huy hieu gamification & nut Dang xuat gon gang).
 */
@Composable
fun DauTrang(
    subtitle: String = "Mini Project - Lập trình ứng dụng di động",
    streakCount: Int? = null,
    xpPoints: Int? = null,
    onStatsClick: (() -> Unit)? = null,
    onLogoutClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Brand V box with soft indigo shadow halo
        Box(
            modifier = Modifier
                .size(36.dp)
                .shadow(10.dp, RoundedCornerShape(10.dp), ambientColor = MauChinh, spotColor = MauChinh)
                .background(
                    brush = Brush.linearGradient(listOf(MauTimDam, MauChinh)),
                    shape = RoundedCornerShape(10.dp)
                )
                .border(1.dp, MauTimNhat.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "V",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "VocabMaster",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .background(MauXanhDuong.copy(alpha = 0.15f), RoundedCornerShape(50))
                        .border(1.dp, MauXanhDuong.copy(alpha = 0.30f), RoundedCornerShape(50))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "PRO",
                        color = MauXanhDuong,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                }
            }
            Text(
                text = subtitle,
                color = MauChuPhu,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (streakCount != null) {
            Spacer(modifier = Modifier.width(6.dp))
            HeaderStatPill(
                icon = LucideIcons.Flame,
                text = "$streakCount",
                tint = MauVang,
                bg = MauVang.copy(alpha = 0.15f),
                border = MauVang.copy(alpha = 0.30f),
                onClick = onStatsClick
            )
        }

        if (xpPoints != null) {
            Spacer(modifier = Modifier.width(5.dp))
            HeaderStatPill(
                icon = LucideIcons.Zap,
                text = "$xpPoints",
                tint = MauTimNhat,
                iconTint = MauChinh,
                bg = MauChinh.copy(alpha = 0.15f),
                border = MauChinh.copy(alpha = 0.30f),
                onClick = onStatsClick
            )
        }

        if (onLogoutClick != null) {
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MauThePhu.copy(alpha = 0.9f))
                    .border(1.dp, MauVien, RoundedCornerShape(10.dp))
                    .clickable(onClick = onLogoutClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LucideIcons.LogOut,
                    contentDescription = "Đăng xuất",
                    tint = MauChuPhu,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun HeaderStatPill(
    icon: ImageVector,
    text: String,
    tint: Color,
    iconTint: Color = tint,
    bg: Color,
    border: Color,
    onClick: (() -> Unit)?
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            color = tint,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
fun ChipLoc(text: String, dangChon: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(
        targetValue = if (dangChon) MauChinh else MauThe,
        animationSpec = tween(180),
        label = "chipBg"
    )
    val border by animateColorAsState(
        targetValue = if (dangChon) MauChinh else MauVien,
        animationSpec = tween(180),
        label = "chipBorder"
    )
    val textColor by animateColorAsState(
        targetValue = if (dangChon) Color.White else MauChuPhu,
        animationSpec = tween(180),
        label = "chipText"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val chipScale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
        label = "chipScale"
    )
    Box(
        modifier = Modifier
            .scale(chipScale)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(50))
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .padding(horizontal = 13.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (dangChon) FontWeight.Bold else FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
fun OThongKeNho(
    tieuDe: String,
    giaTri: String,
    mauTieuDe: Color,
    mauGiaTri: Color,
    mauVien: Color = MauVien.copy(alpha = 0.4f),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(MauNen.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .border(1.dp, mauVien, RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = tieuDe.uppercase(),
                color = mauTieuDe,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = giaTri,
                color = mauGiaTri,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun TheThongKe(
    tieuDe: String,
    giaTri: String,
    moTa: String,
    mauTieuDe: Color,
    mauGiaTri: Color,
    icon: ImageVector? = null,
    iconBg: Color = mauTieuDe.copy(alpha = 0.15f),
    iconTint: Color = mauTieuDe,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MauVien),
        colors = CardDefaults.cardColors(containerColor = MauThe)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = tieuDe,
                    color = mauTieuDe,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (icon != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(iconBg, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = giaTri,
                color = mauGiaTri,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = moTa,
                color = if (mauGiaTri == Color.White) MauChuPhu else mauGiaTri.copy(alpha = 0.8f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    confirmColor: Color = MauDo,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MauThe,
        titleContentColor = Color.White,
        textContentColor = MauChuPhu,
        shape = RoundedCornerShape(20.dp),
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message, fontSize = 13.sp, lineHeight = 19.sp) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = confirmColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = MauChuPhu)
            }
        }
    )
}

/**
 * Dialog form them/sua tu dong bo 100% voi WordModal.tsx (Sparkles header, 4 level pills, Cancel / Save).
 */
@Composable
fun WordFormDialog(
    title: String,
    initialWord: Word? = null,
    externalError: String? = null,
    isDuplicateExternal: Boolean = false,
    externalErrorPulseKey: Int = 0,
    onClearExternalError: () -> Unit = {},
    toastMessage: String? = null,
    toastIsWarning: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (english: String, phonetic: String, vietnamese: String, example: String, level: String, learned: Boolean, favorite: Boolean) -> Unit
) {
    var english by remember(initialWord) { mutableStateOf(initialWord?.english.orEmpty()) }
    var phonetic by remember(initialWord) { mutableStateOf(initialWord?.phonetic.orEmpty()) }
    var vietnamese by remember(initialWord) { mutableStateOf(initialWord?.vietnamese.orEmpty()) }
    var example by remember(initialWord) { mutableStateOf(initialWord?.example.orEmpty()) }
    var level by remember(initialWord) { mutableStateOf(initialWord?.level?.ifBlank { "A1" } ?: "A1") }
    var learned by remember(initialWord) { mutableStateOf(initialWord?.learned ?: false) }
    var favorite by remember(initialWord) { mutableStateOf(initialWord?.favorite ?: false) }

    var localError by remember(initialWord) { mutableStateOf<String?>(null) }
    var localPulseKey by remember(initialWord) { mutableIntStateOf(0) }
    val activeError = externalError ?: localError
    val activePulseKey = if (externalError != null) externalErrorPulseKey else localPulseKey
    val isDuplicateError = externalError != null && isDuplicateExternal

    fun clearErrorState() {
        if (localError != null) localError = null
        if (externalError != null || isDuplicateExternal) onClearExternalError()
    }

    var dialogVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { dialogVisible = true }
    val dialogAlpha by animateFloatAsState(
        targetValue = if (dialogVisible) 1f else 0f,
        animationSpec = tween(200, easing = AiStudioEase),
        label = "modalAlpha"
    )
    val dialogScale by animateFloatAsState(
        targetValue = if (dialogVisible) 1f else 0.94f,
        animationSpec = tween(200, easing = AiStudioEase),
        label = "modalScale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(dialogAlpha)
                .scale(dialogScale),
            shape = RoundedCornerShape(20.dp),
            color = MauThe,
            border = BorderStroke(1.dp, MauVien)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(MauChinh.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .border(1.dp, MauChinh.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = LucideIcons.Sparkles,
                            contentDescription = null,
                            tint = MauChinh,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = LucideIcons.XClose,
                            contentDescription = "Đóng cửa sổ",
                            tint = MauChuPhu,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MauVien)
                Spacer(modifier = Modifier.height(14.dp))

                AnimatedContent(
                    targetState = activeError to activePulseKey,
                    transitionSpec = {
                        (fadeIn(tween(220, easing = AiStudioEase)) +
                            slideInVertically(tween(220, easing = AiStudioEase)) { -it / 4 } +
                            scaleIn(tween(220, easing = AiStudioEase), initialScale = 0.98f)) togetherWith
                            (fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.98f))
                    },
                    label = "wordModalAlert"
                ) { (errMsg, _) ->
                    if (!errMsg.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MauDo.copy(alpha = 0.15f))
                                .border(1.dp, MauDo.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = LucideIcons.AlertCircle,
                                contentDescription = null,
                                tint = MauDo,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = errMsg,
                                color = Color(0xFFFCA5A5),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                ModalInputField(
                    label = "Từ tiếng Anh *",
                    value = english,
                    onValueChange = {
                        english = it
                        clearErrorState()
                    },
                    placeholder = "ví dụ: gorgeous",
                    isError = isDuplicateError
                )
                Spacer(modifier = Modifier.height(12.dp))
                ModalInputField(
                    "Phiên âm (IPA)",
                    phonetic,
                    { phonetic = it },
                    "ví dụ: /ˈɡɔː.dʒəs/",
                    monospace = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                ModalInputField(
                    label = "Nghĩa tiếng Việt *",
                    value = vietnamese,
                    onValueChange = {
                        vietnamese = it
                        clearErrorState()
                    },
                    placeholder = "ví dụ: tuyệt đẹp, rực rỡ",
                    isError = isDuplicateError
                )
                Spacer(modifier = Modifier.height(12.dp))
                ModalInputField("Câu ví dụ", example, { example = it }, "ví dụ: What a gorgeous view!", singleLine = false)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Mức độ (Level)",
                    color = MauChuPhu,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("A1", "A2", "B1", "B2").forEach { lvl ->
                        val selected = level.equals(lvl, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MauXanhDuong.copy(alpha = 0.2f) else MauNen)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) MauXanhDuong else MauVien,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { level = lvl }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lvl,
                                color = if (selected) MauXanhDuong else MauChuPhu,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Status checks matching WordModal.tsx lines 201-225
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { learned = !learned }
                    ) {
                        Checkbox(
                            checked = learned,
                            onCheckedChange = { learned = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MauXanhLa,
                                uncheckedColor = MauVien,
                                checkmarkColor = MauNen
                            )
                        )
                        Text(
                            text = "Đánh dấu đã học",
                            color = if (learned) MauXanhLa else MauChuPhu,
                            fontSize = 12.sp,
                            fontWeight = if (learned) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { favorite = !favorite }
                    ) {
                        Checkbox(
                            checked = favorite,
                            onCheckedChange = { favorite = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MauVang,
                                uncheckedColor = MauVien,
                                checkmarkColor = MauNen
                            )
                        )
                        Text(
                            text = "Yêu thích",
                            color = if (favorite) MauVang else MauChuPhu,
                            fontSize = 12.sp,
                            fontWeight = if (favorite) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MauVien)
                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MauVien, RoundedCornerShape(12.dp))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Hủy", color = MauChuPhu, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MauChinh)
                            .clickable {
                                val trimmedEnglish = english.trim()
                                val trimmedVietnamese = vietnamese.trim()
                                when {
                                    trimmedEnglish.isEmpty() -> {
                                        localError = "Vui lòng nhập từ tiếng Anh"
                                        localPulseKey++
                                    }

                                    trimmedVietnamese.isEmpty() -> {
                                        localError = "Vui lòng nhập nghĩa tiếng Việt"
                                        localPulseKey++
                                    }

                                    else -> {
                                        localError = null
                                        onSave(
                                            trimmedEnglish,
                                            phonetic.trim().ifEmpty { "/$trimmedEnglish/" },
                                            trimmedVietnamese,
                                            example.trim().ifEmpty { "This is an example for \"$trimmedEnglish\"." },
                                            level.trim().ifEmpty { "A1" }.uppercase(),
                                            learned,
                                            favorite
                                        )
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Lưu", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }
        }
        InPhoneTopToast(
            message = toastMessage,
            isWarning = toastIsWarning,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
                .zIndex(10f)
        )
        }
    }
}

@Composable
private fun ModalInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    monospace: Boolean = false,
    singleLine: Boolean = true,
    isError: Boolean = false
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> MauDo.copy(alpha = 0.85f)
            focused -> MauChinh
            else -> MauVien
        },
        animationSpec = tween(180),
        label = "modalFieldBorder"
    )
    Column {
        Text(
            text = label,
            color = MauChuPhu,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MauNen, RoundedCornerShape(12.dp))
                .border(
                    width = if (isError || focused) 1.5.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = if (singleLine) 11.dp else 10.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = MauChuPhu.copy(alpha = 0.5f),
                    fontSize = 13.sp,
                    fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                maxLines = if (singleLine) 1 else 3,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 13.sp,
                    fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default
                ),
                cursorBrush = SolidColor(MauChinh),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
            )
        }
    }
}

/**
 * WordCard khop 100% voi thiet ke WordCard.tsx & anh giao dien mau cua nguoi dung:
 * nut loa vuong ben trai, badge loai tu (NOUN/VERB/ADJ) + cap do (A1/A2), ngoi sao yeu thich,
 * khung Nghia/Vi du bo goc ben trong co highlight tu tieng Anh trong cau vi du,
 * va hang nut footer gom toggle pill (Chua hoc / Da hoc), 4 icon thao tac va nut [↗ Từ điển].
 */
@Composable
fun WordItem(
    word: Word,
    onLearnClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onSpeakClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onShareClick: () -> Unit,
    onDictionaryClick: () -> Unit
) {
    var playingPulse by remember { mutableStateOf(false) }
    var starPop by remember { mutableStateOf(false) }

    LaunchedEffect(playingPulse) {
        if (playingPulse) {
            delay(650)
            playingPulse = false
        }
    }
    LaunchedEffect(starPop) {
        if (starPop) {
            delay(220)
            starPop = false
        }
    }

    val speakerScale by animateFloatAsState(
        targetValue = if (playingPulse) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "wordSpeakerScale"
    )
    val starScale by animateFloatAsState(
        targetValue = if (starPop) 1.25f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "wordStarScale"
    )
    val posTag = remember(word.english, word.vietnamese) { inferPartOfSpeech(word.english) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MauVien),
        colors = CardDefaults.cardColors(containerColor = MauThe)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            // Top Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Hero Speaker Icon Button
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(36.dp)
                        .scale(speakerScale)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (playingPulse) MauChinh else MauNen)
                        .border(
                            1.dp,
                            if (playingPulse) MauChinh else MauVien,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            playingPulse = true
                            onSpeakClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = LucideIcons.Volume2,
                        contentDescription = "Phát âm từ ${word.english}",
                        tint = if (playingPulse) Color.White else MauTimNhat,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = word.english,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (posTag != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(MauVien.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = posTag,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MauChuPhu
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(MauXanhDuong.copy(alpha = 0.15f), RoundedCornerShape(50))
                                .border(1.dp, MauXanhDuong.copy(alpha = 0.30f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = word.level,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MauXanhDuong
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = word.phonetic,
                        color = MauChuPhu,
                        fontFamily = FontFamily.Monospace,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp
                    )
                }

                // Favorite Star Button
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            starPop = true
                            onFavoriteClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (word.favorite) LucideIcons.StarFilled else LucideIcons.StarOutline,
                        contentDescription = if (word.favorite) "Bỏ yêu thích" else "Yêu thích",
                        tint = if (word.favorite) MauVang else MauChuPhu.copy(alpha = 0.6f),
                        modifier = Modifier
                            .size(19.dp)
                            .scale(starScale)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Inner Meaning & Example Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MauNen.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .border(1.dp, MauVien.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "NGHĨA:",
                        color = MauChuPhu,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = word.vietnamese,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                HorizontalDivider(color = MauVien.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = "VÍ DỤ:",
                        color = MauChuPhu.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = remember(word.example, word.english) {
                            highlightWordInExample(word.example, word.english)
                        },
                        color = MauChuPhu,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MauVien.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            // Action Footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Learned Status Toggle Pill
                val learnBg by animateColorAsState(
                    targetValue = if (word.learned) MauXanhLa.copy(alpha = 0.15f) else MauVien.copy(alpha = 0.30f),
                    animationSpec = tween(220),
                    label = "learnBg"
                )
                val learnBorder by animateColorAsState(
                    targetValue = if (word.learned) MauXanhLa.copy(alpha = 0.40f) else MauVien,
                    animationSpec = tween(220),
                    label = "learnBorder"
                )
                val learnTint by animateColorAsState(
                    targetValue = if (word.learned) MauXanhLa else MauChuPhu,
                    animationSpec = tween(220),
                    label = "learnTint"
                )
                val learnInteraction = remember { MutableInteractionSource() }
                val learnPressed by learnInteraction.collectIsPressedAsState()
                val learnScale by animateFloatAsState(
                    targetValue = if (learnPressed) 0.95f else 1f,
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
                    label = "learnScale"
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .scale(learnScale)
                        .clip(RoundedCornerShape(50))
                        .background(learnBg)
                        .border(1.dp, learnBorder, RoundedCornerShape(50))
                        .clickable(
                            interactionSource = learnInteraction,
                            indication = null,
                            onClick = onLearnClick
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    if (word.learned) {
                        Icon(
                            imageVector = LucideIcons.CheckCircle2,
                            contentDescription = null,
                            tint = learnTint,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .border(2.dp, learnTint, CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (word.learned) "Đã học" else "Chưa học",
                        color = learnTint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Secondary Tool Buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    SmallToolIcon(LucideIcons.Volume2, "Nghe phát âm", MauChuPhu) {
                        playingPulse = true
                        onSpeakClick()
                    }
                    SmallToolIcon(LucideIcons.Edit2, "Chỉnh sửa từ", MauChuPhu, onEditClick)
                    SmallToolIcon(LucideIcons.Trash2, "Xóa từ", MauChuPhu, onDeleteClick)
                    SmallToolIcon(LucideIcons.Share2, "Chia sẻ từ", MauChuPhu, onShareClick)

                    Spacer(modifier = Modifier.width(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MauXanhDuong.copy(alpha = 0.10f))
                            .border(1.dp, MauXanhDuong.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                            .clickable(onClick = onDictionaryClick)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = LucideIcons.ExternalLink,
                            contentDescription = null,
                            tint = MauXanhDuong,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Từ điển",
                            color = MauXanhDuong,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallToolIcon(
    icon: ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
    }
}

internal fun highlightWordInExample(exampleText: String, targetWord: String) = buildAnnotatedString {
    append("\"")
    val trimmed = targetWord.trim()
    if (trimmed.isEmpty()) {
        append(exampleText)
    } else {
        val regex = Regex(Regex.escape(trimmed), RegexOption.IGNORE_CASE)
        var lastIndex = 0
        for (match in regex.findAll(exampleText)) {
            if (match.range.first > lastIndex) {
                append(exampleText.substring(lastIndex, match.range.first))
            }
            withStyle(
                SpanStyle(
                    color = MauTimNhat,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Normal,
                    textDecoration = TextDecoration.Underline
                )
            ) {
                append(match.value)
            }
            lastIndex = match.range.last + 1
        }
        if (lastIndex < exampleText.length) {
            append(exampleText.substring(lastIndex))
        }
    }
    append("\"")
}

internal fun inferPartOfSpeech(english: String): String? = when (english.trim().lowercase()) {
    "apple", "book", "home", "school", "teacher", "friend", "water", "family",
    "music", "morning", "computer", "library", "people", "world", "city", "time",
    "night", "rain", "dog", "cat", "money", "food", "story", "dream", "question",
    "answer", "idea", "future", "country", "language" -> "NOUN"
    "learn", "speak", "eat", "run", "travel", "remember", "read", "write",
    "listen", "watch", "play", "help", "buy", "think", "try" -> "VERB"
    "happy", "beautiful", "important", "different", "interesting" -> "ADJ"
    else -> null
}

/**
 * Bottom Navigation dung chung cho ca 4 man hinh chinh (Tu vung, Kiem tra, Flashcard, Tien do),
 * khop 100% voi BottomNav.tsx (thanh sang o dinh, badge so luong tu, icon Lucide).
 */
@Composable
fun StyledBottomNav(
    activeTab: Int,
    wordCount: Int,
    onSelectVocab: () -> Unit,
    onSelectQuiz: () -> Unit,
    onSelectFlashcard: () -> Unit,
    onSelectProgress: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MauThe.copy(alpha = 0.96f))
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = MauVien)
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            BottomNavTab(
                label = "Từ vựng",
                icon = LucideIcons.BookOpen,
                selected = activeTab == 0,
                badge = if (wordCount > 0) wordCount else null,
                onClick = onSelectVocab,
                modifier = Modifier.weight(1f)
            )
            BottomNavTab(
                label = "Kiểm tra",
                icon = LucideIcons.HelpCircle,
                selected = activeTab == 1,
                onClick = onSelectQuiz,
                modifier = Modifier.weight(1f)
            )
            BottomNavTab(
                label = "Flashcard",
                icon = LucideIcons.Layers,
                selected = activeTab == 2,
                onClick = onSelectFlashcard,
                modifier = Modifier.weight(1f)
            )
            BottomNavTab(
                label = "Tiến độ",
                icon = LucideIcons.BarChart3,
                selected = activeTab == 3,
                onClick = onSelectProgress,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badge: Int? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.1f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "navScale_$label"
    )
    val tabBg by animateColorAsState(
        targetValue = if (selected) MauChinh.copy(alpha = 0.15f) else Color.Transparent,
        animationSpec = tween(200),
        label = "navBg_$label"
    )
    val accentColor by animateColorAsState(
        targetValue = if (selected) MauChinh else MauChuPhu,
        animationSpec = tween(200),
        label = "navTint_$label"
    )
    val badgeText = when {
        badge == null || badge <= 0 -> null
        badge > 99 -> "99+"
        else -> "$badge"
    }

    Box(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(tabBg)
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier
                        .size(20.dp)
                        .scale(iconScale)
                )
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .offset(x = 11.dp, y = (-5).dp)
                            .defaultMinSize(minWidth = 16.dp)
                            .heightIn(min = 15.dp)
                            .background(MauChinh, CircleShape)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeText,
                            color = Color.White,
                            style = TextStyle(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 11.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = selected,
            enter = fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.6f),
            exit = fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-6).dp)
        ) {
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(2.5.dp)
                    .shadow(6.dp, CircleShape, ambientColor = MauChinh, spotColor = MauChinh)
                    .background(MauChinh, CircleShape)
            )
        }
    }
}

/**
 * In-app Top Floating Toast Notification khop App.tsx (slide tu dinh xuong, bo tron, icon CheckCircle2 xanh).
 */
@Composable
fun InPhoneTopToast(
    message: String?,
    isWarning: Boolean = false,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isWarning) MauDo.copy(alpha = 0.60f) else MauChinh.copy(alpha = 0.60f)
    val shadowColor = if (isWarning) MauDo else MauChinh
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(200)) + slideInVertically(tween(220, easing = AiStudioEase)) { -it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 2 },
        modifier = modifier
    ) {
        if (message != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .shadow(16.dp, CircleShape, ambientColor = shadowColor, spotColor = Color.Black)
                    .background(MauThe.copy(alpha = 0.96f), CircleShape)
                    .border(1.dp, borderColor, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Icon(
                    imageVector = if (isWarning) LucideIcons.AlertCircle else LucideIcons.CheckCircle2,
                    contentDescription = null,
                    tint = if (isWarning) MauDo else MauXanhLa,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
