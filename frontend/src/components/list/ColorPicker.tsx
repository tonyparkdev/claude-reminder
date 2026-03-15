'use client';

import { Check } from 'lucide-react';
import { LIST_COLORS } from '@/lib/constants';

interface ColorPickerProps {
  selectedColor: string;
  onSelect: (colorName: string) => void;
}

export default function ColorPicker({ selectedColor, onSelect }: ColorPickerProps) {
  return (
    <div className="grid grid-cols-4 gap-3">
      {LIST_COLORS.map((color) => (
        <button
          key={color.name}
          onClick={() => onSelect(color.name)}
          className="flex h-10 w-10 items-center justify-center rounded-full mx-auto transition-transform hover:scale-110"
          style={{ backgroundColor: color.value }}
          title={color.name}
        >
          {selectedColor === color.name && (
            <Check className="h-5 w-5 text-white" strokeWidth={3} />
          )}
        </button>
      ))}
    </div>
  );
}
