package com.vocabmaster.data.quiz

import com.vocabmaster.data.vocab.Word

/**
 * Ham thuan xu ly logic tao cau hoi trac nghiem & xep loai diem (co the test bang JUnit).
 * Da sua loi lay dap an nhieu tu toan bo kho tu vung, loai bo trung lap va tranh trung voi dap an dung.
 */
object QuizLogic {

    fun generateChoices(
        allWords: List<Word>,
        currentWord: Word,
        reverseDirection: Boolean,
        maxChoices: Int = 4
    ): List<String> {
        val correctAnswer = if (reverseDirection) currentWord.english else currentWord.vietnamese
        val choices = mutableListOf(correctAnswer)

        val distractors = allWords
            .asSequence()
            .filter { it.id != currentWord.id }
            .map { if (reverseDirection) it.english else it.vietnamese }
            .filter { it.isNotBlank() && !it.equals(correctAnswer, ignoreCase = true) }
            .distinct()
            .toList()
            .shuffled()

        for (option in distractors) {
            if (choices.size >= maxChoices) break
            choices.add(option)
        }
        return choices.shuffled()
    }

    fun rankScore(score: Int, totalQuestions: Int): String {
        val percent = if (totalQuestions <= 0) 0.0 else score * 100.0 / totalQuestions
        return when {
            percent >= 80 -> "Giỏi"
            percent >= 65 -> "Khá"
            percent >= 50 -> "Trung bình"
            else -> "Yếu"
        }
    }
}
