import { create } from 'zustand';
import api from '@/lib/api';
import type { ReminderList, ListCreateRequest, ListUpdateRequest, SmartListCounts } from '@/types/list';
import type { ApiResponse } from '@/types/auth';

interface ListState {
  lists: ReminderList[];
  smartListCounts: SmartListCounts;
  isLoading: boolean;

  fetchLists: () => Promise<void>;
  fetchCounts: () => Promise<void>;
  create: (request: ListCreateRequest) => Promise<ReminderList>;
  update: (id: string, request: ListUpdateRequest) => Promise<void>;
  delete: (id: string) => Promise<void>;
}

export const useListStore = create<ListState>((set, get) => ({
  lists: [],
  smartListCounts: { today: 0, scheduled: 0, all: 0, flagged: 0, completed: 0 },
  isLoading: false,

  fetchLists: async () => {
    set({ isLoading: true });
    try {
      const response = await api.get<ApiResponse<ReminderList[]>>('/lists');
      set({ lists: response.data.data, isLoading: false });
    } catch {
      set({ isLoading: false });
    }
  },

  fetchCounts: async () => {
    try {
      const response = await api.get<ApiResponse<SmartListCounts>>('/smart-lists/counts');
      set({ smartListCounts: response.data.data });
    } catch {
      // silently fail
    }
  },

  create: async (request: ListCreateRequest) => {
    const response = await api.post<ApiResponse<ReminderList>>('/lists', request);
    const newList = response.data.data;
    set({ lists: [...get().lists, newList] });
    return newList;
  },

  update: async (id: string, request: ListUpdateRequest) => {
    const response = await api.put<ApiResponse<ReminderList>>(`/lists/${id}`, request);
    const updated = response.data.data;
    set({
      lists: get().lists.map(l => l.id === id ? updated : l),
    });
  },

  delete: async (id: string) => {
    await api.delete(`/lists/${id}`);
    set({ lists: get().lists.filter(l => l.id !== id) });
  },
}));
