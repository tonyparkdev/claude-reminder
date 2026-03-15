import { create } from 'zustand';
import api from '@/lib/api';
import { setTokens, clearTokens } from '@/lib/auth';
import type { User, LoginRequest, SignUpRequest, AuthResponse, ApiResponse } from '@/types/auth';

interface AuthState {
  user: User | null;
  isLoading: boolean;
  error: string | null;

  signup: (request: SignUpRequest) => Promise<void>;
  login: (request: LoginRequest) => Promise<void>;
  logout: () => void;
  fetchCurrentUser: () => Promise<void>;
  clearError: () => void;
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  isLoading: false,
  error: null,

  signup: async (request: SignUpRequest) => {
    set({ isLoading: true, error: null });
    try {
      const response = await api.post<ApiResponse<AuthResponse>>('/auth/signup', request);
      const { accessToken, refreshToken } = response.data.data;
      setTokens(accessToken, refreshToken);
      set({ isLoading: false });
    } catch (error: any) {
      const message = error.response?.data?.message ?? '회원가입에 실패했습니다.';
      set({ isLoading: false, error: message });
      throw error;
    }
  },

  login: async (request: LoginRequest) => {
    set({ isLoading: true, error: null });
    try {
      const response = await api.post<ApiResponse<AuthResponse>>('/auth/login', request);
      const { accessToken, refreshToken } = response.data.data;
      setTokens(accessToken, refreshToken);
      set({ isLoading: false });
    } catch (error: any) {
      const message = error.response?.data?.message ?? '로그인에 실패했습니다.';
      set({ isLoading: false, error: message });
      throw error;
    }
  },

  logout: () => {
    clearTokens();
    set({ user: null });
  },

  fetchCurrentUser: async () => {
    try {
      const response = await api.get<ApiResponse<User>>('/auth/me');
      set({ user: response.data.data });
    } catch {
      clearTokens();
      set({ user: null });
    }
  },

  clearError: () => set({ error: null }),
}));
