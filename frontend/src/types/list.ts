export interface ReminderList {
  id: string;
  name: string;
  color: string;
  icon: string;
  isDefault: boolean;
  sortOrder: number;
  showCompleted: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ListCreateRequest {
  name: string;
  color?: string;
  icon?: string;
}

export interface ListUpdateRequest {
  name?: string;
  color?: string;
  icon?: string;
  showCompleted?: boolean;
}

export interface SmartListCounts {
  today: number;
  scheduled: number;
  all: number;
  flagged: number;
  completed: number;
}

export type SmartListType = 'today' | 'scheduled' | 'all' | 'flagged' | 'completed';
