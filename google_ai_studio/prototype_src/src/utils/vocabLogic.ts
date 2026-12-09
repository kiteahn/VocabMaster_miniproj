import { Word, WordLevel, StatsSummary, QuizQuestion } from '../types.ts';

export const STORAGE_KEY = 'vocabmaster_words_v1';

export const DEFAULT_WORDS: Word[] = [
  {
    id: 'w-1',
    word: 'apple',
    phonetic: '/ˈæp.əl/',
    meaning: 'quả táo',
    example: 'I eat an apple every day.',
    level: 'A1',
    partOfSpeech: 'noun',
    isLearned: true,
    isFavorite: false,
    createdAt: 1,
  },
  {
    id: 'w-2',
    word: 'book',
    phonetic: '/bʊk/',
    meaning: 'quyển sách',
    example: 'She is reading a book.',
    level: 'A1',
    partOfSpeech: 'noun',
    isLearned: true,
    isFavorite: true,
    createdAt: 2,
  },
  {
    id: 'w-3',
    word: 'teacher',
    phonetic: '/ˈtiː.tʃər/',
    meaning: 'giáo viên',
    example: 'The teacher is very kind.',
    level: 'A1',
    partOfSpeech: 'noun',
    isLearned: false,
    isFavorite: false,
    createdAt: 3,
  },
  {
    id: 'w-4',
    word: 'beautiful',
    phonetic: '/ˈbjuː.tɪ.fəl/',
    meaning: 'đẹp',
    example: 'The flower is beautiful.',
    level: 'A2',
    partOfSpeech: 'adj',
    isLearned: false,
    isFavorite: false,
    createdAt: 4,
  },
  {
    id: 'w-5',
    word: 'computer',
    phonetic: '/kəmˈpjuː.tər/',
    meaning: 'máy tính',
    example: 'This computer is new.',
    level: 'A2',
    partOfSpeech: 'noun',
    isLearned: true,
    isFavorite: false,
    createdAt: 5,
  },
  {
    id: 'w-6',
    word: 'question',
    phonetic: '/ˈkwes.tʃən/',
    meaning: 'câu hỏi',
    example: 'Can I ask a question?',
    level: 'A2',
    partOfSpeech: 'noun',
    isLearned: false,
    isFavorite: true,
    createdAt: 6,
  },
  {
    id: 'w-7',
    word: 'family',
    phonetic: '/ˈfæm.əl.i/',
    meaning: 'gia đình',
    example: 'I love my family.',
    level: 'A1',
    partOfSpeech: 'noun',
    isLearned: false,
    isFavorite: false,
    createdAt: 7,
  },
  {
    id: 'w-8',
    word: 'travel',
    phonetic: '/ˈtræv.əl/',
    meaning: 'du lịch',
    example: 'They travel every summer.',
    level: 'A2',
    partOfSpeech: 'verb',
    isLearned: false,
    isFavorite: false,
    createdAt: 8,
  },
];

export function loadWords(): Word[] {
  if (typeof window === 'undefined' || !window.localStorage) {
    return DEFAULT_WORDS;
  }
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(DEFAULT_WORDS));
      return DEFAULT_WORDS;
    }
    const parsed = JSON.parse(raw);
    if (Array.isArray(parsed) && parsed.length > 0) {
      return parsed;
    }
  } catch {
    // ignore parse error and fallback
  }
  return DEFAULT_WORDS;
}

export function saveWords(words: Word[]): void {
  if (typeof window === 'undefined' || !window.localStorage) {
    return;
  }
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(words));
  } catch (e) {
    console.error('Failed to save to localStorage:', e);
  }
}

export function calculateStats(words: Word[]): StatsSummary {
  const total = words.length;
  const learned = words.filter((w) => w.isLearned).length;
  const unlearned = total - learned;
  const favorite = words.filter((w) => w.isFavorite).length;
  const percent = total > 0 ? Math.round((learned / total) * 100) : 0;

  const levelCounts: { [key in WordLevel]?: { total: number; learned: number } } = {};
  const levels: WordLevel[] = ['A1', 'A2', 'B1', 'B2'];
  for (const lvl of levels) {
    const totalInLvl = words.filter((w) => w.level === lvl).length;
    const learnedInLvl = words.filter((w) => w.level === lvl && w.isLearned).length;
    if (totalInLvl > 0) {
      levelCounts[lvl] = { total: totalInLvl, learned: learnedInLvl };
    }
  }

  return {
    total,
    learned,
    unlearned,
    favorite,
    percent,
    levelCounts,
  };
}

