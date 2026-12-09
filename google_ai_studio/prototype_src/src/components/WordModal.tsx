import React, { useState, useEffect } from 'react';
import { AnimatePresence, motion } from 'motion/react';
import { X, Sparkles, AlertCircle } from 'lucide-react';
import { Word, WordLevel } from '../types.ts';
import { findDuplicateWord } from '../utils/vocabLogic.ts';

interface WordModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSave: (wordData: Omit<Word, 'id' | 'createdAt'>, existingId?: string) => boolean;
  editingWord: Word | null;
  existingWords: Word[];
  onNotify?: (msg: string, type?: 'success' | 'warning') => void;
}

export const WordModal: React.FC<WordModalProps> = ({
  isOpen,
  onClose,
  onSave,
  editingWord,
  existingWords,
  onNotify,
}) => {
  const [word, setWord] = useState('');
  const [phonetic, setPhonetic] = useState('');
  const [meaning, setMeaning] = useState('');
  const [example, setExample] = useState('');
  const [level, setLevel] = useState<WordLevel>('A1');
  const [isLearned, setIsLearned] = useState(false);
  const [isFavorite, setIsFavorite] = useState(false);
  const [error, setError] = useState('');
  const [isDuplicateError, setIsDuplicateError] = useState(false);
  const [errorPulseKey, setErrorPulseKey] = useState(0);

  useEffect(() => {
    if (editingWord) {
      setWord(editingWord.word);
      setPhonetic(editingWord.phonetic);
      setMeaning(editingWord.meaning);
      setExample(editingWord.example);
      setLevel(editingWord.level);
      setIsLearned(editingWord.isLearned);
      setIsFavorite(editingWord.isFavorite);
    } else {
      setWord('');
      setPhonetic('');
      setMeaning('');
      setExample('');
      setLevel('A1');
      setIsLearned(false);
      setIsFavorite(false);
    }
    setError('');
    setIsDuplicateError(false);
  }, [editingWord, isOpen]);

  if (!isOpen) return null;

  const clearErrorState = () => {
    if (error) setError('');
    if (isDuplicateError) setIsDuplicateError(false);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const trimmedWord = word.trim();
    const trimmedMeaning = meaning.trim();

    if (!trimmedWord) {
      setError('Vui lòng nhập từ tiếng Anh');
      setIsDuplicateError(false);
      setErrorPulseKey((prev) => prev + 1);
      return;
    }
    if (!trimmedMeaning) {
      setError('Vui lòng nhập nghĩa tiếng Việt');
      setIsDuplicateError(false);
      setErrorPulseKey((prev) => prev + 1);
      return;
    }

    const duplicate = findDuplicateWord(
      existingWords,
      trimmedWord,
      trimmedMeaning,
      editingWord?.id
    );

    if (duplicate) {
      const warningMsg = `Từ "${trimmedWord}" với nghĩa "${trimmedMeaning}" đã tồn tại trong kho từ vựng!`;
      setError(warningMsg);
      setIsDuplicateError(true);
      setErrorPulseKey((prev) => prev + 1);
      onNotify?.(
        `Từ "${trimmedWord}" (${trimmedMeaning}) đã có trong kho từ vựng!`,
        'warning'
      );
      return;
    }

    const saved = onSave(
      {
        word: trimmedWord,
        phonetic: phonetic.trim() || `/${trimmedWord}/`,
        meaning: trimmedMeaning,
        example: example.trim() || `This is an example for "${trimmedWord}".`,
        level,
        isLearned,
        isFavorite,
      },
      editingWord ? editingWord.id : undefined
    );

    if (saved) {
      onClose();
    } else {
      const warningMsg = `Từ "${trimmedWord}" với nghĩa "${trimmedMeaning}" đã tồn tại trong kho từ vựng!`;
      setError(warningMsg);
      setIsDuplicateError(true);
      setErrorPulseKey((prev) => prev + 1);
    }
  };

  const duplicateFieldClass = isDuplicateError
    ? 'border-red-500/80 ring-1 ring-red-500/40 focus:border-red-400 focus:ring-red-400/50'
    : 'border-[#2E3A5F] focus:border-[#6366F1] focus:ring-1 focus:ring-[#6366F1]';

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
      className="absolute inset-0 z-50 flex items-center justify-center p-3 bg-black/80 backdrop-blur-sm animate-in fade-in duration-200"
    >
      <div
        className="w-full max-w-[360px] bg-[#151B33] border border-[#2E3A5F] rounded-2xl shadow-2xl p-4 text-white max-h-[92%] overflow-y-auto"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between pb-3 mb-4 border-b border-[#2E3A5F]">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-lg bg-[#6366F1]/20 border border-[#6366F1]/30 flex items-center justify-center text-[#6366F1]">
              <Sparkles className="w-4 h-4" />
            </div>
            <h2 id="modal-title" className="text-lg font-bold text-white">
              {editingWord ? 'Chỉnh sửa từ' : 'Thêm từ mới'}
            </h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Đóng cửa sổ"
            className="p-1.5 rounded-lg text-[#94A3B8] hover:text-white hover:bg-white/10 transition-colors cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <AnimatePresence mode="wait">
          {error && (
            <motion.div
              key={`word-modal-error-${errorPulseKey}`}
              role="alert"
              initial={{ opacity: 0, y: -6, scale: 0.98 }}
              animate={{ opacity: 1, y: 0, scale: 1 }}
              exit={{ opacity: 0, y: -6, scale: 0.98 }}
              transition={{ duration: 0.22, ease: [0.16, 1, 0.3, 1] }}
              className="mb-4 px-3 py-2.5 rounded-xl bg-red-500/15 border border-red-500/40 text-red-300 text-xs font-medium flex items-start gap-2 shadow-[0_0_14px_rgba(239,68,68,0.18)]"
            >
              <AlertCircle className="w-4 h-4 text-red-400 flex-shrink-0 mt-0.5" />
              <span className="leading-relaxed">{error}</span>
            </motion.div>
          )}
        </AnimatePresence>

        <form onSubmit={handleSubmit} className="space-y-3.5" noValidate>
          {/* Field 1: Từ tiếng Anh */}
          <div>
            <label className="block text-xs font-semibold text-[#94A3B8] mb-1.5">
              Từ tiếng Anh <span className="text-[#6366F1]">*</span>
            </label>
            <input
              type="text"
              required
              value={word}
              aria-invalid={isDuplicateError}
              onChange={(e) => {
                setWord(e.target.value);
                clearErrorState();
              }}
              placeholder="ví dụ: gorgeous"
              className={`w-full px-3.5 py-2.5 rounded-xl bg-[#0A0F24] border text-white text-sm placeholder-[#94A3B8]/50 focus:outline-none transition-all ${duplicateFieldClass}`}
            />
          </div>

          {/* Field 2: Phiên âm */}
          <div>
            <label className="block text-xs font-semibold text-[#94A3B8] mb-1.5">
              Phiên âm (IPA)
            </label>
            <input
              type="text"
              value={phonetic}
              onChange={(e) => setPhonetic(e.target.value)}
              placeholder="ví dụ: /ˈɡɔː.dʒəs/"
              className="w-full px-3.5 py-2.5 rounded-xl bg-[#0A0F24] border border-[#2E3A5F] text-white text-sm placeholder-[#94A3B8]/50 focus:outline-none focus:border-[#6366F1] focus:ring-1 focus:ring-[#6366F1] transition-colors font-mono"
            />
          </div>

          {/* Field 3: Nghĩa tiếng Việt */}
          <div>
            <label className="block text-xs font-semibold text-[#94A3B8] mb-1.5">
              Nghĩa tiếng Việt <span className="text-[#6366F1]">*</span>
            </label>
            <input
              type="text"
              required
              value={meaning}
              aria-invalid={isDuplicateError}
              onChange={(e) => {
                setMeaning(e.target.value);
                clearErrorState();
              }}
              placeholder="ví dụ: tuyệt đẹp, rực rỡ"
              className={`w-full px-3.5 py-2.5 rounded-xl bg-[#0A0F24] border text-white text-sm placeholder-[#94A3B8]/50 focus:outline-none transition-all ${duplicateFieldClass}`}
            />
          </div>

          {/* Field 4: Câu ví dụ */}
          <div>
            <label className="block text-xs font-semibold text-[#94A3B8] mb-1.5">
              Câu ví dụ
            </label>
            <textarea
              rows={2}
              value={example}
              onChange={(e) => setExample(e.target.value)}
              placeholder="ví dụ: What a gorgeous view!"
              className="w-full px-3.5 py-2 rounded-xl bg-[#0A0F24] border border-[#2E3A5F] text-white text-sm placeholder-[#94A3B8]/50 focus:outline-none focus:border-[#6366F1] focus:ring-1 focus:ring-[#6366F1] transition-colors resize-none"
            />
          </div>

          {/* Field 5: Mức độ */}
          <div>
            <label className="block text-xs font-semibold text-[#94A3B8] mb-1.5">
              Mức độ (Level)
            </label>
            <div className="grid grid-cols-4 gap-2">
              {(['A1', 'A2', 'B1', 'B2'] as WordLevel[]).map((lvl) => (
                <button
                  key={lvl}
                  type="button"
                  onClick={() => setLevel(lvl)}
                  className={`py-2 text-xs font-bold rounded-xl border transition-all cursor-pointer ${
                    level === lvl
                      ? 'bg-[#38BDF8]/20 border-[#38BDF8] text-[#38BDF8] shadow-[0_0_10px_rgba(56,189,248,0.2)]'
                      : 'bg-[#0A0F24] border-[#2E3A5F] text-[#94A3B8] hover:text-white hover:border-[#38BDF8]/50'
                  }`}
                >
                  {lvl}
                </button>
              ))}
            </div>
          </div>

          {/* Status checks */}
          <div className="pt-2 flex items-center justify-between text-xs text-[#94A3B8]">
            <label className="flex items-center gap-2 cursor-pointer">
              <input
                type="checkbox"
                checked={isLearned}
                onChange={(e) => setIsLearned(e.target.checked)}
                className="w-4 h-4 rounded text-[#34D399] bg-[#0A0F24] border-[#2E3A5F] focus:ring-0 focus:ring-offset-0 cursor-pointer accent-[#34D399]"
              />
              <span className={isLearned ? 'text-[#34D399] font-medium' : ''}>
                Đánh dấu đã học
              </span>
            </label>

            <label className="flex items-center gap-2 cursor-pointer">
              <input
                type="checkbox"
                checked={isFavorite}
                onChange={(e) => setIsFavorite(e.target.checked)}
                className="w-4 h-4 rounded text-[#FBBF24] bg-[#0A0F24] border-[#2E3A5F] focus:ring-0 focus:ring-offset-0 cursor-pointer accent-[#FBBF24]"
              />
              <span className={isFavorite ? 'text-[#FBBF24] font-medium' : ''}>
                Yêu thích
              </span>
            </label>
          </div>

          {/* Action buttons: Lưu / Hủy */}
          <div className="flex items-center gap-3 pt-3 border-t border-[#2E3A5F]">
            <button
              type="button"
              onClick={onClose}
              className="flex-1 py-2.5 rounded-xl border border-[#2E3A5F] text-[#94A3B8] hover:text-white hover:bg-white/5 font-semibold text-sm transition-colors cursor-pointer"
            >
              Hủy
            </button>
            <button
              type="submit"
              className="flex-1 py-2.5 rounded-xl bg-[#6366F1] hover:bg-[#4F46E5] text-white font-semibold text-sm shadow-lg shadow-indigo-500/25 transition-all cursor-pointer"
            >
              Lưu
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
