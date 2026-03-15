'use client';

import { useUIStore } from '@/stores/uiStore';
import { getColorValue } from '@/lib/constants';
import type { ReminderList } from '@/types/list';

interface ListItemProps {
  list: ReminderList;
  count?: number;
  onContextMenu?: (e: React.MouseEvent, list: ReminderList) => void;
}

export default function ListItem({ list, count, onContextMenu }: ListItemProps) {
  const { selectedView, selectList } = useUIStore();
  const isSelected =
    selectedView?.type === 'list' && selectedView.listId === list.id;
  const colorValue = getColorValue(list.color);

  return (
    <button
      onClick={() => selectList(list.id)}
      onContextMenu={(e) => onContextMenu?.(e, list)}
      className={`flex w-full items-center gap-3 rounded-lg px-3 py-2 text-left transition-colors ${
        isSelected
          ? 'bg-system-blue/15'
          : 'hover:bg-foreground/5'
      }`}
    >
      <div
        className="h-3 w-3 flex-shrink-0 rounded-full"
        style={{ backgroundColor: colorValue }}
      />
      <span className="flex-1 truncate text-sm text-foreground">
        {list.name}
      </span>
      {count !== undefined && count > 0 && (
        <span className="text-xs text-tertiary-text">{count}</span>
      )}
    </button>
  );
}
