import type { Metadata } from 'next';
import ThemeInitializer from '@/components/common/ThemeInitializer';
import './globals.css';

export const metadata: Metadata = {
  title: 'Claude Reminder',
  description: 'Apple Reminders 스타일 할 일 관리 앱',
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="ko" suppressHydrationWarning>
      <body className="font-sans antialiased">
        <ThemeInitializer />
        {children}
      </body>
    </html>
  );
}
