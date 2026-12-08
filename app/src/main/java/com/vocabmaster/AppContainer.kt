package com.vocabmaster

import android.content.Context
import com.vocabmaster.core.security.SessionStore
import com.vocabmaster.core.speech.SpeechService
import com.vocabmaster.core.speech.VocabSpeechManager
import com.vocabmaster.data.challenge.ChallengeDatabase
import com.vocabmaster.data.challenge.ChallengeRepository
import com.vocabmaster.data.quiz.QuizDatabase
import com.vocabmaster.data.quiz.QuizRepository
import com.vocabmaster.data.user.UserDatabase
import com.vocabmaster.data.user.UserRepository
import com.vocabmaster.data.vocab.VocabDatabase
import com.vocabmaster.data.vocab.WordRepository

/**
 * Noi cung cap cac thanh phan dung chung cho toan ung dung.
 * Moi module (User, Vocab, Quiz, Challenge) co RoomDatabase va Repository doc lap rieng biet.
 */
object AppContainer {

    @Volatile
    private var cachedWordRepository: WordRepository? = null

    @Volatile
    private var cachedUserRepository: UserRepository? = null

    @Volatile
    private var cachedQuizRepository: QuizRepository? = null

    @Volatile
    private var cachedChallengeRepository: ChallengeRepository? = null

    @Volatile
    private var cachedSessionStore: SessionStore? = null

    @Volatile
    private var cachedSpeechService: SpeechService? = null

    fun userDatabase(context: Context): UserDatabase = UserDatabase.getInstance(context)

    fun vocabDatabase(context: Context): VocabDatabase = VocabDatabase.getInstance(context)

    fun quizDatabase(context: Context): QuizDatabase = QuizDatabase.getInstance(context)

    fun challengeDatabase(context: Context): ChallengeDatabase = ChallengeDatabase.getInstance(context)

    fun wordRepository(context: Context): WordRepository =
        cachedWordRepository ?: synchronized(this) {
            cachedWordRepository ?: WordRepository(vocabDatabase(context))
                .also { cachedWordRepository = it }
        }

    fun userRepository(context: Context): UserRepository =
        cachedUserRepository ?: synchronized(this) {
            cachedUserRepository ?: UserRepository(
                database = userDatabase(context),
                sessionStore = sessionStore(context)
            ).also { cachedUserRepository = it }
        }

    fun quizRepository(context: Context): QuizRepository =
        cachedQuizRepository ?: synchronized(this) {
            cachedQuizRepository ?: QuizRepository(quizDatabase(context))
                .also { cachedQuizRepository = it }
        }

    fun challengeRepository(context: Context): ChallengeRepository =
        cachedChallengeRepository ?: synchronized(this) {
            cachedChallengeRepository ?: ChallengeRepository(challengeDatabase(context))
                .also { cachedChallengeRepository = it }
        }

    fun sessionStore(context: Context): SessionStore =
        cachedSessionStore ?: synchronized(this) {
            cachedSessionStore ?: SessionStore(context.applicationContext)
                .also { cachedSessionStore = it }
        }

    fun speechService(context: Context): SpeechService =
        cachedSpeechService ?: synchronized(this) {
            cachedSpeechService ?: VocabSpeechManager(context)
                .also { cachedSpeechService = it }
        }
}
