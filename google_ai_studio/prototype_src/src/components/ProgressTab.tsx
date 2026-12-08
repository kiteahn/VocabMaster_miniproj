import React from 'react';
import {
  BarChart3,
  CheckCircle,
  Clock,
  Star,
  BookOpen,
  Award,
  RotateCcw,
  Sparkles,
  Flame,
  Zap,
  TrendingUp,
  LogOut,
  UserCheck,
} from 'lucide-react';
import { AuthSession, Word } from '../types.ts';
import { calculateStats } from '../utils/vocabLogic.ts';

interface ProgressTabProps {
  words: Word[];
  onResetSampleData: () => void;
  onNotify: (msg: string) => void;
  currentUser?: AuthSession | null;
  onLogout?: () => void;
}

export const ProgressTab: React.FC<ProgressTabProps> = ({
  words,
  onResetSampleData,
  onNotify,
  currentUser,
  onLogout,
}) => {
  const stats = calculateStats(words);

  const handleReset = () => {
    if (
      window.confirm(
        'Bạn có muốn đặt lại danh sách từ vựng về 8 từ mẫu ban đầu (apple, book, teacher...)?'
      )
    ) {
      onResetSampleData();
      onNotify('Đã khôi phục dữ liệu mẫu ban đầu!');
    }
  };

  const daysOfWeek = [
    { label: 'T2', active: true },
    { label: 'T3', active: true },
    { label: 'T4', active: true },
    { label: 'T5', active: true },
    { label: 'T6', active: true },
    { label: 'T7', active: false },
    { label: 'CN', active: false },
  ];

  return (
    <div className="space-y-3.5 pb-20 max-w-lg mx-auto">
      {/* Title */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-sm font-bold text-white tracking-tight">
            Thống kê tiến độ học tập
          </h2>
          <p className="text-[11px] text-[#94A3B8]">
            Hành trình ghi nhớ và nâng cao vốn từ
          </p>
        </div>
        <div className="flex items-center gap-1 px-2.5 py-1 rounded-full bg-amber-500/15 border border-amber-500/30 text-amber-400 text-xs font-bold">
          <Flame className="w-3.5 h-3.5 fill-amber-400" />
          <span>5 ngày</span>
        </div>
      </div>

      {/* Main Overall Progress Banner */}
      <div className="bg-gradient-to-br from-[#151B33] via-[#151B33] to-[#1E1B4B] border border-[#2E3A5F] rounded-2xl p-4 shadow-lg relative overflow-hidden">
        <div className="flex items-center justify-between mb-2">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-xl bg-[#6366F1]/20 border border-[#6366F1]/40 flex items-center justify-center text-[#6366F1]">
              <Award className="w-4 h-4" />
            </div>
            <div>
              <div className="text-[10px] uppercase font-bold text-[#94A3B8] tracking-wider">
                Tỷ lệ hoàn thành
              </div>
              <div className="text-base font-black text-white">
                {stats.learned} / {stats.total} từ đã thuộc
              </div>
            </div>
          </div>
          <span className="text-2xl font-black text-[#6366F1]">
            {stats.percent}%
          </span>
        </div>

        {/* Progress Bar with Indigo glow */}
        <div className="w-full h-2.5 bg-[#0A0F24] rounded-full overflow-hidden border border-[#2E3A5F] mb-2">
          <div
            className="h-full bg-gradient-to-r from-[#4F46E5] via-[#6366F1] to-[#34D399] rounded-full transition-all duration-700 shadow-[0_0_12px_rgba(99,102,241,0.5)]"
            style={{ width: `${stats.percent}%` }}
          />
        </div>

        <div className="flex items-center justify-between text-[10px] text-[#94A3B8]">
          <span>Bắt đầu (0%)</span>
          <span className="text-[#34D399] font-semibold">Mục tiêu 100%</span>
        </div>
      </div>

      {/* 4 Stat Cards: Tổng số từ, Đã học, Chưa học, Yêu thích */}
      <div className="grid grid-cols-2 gap-2.5">
        {/* Tổng số từ */}
        <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-3.5 shadow-sm">
          <div className="flex items-center justify-between mb-1">
            <span className="text-[11px] font-semibold text-[#94A3B8]">Tổng số từ</span>
            <div className="w-6 h-6 rounded-lg bg-[#38BDF8]/10 text-[#38BDF8] flex items-center justify-center">
              <BookOpen className="w-3 h-3" />
            </div>
          </div>
          <div className="text-2xl font-black text-white">{stats.total}</div>
          <div className="text-[10px] text-[#94A3B8] mt-0.5">Từ trong bộ sưu tập</div>
        </div>

        {/* Đã học */}
        <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-3.5 shadow-sm">
          <div className="flex items-center justify-between mb-1">
            <span className="text-[11px] font-semibold text-[#34D399]">Đã học</span>
            <div className="w-6 h-6 rounded-lg bg-[#34D399]/15 text-[#34D399] flex items-center justify-center">
              <CheckCircle className="w-3 h-3" />
            </div>
          </div>
          <div className="text-2xl font-black text-[#34D399]">{stats.learned}</div>
          <div className="text-[10px] text-[#34D399]/80 mt-0.5">
            Chiếm {stats.percent}% tổng số
          </div>
        </div>

        {/* Chưa học */}
        <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-3.5 shadow-sm">
          <div className="flex items-center justify-between mb-1">
            <span className="text-[11px] font-semibold text-[#94A3B8]">Chưa học</span>
            <div className="w-6 h-6 rounded-lg bg-[#2E3A5F]/40 text-[#94A3B8] flex items-center justify-center">
              <Clock className="w-3 h-3" />
            </div>
          </div>
          <div className="text-2xl font-black text-white">{stats.unlearned}</div>
          <div className="text-[10px] text-[#94A3B8] mt-0.5">Cần tiếp tục ôn tập</div>
        </div>

        {/* Yêu thích */}
        <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-3.5 shadow-sm">
          <div className="flex items-center justify-between mb-1">
            <span className="text-[11px] font-semibold text-[#FBBF24]">Yêu thích</span>
            <div className="w-6 h-6 rounded-lg bg-[#FBBF24]/15 text-[#FBBF24] flex items-center justify-center">
              <Star className="w-3 h-3 fill-[#FBBF24]" />
            </div>
          </div>
          <div className="text-2xl font-black text-[#FBBF24]">{stats.favorite}</div>
          <div className="text-[10px] text-[#FBBF24]/80 mt-0.5">Được gắn dấu sao</div>
        </div>
      </div>

      {/* Simple Bar Breakdown by Level (A1, A2) */}
      <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-4 shadow-sm space-y-3">
        <div className="flex items-center justify-between">
          <h3 className="text-xs font-bold text-white flex items-center gap-1.5">
            <BarChart3 className="w-3.5 h-3.5 text-[#38BDF8]" />
            Phân loại theo cấp độ (CEFR)
          </h3>
          <span className="text-[11px] text-[#94A3B8]">A1, A2</span>
        </div>

        <div className="space-y-3">
          {(['A1', 'A2'] as const).map((lvl) => {
            const data = stats.levelCounts[lvl] || { total: 0, learned: 0 };
            const lvlPercent = data.total > 0 ? Math.round((data.learned / data.total) * 100) : 0;

            return (
              <div key={lvl} className="space-y-1">
                <div className="flex items-center justify-between text-xs">
                  <div className="flex items-center gap-2">
                    <span className="px-2 py-0.2 rounded-full font-bold text-[10px] bg-[#38BDF8]/15 text-[#38BDF8] border border-[#38BDF8]/30">
                      Cấp {lvl}
                    </span>
                    <span className="text-[#94A3B8] text-[11px]">
                      {data.learned}/{data.total} từ đã học
                    </span>
                  </div>
                  <span className="font-bold text-white text-xs">{lvlPercent}%</span>
                </div>

                <div className="w-full h-1.5 bg-[#0A0F24] rounded-full overflow-hidden border border-[#2E3A5F]">
                  <div
                    className="h-full bg-gradient-to-r from-[#38BDF8] to-[#6366F1] rounded-full transition-all duration-500"
                    style={{ width: `${lvlPercent}%` }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Weekly Activity Heatmap */}
      <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-3.5 shadow-sm">
        <div className="flex items-center justify-between mb-2">
          <span className="text-xs font-bold text-white flex items-center gap-1.5">
            <TrendingUp className="w-3.5 h-3.5 text-[#34D399]" />
            Hoạt động tuần này
          </span>
          <span className="text-[10px] text-[#34D399] font-bold">5/7 ngày</span>
        </div>
        <div className="grid grid-cols-7 gap-1.5 text-center">
          {daysOfWeek.map((day, idx) => (
            <div key={idx} className="flex flex-col items-center gap-1">
              <div
                className={`w-7 h-7 rounded-xl flex items-center justify-center text-xs font-bold border transition-all ${
                  day.active
                    ? 'bg-[#34D399]/20 border-[#34D399] text-[#34D399] shadow-sm shadow-[#34D399]/30'
                    : 'bg-[#0A0F24] border-[#2E3A5F] text-[#94A3B8]'
                }`}
              >
                {day.active ? '✓' : ''}
              </div>
              <span className="text-[10px] font-semibold text-[#94A3B8]">
                {day.label}
              </span>
            </div>
          ))}
        </div>
      </div>

      {/* Motivational Tip Card */}
      <div className="bg-[#151B33]/60 border border-[#2E3A5F]/60 rounded-2xl p-3 flex items-start gap-2.5">
        <div className="w-7 h-7 rounded-lg bg-amber-500/15 text-[#FBBF24] flex items-center justify-center flex-shrink-0 mt-0.5">
          <Sparkles className="w-3.5 h-3.5" />
        </div>
        <div className="text-[11px] leading-relaxed">
          <span className="font-bold text-white block">Mẹo học từ vựng chuẩn mực:</span>
          <span className="text-[#94A3B8]">
            Học kết hợp phát âm to và làm bài trắc nghiệm ngay sau khi lật flashcard giúp củng cố
            vùng nhớ não bộ tăng gấp 3 lần so với chỉ đọc thụ động.
          </span>
        </div>
      </div>

      {/* Reset & Account Logout Actions */}
      <div className="pt-1 space-y-2.5">
        {currentUser && (
          <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl px-3.5 py-2.5 flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-8 h-8 rounded-xl bg-[#6366F1]/20 border border-[#6366F1]/35 text-[#818CF8] flex items-center justify-center flex-shrink-0">
                <UserCheck className="w-4 h-4" />
              </div>
              <div className="min-w-0">
                <div className="text-xs font-bold text-white truncate">
                  {currentUser.displayName}
                </div>
                <div className="text-[10px] text-[#94A3B8] truncate">
                  @{currentUser.username} · Lưu cục bộ Room DB
                </div>
              </div>
            </div>
            {onLogout && (
              <button
                type="button"
                onClick={onLogout}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-rose-500/12 hover:bg-rose-500/20 border border-rose-500/30 text-rose-300 hover:text-rose-200 text-xs font-semibold transition-all active:scale-95 cursor-pointer whitespace-nowrap flex-shrink-0"
              >
                <LogOut className="w-3.5 h-3.5" />
                <span>Đăng xuất</span>
              </button>
            )}
          </div>
        )}

        <div className="text-center">
          <button
            type="button"
            onClick={handleReset}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl border border-[#2E3A5F] bg-[#0A0F24] text-xs font-semibold text-[#94A3B8] hover:text-white hover:border-[#6366F1]/60 transition-colors cursor-pointer"
          >
            <RotateCcw className="w-3 h-3" />
            Khôi phục 8 từ mẫu ban đầu
          </button>
        </div>
      </div>
    </div>
  );
};