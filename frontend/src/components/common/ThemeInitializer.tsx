'use client';

import { useEffect } from 'react';
import { useUIStore } from '@/stores/uiStore';

export default function ThemeInitializer() {
  useEffect(() => {
    useUIStore.getState().initTheme();
  }, []);

  return null;
}
