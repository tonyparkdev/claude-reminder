'use client';

interface DatePickerProps {
  value: string | null;
  onChange: (value: string | null) => void;
  label?: string;
}

export default function DatePicker({ value, onChange, label }: DatePickerProps) {
  return (
    <div className="flex flex-col gap-1">
      {label && (
        <label className="text-xs font-medium text-tertiary-text">
          {label}
        </label>
      )}
      <div className="flex items-center gap-2">
        <input
          type="date"
          value={value ?? ''}
          onChange={(e) => onChange(e.target.value || null)}
          className="flex-1 rounded-lg border border-separator bg-background px-3 py-1.5 text-sm text-foreground focus:outline-none focus:ring-2 focus:ring-system-blue/30"
        />
        {value && (
          <button
            onClick={() => onChange(null)}
            className="text-xs text-system-red hover:underline"
          >
            해제
          </button>
        )}
      </div>
    </div>
  );
}
