import React, { useState } from 'react';
import { Search, Plus, Filter, X, Sparkles, BookOpen, CheckCircle, Star } from 'lucide-react';
import { Word } from '../types.ts';
import { WordCard } from './WordCard.tsx';
import { calculateStats, filterWords } from '../utils/vocabLogic.ts';

interface WordListTabProps {
  words: Word[];
  onToggleLearned: (id: string) => void;
  onToggleFavorite: (id: string) => void;
  onEdit: (word: Word) => void;
  onDelete: (id: string) => void;
  onOpenAddModal: () => void;
  onNotify: (msg: string) => void;
  searchQuery?: string;
  onSearchChange?: (query: string) => void;
  isDesktop?: boolean;
}

type FilterType = 'all' | 'learned' | 'unlearned' | 'favorite' | 'A1' | 'A2';

export const WordListTab: React.FC<WordListTabProps> = ({
  words,
  onToggleLearned,
  onToggleFavorite,
  onEdit,
  onDelete,
  onOpenAddModal,
  onNotify,
  searchQuery: externalSearchQuery,
  onSearchChange: externalOnSearchChange,
  isDesktop = false,
}) => {
  const [internalSearchQuery, setInternalSearchQuery] = useState('');
  const [activeFilter, setActiveFilter] = useState<FilterType>('all');

  const searchQuery =
    externalSearchQuery !== undefined ? externalSearchQuery : internalSearchQuery;
  const handleSearchChange = (val: string) => {
    if (externalOnSearchChange) {
      externalOnSearchChange(val);
    } else {
      setInternalSearchQuery(val);
    }
  };

  const stats = calculateStats(words);
  const filteredWords = filterWords(words, searchQuery, activeFilter);

  const filters: { id: FilterType; label: string }[] = [
    { id: 'all', label: `Tất cả (${words.length})` },
    { id: 'learned', label: `Đã học (${stats.learned})` },
    { id: 'unlearned', label: `Chưa học (${stats.unlearned})` },
    { id: 'favorite', label: `Yêu thích (${stats.favorite})` },
    { id: 'A1', label: 'Cấp A1' },
    { id: 'A2', label: 'Cấp A2' },
  ];

  return (
    <div className={`space-y-3.5 ${isDesktop ? 'pb-12 max-w-7xl mx-auto' : 'pb-24'}`}>
      {/* Sleek Progress Card: "Đã học X / Y từ" */}
      <section
        aria-label="Tiến độ học tập"
        className="bg-gradient-to-br from-[#151B33] via-[#151B33] to-[#1A2342] border border-[#2E3A5F] rounded-2xl p-4 shadow-lg relative overflow-hidden"
      >
        <div className="flex items-center justify-between mb-2">
          <div className="flex items-center gap-2">
            <span className="text-sm font-bold text-white tracking-tight">
              Đã học {stats.learned} / {stats.total} từ
            </span>
            <span className="text-xs font-extrabold text-[#6366F1] bg-[#6366F1]/15 border border-[#6366F1]/30 px-2 py-0.5 rounded-full">
              {stats.percent}%
            </span>
          </div>
          <span className="text-[11px] font-semibold text-[#38BDF8] bg-[#38BDF8]/10 px-2 py-0.5 rounded-full">
            Mục tiêu tuần
          </span>
        </div>

        {/* Progress Bar with vibrant Indigo gradient */}
        <div className="w-full h-2.5 bg-[#0A0F24] rounded-full overflow-hidden border border-[#2E3A5F]/60 mb-3">
          <div
            className="h-full bg-gradient-to-r from-[#6366F1] to-[#34D399] rounded-full transition-all duration-500 shadow-[0_0_12px_rgba(99,102,241,0.5)]"
            style={{ width: `${stats.percent}%` }}
          />
        </div>

        {/* Small Stat Row: Tổng số từ, Đã học, Yêu thích */}
        <div className="grid grid-cols-3 gap-2 pt-2 border-t border-[#2E3A5F]/50 text-center">
          <div className="p-2 rounded-xl bg-[#0A0F24]/60 border border-[#2E3A5F]/40 flex flex-col items-center">
            <div className="text-[10px] uppercase font-bold tracking-wider text-[#94A3B8]">
              Tổng số từ
            </div>
            <div className="text-base font-extrabold text-white mt-0.5">
              {stats.total}
            </div>
          </div>
          <div className="p-2 rounded-xl bg-[#0A0F24]/60 border border-[#34D399]/30 flex flex-col items-center">
            <div className="text-[10px] uppercase font-bold tracking-wider text-[#34D399]">
              Đã học
            </div>
            <div className="text-base font-extrabold text-[#34D399] mt-0.5">
              {stats.learned}
            </div>
          </div>
          <div className="p-2 rounded-xl bg-[#0A0F24]/60 border border-[#FBBF24]/30 flex flex-col items-center">
            <div className="text-[10px] uppercase font-bold tracking-wider text-[#FBBF24]">
              Yêu thích
            </div>
            <div className="text-base font-extrabold text-[#FBBF24] mt-0.5">
              {stats.favorite}
            </div>
          </div>
        </div>
      </section>

      {/* Modern Search Input */}
      <div className="relative">
        <Search className="w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 text-[#94A3B8]" />
        <input
          type="text"
          value={searchQuery}
          onChange={(e) => handleSearchChange(e.target.value)}
          placeholder="Tìm kiếm từ..."
          aria-label="Tìm kiếm từ vựng"
          className="w-full pl-10 pr-9 py-2.5 rounded-xl bg-[#151B33] border border-[#2E3A5F] text-white text-xs placeholder-[#94A3B8]/60 focus:outline-none focus:border-[#6366F1] focus:ring-1 focus:ring-[#6366F1] transition-colors"
        />
        {searchQuery && (
          <button
            type="button"
            onClick={() => handleSearchChange('')}
            aria-label="Xóa nội dung tìm kiếm"
            className="absolute right-3 top-1/2 -translate-y-1/2 text-[#94A3B8] hover:text-white"
          >
            <X className="w-4 h-4" />
          </button>
        )}
      </div>

      {/* Filter Chips row with smooth horizontal scroll */}
      <div className="flex items-center gap-1.5 overflow-x-auto pb-1 pt-0.5 scrollbar-none no-scrollbar">
        {filters.map((f) => (
          <button
            key={f.id}
            onClick={() => setActiveFilter(f.id)}
            className={`px-3 py-1 rounded-full text-xs font-semibold whitespace-nowrap transition-all cursor-pointer ${
              activeFilter === f.id
                ? 'bg-[#6366F1] text-white shadow-md shadow-indigo-500/30'
                : 'bg-[#151B33] border border-[#2E3A5F] text-[#94A3B8] hover:text-white hover:border-[#6366F1]/40'
            }`}
          >
            {f.label}
          </button>
        ))}
      </div>

      {/* List of word cards */}
      <div
        className={
          isDesktop
            ? 'grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-3.5'
            : 'space-y-3'
        }
      >
        {filteredWords.length > 0 ? (
          filteredWords.map((word) => (
            <WordCard
              key={word.id}
              word={word}
              onToggleLearned={onToggleLearned}
              onToggleFavorite={onToggleFavorite}
              onEdit={onEdit}
              onDelete={onDelete}
              onNotify={onNotify}
            />
          ))
        ) : (
          <div className="col-span-full text-center py-10 px-4 bg-[#151B33]/50 rounded-2xl border border-[#2E3A5F] border-dashed">
            <Filter className="w-8 h-8 text-[#94A3B8] mx-auto mb-2 opacity-50" />
            <p className="text-white text-sm font-semibold">Không tìm thấy từ vựng nào</p>
            <p className="text-xs text-[#94A3B8] mt-1">
              Thử tìm kiếm với từ khóa khác hoặc bấm nút bên dưới để thêm từ mới
            </p>
            <button
              type="button"
              onClick={onOpenAddModal}
              className="mt-3.5 inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-[#6366F1] text-white text-xs font-bold shadow-md cursor-pointer hover:bg-[#4F46E5]"
            >
              <Plus className="w-4 h-4" />
              Thêm từ ngay
            </button>
          </div>
        )}
      </div>

      {/* Floating Action Button "+" (indigo) inside phone frame */}
      <button
        type="button"
        onClick={onOpenAddModal}
        aria-label="Thêm từ mới"
        className="absolute bottom-18 right-3.5 w-12 h-12 rounded-full bg-gradient-to-tr from-[#4F46E5] to-[#6366F1] hover:from-[#4338CA] hover:to-[#4F46E5] text-white flex items-center justify-center shadow-xl shadow-indigo-600/50 border border-indigo-300/40 cursor-pointer transition-transform hover:scale-105 active:scale-95 z-20"
      >
        <Plus className="w-6 h-6 stroke-[2.5]" />
      </button>
    </div>
  );
};