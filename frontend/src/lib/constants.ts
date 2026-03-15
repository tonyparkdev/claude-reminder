export const LIST_COLORS = [
  { name: 'RED', value: '#FF3B30' },
  { name: 'ORANGE', value: '#FF9500' },
  { name: 'YELLOW', value: '#FFCC00' },
  { name: 'GREEN', value: '#34C759' },
  { name: 'TEAL', value: '#5AC8FA' },
  { name: 'BLUE', value: '#007AFF' },
  { name: 'INDIGO', value: '#5856D6' },
  { name: 'PURPLE', value: '#AF52DE' },
  { name: 'PINK', value: '#FF2D55' },
  { name: 'BROWN', value: '#A2845E' },
  { name: 'GRAY', value: '#8E8E93' },
  { name: 'BLACK', value: '#1C1C1E' },
] as const;

export const LIST_ICONS = [
  'list', 'bookmark', 'star', 'heart', 'flag',
  'briefcase', 'graduation-cap', 'cart', 'gift', 'home',
  'plane', 'music', 'camera', 'gamepad', 'coffee',
] as const;

export function getColorValue(colorName: string): string {
  const color = LIST_COLORS.find(c => c.name === colorName);
  return color?.value ?? '#007AFF';
}

export const SMART_LIST_COLORS = {
  today: '#007AFF',
  scheduled: '#FF3B30',
  all: '#8E8E93',
  flagged: '#FF9500',
  completed: '#8E8E93',
} as const;
