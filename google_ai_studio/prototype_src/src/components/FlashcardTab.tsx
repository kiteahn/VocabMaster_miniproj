import React, { useState } from 'react';
import {
  RotateCcw,
  Volume2,
  ChevronLeft,
  ChevronRight,
  Sparkles,
  Check,
  Star,
  Layers,
  X,
} from 'lucide-react';
import { Word } from '../types.ts';
import { speakEnglishWord } from '../utils/audio.ts';

interface FlashcardTabProps {
  words: Word[];
  onToggleLearned: (id: string) => void;
  onToggleFavorite: (id: string) => void;
  onNotify: (msg: string) => void;
}

export const FlashcardTab: React.FC<FlashcardTabProps> = ({
  words,
  onToggleLearned,
  onToggleFavorite,
  onNotify,
}) => {
  const [currentIndex, setCurrentIndex] = useState(0);
  const [isFlipped, setIsFlipped] = useState(false);
  const [isPlayingAudio, setIsPlayingAudio] = useState(false);

  if (words.length === 0) {
    return (
      <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-8 text-center space-y-3 my-8">
        <Layers className="w-12 h-12 text-[#94A3B8] mx-auto opacity-50" />
        <h2 className="text-base font-bold text-white">Chưa có flashcard nào</h2>
        <p className="text-xs text-[#94A3B8]">
          Hãy thêm từ mới ở tab Từ vựng để bắt đầu luyện tập với flashcard 3D.
        </p>
      </div>
    );
  }

  const safeIndex = Math.min(currentIndex, words.length - 1);
  const currentWord = words[safeIndex];

  const handleFlip = () => {
    setIsFlipped(!isFlipped);
  };

  const handleSpeak = (e?: React.MouseEvent) => {
    if (e) e.stopPropagation();
    setIsPlayingAudio(true);
    speakEnglishWord(
      currentWord.word,
      () => setIsPlayingAudio(true),
      () => setIsPlayingAudio(false)
    );
  };

  const handleNext = () => {
    setIsFlipped(false);
    setTimeout(() => {
      setCurrentIndex((prev) => (prev + 1) % words.length);
    }, 150);
  };

  const handlePrev = () => {
    setIsFlipped(false);
    setTimeout(() => {
      setCurrentIndex((prev) => (prev - 1 + words.length) % words.length);
    }, 150);
  };

  return (
    <div className="space-y-3.5 pb-20 max-w-lg mx-auto">
      {/* Top Header & Counter */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-sm font-bold text-white tracking-tight">
            Luyện Flashcard 3D
          </h2>
          <p className="text-[11px] text-[#94A3B8]">Ghi nhớ phản xạ từ vựng</p>
        </div>
        <div className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#6366F1]/15 text-[#818CF8] border border-[#6366F1]/30">
          Thẻ {safeIndex + 1} / {words.length}
        </div>
      </div>

      {/* Progress Line */}
      <div className="w-full h-1 bg-[#151B33] rounded-full overflow-hidden border border-[#2E3A5F]/50">
        <div
          className="h-full bg-gradient-to-r from-[#6366F1] to-[#38BDF8] rounded-full transition-all duration-300"
          style={{ width: `${((safeIndex + 1) / words.length) * 100}%` }}
        />
      </div>

      {/* Big Centered Flashcard with 3D Flip */}
      <div
        className="perspective-1000 w-full min-h-[310px] cursor-pointer"
        onClick={handleFlip}
      >
        <div
          className={`relative w-full h-[310px] transition-transform duration-500 transform-style-3d ${
            isFlipped ? 'rotate-y-180' : ''
          }`}
        >
          {/* FRONT SIDE */}
          <div className="absolute inset-0 backface-hidden bg-gradient-to-br from-[#151B33] via-[#151B33] to-[#192244] border-2 border-[#2E3A5F] hover:border-[#6366F1]/60 rounded-3xl p-5 flex flex-col justify-between shadow-2xl transition-all">
            {/* Top row */}
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-1.5">
                <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#38BDF8]/15 text-[#38BDF8] border border-[#38BDF8]/30">
                  {currentWord.level}
                </span>
                {currentWord.partOfSpeech && (
                  <span className="px-2 py-0.5 rounded-md text-[10px] font-bold bg-[#2E3A5F]/60 text-[#94A3B8] uppercase">
                    {currentWord.partOfSpeech}
                  </span>
                )}
              </div>

              <div className="flex items-center gap-2">
                {currentWord.isLearned && (
                  <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-[#34D399]/15 text-[#34D399] border border-[#34D399]/30 flex items-center gap-1">
                    <Check className="w-3 h-3" /> Đã thuộc
                  </span>
                )}
                <button
                  type="button"
                  onClick={(e) => {
                    e.stopPropagation();
                    onToggleFavorite(currentWord.id);
                  }}
                  aria-label={
                    currentWord.isFavorite
                      ? `Bỏ yêu thích từ ${currentWord.word}`
                      : `Yêu thích từ ${currentWord.word}`
                  }
                  className="p-1 rounded-lg text-[#FBBF24] hover:bg-white/5 cursor-pointer"
                >
                  <Star
                    className={`w-4 h-4 ${
                      currentWord.isFavorite ? 'fill-[#FBBF24] text-[#FBBF24]' : 'text-[#94A3B8]'
                    }`}
                  />
                </button>
              </div>
            </div>

            {/* Center: Word and Phonetic */}
            <div className="text-center my-auto space-y-2">
              <h3 className="text-3xl font-black text-white tracking-tight">
                {currentWord.word}
              </h3>
              <div className="text-xs italic text-[#94A3B8] font-mono">
                {currentWord.phonetic}
              </div>

              {/* Speaker action */}
              <button
                type="button"
                onClick={handleSpeak}
                aria-label={`Phát âm từ ${currentWord.word}`}
                className="mt-1 inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#0A0F24] border border-[#2E3A5F] hover:border-[#6366F1] text-xs font-semibold text-[#818CF8] hover:text-white transition-colors cursor-pointer"
              >
                <Volume2 className={`w-3.5 h-3.5 ${isPlayingAudio ? 'animate-pulse' : ''}`} />
                <span>Nghe phát âm</span>
              </button>
            </div>

            {/* Bottom prompt */}
            <div className="text-center pt-2 border-t border-[#2E3A5F]/40 flex items-center justify-center gap-1.5 text-[11px] text-[#94A3B8]">
              <Sparkles className="w-3.5 h-3.5 text-[#6366F1]" />
              <span>Chạm vào thẻ để lật xem nghĩa</span>
            </div>
          </div>

          {/* BACK SIDE */}
          <div className="absolute inset-0 backface-hidden rotate-y-180 bg-gradient-to-br from-[#151B33] via-[#151B33] to-[#1E1B4B] border-2 border-[#6366F1]/50 rounded-3xl p-5 flex flex-col justify-between shadow-2xl">
            {/* Top row */}
            <div className="flex items-center justify-between">
              <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#38BDF8]/15 text-[#38BDF8] border border-[#38BDF8]/30">
                Cấp độ {currentWord.level}
              </span>
              <span className="text-[11px] text-[#6366F1] font-bold bg-[#6366F1]/15 px-2 py-0.5 rounded-full">
                Mặt sau
              </span>
            </div>

            {/* Center: Meaning & Example */}
            <div className="text-center my-auto space-y-3 px-2">
              <div>
                <span className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-wider block mb-0.5">
                  Nghĩa tiếng Việt
                </span>
                <p className="text-2xl font-black text-white">
                  {currentWord.meaning}
                </p>
              </div>

              <div className="pt-2 border-t border-[#2E3A5F]/50">
                <span className="text-[10px] font-bold text-[#94A3B8] uppercase tracking-wider block mb-0.5">
                  Ví dụ trong câu
                </span>
                <p className="text-xs text-[#94A3B8] italic leading-relaxed">
                  "{currentWord.example}"
                </p>
              </div>
            </div>

            {/* Bottom: Quick mark learned */}
            <div className="pt-2 border-t border-[#2E3A5F]/40 flex items-center justify-between">
              <button
                type="button"
                onClick={(e) => {
                  e.stopPropagation();
                  onToggleLearned(currentWord.id);
                }}
                className={`text-[11px] px-3 py-1.5 rounded-xl border font-bold inline-flex items-center gap-1.5 cursor-pointer ${
                  currentWord.isLearned
                    ? 'bg-[#34D399]/20 text-[#34D399] border-[#34D399]/40'
                    : 'bg-[#0A0F24] text-[#94A3B8] border-[#2E3A5F] hover:text-white'
                }`}
              >
                <Check className="w-3.5 h-3.5" />
                {currentWord.isLearned ? 'Đã thuộc từ này' : 'Đánh dấu đã thuộc'}
              </button>

              <span className="text-[10px] text-[#94A3B8]">Chạm lại để lật</span>
            </div>
          </div>
        </div>
      </div>

      {/* Buttons: Lật thẻ, Nghe, Từ tiếp theo */}
      <div className="grid grid-cols-3 gap-2 pt-1">
        <button
          type="button"
          onClick={handleFlip}
          className="py-2.5 px-2 rounded-xl bg-[#151B33] border border-[#2E3A5F] hover:border-[#6366F1] text-white font-bold text-xs flex items-center justify-center gap-1.5 transition-colors cursor-pointer"
        >
          <RotateCcw className="w-3.5 h-3.5 text-[#6366F1]" />
          <span>Lật thẻ</span>
        </button>

        <button
          type="button"
          onClick={() => handleSpeak()}
          className="py-2.5 px-2 rounded-xl bg-[#151B33] border border-[#2E3A5F] hover:border-[#6366F1] text-white font-bold text-xs flex items-center justify-center gap-1.5 transition-colors cursor-pointer"
        >
          <Volume2 className="w-3.5 h-3.5 text-[#38BDF8]" />
          <span>Nghe</span>
        </button>

        <button
          type="button"
          onClick={handleNext}
          className="py-2.5 px-2 rounded-xl bg-gradient-to-r from-[#4F46E5] to-[#6366F1] hover:from-[#4338CA] hover:to-[#4F46E5] text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-lg shadow-indigo-500/25 transition-all cursor-pointer"
        >
          <span>Từ tiếp theo</span>
          <ChevronRight className="w-3.5 h-3.5" />
        </button>
      </div>

      {/* Secondary navigation */}
      <div className="flex items-center justify-center pt-0.5">
        <button
          type="button"
          onClick={handlePrev}
          className="text-[11px] text-[#94A3B8] hover:text-white inline-flex items-center gap-1 cursor-pointer py-1 px-3"
        >
          <ChevronLeft className="w-3 h-3" />
          Quay lại từ trước
        </button>
      </div>
    </div>
  );
};