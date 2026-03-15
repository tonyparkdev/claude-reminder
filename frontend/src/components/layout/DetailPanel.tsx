'use client';

import { useState, useEffect, useRef, useCallback } from 'react';
import { X, Trash2, Flag } from 'lucide-react';
import { useUIStore } from '@/stores/uiStore';
import { useReminderStore } from '@/stores/reminderStore';
import { useListStore } from '@/stores/listStore';
import DatePicker from '@/components/common/DatePicker';
import { getColorValue } from '@/lib/constants';
import type { Priority, Reminder, ReminderUpdateRequest } from '@/types/reminder';

const PRIORITIES: { value: Priority; label: string }[] = [
  { value: 'NONE', label: '없음' },
  { value: 'LOW', label: '!' },
  { value: 'MEDIUM', label: '!!' },
  { value: 'HIGH', label: '!!!' },
];

export default function DetailPanel() {
  const { detailPanelOpen, selectedReminderId, closeDetailPanel } = useUIStore();
  const { reminders, update, delete: deleteReminder } = useReminderStore();
  const { lists, fetchCounts, fetchLists } = useListStore();

  const reminder = reminders.find((r) => r.id === selectedReminderId);

  const [title, setTitle] = useState('');
  const [notes, setNotes] = useState('');
  const [dueDate, setDueDate] = useState<string | null>(null);
  const [dueTime, setDueTime] = useState<string | null>(null);
  const [priority, setPriority] = useState<Priority>('NONE');
  const [isFlagged, setIsFlagged] = useState(false);
  const [listId, setListId] = useState('');

  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const textareaRef = useRef<HTMLTextAreaElement>(null);

  // Sync from reminder prop
  useEffect(() => {
    if (!reminder) return;
    setTitle(reminder.title);
    setNotes(reminder.notes ?? '');
    setDueDate(reminder.dueDate);
    setDueTime(reminder.dueTime);
    setPriority(reminder.priority);
    setIsFlagged(reminder.isFlagged);
    setListId(reminder.listId);
  }, [reminder?.id]); // Only re-sync when a different reminder is selected

  // Auto-resize textarea
  useEffect(() => {
    if (textareaRef.current) {
      textareaRef.current.style.height = 'auto';
      textareaRef.current.style.height =
        textareaRef.current.scrollHeight + 'px';
    }
  }, [notes]);

  const saveDebounced = useCallback(
    (changes: ReminderUpdateRequest) => {
      if (!selectedReminderId) return;
      if (debounceRef.current) clearTimeout(debounceRef.current);
      debounceRef.current = setTimeout(async () => {
        await update(selectedReminderId, changes);
        await Promise.all([fetchCounts(), fetchLists()]);
      }, 500);
    },
    [selectedReminderId, update, fetchCounts, fetchLists]
  );

  const handleTitleChange = (val: string) => {
    setTitle(val);
    saveDebounced({ title: val });
  };

  const handleNotesChange = (val: string) => {
    setNotes(val);
    saveDebounced({ notes: val });
  };

  const handleDateChange = (val: string | null) => {
    setDueDate(val);
    if (!val) {
      setDueTime(null);
      saveDebounced({ dueDate: undefined, dueTime: undefined });
    } else {
      saveDebounced({ dueDate: val });
    }
  };

  const handleTimeChange = (val: string) => {
    const time = val || null;
    setDueTime(time);
    saveDebounced({ dueTime: time ?? undefined });
  };

  const handlePriorityChange = (val: Priority) => {
    setPriority(val);
    saveDebounced({ priority: val });
  };

  const handleFlagToggle = () => {
    const newValue = !isFlagged;
    setIsFlagged(newValue);
    saveDebounced({ isFlagged: newValue });
  };

  const handleListChange = async (newListId: string) => {
    if (!selectedReminderId || newListId === listId) return;
    setListId(newListId);
    // Immediate save for list change
    if (debounceRef.current) clearTimeout(debounceRef.current);
    await update(selectedReminderId, { listId: newListId });
    await Promise.all([fetchCounts(), fetchLists()]);
  };

  const handleDelete = async () => {
    if (!selectedReminderId) return;
    const confirmed = window.confirm('이 리마인더를 삭제하시겠습니까?');
    if (!confirmed) return;

    closeDetailPanel();
    await deleteReminder(selectedReminderId);
    await Promise.all([fetchCounts(), fetchLists()]);
  };

  if (!reminder) {
    return (
      <div className="flex h-full w-[350px] flex-shrink-0 items-center justify-center border-l border-separator bg-card">
        <p className="text-sm text-tertiary-text">리마인더를 선택하세요</p>
      </div>
    );
  }

  return (
    <div className="flex h-full w-[350px] flex-shrink-0 flex-col border-l border-separator bg-card">
      {/* Header */}
      <div className="flex items-center justify-between border-b border-separator px-4 py-3">
        <h2 className="text-sm font-semibold text-foreground">상세 정보</h2>
        <button
          onClick={closeDetailPanel}
          className="rounded-md p-1 text-tertiary-text hover:bg-foreground/5 hover:text-foreground"
        >
          <X className="h-4 w-4" />
        </button>
      </div>

      {/* Scrollable content */}
      <div className="flex-1 overflow-y-auto p-4 space-y-5">
        {/* Title */}
        <input
          type="text"
          value={title}
          onChange={(e) => handleTitleChange(e.target.value)}
          className="w-full border-none bg-transparent p-0 text-xl font-semibold text-foreground focus:outline-none focus:ring-0"
          style={{ boxShadow: 'none' }}
          placeholder="제목"
        />

        {/* Notes */}
        <textarea
          ref={textareaRef}
          value={notes}
          onChange={(e) => handleNotesChange(e.target.value)}
          placeholder="메모"
          rows={2}
          className="w-full resize-none border-none bg-transparent p-0 text-sm text-foreground placeholder-tertiary-text focus:outline-none focus:ring-0"
          style={{ boxShadow: 'none' }}
        />

        {/* Separator */}
        <div className="border-b border-separator" />

        {/* Date */}
        <DatePicker
          value={dueDate}
          onChange={handleDateChange}
          label="날짜"
        />

        {/* Time - only if date is set */}
        {dueDate && (
          <div className="flex flex-col gap-1">
            <label className="text-xs font-medium text-tertiary-text">
              시간
            </label>
            <div className="flex items-center gap-2">
              <input
                type="time"
                value={dueTime ?? ''}
                onChange={(e) => handleTimeChange(e.target.value)}
                className="flex-1 rounded-lg border border-separator bg-background px-3 py-1.5 text-sm text-foreground focus:outline-none focus:ring-2 focus:ring-system-blue/30"
              />
              {dueTime && (
                <button
                  onClick={() => handleTimeChange('')}
                  className="text-xs text-system-red hover:underline"
                >
                  해제
                </button>
              )}
            </div>
          </div>
        )}

        {/* Separator */}
        <div className="border-b border-separator" />

        {/* Priority */}
        <div className="flex flex-col gap-1">
          <label className="text-xs font-medium text-tertiary-text">
            우선순위
          </label>
          <div className="flex rounded-lg border border-separator overflow-hidden">
            {PRIORITIES.map((p) => (
              <button
                key={p.value}
                onClick={() => handlePriorityChange(p.value)}
                className={`flex-1 px-3 py-1.5 text-sm font-medium transition-colors ${
                  priority === p.value
                    ? 'bg-system-blue text-white'
                    : 'bg-background text-foreground hover:bg-foreground/5'
                }`}
              >
                {p.label}
              </button>
            ))}
          </div>
        </div>

        {/* Flag */}
        <div className="flex items-center justify-between">
          <label className="text-sm text-foreground">깃발</label>
          <button
            onClick={handleFlagToggle}
            className={`flex h-8 w-8 items-center justify-center rounded-md transition-colors ${
              isFlagged
                ? 'bg-system-orange/15 text-system-orange'
                : 'bg-foreground/5 text-tertiary-text'
            }`}
          >
            <Flag
              className="h-4 w-4"
              fill={isFlagged ? '#FF9500' : 'none'}
            />
          </button>
        </div>

        {/* Separator */}
        <div className="border-b border-separator" />

        {/* List selector */}
        <div className="flex flex-col gap-1">
          <label className="text-xs font-medium text-tertiary-text">
            리스트
          </label>
          <select
            value={listId}
            onChange={(e) => handleListChange(e.target.value)}
            className="w-full rounded-lg border border-separator bg-background px-3 py-2 text-sm text-foreground focus:outline-none focus:ring-2 focus:ring-system-blue/30"
          >
            {lists.map((list) => (
              <option key={list.id} value={list.id}>
                {list.name}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Delete button */}
      <div className="border-t border-separator p-4">
        <button
          onClick={handleDelete}
          className="flex w-full items-center justify-center gap-2 rounded-lg bg-system-red/10 px-4 py-2 text-sm font-medium text-system-red hover:bg-system-red/20"
        >
          <Trash2 className="h-4 w-4" />
          <span>리마인더 삭제</span>
        </button>
      </div>
    </div>
  );
}
