'use client';

import { useUIStore } from '@/stores/uiStore';
import { useReminderStore } from '@/stores/reminderStore';
import { useListStore } from '@/stores/listStore';
import { useEffect } from 'react';
import { Inbox } from 'lucide-react';
import ReminderList from '@/components/reminder/ReminderList';
import ReminderForm from '@/components/reminder/ReminderForm';
import { SMART_LIST_COLORS } from '@/lib/constants';
import { getColorValue } from '@/lib/constants';

export default function MainContent() {
  const { selectedView } = useUIStore();
  const { reminders, isLoading, fetchReminders, fetchSmartList, search } =
    useReminderStore();
  const { lists } = useListStore();

  useEffect(() => {
    if (!selectedView) return;

    if (selectedView.type === 'smart') {
      fetchSmartList(selectedView.smartListType);
    } else if (selectedView.type === 'list') {
      fetchReminders(selectedView.listId);
    } else if (selectedView.type === 'search') {
      search(selectedView.query);
    }
  }, [selectedView, fetchReminders, fetchSmartList, search]);

  // Empty state - no view selected
  if (!selectedView) {
    return (
      <div className="flex flex-1 items-center justify-center bg-background">
        <div className="text-center">
          <Inbox className="mx-auto mb-3 h-16 w-16 text-tertiary-text/50" />
          <p className="text-lg font-medium text-tertiary-text">
            리스트를 선택하세요
          </p>
        </div>
      </div>
    );
  }

  // Get view title
  const getTitle = () => {
    if (selectedView.type === 'smart') {
      const labels: Record<string, string> = {
        today: '오늘',
        scheduled: '예정',
        all: '전체',
        flagged: '깃발',
        completed: '완료됨',
      };
      return labels[selectedView.smartListType] ?? '';
    }
    if (selectedView.type === 'list') {
      const list = lists.find((l) => l.id === selectedView.listId);
      return list?.name ?? '';
    }
    if (selectedView.type === 'search') {
      return `"${selectedView.query}" 검색 결과`;
    }
    return '';
  };

  // Get title color
  const getTitleColor = () => {
    if (selectedView.type === 'smart') {
      return SMART_LIST_COLORS[selectedView.smartListType];
    }
    if (selectedView.type === 'list') {
      const list = lists.find((l) => l.id === selectedView.listId);
      return list ? getColorValue(list.color) : undefined;
    }
    return undefined;
  };

  return (
    <div className="flex flex-1 flex-col overflow-hidden bg-background">
      {/* Header */}
      <div className="flex-shrink-0 px-6 pt-6 pb-2">
        <h1
          className="text-3xl font-bold"
          style={{ color: getTitleColor() }}
        >
          {getTitle()}
        </h1>
      </div>

      {/* Content area */}
      <div className="flex-1 overflow-y-auto px-3">
        {isLoading ? (
          <div className="flex items-center justify-center py-12">
            <div className="h-6 w-6 animate-spin rounded-full border-2 border-system-blue border-t-transparent" />
          </div>
        ) : (
          <ReminderList reminders={reminders} />
        )}
      </div>
    </div>
  );
}
