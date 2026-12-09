import React, { useState, useEffect } from 'react';
import { AnimatePresence, motion } from 'motion/react';
import { AuthSession, Word, TabId } from './types.ts';
import {
  loadWords,
  saveWords,
  DEFAULT_WORDS,
  findDuplicateWord,
} from './utils/vocabLogic.ts';
import { loadSession, saveSession } from './utils/authLogic.ts';
import { Header } from './components/Header.tsx';
import { BottomNav } from './components/BottomNav.tsx';
import { PhoneMockup } from './components/PhoneMockup.tsx';
import { AuthScreen } from './components/AuthScreen.tsx';
import { WordListTab } from './components/WordListTab.tsx';
import { QuizTab } from './components/QuizTab.tsx';
import { FlashcardTab } from './components/FlashcardTab.tsx';
import { ProgressTab } from './components/ProgressTab.tsx';
import { WordModal } from './components/WordModal.tsx';
import { CheckCircle2, AlertCircle, Smartphone, RotateCcw, LogOut } from 'lucide-react';

export default function App() {
  const [session, setSession] = useState<AuthSession | null>(() => loadSession());
  const [words, setWords] = useState<Word[]>(() => loadWords());
  const [activeTab, setActiveTab] = useState<TabId>('vocab');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingWord, setEditingWord] = useState<Word | null>(null);
  const [toastMessage, setToastMessage] = useState<string | null>(null);
  const [toastType, setToastType] = useState<'success' | 'warning'>('success');

  // Sync to localStorage whenever words change
  useEffect(() => {
    saveWords(words);
  }, [words]);

  const showToast = (message: string, type: 'success' | 'warning' = 'success') => {
    setToastType(type);
    setToastMessage(message);
    setTimeout(() => {
      setToastMessage((prev) => (prev === message ? null : prev));
    }, 2800);
  };

  const handleAuthSuccess = (nextSession: AuthSession, isNewAccount = false) => {
    setSession(nextSession);
    setActiveTab('vocab');
    showToast(
      isNewAccount
        ? `Chào mừng ${nextSession.displayName}! Tài khoản đã sẵn sàng.`
        : `Chào mừng trở lại, ${nextSession.displayName}!`
    );
  };

  const handleLogout = () => {
    saveSession(null);
    setSession(null);
    setIsModalOpen(false);
    setEditingWord(null);
    showToast('Đã đăng xuất tài khoản. Hẹn gặp lại!');
  };

  const handleToggleLearned = (id: string) => {
    setWords((prev) =>
      prev.map((w) => {
        if (w.id === id) {
          const nextState = !w.isLearned;
          showToast(
            nextState
              ? `Đã thuộc từ "${w.word}"! +10 XP`
              : `Đã chuyển "${w.word}" sang chưa học.`
          );
          return { ...w, isLearned: nextState };
        }
        return w;
      })
    );
  };

  const handleToggleFavorite = (id: string) => {
    setWords((prev) =>
      prev.map((w) => {
        if (w.id === id) {
          const nextState = !w.isFavorite;
          showToast(
            nextState
              ? `Đã thêm "${w.word}" vào yêu thích!`
              : `Đã xóa "${w.word}" khỏi yêu thích.`
          );
          return { ...w, isFavorite: nextState };
        }
        return w;
      })
    );
  };

  const handleOpenAddModal = () => {
    setEditingWord(null);
    setIsModalOpen(true);
  };

  const handleOpenEditModal = (word: Word) => {
    setEditingWord(word);
    setIsModalOpen(true);
  };

  const handleSaveWord = (
    wordData: Omit<Word, 'id' | 'createdAt'>,
    existingId?: string
  ): boolean => {
    const duplicate = findDuplicateWord(words, wordData.word, wordData.meaning, existingId);
    if (duplicate) {
      showToast(`Từ "${wordData.word}" (${wordData.meaning}) đã có trong kho từ vựng!`, 'warning');
      return false;
    }
    if (existingId) {
      setWords((prev) =>
        prev.map((w) =>
          w.id === existingId
            ? { ...w, ...wordData }
            : w
        )
      );
      showToast(`Đã cập nhật từ "${wordData.word}"!`);
    } else {
      const newWord: Word = {
        ...wordData,
        id: `word-${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
        createdAt: Date.now(),
      };
      setWords((prev) => [newWord, ...prev]);
      showToast(`Đã thêm từ mới "${wordData.word}"! +15 XP`);
    }
    return true;
  };

  const handleDeleteWord = (id: string) => {
    const target = words.find((w) => w.id === id);
    setWords((prev) => prev.filter((w) => w.id !== id));
    showToast(`Đã xóa từ "${target ? target.word : ''}".`);
  };

  const handleResetSampleData = () => {
    setWords(DEFAULT_WORDS);
    saveWords(DEFAULT_WORDS);
    showToast('Đã khôi phục 8 từ mẫu ban đầu!');
  };

  return (
    <div className="min-h-screen bg-[#060919] text-white flex flex-col items-center justify-center p-2 sm:p-5 relative overflow-x-hidden selection:bg-[#6366F1] selection:text-white">
      {/* Background ambient lighting */}
      <div className="fixed inset-0 pointer-events-none overflow-hidden">
        <div className="absolute top-1/4 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[600px] h-[600px] bg-[#6366F1]/10 rounded-full blur-[140px]" />
        <div className="absolute bottom-1/4 left-1/3 w-[500px] h-[500px] bg-[#38BDF8]/10 rounded-full blur-[140px]" />
      </div>

      {/* Presentation Top Bar */}
      <div className="mb-3.5 z-10 flex items-center gap-2.5 flex-wrap justify-center">
        <div className="inline-flex items-center gap-2 px-3.5 py-1.5 rounded-full bg-[#151B33] border border-[#2E3A5F] shadow-lg">
          <Smartphone className="w-4 h-4 text-[#6366F1]" />
          <span className="text-xs font-bold text-white tracking-tight">
            Mô phỏng Ứng dụng Di động
          </span>
        </div>

        <button
          type="button"
          onClick={handleResetSampleData}
          title="Đặt lại 8 từ mẫu ban đầu"
          className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#151B33]/80 hover:bg-[#151B33] border border-[#2E3A5F] hover:border-[#6366F1] text-[11px] font-semibold text-[#94A3B8] hover:text-white transition-colors cursor-pointer shadow"
        >
          <RotateCcw className="w-3 h-3" />
          <span>Đặt lại mẫu</span>
        </button>

        {session && (
          <button
            type="button"
            onClick={handleLogout}
            title="Quay lại màn hình Đăng nhập"
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[#151B33]/80 hover:bg-rose-500/15 border border-[#2E3A5F] hover:border-rose-400/50 text-[11px] font-semibold text-[#94A3B8] hover:text-rose-300 transition-colors cursor-pointer shadow"
          >
            <LogOut className="w-3 h-3" />
            <span>Đăng xuất</span>
          </button>
        )}
      </div>

      {/* Realistic Smartphone Hardware Mockup */}
      <PhoneMockup>
        {/* In-Phone Toast Notification (visible across Auth & Main App) */}
        <AnimatePresence>
          {toastMessage && (
            <motion.div
              key="in-phone-toast"
              initial={{ opacity: 0, y: -12 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -10 }}
              transition={{ duration: 0.2 }}
              role="status"
              className={`absolute ${
                session ? 'top-16' : 'top-3'
              } left-1/2 -translate-x-1/2 z-50 max-w-[340px] w-[90%] px-3.5 py-2 rounded-full bg-[#151B33]/95 border ${
                toastType === 'warning' ? 'border-red-500/60' : 'border-[#6366F1]/60'
              } text-white text-xs font-semibold shadow-2xl backdrop-blur-md flex items-center gap-2`}
            >
              {toastType === 'warning' ? (
                <AlertCircle className="w-3.5 h-3.5 text-red-400 flex-shrink-0" />
              ) : (
                <CheckCircle2 className="w-3.5 h-3.5 text-[#34D399] flex-shrink-0" />
              )}
              <span className="truncate">{toastMessage}</span>
            </motion.div>
          )}
        </AnimatePresence>

        <AnimatePresence mode="wait">
          {!session ? (
            <motion.div
              key="auth-view"
              initial={{ opacity: 0, scale: 0.98 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.98 }}
              transition={{ duration: 0.24, ease: [0.16, 1, 0.3, 1] }}
              className="flex-1 flex flex-col overflow-hidden"
            >
              <AuthScreen onAuthSuccess={handleAuthSuccess} />
            </motion.div>
          ) : (
            <motion.div
              key="main-app-view"
              initial={{ opacity: 0, y: 8 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -8 }}
              transition={{ duration: 0.26, ease: [0.16, 1, 0.3, 1] }}
              className="flex-1 flex flex-col overflow-hidden relative"
            >
              {/* Modern In-App Header */}
              <Header
                streakDays={5}
                xpPoints={340}
                userDisplayName={session.displayName}
                onLogout={handleLogout}
              />

              {/* Internal Scrollable Content Viewport */}
              <main className="flex-1 p-3.5 overflow-y-auto relative scroll-smooth">
                {activeTab === 'vocab' && (
                  <WordListTab
                    words={words}
                    onToggleLearned={handleToggleLearned}
                    onToggleFavorite={handleToggleFavorite}
                    onEdit={handleOpenEditModal}
                    onDelete={handleDeleteWord}
                    onOpenAddModal={handleOpenAddModal}
                    onNotify={showToast}
                    isDesktop={false}
                  />
                )}

                {activeTab === 'quiz' && (
                  <QuizTab
                    words={words}
                    onBackToVocab={() => setActiveTab('vocab')}
                    onNotify={showToast}
                  />
                )}

                {activeTab === 'flashcard' && (
                  <FlashcardTab
                    words={words}
                    onToggleLearned={handleToggleLearned}
                    onToggleFavorite={handleToggleFavorite}
                    onNotify={showToast}
                  />
                )}

                {activeTab === 'progress' && (
                  <ProgressTab
                    words={words}
                    onResetSampleData={handleResetSampleData}
                    onNotify={showToast}
                    currentUser={session}
                    onLogout={handleLogout}
                  />
                )}
              </main>

              {/* Bottom Tab Bar always visible in phone */}
              <BottomNav
                activeTab={activeTab}
                onTabChange={setActiveTab}
                wordCount={words.length}
              />

              {/* Add / Edit Word Modal rendered inside phone boundaries */}
              <WordModal
                isOpen={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                onSave={handleSaveWord}
                editingWord={editingWord}
                existingWords={words}
                onNotify={showToast}
              />
            </motion.div>
          )}
        </AnimatePresence>
      </PhoneMockup>
    </div>
  );
}