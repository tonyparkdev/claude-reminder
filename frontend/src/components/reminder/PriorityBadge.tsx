'use client';

import type { Priority } from '@/types/reminder';

interface PriorityBadgeProps {
  priority: Priority;
}

const PRIORITY_CONFIG: Record<
  Priority,
  { label: string; color: string } | null
> = {
  NONE: null,
  LOW: { label: '!', color: '#007AFF' },
  MEDIUM: { label: '!!', color: '#FFCC00' },
  HIGH: { label: '!!!', color: '#FF3B30' },
};

export default function PriorityBadge({ priority }: PriorityBadgeProps) {
  const config = PRIORITY_CONFIG[priority];
  if (!config) return null;

  return (
    <span
      className="text-xs font-bold"
      style={{ color: config.color }}
    >
      {config.label}
    </span>
  );
}
