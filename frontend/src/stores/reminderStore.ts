import { create } from 'zustand';
import api from '@/lib/api';
import type { Reminder, ReminderCreateRequest, ReminderUpdateRequest } from '@/types/reminder';
import type { ApiResponse } from '@/types/auth';

interface ReminderState {
  reminders: Reminder[];
  isLoading: boolean;

  fetchReminders: (listId: string) => Promise<void>;
  fetchSmartList: (type: string) => Promise<void>;
  search: (query: string) => Promise<void>;
  create: (request: ReminderCreateRequest) => Promise<Reminder>;
  update: (id: string, request: ReminderUpdateRequest) => Promise<void>;
  delete: (id: string) => Promise<void>;
  toggleComplete: (id: string) => Promise<void>;
  toggleFlag: (id: string) => Promise<void>;
  clearReminders: () => void;
}

export const useReminderStore = create<ReminderState>((set, get) => ({
  reminders: [],
  isLoading: false,

  fetchReminders: async (listId: string) => {
    set({ isLoading: true });
    try {
      const response = await api.get<ApiResponse<Reminder[]>>(`/reminders?listId=${listId}`);
      set({ reminders: response.data.data, isLoading: false });
    } catch {
      set({ isLoading: false });
    }
  },

  fetchSmartList: async (type: string) => {
    set({ isLoading: true });
    try {
      const response = await api.get<ApiResponse<Reminder[]>>(`/smart-lists/${type}`);
      set({ reminders: response.data.data, isLoading: false });
    } catch {
      set({ isLoading: false });
    }
  },

  search: async (query: string) => {
    set({ isLoading: true });
    try {
      const response = await api.get<ApiResponse<Reminder[]>>(`/search?q=${encodeURIComponent(query)}`);
      set({ reminders: response.data.data, isLoading: false });
    } catch {
      set({ isLoading: false });
    }
  },

  create: async (request: ReminderCreateRequest) => {
    const response = await api.post<ApiResponse<Reminder>>('/reminders', request);
    const newReminder = response.data.data;
    set({ reminders: [...get().reminders, newReminder] });
    return newReminder;
  },

  update: async (id: string, request: ReminderUpdateRequest) => {
    const response = await api.put<ApiResponse<Reminder>>(`/reminders/${id}`, request);
    const updated = response.data.data;
    set({
      reminders: get().reminders.map(r => r.id === id ? updated : r),
    });
  },

  delete: async (id: string) => {
    await api.delete(`/reminders/${id}`);
    set({ reminders: get().reminders.filter(r => r.id !== id) });
  },

  toggleComplete: async (id: string) => {
    const response = await api.patch<ApiResponse<Reminder>>(`/reminders/${id}/complete`);
    const updated = response.data.data;
    set({
      reminders: get().reminders.map(r => r.id === id ? updated : r),
    });
  },

  toggleFlag: async (id: string) => {
    const response = await api.patch<ApiResponse<Reminder>>(`/reminders/${id}/flag`);
    const updated = response.data.data;
    set({
      reminders: get().reminders.map(r => r.id === id ? updated : r),
    });
  },

  clearReminders: () => set({ reminders: [] }),
}));
