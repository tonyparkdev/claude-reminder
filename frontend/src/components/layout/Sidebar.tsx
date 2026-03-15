'use client';

import SearchBar from '@/components/common/SearchBar';
import SmartListNav from '@/components/smart-list/SmartListNav';
import ListItem from '@/components/list/ListItem';
import { useListStore } from '@/stores/listStore';
import { useReminderStore } from '@/stores/reminderStore';
import { useAuthStore } from '@/stores/authStore';
import ThemeToggle from '@/components/common/ThemeToggle';
import { Plus, LogOut } from 'lucide-react';
import type { ReminderList } from '@/types/list';

interface SidebarProps {
  onAddList: () => void;
  onEditList: (list: ReminderList) => void;
}

export default function Sidebar({ onAddList, onEditList }: SidebarProps) {
  const { lists } = useListStore();
  const { reminders } = useReminderStore();
  const { user, logout } = useAuthStore();

  // Count incomplete reminders per list
  const getListCount = (listId: string) => {
    return reminders.filter(
      (r) => r.listId === listId && !r.isCompleted
    ).length;
  };

  const handleContextMenu = (e: React.MouseEvent, list: ReminderList) => {
    e.preventDefault();
    onEditList(list);
  };

  const handleLogout = () => {
    logout();
    window.location.href = '/login';
  };

  return (
    <aside className="flex h-full w-[280px] flex-shrink-0 flex-col border-r border-separator bg-sidebar">
      {/* Search */}
      <SearchBar />

      {/* Smart Lists */}
      <SmartListNav />

      {/* Separator */}
      <div className="mx-3 border-b border-separator" />

      {/* My Lists Header */}
      <div className="px-4 pt-3 pb-1">
        <span className="text-xs font-semibold uppercase text-tertiary-text">
          나의 리스트
        </span>
      </div>

      {/* List Items - scrollable */}
      <div className="flex-1 overflow-y-auto px-1">
        {lists.map((list) => (
          <ListItem
            key={list.id}
            list={list}
            onContextMenu={handleContextMenu}
          />
        ))}
      </div>

      {/* Bottom Actions */}
      <div className="border-t border-separator px-3 py-2">
        <button
          onClick={onAddList}
          className="flex w-full items-center gap-2 rounded-lg px-2 py-1.5 text-sm text-system-blue hover:bg-foreground/5"
        >
          <Plus className="h-4 w-4" />
          <span>리스트 추가</span>
        </button>
      </div>

      {/* User info + Theme + Logout */}
      <div className="border-t border-separator px-3 py-2">
        <div className="flex items-center justify-between">
          <span className="truncate text-xs text-tertiary-text">
            {user?.name ?? user?.email}
          </span>
          <div className="flex items-center gap-1">
            <ThemeToggle />
            <button
              onClick={handleLogout}
              className="rounded-md p-1 text-tertiary-text hover:bg-foreground/5 hover:text-foreground"
              title="로그아웃"
            >
              <LogOut className="h-3.5 w-3.5" />
            </button>
          </div>
        </div>
      </div>
    </aside>
  );
}
