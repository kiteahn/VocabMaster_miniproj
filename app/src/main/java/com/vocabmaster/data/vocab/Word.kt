package com.vocabmaster.data.vocab

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Bang "words" trong VocabDatabase (kho tu vung doc lap).
 * Co index cho cac cot thuong xuyen tim kiem / loc de truy van nhanh khi kho tu lon.
 */
@Entity(
    tableName = "words",
    indices = [
        Index(value = ["english"]),
        Index(value = ["level"]),
        Index(value = ["learned"]),
        Index(value = ["favorite"])
    ]
)
data class Word(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val english: String,
    val phonetic: String,
    val vietnamese: String,
    val example: String,
    val level: String,
    val learned: Boolean = false,
    val favorite: Boolean = false
)

// Danh sach 50 tu mau nap lan chay dau tien
fun danhSachTuMau(): List<Word> = listOf(
    Word(english = "apple", phonetic = "/ˈæp.əl/", vietnamese = "quả táo", example = "I eat an apple every day.", level = "A1"),
    Word(english = "book", phonetic = "/bʊk/", vietnamese = "quyển sách", example = "She is reading a book.", level = "A1"),
    Word(english = "home", phonetic = "/hoʊm/", vietnamese = "nhà", example = "We go home at five.", level = "A1"),
    Word(english = "school", phonetic = "/skuːl/", vietnamese = "trường học", example = "My school is near my house.", level = "A1"),
    Word(english = "teacher", phonetic = "/ˈtiː.tʃər/", vietnamese = "giáo viên", example = "The teacher is very kind.", level = "A1"),
    Word(english = "friend", phonetic = "/frend/", vietnamese = "bạn bè", example = "He is my best friend.", level = "A1"),
    Word(english = "water", phonetic = "/ˈwɔː.tər/", vietnamese = "nước", example = "Please drink more water.", level = "A1"),
    Word(english = "family", phonetic = "/ˈfæm.əl.i/", vietnamese = "gia đình", example = "I love my family.", level = "A1"),
    Word(english = "happy", phonetic = "/ˈhæp.i/", vietnamese = "vui vẻ", example = "The children are happy.", level = "A1"),
    Word(english = "learn", phonetic = "/lɜːrn/", vietnamese = "học", example = "We learn English at school.", level = "A1"),
    Word(english = "speak", phonetic = "/spiːk/", vietnamese = "nói", example = "Can you speak English?", level = "A1"),
    Word(english = "eat", phonetic = "/iːt/", vietnamese = "ăn", example = "We eat breakfast at home.", level = "A1"),
    Word(english = "run", phonetic = "/rʌn/", vietnamese = "chạy", example = "He can run very fast.", level = "A1"),
    Word(english = "music", phonetic = "/ˈmjuː.zɪk/", vietnamese = "âm nhạc", example = "I listen to music every day.", level = "A1"),
    Word(english = "morning", phonetic = "/ˈmɔːr.nɪŋ/", vietnamese = "buổi sáng", example = "I get up early in the morning.", level = "A1"),
    Word(english = "beautiful", phonetic = "/ˈbjuː.tɪ.fəl/", vietnamese = "đẹp", example = "The flower is beautiful.", level = "A2"),
    Word(english = "travel", phonetic = "/ˈtræv.əl/", vietnamese = "du lịch", example = "They travel every summer.", level = "A2"),
    Word(english = "computer", phonetic = "/kəmˈpjuː.tər/", vietnamese = "máy tính", example = "This computer is new.", level = "A2"),
    Word(english = "library", phonetic = "/ˈlaɪ.brer.i/", vietnamese = "thư viện", example = "The library opens at seven.", level = "A2"),
    Word(english = "remember", phonetic = "/rɪˈmem.bər/", vietnamese = "ghi nhớ", example = "Please remember this word.", level = "A2"),
    Word(english = "people", phonetic = "/ˈpiː.pəl/", vietnamese = "mọi người", example = "Many people learn English.", level = "A1"),
    Word(english = "world", phonetic = "/wɜːrld/", vietnamese = "thế giới", example = "She wants to travel the world.", level = "A1"),
    Word(english = "city", phonetic = "/ˈsɪt.i/", vietnamese = "thành phố", example = "Hanoi is a big city.", level = "A1"),
    Word(english = "time", phonetic = "/taɪm/", vietnamese = "thời gian", example = "We don't have much time.", level = "A1"),
    Word(english = "night", phonetic = "/naɪt/", vietnamese = "ban đêm", example = "The moon shines at night.", level = "A1"),
    Word(english = "rain", phonetic = "/reɪn/", vietnamese = "mưa", example = "It will rain tomorrow.", level = "A1"),
    Word(english = "dog", phonetic = "/dɔːɡ/", vietnamese = "con chó", example = "The dog is running.", level = "A1"),
    Word(english = "cat", phonetic = "/kæt/", vietnamese = "con mèo", example = "My cat is very cute.", level = "A1"),
    Word(english = "money", phonetic = "/ˈmʌn.i/", vietnamese = "tiền", example = "He saves money every month.", level = "A1"),
    Word(english = "food", phonetic = "/fuːd/", vietnamese = "thức ăn", example = "Vietnamese food is delicious.", level = "A1"),
    Word(english = "read", phonetic = "/riːd/", vietnamese = "đọc", example = "I read a book every night.", level = "A1"),
    Word(english = "write", phonetic = "/raɪt/", vietnamese = "viết", example = "Write your name here.", level = "A1"),
    Word(english = "listen", phonetic = "/ˈlɪs.ən/", vietnamese = "nghe", example = "Listen to the teacher carefully.", level = "A1"),
    Word(english = "watch", phonetic = "/wɑːtʃ/", vietnamese = "xem", example = "We watch TV together.", level = "A1"),
    Word(english = "play", phonetic = "/pleɪ/", vietnamese = "chơi", example = "Children play in the park.", level = "A1"),
    Word(english = "help", phonetic = "/help/", vietnamese = "giúp đỡ", example = "Can you help me?", level = "A1"),
    Word(english = "buy", phonetic = "/baɪ/", vietnamese = "mua", example = "She buys a new book.", level = "A1"),
    Word(english = "give", phonetic = "/ɡɪv/", vietnamese = "cho, tặng", example = "Give me five minutes.", level = "A1"),
    Word(english = "know", phonetic = "/noʊ/", vietnamese = "biết", example = "I know this word.", level = "A1"),
    Word(english = "want", phonetic = "/wɑːnt/", vietnamese = "muốn", example = "I want to learn English.", level = "A1"),
    Word(english = "question", phonetic = "/ˈkwes.tʃən/", vietnamese = "câu hỏi", example = "Can I ask a question?", level = "A2"),
    Word(english = "answer", phonetic = "/ˈæn.sər/", vietnamese = "câu trả lời", example = "Please answer the question.", level = "A2"),
    Word(english = "understand", phonetic = "/ˌʌn.dərˈstænd/", vietnamese = "hiểu", example = "I understand the lesson.", level = "A2"),
    Word(english = "language", phonetic = "/ˈlæŋ.ɡwɪdʒ/", vietnamese = "ngôn ngữ", example = "English is a world language.", level = "A2"),
    Word(english = "practice", phonetic = "/ˈpræk.tɪs/", vietnamese = "luyện tập", example = "Practice makes perfect.", level = "A2"),
    Word(english = "important", phonetic = "/ɪmˈpɔːr.tənt/", vietnamese = "quan trọng", example = "This lesson is important.", level = "A2"),
    Word(english = "different", phonetic = "/ˈdɪf.ər.ənt/", vietnamese = "khác nhau", example = "These two words are different.", level = "A2"),
    Word(english = "country", phonetic = "/ˈkʌn.tri/", vietnamese = "đất nước", example = "Vietnam is my country.", level = "A2"),
    Word(english = "think", phonetic = "/θɪŋk/", vietnamese = "nghĩ, suy nghĩ", example = "I think it is easy.", level = "A2"),
    Word(english = "try", phonetic = "/traɪ/", vietnamese = "thử, cố gắng", example = "Try your best.", level = "A2")
)
