'use client';

import { Sun, Moon, Monitor } from 'lucide-react';
import { useUIStore } from '@/stores/uiStore';

export default function ThemeToggle() {
  const { theme, setTheme } = useUIStore();

  const next = () => {
    if (theme === 'light') setTheme('dark');
    else if (theme === 'dark') setTheme('system');
    else setTheme('light');
  };

  const Icon = theme === 'dark' ? Moon : theme === 'light' ? Sun : Monitor;
  const label =
    theme === 'dark' ? '다크' : theme === 'light' ? '라이트' : '시스템';

  return (
    <button
      onClick={next}
      className="flex items-center gap-1.5 rounded-md px-2 py-1 text-xs text-tertiary-text hover:bg-foreground/5 hover:text-foreground"
      title={`테마: ${label}`}
    >
      <Icon className="h-3.5 w-3.5" />
      <span>{label}</span>
    </button>
  );
}
