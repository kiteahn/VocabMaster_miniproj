import React from 'react';
import { Flame, Zap, LogOut } from 'lucide-react';

interface HeaderProps {
  streakDays?: number;
  xpPoints?: number;
  userDisplayName?: string;
  onLogout?: () => void;
}

export const Header: React.FC<HeaderProps> = ({
  streakDays = 5,
  xpPoints = 320,
  userDisplayName,
  onLogout,
}) => {
  return (
    <header className="bg-[#151B33]/95 backdrop-blur-md border-b border-[#2E3A5F] px-3.5 py-2.5 sticky top-0 z-30 select-none">
      <div className="flex items-center justify-between gap-2">
        {/* Brand identity */}
        <div className="flex items-center gap-2.5 min-w-0 flex-1">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-tr from-[#4F46E5] to-[#6366F1] flex items-center justify-center shadow-md shadow-indigo-500/30 border border-indigo-400/40 flex-shrink-0">
            <span className="text-white font-black text-lg tracking-tight">V</span>
          </div>
          <div className="min-w-0">
            <div className="flex items-center gap-1.5">
              <h1 className="text-white font-extrabold text-sm leading-tight tracking-tight whitespace-nowrap">
                VocabMaster
              </h1>
              <span className="text-[10px] font-bold px-1.5 py-0.2 rounded-full bg-[#38BDF8]/15 text-[#38BDF8] border border-[#38BDF8]/30 flex-shrink-0">
                PRO
              </span>
            </div>
            <p className="text-[#94A3B8] text-[11px] font-medium leading-tight truncate">
              {userDisplayName
                ? `Xin chào, ${userDisplayName}`
                : 'Mini Project - Lập trình ứng dụng di động'}
            </p>
          </div>
        </div>

        {/* Gamification stats + Logout button */}
        <div className="flex items-center gap-1.5 flex-shrink-0">
          {/* Streak pill */}
          <div
            title={`Chuỗi ${streakDays} ngày học liên tiếp`}
            className="flex items-center gap-1 px-2 py-1 rounded-full bg-amber-500/15 border border-amber-500/30 text-[#FBBF24] text-xs font-bold shadow-sm tabular-nums"
          >
            <Flame className="w-3.5 h-3.5 fill-[#FBBF24] text-[#FBBF24]" />
            <span>{streakDays}</span>
          </div>

          {/* XP pill */}
          <div
            title={`${xpPoints} điểm kinh nghiệm`}
            className="flex items-center gap-1 px-2 py-1 rounded-full bg-[#6366F1]/15 border border-[#6366F1]/30 text-[#818CF8] text-xs font-bold shadow-sm tabular-nums"
          >
            <Zap className="w-3.5 h-3.5 fill-[#6366F1] text-[#6366F1]" />
            <span>{xpPoints}</span>
          </div>

          {/* Compact Logout Button */}
          {onLogout && (
            <button
              type="button"
              onClick={onLogout}
              title="Đăng xuất"
              aria-label="Đăng xuất tài khoản"
              className="w-8 h-8 rounded-xl bg-[#1E2749]/90 hover:bg-rose-500/15 border border-[#2E3A5F] hover:border-rose-400/50 text-[#94A3B8] hover:text-rose-400 flex items-center justify-center transition-all active:scale-95 cursor-pointer"
            >
              <LogOut className="w-3.5 h-3.5" />
            </button>
          )}
        </div>
      </div>
    </header>
  );
};