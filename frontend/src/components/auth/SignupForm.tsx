'use client';

import { useState, FormEvent } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { useAuthStore } from '@/stores/authStore';

export default function SignupForm() {
  const router = useRouter();
  const { signup, isLoading, error, clearError } = useAuthStore();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [localError, setLocalError] = useState<string | null>(null);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setLocalError(null);

    if (password !== confirmPassword) {
      setLocalError('비밀번호가 일치하지 않습니다.');
      return;
    }

    try {
      await signup({ name, email, password });
      router.push('/reminders');
    } catch {
      // error is handled by the store
    }
  };

  const displayError = localError || error;

  return (
    <div className="flex min-h-screen items-center justify-center bg-background px-4">
      <div className="w-full max-w-sm">
        {/* Logo & Title */}
        <div className="mb-8 text-center">
          <div className="mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-2xl bg-system-blue">
            <svg
              className="h-8 w-8 text-white"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
              strokeWidth={2}
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4"
              />
            </svg>
          </div>
          <h1 className="text-2xl font-bold text-foreground">미리알림</h1>
          <p className="mt-1 text-sm text-tertiary-text">새 계정을 만드세요</p>
        </div>

        {/* Form Card */}
        <div className="rounded-2xl bg-card p-6 shadow-sm">
          <form onSubmit={handleSubmit} className="space-y-4">
            {displayError && (
              <div className="rounded-lg bg-system-red/10 px-4 py-3 text-sm text-system-red">
                {displayError}
              </div>
            )}

            <div>
              <label
                htmlFor="name"
                className="mb-1 block text-sm font-medium text-secondary-text"
              >
                이름
              </label>
              <input
                id="name"
                type="text"
                value={name}
                onChange={(e) => {
                  setName(e.target.value);
                  clearError();
                  setLocalError(null);
                }}
                placeholder="홍길동"
                required
                className="w-full rounded-lg border border-separator bg-background px-4 py-2.5 text-sm text-foreground placeholder:text-tertiary-text focus:border-system-blue"
              />
            </div>

            <div>
              <label
                htmlFor="email"
                className="mb-1 block text-sm font-medium text-secondary-text"
              >
                이메일
              </label>
              <input
                id="email"
                type="email"
                value={email}
                onChange={(e) => {
                  setEmail(e.target.value);
                  clearError();
                  setLocalError(null);
                }}
                placeholder="example@email.com"
                required
                className="w-full rounded-lg border border-separator bg-background px-4 py-2.5 text-sm text-foreground placeholder:text-tertiary-text focus:border-system-blue"
              />
            </div>

            <div>
              <label
                htmlFor="password"
                className="mb-1 block text-sm font-medium text-secondary-text"
              >
                비밀번호
              </label>
              <input
                id="password"
                type="password"
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value);
                  clearError();
                  setLocalError(null);
                }}
                placeholder="8자 이상"
                required
                minLength={8}
                className="w-full rounded-lg border border-separator bg-background px-4 py-2.5 text-sm text-foreground placeholder:text-tertiary-text focus:border-system-blue"
              />
            </div>

            <div>
              <label
                htmlFor="confirmPassword"
                className="mb-1 block text-sm font-medium text-secondary-text"
              >
                비밀번호 확인
              </label>
              <input
                id="confirmPassword"
                type="password"
                value={confirmPassword}
                onChange={(e) => {
                  setConfirmPassword(e.target.value);
                  setLocalError(null);
                }}
                placeholder="비밀번호 재입력"
                required
                minLength={8}
                className="w-full rounded-lg border border-separator bg-background px-4 py-2.5 text-sm text-foreground placeholder:text-tertiary-text focus:border-system-blue"
              />
            </div>

            <button
              type="submit"
              disabled={isLoading}
              className="w-full rounded-lg bg-system-blue px-4 py-2.5 text-sm font-semibold text-white transition-opacity hover:opacity-90 disabled:opacity-50"
            >
              {isLoading ? '가입 중...' : '회원가입'}
            </button>
          </form>
        </div>

        {/* Login Link */}
        <p className="mt-6 text-center text-sm text-tertiary-text">
          이미 계정이 있으신가요?{' '}
          <Link href="/login" className="font-medium text-system-blue hover:underline">
            로그인
          </Link>
        </p>
      </div>
    </div>
  );
}
