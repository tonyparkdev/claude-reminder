'use client';

import { useState } from 'react';
import { ChevronDown, ChevronRight } from 'lucide-react';
import ReminderItem from './ReminderItem';
import ReminderForm from './ReminderForm';
import type { Reminder } from '@/types/reminder';

interface ReminderListProps {
  reminders: Reminder[];
}

export default function ReminderList({ reminders }: ReminderListProps) {
  const [showCompleted, setShowCompleted] = useState(false);

  const incomplete = reminders.filter((r) => !r.isCompleted);
  const completed = reminders.filter((r) => r.isCompleted);

  return (
    <div className="flex flex-col">
      {/* Incomplete reminders */}
      <div>
        {incomplete.map((reminder) => (
          <ReminderItem key={reminder.id} reminder={reminder} />
        ))}
      </div>

      {/* Add reminder form */}
      <ReminderForm />

      {/* Completed section */}
      {completed.length > 0 && (
        <div className="mt-4">
          <button
            onClick={() => setShowCompleted(!showCompleted)}
            className="flex items-center gap-1 px-3 py-1.5 text-sm font-medium text-tertiary-text hover:text-foreground"
          >
            {showCompleted ? (
              <ChevronDown className="h-4 w-4" />
            ) : (
              <ChevronRight className="h-4 w-4" />
            )}
            <span>완료됨 ({completed.length})</span>
          </button>

          {showCompleted && (
            <div>
              {completed.map((reminder) => (
                <ReminderItem key={reminder.id} reminder={reminder} />
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
