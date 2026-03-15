'use client';

import { useState, useEffect, useRef } from 'react';
import Modal from '@/components/common/Modal';
import ColorPicker from './ColorPicker';
import { useListStore } from '@/stores/listStore';
import { getColorValue } from '@/lib/constants';
import { Trash2 } from 'lucide-react';
import type { ReminderList } from '@/types/list';

interface ListFormProps {
  isOpen: boolean;
  onClose: () => void;
  editingList?: ReminderList | null;
}

export default function ListForm({ isOpen, onClose, editingList }: ListFormProps) {
  const [name, setName] = useState('');
  const [color, setColor] = useState('BLUE');
  const [isSubmitting, setIsSubmitting] = useState(false);
  const inputRef = useRef<HTMLInputElement>(null);
  const { create, update, delete: deleteList } = useListStore();

  const isEditMode = !!editingList;

  useEffect(() => {
    if (isOpen) {
      if (editingList) {
        setName(editingList.name);
        setColor(editingList.color);
      } else {
        setName('');
        setColor('BLUE');
      }
      setTimeout(() => inputRef.current?.focus(), 100);
    }
  }, [isOpen, editingList]);

  const handleSubmit = async () => {
    const trimmed = name.trim();
    if (!trimmed) return;
    setIsSubmitting(true);

    try {
      if (isEditMode && editingList) {
        await update(editingList.id, { name: trimmed, color });
      } else {
        await create({ name: trimmed, color });
      }
      onClose();
    } catch {
      // Handle error
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleDelete = async () => {
    if (!editingList) return;
    if (editingList.isDefault) return;

    const confirmed = window.confirm(
      '이 리스트의 모든 리마인더가 삭제됩니다. 계속하시겠습니까?'
    );
    if (!confirmed) return;

    setIsSubmitting(true);
    try {
      await deleteList(editingList.id);
      onClose();
    } catch {
      // Handle error
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      handleSubmit();
    }
  };

  const colorValue = getColorValue(color);

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={isEditMode ? '리스트 편집' : '새로운 리스트'}
    >
      <div className="space-y-5">
        {/* Preview circle */}
        <div className="flex justify-center">
          <div
            className="flex h-16 w-16 items-center justify-center rounded-full text-2xl text-white"
            style={{ backgroundColor: colorValue }}
          >
            <svg
              className="h-8 w-8"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
              strokeWidth={2}
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M4 6h16M4 10h16M4 14h16M4 18h16"
              />
            </svg>
          </div>
        </div>

        {/* Name input */}
        <input
          ref={inputRef}
          type="text"
          value={name}
          onChange={(e) => setName(e.target.value)}
          onKeyDown={handleKeyDown}
          placeholder="리스트 이름"
          className="w-full rounded-lg border border-separator bg-background px-4 py-2.5 text-center text-base text-foreground placeholder-tertiary-text focus:outline-none focus:ring-2 focus:ring-system-blue/30"
        />

        {/* Color picker */}
        <ColorPicker selectedColor={color} onSelect={setColor} />

        {/* Action buttons */}
        <div className="flex gap-3">
          <button
            onClick={onClose}
            className="flex-1 rounded-lg bg-foreground/5 px-4 py-2 text-sm font-medium text-foreground hover:bg-foreground/10"
          >
            취소
          </button>
          <button
            onClick={handleSubmit}
            disabled={!name.trim() || isSubmitting}
            className="flex-1 rounded-lg bg-system-blue px-4 py-2 text-sm font-medium text-white hover:bg-system-blue/90 disabled:opacity-50"
          >
            {isEditMode ? '완료' : '생성'}
          </button>
        </div>

        {/* Delete button - only in edit mode, non-default list */}
        {isEditMode && editingList && !editingList.isDefault && (
          <button
            onClick={handleDelete}
            disabled={isSubmitting}
            className="flex w-full items-center justify-center gap-2 rounded-lg px-4 py-2 text-sm font-medium text-system-red hover:bg-system-red/10 disabled:opacity-50"
          >
            <Trash2 className="h-4 w-4" />
            <span>리스트 삭제</span>
          </button>
        )}
      </div>
    </Modal>
  );
}
