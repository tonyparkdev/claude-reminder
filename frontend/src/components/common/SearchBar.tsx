'use client';

import { useState, useCallback, useRef, useEffect } from 'react';
import { Search, X } from 'lucide-react';
import { useUIStore } from '@/stores/uiStore';
import { useReminderStore } from '@/stores/reminderStore';

export default function SearchBar() {
  const [value, setValue] = useState('');
  const debounceRef = useRef<ReturnType<typeof setTimeout> | null>(null);
  const inputRef = useRef<HTMLInputElement>(null);
  const { selectSearch, searchQuery } = useUIStore();
  const { search } = useReminderStore();

  useEffect(() => {
    if (!searchQuery) {
      setValue('');
    }
  }, [searchQuery]);

  const handleSearch = useCallback(
    (query: string) => {
      if (debounceRef.current) {
        clearTimeout(debounceRef.current);
      }
      debounceRef.current = setTimeout(() => {
        if (query.trim()) {
          selectSearch(query.trim());
          search(query.trim());
        }
      }, 300);
    },
    [selectSearch, search]
  );

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const newValue = e.target.value;
    setValue(newValue);
    if (newValue.trim()) {
      handleSearch(newValue);
    }
  };

  const handleClear = () => {
    setValue('');
    if (debounceRef.current) {
      clearTimeout(debounceRef.current);
    }
    inputRef.current?.focus();
  };

  return (
    <div className="relative px-3 py-2">
      <div className="relative">
        <Search className="absolute left-2.5 top-1/2 h-4 w-4 -translate-y-1/2 text-tertiary-text" />
        <input
          ref={inputRef}
          type="text"
          value={value}
          onChange={handleChange}
          placeholder="검색"
          className="w-full rounded-lg bg-card py-1.5 pl-8 pr-8 text-sm text-foreground placeholder-tertiary-text focus:outline-none focus:ring-2 focus:ring-system-blue/30"
        />
        {value && (
          <button
            onClick={handleClear}
            className="absolute right-2 top-1/2 -translate-y-1/2 rounded-full bg-tertiary-text/30 p-0.5 hover:bg-tertiary-text/50"
          >
            <X className="h-3 w-3 text-foreground" />
          </button>
        )}
      </div>
    </div>
  );
}
