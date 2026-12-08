import React, { useState } from 'react';
import { motion, AnimatePresence } from 'motion/react';
import {
  User,
  UserRound,
  Lock,
  KeyRound,
  Eye,
  EyeOff,
  LogIn,
  UserPlus,
  Database,
  WifiOff,
  Zap,
  AlertCircle,
  ShieldCheck,
} from 'lucide-react';
import { AuthSession } from '../types.ts';
import {
  loginAccount,
  registerAccount,
  quickDemoLogin,
  quickSampleRegister,
} from '../utils/authLogic.ts';

interface AuthScreenProps {
  onAuthSuccess: (session: AuthSession, isNewAccount?: boolean) => void;
}

type AuthMode = 'login' | 'register';

export const AuthScreen: React.FC<AuthScreenProps> = ({ onAuthSuccess }) => {
  const [mode, setMode] = useState<AuthMode>('login');
  const [username, setUsername] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSwitchMode = (nextMode: AuthMode) => {
    if (nextMode === mode) return;
    setMode(nextMode);
    setError(null);
    setShowPassword(false);
    setShowConfirmPassword(false);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (mode === 'login') {
      const result = loginAccount(username, password);
      if (result.success && result.session) {
        onAuthSuccess(result.session, false);
      } else {
        setError(result.error || 'Đăng nhập không thành công.');
      }
    } else {
      const result = registerAccount(
        username,
        displayName,
        password,
        confirmPassword
      );
      if (result.success && result.session) {
        onAuthSuccess(result.session, true);
      } else {
        setError(result.error || 'Tạo tài khoản không thành công.');
      }
    }
  };

  const handleQuickAction = () => {
    setError(null);
    if (mode === 'login') {
      const session = quickDemoLogin();
      onAuthSuccess(session, false);
    } else {
      const session = quickSampleRegister();
      onAuthSuccess(session, true);
    }
  };

  const isLogin = mode === 'login';

  return (
    <div className="flex-1 flex flex-col overflow-y-auto px-4 py-5 bg-[#0A0F24] relative">
      {/* Subtle ambient navy/indigo glow behind brand */}
      <div className="pointer-events-none absolute top-0 left-1/2 -translate-x-1/2 w-64 h-48 bg-[#6366F1]/20 rounded-full blur-[72px]" />
      <div className="pointer-events-none absolute top-24 right-2 w-32 h-32 bg-[#38BDF8]/10 rounded-full blur-[56px]" />

      <div className="relative z-10 flex-1 flex flex-col justify-between gap-4">
        {/* Top Hero Brand Block */}
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.35, ease: [0.16, 1, 0.3, 1] }}
          className="flex flex-col items-center text-center pt-2"
        >
          {/* Glowing V Logo */}
          <div className="relative mb-3">
            <div className="absolute -inset-2 rounded-3xl bg-gradient-to-tr from-[#6366F1]/50 via-[#38BDF8]/30 to-[#34D399]/30 blur-xl opacity-80" />
            <div className="relative w-16 h-16 rounded-2xl bg-gradient-to-tr from-[#4F46E5] via-[#6366F1] to-[#38BDF8] flex items-center justify-center border border-indigo-300/40 shadow-[0_0_28px_rgba(99,102,241,0.55)]">
              <span className="text-white font-black text-3xl tracking-tight drop-shadow-[0_2px_6px_rgba(0,0,0,0.35)]">
                V
              </span>
            </div>
          </div>

          {/* App Title + PRO Badge */}
          <div className="flex items-center justify-center gap-2">
            <h1 className="text-white font-extrabold text-xl tracking-tight">
              VocabMaster
            </h1>
            <span className="text-[11px] font-extrabold px-2 py-0.5 rounded-full bg-[#38BDF8]/15 text-[#38BDF8] border border-[#38BDF8]/35 shadow-[0_0_12px_rgba(56,189,248,0.25)]">
              PRO
            </span>
          </div>

          <p className="text-[#94A3B8] text-xs font-medium mt-1.5 max-w-[260px] leading-relaxed">
            Chinh phục từ vựng tiếng Anh thông minh với Flashcard 3D &amp; Trắc nghiệm
          </p>
        </motion.div>

        {/* Main Auth Card */}
        <motion.div
          initial={{ opacity: 0, y: 12 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.35, delay: 0.05, ease: [0.16, 1, 0.3, 1] }}
          className="bg-[#151B33]/95 border border-[#2E3A5F] rounded-3xl p-4 shadow-[0_14px_36px_-10px_rgba(0,0,0,0.65),0_0_0_1px_rgba(99,102,241,0.12)]"
        >
          {/* Sliding Segmented Tab Switcher */}
          <div
            role="tablist"
            aria-label="Chế độ xác thực"
            className="relative grid grid-cols-2 p-1 rounded-2xl bg-[#0A0F24] border border-[#2E3A5F] mb-4"
          >
            {(['login', 'register'] as const).map((tab) => {
              const active = mode === tab;
              return (
                <button
                  key={tab}
                  type="button"
                  role="tab"
                  aria-selected={active}
                  onClick={() => handleSwitchMode(tab)}
                  className={`relative z-10 py-2.5 text-xs font-bold rounded-xl transition-colors duration-200 cursor-pointer whitespace-nowrap ${
                    active ? 'text-white' : 'text-[#94A3B8] hover:text-white/90'
                  }`}
                >
                  {active && (
                    <motion.div
                      layoutId="auth-tab-pill"
                      transition={{ type: 'spring', stiffness: 420, damping: 32 }}
                      className="absolute inset-0 rounded-xl bg-gradient-to-r from-[#1E2749] to-[#26325F] border border-[#6366F1]/50 shadow-[0_0_14px_rgba(99,102,241,0.28)]"
                    />
                  )}
                  <span className="relative z-10">
                    {tab === 'login' ? 'Đăng nhập' : 'Đăng ký'}
                  </span>
                </button>
              );
            })}
          </div>

          {/* Inline Error Banner */}
          <AnimatePresence mode="wait">
            {error && (
              <motion.div
                key="auth-error"
                initial={{ opacity: 0, y: -6 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -6 }}
                transition={{ duration: 0.18 }}
                role="alert"
                className="mb-3.5 px-3 py-2.5 rounded-xl bg-rose-500/12 border border-rose-500/35 text-rose-300 text-[11px] font-medium flex items-start gap-2"
              >
                <AlertCircle className="w-4 h-4 text-rose-400 flex-shrink-0 mt-0.5" />
                <span className="leading-snug">{error}</span>
              </motion.div>
            )}
          </AnimatePresence>

          {/* Form Fields */}
          <form onSubmit={handleSubmit} className="space-y-3" noValidate>
            {/* Username */}
            <div>
              <label
                htmlFor="auth-username"
                className="block text-[11px] font-semibold text-[#94A3B8] mb-1.5"
              >
                Tên đăng nhập
              </label>
              <div className="relative flex items-center bg-[#0A0F24] border border-[#2E3A5F] focus-within:border-[#6366F1] focus-within:ring-2 focus-within:ring-[#6366F1]/25 rounded-xl transition-all">
                <User className="w-4 h-4 text-[#6366F1] ml-3.5 flex-shrink-0" />
                <input
                  id="auth-username"
                  type="text"
                  autoComplete="username"
                  value={username}
                  onChange={(e) => {
                    setUsername(e.target.value);
                    if (error) setError(null);
                  }}
                  placeholder={
                    isLogin
                      ? 'Nhập tên đăng nhập (vd: hocvien)'
                      : 'Chọn tên đăng nhập (vd: minhanh)'
                  }
                  className="w-full px-3 py-2.5 bg-transparent text-white text-xs font-medium placeholder-[#94A3B8]/50 focus:outline-none"
                />
              </div>
            </div>

            {/* Display Name (Register only) */}
            <AnimatePresence initial={false}>
              {!isLogin && (
                <motion.div
                  key="display-name-field"
                  initial={{ opacity: 0, height: 0 }}
                  animate={{ opacity: 1, height: 'auto' }}
                  exit={{ opacity: 0, height: 0 }}
                  transition={{ duration: 0.22, ease: [0.16, 1, 0.3, 1] }}
                  className="overflow-hidden"
                >
                  <div className="pt-0.5">
                    <label
                      htmlFor="auth-displayname"
                      className="block text-[11px] font-semibold text-[#94A3B8] mb-1.5"
                    >
                      Tên hiển thị
                    </label>
                    <div className="relative flex items-center bg-[#0A0F24] border border-[#2E3A5F] focus-within:border-[#38BDF8] focus-within:ring-2 focus-within:ring-[#38BDF8]/25 rounded-xl transition-all">
                      <UserRound className="w-4 h-4 text-[#38BDF8] ml-3.5 flex-shrink-0" />
                      <input
                        id="auth-displayname"
                        type="text"
                        autoComplete="name"
                        value={displayName}
                        onChange={(e) => {
                          setDisplayName(e.target.value);
                          if (error) setError(null);
                        }}
                        placeholder="Ví dụ: Nguyễn Minh Anh"
                        className="w-full px-3 py-2.5 bg-transparent text-white text-xs font-medium placeholder-[#94A3B8]/50 focus:outline-none"
                      />
                    </div>
                  </div>
                </motion.div>
              )}
            </AnimatePresence>

            {/* Password */}
            <div>
              <label
                htmlFor="auth-password"
                className="block text-[11px] font-semibold text-[#94A3B8] mb-1.5"
              >
                Mật khẩu
              </label>
              <div className="relative flex items-center bg-[#0A0F24] border border-[#2E3A5F] focus-within:border-[#6366F1] focus-within:ring-2 focus-within:ring-[#6366F1]/25 rounded-xl transition-all">
                <Lock className="w-4 h-4 text-[#6366F1] ml-3.5 flex-shrink-0" />
                <input
                  id="auth-password"
                  type={showPassword ? 'text' : 'password'}
                  autoComplete={isLogin ? 'current-password' : 'new-password'}
                  value={password}
                  onChange={(e) => {
                    setPassword(e.target.value);
                    if (error) setError(null);
                  }}
                  placeholder={
                    isLogin ? 'Nhập mật khẩu (mẫu: 123456)' : 'Tối thiểu 4 ký tự'
                  }
                  className="w-full px-3 py-2.5 bg-transparent text-white text-xs font-medium placeholder-[#94A3B8]/50 focus:outline-none"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((prev) => !prev)}
                  aria-label={showPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'}
                  className="min-w-[40px] min-h-[40px] flex items-center justify-center text-[#94A3B8] hover:text-white transition-colors cursor-pointer flex-shrink-0"
                >
                  {showPassword ? (
                    <EyeOff className="w-4 h-4" />
                  ) : (
                    <Eye className="w-4 h-4" />
                  )}
                </button>
              </div>
            </div>

            {/* Confirm Password (Register only) */}
            <AnimatePresence initial={false}>
              {!isLogin && (
                <motion.div
                  key="confirm-password-field"
                  initial={{ opacity: 0, height: 0 }}
                  animate={{ opacity: 1, height: 'auto' }}
                  exit={{ opacity: 0, height: 0 }}
                  transition={{ duration: 0.22, ease: [0.16, 1, 0.3, 1] }}
                  className="overflow-hidden"
                >
                  <div className="pt-0.5">
                    <label
                      htmlFor="auth-confirm-password"
                      className="block text-[11px] font-semibold text-[#94A3B8] mb-1.5"
                    >
                      Nhập lại mật khẩu
                    </label>
                    <div className="relative flex items-center bg-[#0A0F24] border border-[#2E3A5F] focus-within:border-[#34D399] focus-within:ring-2 focus-within:ring-[#34D399]/25 rounded-xl transition-all">
                      <KeyRound className="w-4 h-4 text-[#34D399] ml-3.5 flex-shrink-0" />
                      <input
                        id="auth-confirm-password"
                        type={showConfirmPassword ? 'text' : 'password'}
                        autoComplete="new-password"
                        value={confirmPassword}
                        onChange={(e) => {
                          setConfirmPassword(e.target.value);
                          if (error) setError(null);
                        }}
                        placeholder="Xác nhận lại mật khẩu"
                        className="w-full px-3 py-2.5 bg-transparent text-white text-xs font-medium placeholder-[#94A3B8]/50 focus:outline-none"
                      />
                      <button
                        type="button"
                        onClick={() => setShowConfirmPassword((prev) => !prev)}
                        aria-label={
                          showConfirmPassword
                            ? 'Ẩn mật khẩu xác nhận'
                            : 'Hiện mật khẩu xác nhận'
                        }
                        className="min-w-[40px] min-h-[40px] flex items-center justify-center text-[#94A3B8] hover:text-white transition-colors cursor-pointer flex-shrink-0"
                      >
                        {showConfirmPassword ? (
                          <EyeOff className="w-4 h-4" />
                        ) : (
                          <Eye className="w-4 h-4" />
                        )}
                      </button>
                    </div>
                  </div>
                </motion.div>
              )}
            </AnimatePresence>

            {/* Primary Purple Gradient Action Button */}
            <div className="pt-1.5">
              <button
                type="submit"
                className="w-full min-h-[46px] px-4 py-3 rounded-2xl bg-gradient-to-r from-[#4F46E5] via-[#6366F1] to-[#7C3AED] hover:from-[#4338CA] hover:via-[#4F46E5] hover:to-[#6D28D9] text-white font-bold text-sm shadow-[0_10px_24px_-6px_rgba(99,102,241,0.6)] border border-indigo-400/35 flex items-center justify-center gap-2 transition-all active:scale-[0.98] cursor-pointer whitespace-nowrap"
              >
                {isLogin ? (
                  <>
                    <LogIn className="w-4 h-4" />
                    <span>Đăng nhập</span>
                  </>
                ) : (
                  <>
                    <UserPlus className="w-4 h-4" />
                    <span>Tạo tài khoản</span>
                  </>
                )}
              </button>
            </div>
          </form>

          {/* Divider + Instant Demo Access */}
          <div className="mt-3.5 pt-3 border-t border-[#2E3A5F]/80 space-y-2">
            <button
              type="button"
              onClick={handleQuickAction}
              className="w-full min-h-[42px] px-3.5 py-2.5 rounded-xl bg-[#1E2749]/90 hover:bg-[#1E2749] border border-[#38BDF8]/30 hover:border-[#38BDF8]/60 text-[#38BDF8] font-semibold text-xs flex items-center justify-center gap-2 transition-all active:scale-[0.98] cursor-pointer whitespace-nowrap"
            >
              <Zap className="w-3.5 h-3.5 fill-[#FBBF24] text-[#FBBF24]" />
              <span>
                {isLogin
                  ? 'Đăng nhập mẫu tức thì (hocvien)'
                  : 'Đăng ký & vào app mẫu tức thì'}
              </span>
            </button>

            {isLogin && (
              <p className="text-center text-[11px] text-[#94A3B8]">
                Tài khoản mẫu:{' '}
                <span className="text-white font-semibold">hocvien</span> · Mật khẩu:{' '}
                <span className="text-white font-semibold">123456</span>
              </p>
            )}
          </div>
        </motion.div>

        {/* Bottom Offline Room Database Security Note */}
        <motion.div
          initial={{ opacity: 0, y: 8 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.35, delay: 0.1, ease: [0.16, 1, 0.3, 1] }}
          className="bg-[#151B33]/75 border border-[#2E3A5F]/90 rounded-2xl px-3.5 py-3 flex items-start gap-2.5 shadow-sm"
        >
          <div className="w-8 h-8 rounded-xl bg-[#34D399]/15 border border-[#34D399]/30 text-[#34D399] flex items-center justify-center flex-shrink-0 mt-0.5">
            <Database className="w-4 h-4" />
          </div>
          <div className="min-w-0 flex-1">
            <div className="flex items-center justify-between gap-2">
              <span className="text-[11px] font-bold text-white flex items-center gap-1">
                <ShieldCheck className="w-3.5 h-3.5 text-[#34D399] flex-shrink-0" />
                <span>Lưu cục bộ Room Database</span>
              </span>
              <span className="inline-flex items-center gap-1 text-[10px] font-semibold text-[#34D399] whitespace-nowrap">
                <WifiOff className="w-3 h-3" />
                Offline
              </span>
            </div>
            <p className="text-[11px] text-[#94A3B8] leading-snug mt-0.5">
              Dữ liệu tài khoản và từ vựng được bảo mật trực tiếp trên thiết bị, học mọi lúc không cần mạng.
            </p>
          </div>
        </motion.div>
      </div>
    </div>
  );
};