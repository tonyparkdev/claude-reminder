'use client';

import { useState, useRef } from 'react';
import { Check, Flag, Info } from 'lucide-react';
import { useReminderStore } from '@/stores/reminderStore';
import { useListStore } from '@/stores/listStore';
import { useUIStore } from '@/stores/uiStore';
import { getColorValue } from '@/lib/constants';
import PriorityBadge from './PriorityBadge';
import type { Reminder } from '@/types/reminder';
import { format, isPast, isToday } from 'date-fns';
import { ko } from 'date-fns/locale';

interface ReminderItemProps {
  reminder: Reminder;
}

export default function ReminderItem({ reminder }: ReminderItemProps) {
  const { toggleComplete, update } = useReminderStore();
  const { fetchCounts, fetchLists } = useListStore();
  const { openDetailPanel, selectedReminderId } = useUIStore();
  const [isEditing, setIsEditing] = useState(false);
  const [editTitle, setEditTitle] = useState(reminder.title);
  const inputRef = useRef<HTMLInputElement>(null);

  const listColor = getColorValue(reminder.listColor);
  const isSelected = selectedReminderId === reminder.id;

  const handleToggleComplete = async () => {
    await toggleComplete(reminder.id);
    await Promise.all([fetchCounts(), fetchLists()]);
  };

  const handleTitleClick = () => {
    setIsEditing(true);
    setEditTitle(reminder.title);
    setTimeout(() => inputRef.current?.focus(), 0);
  };

  const handleTitleSave = async () => {
    setIsEditing(false);
    const trimmed = editTitle.trim();
    if (trimmed && trimmed !== reminder.title) {
      await update(reminder.id, { title: trimmed });
    } else {
      setEditTitle(reminder.title);
    }
  };

  const handleTitleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleTitleSave();
    } else if (e.key === 'Escape') {
      setIsEditing(false);
      setEditTitle(reminder.title);
    }
  };

  const getDueDateDisplay = () => {
    if (!reminder.dueDate) return null;
    const date = new Date(reminder.dueDate + 'T00:00:00');
    const overdue = isPast(date) && !isToday(date) && !reminder.isCompleted;
    const text = isToday(date)
      ? '오늘'
      : format(date, 'M월 d일', { locale: ko });
    return (
      <span
        className={`text-xs ${overdue ? 'text-system-red' : 'text-tertiary-text'}`}
      >
        {text}
        {reminder.dueTime && ` ${reminder.dueTime.slice(0, 5)}`}
      </span>
    );
  };

  return (
    <div
      className={`group flex items-start gap-3 rounded-lg px-3 py-2 transition-colors ${
        isSelected ? 'bg-system-blue/10' : 'hover:bg-foreground/5'
      }`}
    >
      {/* Checkbox */}
      <button
        onClick={handleToggleComplete}
        className="mt-0.5 flex h-5 w-5 flex-shrink-0 items-center justify-center rounded-full border-2 transition-colors"
        style={{
          borderColor: listColor,
          backgroundColor: reminder.isCompleted ? listColor : 'transparent',
        }}
      >
        {reminder.isCompleted && (
          <Check className="h-3 w-3 text-white" strokeWidth={3} />
        )}
      </button>

      {/* Content */}
      <div className="flex-1 min-w-0">
        {isEditing ? (
          <input
            ref={inputRef}
            type="text"
            value={editTitle}
            onChange={(e) => setEditTitle(e.target.value)}
            onBlur={handleTitleSave}
            onKeyDown={handleTitleKeyDown}
            className="w-full border-none bg-transparent p-0 text-sm text-foreground focus:outline-none focus:ring-0"
            style={{ boxShadow: 'none' }}
          />
        ) : (
          <span
            onClick={handleTitleClick}
            className={`cursor-text text-sm ${
              reminder.isCompleted
                ? 'text-tertiary-text line-through'
                : 'text-foreground'
            }`}
          >
            {reminder.title}
          </span>
        )}

        {/* Metadata row */}
        <div className="flex items-center gap-2 mt-0.5">
          {reminder.priority !== 'NONE' && (
            <PriorityBadge priority={reminder.priority} />
          )}
          {getDueDateDisplay()}
          {reminder.notes && (
            <span className="truncate text-xs text-tertiary-text">
              {reminder.notes}
            </span>
          )}
        </div>
      </div>

      {/* Right side actions */}
      <div className="flex flex-shrink-0 items-center gap-1">
        {reminder.isFlagged && (
          <Flag className="h-3.5 w-3.5 text-system-orange" fill="#FF9500" />
        )}
        <button
          onClick={() => openDetailPanel(reminder.id)}
          className="rounded-md p-1 text-tertiary-text opacity-0 transition-opacity hover:text-system-blue group-hover:opacity-100"
          title="상세 정보"
        >
          <Info className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}
