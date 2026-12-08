import React from 'react';
import { BookOpen, HelpCircle, Layers, BarChart3 } from 'lucide-react';
import { TabId } from '../types.ts';

interface BottomNavProps {
  activeTab: TabId;
  onTabChange: (tab: TabId) => void;
  wordCount: number;
}

export const BottomNav: React.FC<BottomNavProps> = ({
  activeTab,
  onTabChange,
  wordCount,
}) => {
  const tabs = [
    {
      id: 'vocab' as TabId,
      label: 'Từ vựng',
      icon: BookOpen,
      badge: wordCount > 0 ? wordCount : undefined,
    },
    {
      id: 'quiz' as TabId,
      label: 'Kiểm tra',
      icon: HelpCircle,
    },
    {
      id: 'flashcard' as TabId,
      label: 'Flashcard',
      icon: Layers,
    },
    {
      id: 'progress' as TabId,
      label: 'Tiến độ',
      icon: BarChart3,
    },
  ];

  return (
    <nav
      aria-label="Điều hướng chính"
      className="absolute bottom-0 left-0 right-0 w-full bg-[#151B33]/95 backdrop-blur-lg border-t border-[#2E3A5F] px-2 py-1.5 z-30 shadow-2xl"
    >
      <div className="grid grid-cols-4 gap-1">
        {tabs.map((tab) => {
          const Icon = tab.icon;
          const isActive = activeTab === tab.id;

          return (
            <button
              key={tab.id}
              onClick={() => onTabChange(tab.id)}
              aria-label={`Chuyển sang tab ${tab.label}`}
              aria-selected={isActive}
              role="tab"
              className={`relative flex flex-col items-center justify-center py-2 px-1 rounded-xl transition-all duration-200 cursor-pointer ${
                isActive
                  ? 'text-white bg-[#6366F1]/15 font-semibold'
                  : 'text-[#94A3B8] hover:text-white hover:bg-white/5 font-medium'
              }`}
            >
              <div className="relative">
                <Icon
                  className={`w-5 h-5 transition-transform duration-200 ${
                    isActive ? 'text-[#6366F1] scale-110' : 'text-[#94A3B8]'
                  }`}
                />
                {tab.badge !== undefined && (
                  <span className="absolute -top-1.5 -right-3 px-1.5 py-0.2 bg-[#6366F1] text-white text-[10px] font-bold rounded-full min-w-4 text-center leading-tight">
                    {tab.badge}
                  </span>
                )}
              </div>
              <span
                className={`text-[11px] mt-1 tracking-tight ${
                  isActive ? 'text-[#6366F1] font-bold' : 'text-[#94A3B8]'
                }`}
              >
                {tab.label}
              </span>
              {isActive && (
                <div className="absolute -top-1.5 left-1/2 -translate-x-1/2 w-6 h-0.5 bg-[#6366F1] rounded-full shadow-[0_0_8px_#6366F1]" />
              )}
            </button>
          );
        })}
      </div>
    </nav>
  );
};