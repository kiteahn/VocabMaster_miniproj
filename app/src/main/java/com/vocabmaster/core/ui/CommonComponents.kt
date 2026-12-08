package com.vocabmaster.core.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocabmaster.data.vocab.Word

/**
 * Header chung cho cac man hinh (Main, Quiz, Flashcard, Challenge).
 */
@Composable
fun DauTrang() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(
                    brush = Brush.linearGradient(listOf(MauChinh, Color(0xFF4F46E5))),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "V",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Học từ vựng tiếng Anh",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Mini Project - Lập trình ứng dụng di động",
                color = MauChuPhu,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .background(Color(0xFF2A2A5E), RoundedCornerShape(50))
                .border(1.dp, MauChinh.copy(alpha = 0.6f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "VocabMaster",
                color = MauChinhNhat,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun ChipLoc(text: String, dangChon: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (dangChon) MauChinh else MaterialTheme.colorScheme.surface,
                RoundedCornerShape(50)
            )
            .border(
                width = 1.dp,
                color = if (dangChon) MauChinh else MauVien,
                shape = RoundedCornerShape(50)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (dangChon) FontWeight.Bold else FontWeight.Medium,
            color = if (dangChon) Color.White else MauChuPhu
        )
    }
}

@Composable
fun OThongKeNho(
    tieuDe: String,
    giaTri: String,
    mauTieuDe: Color,
    mauGiaTri: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(12.dp)
            )
            .border(1.dp, MauVien.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 10.dp)
    ) {
        Column {
            Text(
                text = tieuDe,
                color = mauTieuDe,
                fontSize = 11.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = giaTri,
                color = mauGiaTri,
                fontSize = 18.sp,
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
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MauVien),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = tieuDe,
                color = mauTieuDe,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = giaTri,
                color = mauGiaTri,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = moTa,
                color = MauChuPhu,
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Dialog xac nhan dung chung (thay the cac AlertDialog lap lai cho Xoa tu, Xoa tat ca, Khoi phuc, Dang xuat).
 */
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
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = confirmColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

/**
 * Form Dialog dung chung cho ca Them tu moi va Cap nhat tu (loai bo trung lap code giua AddWordDialog va EditWordDialog).
 */
@Composable
fun WordFormDialog(
    title: String,
    initialWord: Word? = null,
    onDismiss: () -> Unit,
    onSave: (english: String, phonetic: String, vietnamese: String, example: String, level: String) -> Unit
) {
    val context = LocalContext.current

    var english by remember(initialWord) { mutableStateOf(initialWord?.english.orEmpty()) }
    var phonetic by remember(initialWord) { mutableStateOf(initialWord?.phonetic.orEmpty()) }
    var vietnamese by remember(initialWord) { mutableStateOf(initialWord?.vietnamese.orEmpty()) }
    var example by remember(initialWord) { mutableStateOf(initialWord?.example.orEmpty()) }
    var level by remember(initialWord) { mutableStateOf(initialWord?.level.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text("Từ tiếng Anh") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phonetic,
                    onValueChange = { phonetic = it },
                    label = { Text("Phiên âm (ví dụ /ˈæp.əl/)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = vietnamese,
                    onValueChange = { vietnamese = it },
                    label = { Text("Nghĩa tiếng Việt") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = example,
                    onValueChange = { example = it },
                    label = { Text("Câu ví dụ") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = level,
                    onValueChange = { level = it },
                    label = { Text("Mức độ (A1, A2, ...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (english.isNotBlank() && phonetic.isNotBlank() &&
                        vietnamese.isNotBlank() && example.isNotBlank() &&
                        level.isNotBlank()
                    ) {
                        onSave(
                            english.trim(),
                            phonetic.trim(),
                            vietnamese.trim(),
                            example.trim(),
                            level.trim()
                        )
                    } else {
                        Toast.makeText(
                            context,
                            "Vui lòng nhập đầy đủ thông tin",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            ) {
                Text("Lưu", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (word.learned) MauXanhLa.copy(alpha = 0.45f) else MauVien),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = word.english,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .border(1.dp, MauXanhDuong, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = word.level,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MauXanhDuong
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                if (word.learned) {
                    Box(
                        modifier = Modifier
                            .background(MauXanhLa, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "✓ Đã học",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MauNen
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .border(1.dp, MauChuPhu.copy(alpha = 0.6f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Chưa học",
                            fontSize = 11.sp,
                            color = MauChuPhu
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = if (word.favorite) "★" else "☆",
                    fontSize = 22.sp,
                    color = if (word.favorite) MauVang else MauChuPhu,
                    modifier = Modifier
                        .clickable { onFavoriteClick() }
                        .padding(horizontal = 4.dp)
                )
            }
            Text(
                text = word.phonetic,
                color = MauChuPhu,
                fontStyle = FontStyle.Italic,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row {
                Text(text = "Nghĩa: ", color = MauChuPhu, fontSize = 14.sp)
                Text(text = word.vietnamese, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row {
                Text(text = "Ví dụ: ", color = MauChuPhu, fontSize = 13.sp)
                Text(
                    text = "'${word.example}'",
                    color = MauChuPhu,
                    fontStyle = FontStyle.Italic,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MauVien)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onLearnClick,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    colors = if (word.learned) {
                        ButtonDefaults.buttonColors(containerColor = MauXanhLa, contentColor = MauNen)
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = Color.White
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.25f)
                ) {
                    Text(
                        if (word.learned) "Đã học" else "Học từ này",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                WordActionButton("Nghe", onSpeakClick, Modifier.weight(0.95f))
                WordActionButton("Sửa", onEditClick, Modifier.weight(0.9f))
                WordActionButton("Xóa", onDeleteClick, Modifier.weight(0.9f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onShareClick,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = Color.White
                    )
                ) {
                    Text("Chia sẻ", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = onDictionaryClick,
                    colors = ButtonDefaults.textButtonColors(contentColor = MauXanhDuong)
                ) {
                    Text("Tra từ điển →", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun WordActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Text(label, fontSize = 12.sp, maxLines = 1)
    }
}
