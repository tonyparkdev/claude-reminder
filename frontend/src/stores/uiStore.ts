import { create } from 'zustand';
import type { SmartListType } from '@/types/list';

type SelectedView =
  | { type: 'smart'; smartListType: SmartListType }
  | { type: 'list'; listId: string }
  | { type: 'search'; query: string }
  | null;

interface UIState {
  selectedView: SelectedView;
  selectedReminderId: string | null;
  detailPanelOpen: boolean;
  searchQuery: string;
  theme: 'light' | 'dark' | 'system';

  selectSmartList: (type: SmartListType) => void;
  selectList: (listId: string) => void;
  selectSearch: (query: string) => void;
  selectReminder: (id: string | null) => void;
  openDetailPanel: (reminderId: string) => void;
  closeDetailPanel: () => void;
  setSearchQuery: (query: string) => void;
  setTheme: (theme: 'light' | 'dark' | 'system') => void;
  initTheme: () => void;
}

export const useUIStore = create<UIState>((set) => ({
  selectedView: null,
  selectedReminderId: null,
  detailPanelOpen: false,
  searchQuery: '',
  theme: 'system',

  selectSmartList: (smartListType: SmartListType) => {
    set({
      selectedView: { type: 'smart', smartListType },
      selectedReminderId: null,
      detailPanelOpen: false,
    });
  },

  selectList: (listId: string) => {
    set({
      selectedView: { type: 'list', listId },
      selectedReminderId: null,
      detailPanelOpen: false,
    });
  },

  selectSearch: (query: string) => {
    set({
      selectedView: { type: 'search', query },
      selectedReminderId: null,
      detailPanelOpen: false,
    });
  },

  selectReminder: (id: string | null) => {
    set({ selectedReminderId: id });
  },

  openDetailPanel: (reminderId: string) => {
    set({ selectedReminderId: reminderId, detailPanelOpen: true });
  },

  closeDetailPanel: () => {
    set({ detailPanelOpen: false });
  },

  setSearchQuery: (query: string) => {
    set({ searchQuery: query });
  },

  setTheme: (theme: 'light' | 'dark' | 'system') => {
    if (typeof window !== 'undefined') {
      localStorage.setItem('claude_reminder_theme', theme);
    }
    applyTheme(theme);
    set({ theme });
  },

  initTheme: () => {
    if (typeof window === 'undefined') return;
    const saved = localStorage.getItem('claude_reminder_theme') as 'light' | 'dark' | 'system' | null;
    const theme = saved ?? 'system';
    applyTheme(theme);
    set({ theme });
  },
}));

function applyTheme(theme: 'light' | 'dark' | 'system') {
  if (typeof window === 'undefined') return;
  const root = document.documentElement;

  if (theme === 'dark') {
    root.classList.add('dark');
  } else if (theme === 'light') {
    root.classList.remove('dark');
  } else {
    // system
    if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
  }
}