export function gradeQuiz(score: number, total: number): {
  grade: 'Giỏi' | 'Khá' | 'Trung bình' | 'Yếu';
  color: string;
  percentage: number;
} {
  if (total <= 0) {
    return { grade: 'Yếu', color: '#EF4444', percentage: 0 };
  }
  const ratio = score / total;
  const percentage = Math.round(ratio * 100);

  if (ratio >= 0.8) {
    return { grade: 'Giỏi', color: '#34D399', percentage };
  }
  if (ratio >= 0.65) {
    return { grade: 'Khá', color: '#38BDF8', percentage };
  }
  if (ratio >= 0.5) {
    return { grade: 'Trung bình', color: '#FBBF24', percentage };
  }
  return { grade: 'Yếu', color: '#EF4444', percentage };
}

function shuffleArray<T>(arr: T[]): T[] {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

export function generateQuizQuestions(words: Word[], count: number = 5): QuizQuestion[] {
  if (words.length === 0) return [];

  const shuffledWords = shuffleArray(words);
  const selectedWords = shuffledWords.slice(0, Math.min(count, words.length));

  return selectedWords.map((targetWord, index) => {
    const isEven = index % 2 === 0;

    if (isEven) {
      const correctAnswer = targetWord.meaning;
      const otherMeanings = words
        .filter((w) => w.id !== targetWord.id && w.meaning !== correctAnswer)
        .map((w) => w.meaning);
      const uniqueOthers = Array.from(new Set(otherMeanings));
      const distractorMeanings = shuffleArray(uniqueOthers).slice(0, 3);
      const options = shuffleArray([correctAnswer, ...distractorMeanings]);

      return {
        id: `q-${targetWord.id}-${index}`,
        wordId: targetWord.id,
        questionText: `Từ "${targetWord.word}" có nghĩa là gì?`,
        direction: 'en-to-vi',
        correctAnswer,
        options,
        promptWord: targetWord.word,
        phonetic: targetWord.phonetic,
      };
    } else {
      const correctAnswer = targetWord.word;
      const otherWords = words
        .filter((w) => w.id !== targetWord.id && w.word !== correctAnswer)
        .map((w) => w.word);
      const uniqueOthers = Array.from(new Set(otherWords));
      const distractorWords = shuffleArray(uniqueOthers).slice(0, 3);
      const options = shuffleArray([correctAnswer, ...distractorWords]);

      return {
        id: `q-${targetWord.id}-${index}`,
        wordId: targetWord.id,
        questionText: `"${targetWord.meaning}" là nghĩa của từ nào?`,
        direction: 'vi-to-en',
        correctAnswer,
        options,
        promptWord: targetWord.meaning,
      };
    }
  });
}

export function filterWords(
  words: Word[],
  searchQuery: string,
  filterTab: 'all' | 'learned' | 'unlearned' | 'favorite' | 'A1' | 'A2'
): Word[] {
  const query = searchQuery.trim().toLowerCase();

  return words.filter((w) => {
    if (filterTab === 'learned' && !w.isLearned) return false;
    if (filterTab === 'unlearned' && w.isLearned) return false;
    if (filterTab === 'favorite' && !w.isFavorite) return false;
    if (filterTab === 'A1' && w.level !== 'A1') return false;
    if (filterTab === 'A2' && w.level !== 'A2') return false;

    if (query) {
      const matchWord = w.word.toLowerCase().includes(query);
      const matchMeaning = w.meaning.toLowerCase().includes(query);
      const matchExample = w.example.toLowerCase().includes(query);
      const matchPhonetic = w.phonetic.toLowerCase().includes(query);
      return matchWord || matchMeaning || matchExample || matchPhonetic;
    }

    return true;
  });
}

export function findDuplicateWord(
  words: Word[],
  wordInput: string,
  meaningInput: string,
  excludeId?: string
): Word | undefined {
  const normalizedWord = wordInput.trim().toLowerCase();
  const normalizedMeaning = meaningInput.trim().toLowerCase();

  if (!normalizedWord || !normalizedMeaning) {
    return undefined;
  }

  return words.find((item) => {
    if (excludeId && item.id === excludeId) {
      return false;
    }
    if (item.word.trim().toLowerCase() !== normalizedWord) {
      return false;
    }
    return item.meaning.trim().toLowerCase() === normalizedMeaning;
  });
}
