export type WordLevel = 'A1' | 'A2' | 'B1' | 'B2';

export interface Word {
  id: string;
  word: string;          // Từ tiếng Anh
  phonetic: string;      // Phiên âm IPA
  meaning: string;       // Nghĩa tiếng Việt
  example: string;       // Câu ví dụ
  level: WordLevel;      // Mức độ
  partOfSpeech?: string; // Loại từ: noun, verb, adj, etc.
  isLearned: boolean;    // Đã học
  isFavorite: boolean;   // Yêu thích
  createdAt?: number;
}

export type TabId = 'vocab' | 'quiz' | 'flashcard' | 'progress';

export interface QuizQuestion {
  id: string;
  wordId: string;
  questionText: string;
  direction: 'en-to-vi' | 'vi-to-en';
  options: string[];
  correctAnswer: string;
  promptWord: string;
  phonetic?: string;
}

export interface QuizState {
  currentQuestionIndex: number;
  questions: QuizQuestion[];
  userAnswers: { [questionIndex: number]: string };
  isFinished: boolean;
  score: number;
}

export interface StatsSummary {
  total: number;
  learned: number;
  unlearned: number;
  favorite: number;
  percent: number;
  levelCounts: { [key in WordLevel]?: { total: number; learned: number } };
}

export interface UserAccount {
  id: string;
  username: string;
  displayName: string;
  password: string;
  createdAt: number;
}

export interface AuthSession {
  userId: string;
  username: string;
  displayName: string;
  loggedInAt: number;
}