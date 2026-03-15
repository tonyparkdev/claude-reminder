'use client';

import { Calendar, CalendarDays, Inbox, Flag, CheckCircle } from 'lucide-react';
import { useListStore } from '@/stores/listStore';
import { useUIStore } from '@/stores/uiStore';
import { SMART_LIST_COLORS } from '@/lib/constants';
import type { SmartListType } from '@/types/list';

const SMART_LISTS: {
  type: SmartListType;
  label: string;
  icon: React.ElementType;
}[] = [
  { type: 'today', label: '오늘', icon: Calendar },
  { type: 'scheduled', label: '예정', icon: CalendarDays },
  { type: 'all', label: '전체', icon: Inbox },
  { type: 'flagged', label: '깃발', icon: Flag },
  { type: 'completed', label: '완료됨', icon: CheckCircle },
];

export default function SmartListNav() {
  const { smartListCounts } = useListStore();
  const { selectedView, selectSmartList } = useUIStore();

  const isSelected = (type: SmartListType) =>
    selectedView?.type === 'smart' && selectedView.smartListType === type;

  return (
    <div className="grid grid-cols-2 gap-2 px-3 py-2">
      {SMART_LISTS.map(({ type, label, icon: Icon }) => {
        const count = smartListCounts[type];
        const color = SMART_LIST_COLORS[type];
        const selected = isSelected(type);

        return (
          <button
            key={type}
            onClick={() => selectSmartList(type)}
            className={`flex flex-col items-start rounded-xl p-3 text-left transition-colors ${
              selected
                ? 'bg-system-blue/15 ring-1 ring-system-blue/30'
                : 'bg-card hover:bg-card/80'
            }`}
          >
            <div className="flex w-full items-center justify-between">
              <div
                className="flex h-7 w-7 items-center justify-center rounded-full"
                style={{ backgroundColor: color }}
              >
                <Icon className="h-4 w-4 text-white" />
              </div>
              <span className="text-xl font-bold text-foreground">
                {count}
              </span>
            </div>
            <span className="mt-1 text-xs font-medium text-tertiary-text">
              {label}
            </span>
          </button>
        );
      })}
    </div>
  );
}
