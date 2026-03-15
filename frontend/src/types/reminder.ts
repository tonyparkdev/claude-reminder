export type Priority = 'NONE' | 'LOW' | 'MEDIUM' | 'HIGH';

export interface Reminder {
  id: string;
  title: string;
  notes: string | null;
  dueDate: string | null;
  dueTime: string | null;
  isCompleted: boolean;
  completedAt: string | null;
  priority: Priority;
  isFlagged: boolean;
  sortOrder: number;
  listId: string;
  listName: string;
  listColor: string;
  createdAt: string;
  updatedAt: string;
}

export interface ReminderCreateRequest {
  title: string;
  notes?: string;
  dueDate?: string;
  dueTime?: string;
  priority?: Priority;
  isFlagged?: boolean;
  listId: string;
}

export interface ReminderUpdateRequest {
  title?: string;
  notes?: string;
  dueDate?: string;
  dueTime?: string;
  priority?: Priority;
  isFlagged?: boolean;
  listId?: string;
}
