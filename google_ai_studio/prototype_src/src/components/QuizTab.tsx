import React, { useState, useEffect } from 'react';
import {
  HelpCircle,
  CheckCircle,
  XCircle,
  RotateCcw,
  ArrowRight,
  Trophy,
  ArrowLeft,
  Volume2,
  Zap,
  Sparkles,
} from 'lucide-react';
import { Word, QuizQuestion } from '../types.ts';
import { generateQuizQuestions, gradeQuiz } from '../utils/vocabLogic.ts';
import { speakEnglishWord } from '../utils/audio.ts';

interface QuizTabProps {
  words: Word[];
  onBackToVocab: () => void;
  onNotify: (msg: string) => void;
}

export const QuizTab: React.FC<QuizTabProps> = ({
  words,
  onBackToVocab,
  onNotify,
}) => {
  const [questions, setQuestions] = useState<QuizQuestion[]>([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [selectedAnswer, setSelectedAnswer] = useState<string | null>(null);
  const [score, setScore] = useState(0);
  const [isFinished, setIsFinished] = useState(false);
  const [answerHistory, setAnswerHistory] = useState<
    { question: QuizQuestion; selected: string; isCorrect: boolean }[]
  >([]);

  const startNewQuiz = () => {
    const newQuestions = generateQuizQuestions(words, 5);
    setQuestions(newQuestions);
    setCurrentIndex(0);
    setSelectedAnswer(null);
    setScore(0);
    setIsFinished(false);
    setAnswerHistory([]);
  };

  useEffect(() => {
    startNewQuiz();
  }, [words]);

  if (words.length < 2) {
    return (
      <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-6 text-center space-y-4 my-8">
        <HelpCircle className="w-12 h-12 text-[#94A3B8] mx-auto opacity-60" />
        <h2 className="text-base font-bold text-white">Chưa đủ từ vựng để tạo bài kiểm tra</h2>
        <p className="text-xs text-[#94A3B8]">
          Cần ít nhất 2 từ vựng trong danh sách để bắt đầu bài kiểm tra trắc nghiệm.
        </p>
        <button
          type="button"
          onClick={onBackToVocab}
          className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#6366F1] text-white font-semibold text-xs cursor-pointer hover:bg-[#4F46E5]"
        >
          <ArrowLeft className="w-4 h-4" />
          Quay lại thêm từ
        </button>
      </div>
    );
  }

  if (questions.length === 0) {
    return null;
  }

  const currentQ = questions[currentIndex];
  const totalQuestions = questions.length;

  const handleSelectOption = (option: string) => {
    if (selectedAnswer !== null) return;

    setSelectedAnswer(option);
    const isCorrect = option === currentQ.correctAnswer;
    if (isCorrect) {
      setScore((prev) => prev + 1);
    }

    setAnswerHistory((prev) => [
      ...prev,
      {
        question: currentQ,
        selected: option,
        isCorrect,
      },
    ]);
  };

  const handleNextQuestion = () => {
    if (currentIndex + 1 < totalQuestions) {
      setCurrentIndex((prev) => prev + 1);
      setSelectedAnswer(null);
    } else {
      setIsFinished(true);
    }
  };

  // Final Result Screen
  if (isFinished) {
    const { grade, color, percentage } = gradeQuiz(score, totalQuestions);

    return (
      <div className="space-y-4 pb-20 animate-in fade-in duration-300">
        <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-5 text-center shadow-xl relative overflow-hidden">
          {/* Ambient Glow */}
          <div
            className="absolute top-1/3 left-1/2 -translate-x-1/2 -translate-y-1/2 w-44 h-44 rounded-full blur-3xl opacity-25 pointer-events-none"
            style={{ backgroundColor: color }}
          />

          {/* Trophy Badge */}
          <div
            className="w-16 h-16 rounded-2xl mx-auto flex items-center justify-center mb-2.5 shadow-lg border relative"
            style={{
              backgroundColor: `${color}20`,
              borderColor: `${color}50`,
              color,
            }}
          >
            <Trophy className="w-8 h-8 animate-bounce" />
          </div>

          <h2 className="text-lg font-extrabold text-white mb-0.5">
            Hoàn thành bài kiểm tra!
          </h2>
          <p className="text-[11px] text-[#94A3B8] mb-4">
            Đã hoàn thành {totalQuestions} câu trắc nghiệm
          </p>

          {/* Score & Grade Stats Cards */}
          <div className="grid grid-cols-2 gap-2.5 mb-4">
            <div className="p-3 rounded-xl bg-[#0A0F24]/80 border border-[#2E3A5F]">
              <div className="text-[11px] text-[#94A3B8] font-medium">Điểm số</div>
              <div className="text-xl font-black text-white mt-0.5">
                {score} / {totalQuestions}
              </div>
              <div className="text-[10px] text-[#34D399] font-bold mt-0.5">
                +{score * 10} XP
              </div>
            </div>

            <div className="p-3 rounded-xl bg-[#0A0F24]/80 border border-[#2E3A5F]">
              <div className="text-[11px] text-[#94A3B8] font-medium">Xếp loại</div>
              <div className="text-xl font-black mt-0.5" style={{ color }}>
                {grade}
              </div>
              <div className="text-[10px] text-[#94A3B8] mt-0.5">
                {percentage}% chính xác
              </div>
            </div>
          </div>

          {/* Progress percentage bar */}
          <div className="w-full h-2 bg-[#0A0F24] rounded-full overflow-hidden border border-[#2E3A5F] mb-5">
            <div
              className="h-full rounded-full transition-all duration-700 shadow-sm"
              style={{
                width: `${percentage}%`,
                backgroundColor: color,
              }}
            />
          </div>

          {/* Buttons: Làm lại & Quay lại */}
          <div className="flex items-center gap-2.5">
            <button
              type="button"
              onClick={startNewQuiz}
              className="flex-1 inline-flex items-center justify-center gap-1.5 py-2.5 rounded-xl bg-[#6366F1] hover:bg-[#4F46E5] text-white font-bold text-xs shadow-lg shadow-indigo-500/30 transition-all cursor-pointer"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              Làm lại
            </button>
            <button
              type="button"
              onClick={onBackToVocab}
              className="flex-1 inline-flex items-center justify-center gap-1.5 py-2.5 rounded-xl border border-[#2E3A5F] bg-[#0A0F24] text-[#94A3B8] hover:text-white font-bold text-xs transition-colors cursor-pointer"
            >
              <ArrowLeft className="w-3.5 h-3.5" />
              Quay lại
            </button>
          </div>
        </div>

        {/* Detailed Review of Each Question */}
        <div className="space-y-2">
          <h3 className="text-[11px] font-bold uppercase tracking-wider text-[#94A3B8] px-1">
            Chi tiết các câu hỏi:
          </h3>
          {answerHistory.map((item, idx) => (
            <div
              key={idx}
              className={`p-3 rounded-xl border text-xs ${
                item.isCorrect
                  ? 'bg-[#151B33] border-[#34D399]/30 text-white'
                  : 'bg-[#151B33] border-red-500/30 text-white'
              }`}
            >
              <div className="flex items-start justify-between gap-2 mb-1">
                <span className="font-semibold text-xs">{item.question.questionText}</span>
                {item.isCorrect ? (
                  <span className="inline-flex items-center gap-1 text-[#34D399] font-bold text-[10px] flex-shrink-0">
                    <CheckCircle className="w-3 h-3" /> Đúng
                  </span>
                ) : (
                  <span className="inline-flex items-center gap-1 text-red-400 font-bold text-[10px] flex-shrink-0">
                    <XCircle className="w-3 h-3" /> Sai
                  </span>
                )}
              </div>
              <div className="text-[#94A3B8] text-[11px] mt-1 space-y-0.5">
                <div>
                  Bạn chọn:{' '}
                  <span
                    className={
                      item.isCorrect ? 'text-[#34D399] font-semibold' : 'text-red-400 font-semibold'
                    }
                  >
                    {item.selected}
                  </span>
                </div>
                {!item.isCorrect && (
                  <div>
                    Đáp án đúng:{' '}
                    <span className="text-[#34D399] font-bold">
                      {item.question.correctAnswer}
                    </span>
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>
      </div>
    );
  }

  // Active Quiz View
  return (
    <div className="space-y-3 pb-20">
      {/* Quiz Header with progress */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-sm font-bold text-white tracking-tight">
            Bài kiểm tra từ vựng
          </h2>
          <p className="text-[11px] text-[#94A3B8]">Trắc nghiệm phản xạ nghĩa</p>
        </div>
        <div className="flex items-center gap-2">
          <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#6366F1]/20 text-[#818CF8] border border-[#6366F1]/30">
            Câu {currentIndex + 1} / {totalQuestions}
          </span>
        </div>
      </div>

      {/* Animated Progress Line */}
      <div className="w-full h-1.5 bg-[#151B33] rounded-full overflow-hidden border border-[#2E3A5F]">
        <div
          className="h-full bg-gradient-to-r from-[#4F46E5] to-[#6366F1] rounded-full transition-all duration-300"
          style={{ width: `${((currentIndex + 1) / totalQuestions) * 100}%` }}
        />
      </div>

      {/* Question Card alternating two directions */}
      <div className="bg-[#151B33] border border-[#2E3A5F] rounded-2xl p-4 shadow-lg relative">
        <div className="flex items-center justify-between mb-1.5">
          <span className="text-[10px] font-bold tracking-wider uppercase px-2 py-0.5 rounded-md bg-[#38BDF8]/15 text-[#38BDF8] border border-[#38BDF8]/30">
            {currentQ.direction === 'en-to-vi' ? 'EN ➔ VI' : 'VI ➔ EN'}
          </span>

          {currentQ.direction === 'en-to-vi' && (
            <button
              type="button"
              onClick={() => speakEnglishWord(currentQ.promptWord)}
              aria-label={`Nghe phát âm từ ${currentQ.promptWord}`}
              className="p-1.5 rounded-lg bg-[#0A0F24] border border-[#2E3A5F] text-[#818CF8] hover:text-white hover:border-[#6366F1] transition-colors cursor-pointer flex-shrink-0"
            >
              <Volume2 className="w-3.5 h-3.5" />
            </button>
          )}
        </div>

        <h3 className="text-base font-bold text-white leading-snug">
          {currentQ.questionText}
        </h3>

        {currentQ.phonetic && (
          <div className="text-xs italic text-[#94A3B8] font-mono mt-1">
            {currentQ.phonetic}
          </div>
        )}
      </div>

      {/* 4 Answer Options */}
      <div className="space-y-2">
        {currentQ.options.map((option, idx) => {
          const isSelected = selectedAnswer === option;
          const isCorrect = option === currentQ.correctAnswer;
          const hasAnswered = selectedAnswer !== null;

          let btnStyle =
            'bg-[#151B33] border-[#2E3A5F] text-white hover:border-[#6366F1] hover:bg-[#6366F1]/10';

          if (hasAnswered) {
            if (isCorrect) {
              btnStyle =
                'bg-[#34D399]/20 border-[#34D399] text-[#34D399] shadow-[0_0_12px_rgba(52,211,153,0.3)] font-bold';
            } else if (isSelected) {
              btnStyle =
                'bg-red-500/20 border-red-500 text-red-400 shadow-[0_0_12px_rgba(239,68,68,0.3)] font-bold';
            } else {
              btnStyle = 'bg-[#151B33]/40 border-[#2E3A5F]/40 text-[#94A3B8]/60 opacity-60';
            }
          }

          return (
            <button
              key={idx}
              type="button"
              data-testid={`quiz-option-${idx}`}
              aria-label={`Chọn đáp án ${String.fromCharCode(65 + idx)}: ${option}`}
              disabled={hasAnswered}
              onClick={() => handleSelectOption(option)}
              className={`w-full p-3.5 rounded-xl border text-left flex items-center justify-between transition-all duration-200 cursor-pointer ${btnStyle}`}
            >
              <div className="flex items-center gap-3">
                <span
                  className={`w-6 h-6 rounded-lg flex items-center justify-center text-xs font-bold border flex-shrink-0 ${
                    hasAnswered && isCorrect
                      ? 'bg-[#34D399] text-black border-[#34D399]'
                      : hasAnswered && isSelected
                      ? 'bg-red-500 text-white border-red-500'
                      : 'bg-[#0A0F24] border-[#2E3A5F] text-[#94A3B8]'
                  }`}
                >
                  {String.fromCharCode(65 + idx)}
                </span>
                <span className="text-xs font-medium leading-relaxed">{option}</span>
              </div>

              {hasAnswered && isCorrect && (
                <CheckCircle className="w-4 h-4 text-[#34D399] flex-shrink-0" />
              )}
              {hasAnswered && isSelected && !isCorrect && (
                <XCircle className="w-4 h-4 text-red-400 flex-shrink-0" />
              )}
            </button>
          );
        })}
      </div>

      {/* Immediate feedback & "Câu tiếp theo" button */}
      {selectedAnswer !== null && (
        <div className="pt-1 animate-in fade-in duration-200">
          <div
            className={`p-2.5 rounded-xl border mb-2.5 flex items-center gap-2 text-xs font-semibold ${
              selectedAnswer === currentQ.correctAnswer
                ? 'bg-[#34D399]/15 border-[#34D399]/30 text-[#34D399]'
                : 'bg-red-500/15 border-red-500/30 text-red-400'
            }`}
          >
            {selectedAnswer === currentQ.correctAnswer ? (
              <>
                <CheckCircle className="w-4 h-4 flex-shrink-0 text-[#34D399]" />
                <span>Chính xác! +10 XP</span>
              </>
            ) : (
              <>
                <XCircle className="w-4 h-4 flex-shrink-0 text-red-400" />
                <span className="text-[11px]">
                  Chưa đúng! Đáp án đúng:{' '}
                  <strong className="underline text-[#34D399]">
                    {currentQ.correctAnswer}
                  </strong>
                </span>
              </>
            )}
          </div>

          <button
            type="button"
            onClick={handleNextQuestion}
            className="w-full py-3 rounded-xl bg-gradient-to-r from-[#4F46E5] to-[#6366F1] hover:from-[#4338CA] hover:to-[#4F46E5] text-white font-bold text-xs shadow-lg shadow-indigo-500/30 flex items-center justify-center gap-2 cursor-pointer transition-all active:scale-[0.99]"
          >
            {currentIndex + 1 < totalQuestions ? 'Câu tiếp theo' : 'Xem kết quả'}
            <ArrowRight className="w-3.5 h-3.5" />
          </button>
        </div>
      )}
    </div>
  );
};