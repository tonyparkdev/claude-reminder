'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { isAuthenticated } from '@/lib/auth';
import { useAuthStore } from '@/stores/authStore';
import { useListStore } from '@/stores/listStore';

export default function RemindersLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const router = useRouter();
  const [isReady, setIsReady] = useState(false);
  const { fetchCurrentUser } = useAuthStore();
  const { fetchLists, fetchCounts } = useListStore();

  useEffect(() => {
    if (!isAuthenticated()) {
      router.replace('/login');
      return;
    }

    const init = async () => {
      try {
        await Promise.all([fetchCurrentUser(), fetchLists(), fetchCounts()]);
      } catch {
        router.replace('/login');
        return;
      }
      setIsReady(true);
    };

    init();
  }, [router, fetchCurrentUser, fetchLists, fetchCounts]);

  if (!isReady) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-background">
        <div className="h-8 w-8 animate-spin rounded-full border-4 border-system-blue border-t-transparent" />
      </div>
    );
  }

  return <>{children}</>;
}
