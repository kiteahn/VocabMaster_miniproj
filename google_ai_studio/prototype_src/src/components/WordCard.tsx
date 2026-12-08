import React, { useState } from 'react';
import {
  Star,
  Volume2,
  Edit2,
  Trash2,
  Share2,
  ExternalLink,
  Check,
  CheckCircle2,
  MoreVertical,
} from 'lucide-react';
import { Word } from '../types.ts';
import { speakEnglishWord } from '../utils/audio.ts';

interface WordCardProps {
  word: Word;
  onToggleLearned: (id: string) => void;
  onToggleFavorite: (id: string) => void;
  onEdit: (word: Word) => void;
  onDelete: (id: string) => void;
  onNotify: (msg: string) => void;
}

export const WordCard: React.FC<WordCardProps> = ({
  word,
  onToggleLearned,
  onToggleFavorite,
  onEdit,
  onDelete,
  onNotify,
}) => {
  const [isPlayingAudio, setIsPlayingAudio] = useState(false);
  const [showMenu, setShowMenu] = useState(false);

  const handleSpeak = (e: React.MouseEvent) => {
    e.stopPropagation();
    setIsPlayingAudio(true);
    speakEnglishWord(
      word.word,
      () => setIsPlayingAudio(true),
      () => setIsPlayingAudio(false)
    );
  };

  const handleShare = async (e: React.MouseEvent) => {
    e.stopPropagation();
    setShowMenu(false);
    const shareText = `*${word.word}* ${word.phonetic} [${word.level}]\n• Nghĩa: ${word.meaning}\n• Ví dụ: "${word.example}"\n(Học trên VocabMaster)`;

    if (navigator.clipboard && navigator.clipboard.writeText) {
      try {
        await navigator.clipboard.writeText(shareText);
        onNotify(`Đã sao chép từ "${word.word}"!`);
        return;
      } catch {
        // fallback
      }
    }
    onNotify(`Từ "${word.word}": ${word.meaning}`);
  };

  const handleLookupDictionary = (e: React.MouseEvent) => {
    e.stopPropagation();
    setShowMenu(false);
    const url = `https://dictionary.cambridge.org/vi/dictionary/english/${encodeURIComponent(
      word.word.toLowerCase()
    )}`;
    window.open(url, '_blank', 'noopener,noreferrer');
    onNotify(`Đang tra từ điển: "${word.word}"`);
  };

  // Highlight the keyword in example sentence
  const renderHighlightedExample = (exampleText: string, targetWord: string) => {
    const regex = new RegExp(`(${targetWord})`, 'gi');
    const parts = exampleText.split(regex);

    return parts.map((part, index) => {
      if (part.toLowerCase() === targetWord.toLowerCase()) {
        return (
          <span key={index} className="text-[#818CF8] font-bold not-italic underline decoration-[#818CF8]/40">
            {part}
          </span>
        );
      }
      return <span key={index}>{part}</span>;
    });
  };

  return (
    <div
      data-testid={`word-card-${word.id}`}
      className={`relative bg-[#151B33] border rounded-2xl p-4 shadow-md transition-all duration-200 group ${
        word.isLearned
          ? 'border-[#2E3A5F] hover:border-[#34D399]/40'
          : 'border-[#2E3A5F] hover:border-[#6366F1]/50'
      }`}
    >
      {/* Top Header Row: Word, Phonetic, Badges, Star */}
      <div className="flex items-start justify-between gap-2 mb-2">
        <div className="flex items-start gap-2.5">
          {/* Audio Speaker Button (Hero touch target for pronunciation) */}
          <button
            type="button"
            onClick={handleSpeak}
            aria-label={`Phát âm từ ${word.word}`}
            className={`w-9 h-9 rounded-xl flex items-center justify-center transition-all cursor-pointer flex-shrink-0 mt-0.5 ${
              isPlayingAudio
                ? 'bg-[#6366F1] text-white shadow-lg shadow-indigo-500/40 scale-95'
                : 'bg-[#0A0F24] border border-[#2E3A5F] text-[#818CF8] hover:bg-[#6366F1]/20 hover:border-[#6366F1]/50 hover:text-white'
            }`}
          >
            <Volume2
              className={`w-4 h-4 ${isPlayingAudio ? 'animate-pulse' : ''}`}
            />
          </button>

          <div>
            <div className="flex items-center gap-2 flex-wrap">
              <h2 className="text-lg font-bold text-white tracking-tight leading-tight">
                {word.word}
              </h2>

              {/* Part of Speech Pill */}
              {word.partOfSpeech && (
                <span className="text-[10px] font-bold px-1.5 py-0.2 rounded-md bg-[#2E3A5F]/60 text-[#94A3B8] uppercase">
                  {word.partOfSpeech}
                </span>
              )}

              {/* CEFR Level chip */}
              <span className="inline-flex items-center px-2 py-0.2 rounded-full text-[10px] font-bold bg-[#38BDF8]/15 text-[#38BDF8] border border-[#38BDF8]/30">
                {word.level}
              </span>
            </div>

            {/* Phonetic transcription */}
            <div className="text-xs font-mono text-[#94A3B8] italic mt-0.5">
              {word.phonetic}
            </div>
          </div>
        </div>

        {/* Favorite Star Button */}
        <button
          type="button"
          onClick={() => onToggleFavorite(word.id)}
          aria-label={
            word.isFavorite
              ? `Bỏ yêu thích từ ${word.word}`
              : `Yêu thích từ ${word.word}`
          }
          className="p-1.5 rounded-lg text-[#FBBF24] hover:bg-[#FBBF24]/10 transition-colors cursor-pointer flex-shrink-0"
        >
          <Star
            className={`w-5 h-5 transition-transform active:scale-125 ${
              word.isFavorite ? 'fill-[#FBBF24] text-[#FBBF24]' : 'text-[#94A3B8]/60 hover:text-[#FBBF24]'
            }`}
          />
        </button>
      </div>

      {/* Meaning & Example Area */}
      <div className="bg-[#0A0F24]/60 rounded-xl p-3 border border-[#2E3A5F]/40 space-y-1.5 mb-3">
        {/* Meaning */}
        <div className="flex items-baseline gap-2">
          <span className="text-[11px] font-semibold text-[#94A3B8] uppercase tracking-wider flex-shrink-0">
            Nghĩa:
          </span>
          <span className="text-sm font-bold text-white leading-snug">
            {word.meaning}
          </span>
        </div>

        {/* Example */}
        <div className="flex items-start gap-2 pt-1 border-t border-[#2E3A5F]/30">
          <span className="text-[10px] font-semibold text-[#94A3B8]/80 uppercase tracking-wider flex-shrink-0 mt-0.5">
            Ví dụ:
          </span>
          <p className="text-xs text-[#94A3B8] italic leading-relaxed">
            "{renderHighlightedExample(word.example, word.word)}"
          </p>
        </div>
      </div>

      {/* Action Footer: Status toggle and tool actions */}
      <div className="flex items-center justify-between pt-1 border-t border-[#2E3A5F]/50">
        {/* Learned Status Toggle Pill */}
        <button
          type="button"
          onClick={() => onToggleLearned(word.id)}
          aria-label={`Đổi trạng thái học của từ ${word.word}`}
          className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-semibold transition-all cursor-pointer ${
            word.isLearned
              ? 'bg-[#34D399]/15 text-[#34D399] border border-[#34D399]/40 hover:bg-[#34D399]/25 shadow-[0_0_8px_rgba(52,211,153,0.15)]'
              : 'bg-[#2E3A5F]/30 text-[#94A3B8] border border-[#2E3A5F] hover:text-white hover:border-[#6366F1]/50'
          }`}
        >
          {word.isLearned ? (
            <>
              <CheckCircle2 className="w-3.5 h-3.5 text-[#34D399]" />
              <span>Đã học</span>
            </>
          ) : (
            <>
              <div className="w-3 h-3 rounded-full border-2 border-[#94A3B8]" />
              <span>Chưa học</span>
            </>
          )}
        </button>

        {/* Secondary Tool Buttons: Nghe, Sửa, Xóa, Chia sẻ, Tra từ điển */}
        <div className="flex items-center gap-1">
          {/* Nghe button */}
          <button
            type="button"
            onClick={handleSpeak}
            title="Nghe phát âm"
            aria-label={`Phát âm từ ${word.word}`}
            className="p-1.5 rounded-lg text-[#94A3B8] hover:text-white hover:bg-white/5 transition-colors cursor-pointer"
          >
            <Volume2 className="w-3.5 h-3.5" />
          </button>

          {/* Sửa button */}
          <button
            type="button"
            onClick={() => onEdit(word)}
            title="Chỉnh sửa từ"
            aria-label={`Sửa từ ${word.word}`}
            className="p-1.5 rounded-lg text-[#94A3B8] hover:text-[#6366F1] hover:bg-white/5 transition-colors cursor-pointer"
          >
            <Edit2 className="w-3.5 h-3.5" />
          </button>

          {/* Xóa button */}
          <button
            type="button"
            onClick={() => {
              if (window.confirm(`Bạn có chắc chắn muốn xóa từ "${word.word}"?`)) {
                onDelete(word.id);
              }
            }}
            title="Xóa từ"
            aria-label={`Xóa từ ${word.word}`}
            className="p-1.5 rounded-lg text-[#94A3B8] hover:text-red-400 hover:bg-red-500/10 transition-colors cursor-pointer"
          >
            <Trash2 className="w-3.5 h-3.5" />
          </button>

          {/* Chia sẻ button */}
          <button
            type="button"
            onClick={handleShare}
            title="Chia sẻ từ"
            aria-label={`Chia sẻ từ ${word.word}`}
            className="p-1.5 rounded-lg text-[#94A3B8] hover:text-white hover:bg-white/5 transition-colors cursor-pointer"
          >
            <Share2 className="w-3.5 h-3.5" />
          </button>

          {/* Tra từ điển button */}
          <button
            type="button"
            onClick={handleLookupDictionary}
            title="Tra từ điển Cambridge"
            aria-label={`Tra từ điển cho ${word.word}`}
            className="inline-flex items-center gap-1 px-2 py-1 rounded-lg text-[11px] font-semibold bg-[#38BDF8]/10 text-[#38BDF8] border border-[#38BDF8]/20 hover:bg-[#38BDF8]/20 transition-colors cursor-pointer ml-1"
          >
            <ExternalLink className="w-3 h-3" />
            <span>Từ điển</span>
          </button>
        </div>
      </div>
    </div>
  );
};