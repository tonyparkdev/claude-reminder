'use client';

import { useState, useRef } from 'react';
import { Plus } from 'lucide-react';
import { useReminderStore } from '@/stores/reminderStore';
import { useListStore } from '@/stores/listStore';
import { useUIStore } from '@/stores/uiStore';

export default function ReminderForm() {
  const [isOpen, setIsOpen] = useState(false);
  const [title, setTitle] = useState('');
  const inputRef = useRef<HTMLInputElement>(null);
  const { create } = useReminderStore();
  const { fetchCounts, fetchLists } = useListStore();
  const { selectedView } = useUIStore();

  // Only allow adding reminders when viewing a specific user list
  const listId =
    selectedView?.type === 'list' ? selectedView.listId : null;

  if (!listId) return null;

  const handleOpen = () => {
    setIsOpen(true);
    setTimeout(() => inputRef.current?.focus(), 0);
  };

  const handleSubmit = async () => {
    const trimmed = title.trim();
    if (!trimmed) return;

    try {
      await create({ title: trimmed, listId });
      await Promise.all([fetchCounts(), fetchLists()]);
      setTitle('');
      // Keep input open for continuous creation
      inputRef.current?.focus();
    } catch {
      // Error handling can be improved later
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      handleSubmit();
    } else if (e.key === 'Escape') {
      setIsOpen(false);
      setTitle('');
    }
  };

  if (!isOpen) {
    return (
      <button
        onClick={handleOpen}
        className="flex w-full items-center gap-2 px-3 py-2 text-sm text-system-blue hover:bg-foreground/5 rounded-lg"
      >
        <Plus className="h-4 w-4" />
        <span>리마인더 추가</span>
      </button>
    );
  }

  return (
    <div className="flex items-center gap-3 px-3 py-2">
      <div className="flex h-5 w-5 flex-shrink-0 items-center justify-center rounded-full border-2 border-tertiary-text/40" />
      <input
        ref={inputRef}
        type="text"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        onKeyDown={handleKeyDown}
        onBlur={() => {
          if (!title.trim()) {
            setIsOpen(false);
          }
        }}
        placeholder="새로운 리마인더"
        className="flex-1 border-none bg-transparent p-0 text-sm text-foreground placeholder-tertiary-text focus:outline-none focus:ring-0"
        style={{ boxShadow: 'none' }}
      />
    </div>
  );
}
