import { AuthSession, UserAccount } from '../types.ts';

export const ACCOUNTS_STORAGE_KEY = 'vocabmaster_accounts_v1';
export const SESSION_STORAGE_KEY = 'vocabmaster_session_v1';

export const DEMO_ACCOUNT: UserAccount = {
  id: 'u-demo-1',
  username: 'hocvien',
  displayName: 'Học viên PRO',
  password: '123456',
  createdAt: 1,
};

export function loadAccounts(): UserAccount[] {
  if (typeof window === 'undefined' || !window.localStorage) {
    return [DEMO_ACCOUNT];
  }
  try {
    const raw = window.localStorage.getItem(ACCOUNTS_STORAGE_KEY);
    if (!raw) {
      window.localStorage.setItem(
        ACCOUNTS_STORAGE_KEY,
        JSON.stringify([DEMO_ACCOUNT])
      );
      return [DEMO_ACCOUNT];
    }
    const parsed = JSON.parse(raw);
    if (Array.isArray(parsed) && parsed.length > 0) {
      return parsed;
    }
  } catch {
    // fallback to demo account
  }
  return [DEMO_ACCOUNT];
}

export function saveAccounts(accounts: UserAccount[]): void {
  if (typeof window === 'undefined' || !window.localStorage) {
    return;
  }
  try {
    window.localStorage.setItem(ACCOUNTS_STORAGE_KEY, JSON.stringify(accounts));
  } catch (e) {
    console.error('Failed to save accounts:', e);
  }
}

export function loadSession(): AuthSession | null {
  if (typeof window === 'undefined' || !window.localStorage) {
    return null;
  }
  try {
    const raw = window.localStorage.getItem(SESSION_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (
      parsed &&
      typeof parsed.username === 'string' &&
      typeof parsed.displayName === 'string'
    ) {
      return parsed as AuthSession;
    }
  } catch {
    // ignore parse error
  }
  return null;
}

export function saveSession(session: AuthSession | null): void {
  if (typeof window === 'undefined' || !window.localStorage) {
    return;
  }
  try {
    if (session) {
      window.localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(session));
    } else {
      window.localStorage.removeItem(SESSION_STORAGE_KEY);
    }
  } catch (e) {
    console.error('Failed to update session:', e);
  }
}

export interface AuthResult {
  success: boolean;
  session?: AuthSession;
  error?: string;
}

export function loginAccount(
  usernameInput: string,
  passwordInput: string
): AuthResult {
  const username = usernameInput.trim().toLowerCase();
  const password = passwordInput;

  if (!username) {
    return { success: false, error: 'Vui lòng nhập tên đăng nhập.' };
  }
  if (!password) {
    return { success: false, error: 'Vui lòng nhập mật khẩu.' };
  }

  const accounts = loadAccounts();
  const matched = accounts.find(
    (acc) => acc.username.toLowerCase() === username
  );

  if (!matched) {
    return {
      success: false,
      error: 'Tên đăng nhập chưa tồn tại. Hãy thử "hocvien" hoặc đăng ký mới.',
    };
  }

  if (matched.password !== password) {
    return {
      success: false,
      error: 'Mật khẩu không chính xác. Vui lòng kiểm tra lại.',
    };
  }

  const session: AuthSession = {
    userId: matched.id,
    username: matched.username,
    displayName: matched.displayName,
    loggedInAt: Date.now(),
  };
  saveSession(session);
  return { success: true, session };
}

export function registerAccount(
  usernameInput: string,
  displayNameInput: string,
  passwordInput: string,
  confirmPasswordInput: string
): AuthResult {
  const username = usernameInput.trim().toLowerCase();
  const displayName = displayNameInput.trim();
  const password = passwordInput;
  const confirmPassword = confirmPasswordInput;

  if (!username) {
    return { success: false, error: 'Vui lòng nhập tên đăng nhập.' };
  }
  if (username.length < 3) {
    return { success: false, error: 'Tên đăng nhập phải có ít nhất 3 ký tự.' };
  }
  if (!/^[a-z0-9._-]+$/.test(username)) {
    return {
      success: false,
      error: 'Tên đăng nhập chỉ gồm chữ không dấu, số và ký tự . _ -',
    };
  }
  if (!displayName) {
    return { success: false, error: 'Vui lòng nhập tên hiển thị của bạn.' };
  }
  if (password.length < 4) {
    return { success: false, error: 'Mật khẩu cần ít nhất 4 ký tự.' };
  }
  if (password !== confirmPassword) {
    return { success: false, error: 'Mật khẩu nhập lại không khớp.' };
  }

  const accounts = loadAccounts();
  if (accounts.some((acc) => acc.username.toLowerCase() === username)) {
    return {
      success: false,
      error: 'Tên đăng nhập này đã được sử dụng. Vui lòng chọn tên khác.',
    };
  }

  const newAccount: UserAccount = {
    id: `u-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
    username,
    displayName,
    password,
    createdAt: Date.now(),
  };

  saveAccounts([...accounts, newAccount]);

  const session: AuthSession = {
    userId: newAccount.id,
    username: newAccount.username,
    displayName: newAccount.displayName,
    loggedInAt: Date.now(),
  };
  saveSession(session);
  return { success: true, session };
}

export function quickDemoLogin(): AuthSession {
  const accounts = loadAccounts();
  const demo =
    accounts.find((acc) => acc.username === DEMO_ACCOUNT.username) ||
    DEMO_ACCOUNT;
  const session: AuthSession = {
    userId: demo.id,
    username: demo.username,
    displayName: demo.displayName,
    loggedInAt: Date.now(),
  };
  saveSession(session);
  return session;
}

export function quickSampleRegister(): AuthSession {
  const accounts = loadAccounts();
  const suffix = Math.floor(100 + Math.random() * 900);
  const newAccount: UserAccount = {
    id: `u-sample-${Date.now()}`,
    username: `learner${suffix}`,
    displayName: `Học viên #${suffix}`,
    password: '123456',
    createdAt: Date.now(),
  };
  saveAccounts([...accounts, newAccount]);
  const session: AuthSession = {
    userId: newAccount.id,
    username: newAccount.username,
    displayName: newAccount.displayName,
    loggedInAt: Date.now(),
  };
  saveSession(session);
  return session;
}