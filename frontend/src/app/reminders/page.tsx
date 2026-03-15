'use client';

import { useState } from 'react';
import Sidebar from '@/components/layout/Sidebar';
import MainContent from '@/components/layout/MainContent';
import DetailPanel from '@/components/layout/DetailPanel';
import ListForm from '@/components/list/ListForm';
import { useUIStore } from '@/stores/uiStore';
import type { ReminderList } from '@/types/list';

export default function RemindersPage() {
  const { detailPanelOpen } = useUIStore();
  const [listFormOpen, setListFormOpen] = useState(false);
  const [editingList, setEditingList] = useState<ReminderList | null>(null);

  const handleAddList = () => {
    setEditingList(null);
    setListFormOpen(true);
  };

  const handleEditList = (list: ReminderList) => {
    setEditingList(list);
    setListFormOpen(true);
  };

  const handleCloseListForm = () => {
    setListFormOpen(false);
    setEditingList(null);
  };

  return (
    <div className="flex h-screen overflow-hidden bg-background">
      {/* Sidebar - 280px fixed */}
      <Sidebar onAddList={handleAddList} onEditList={handleEditList} />

      {/* Main Content - flex-1 */}
      <MainContent />

      {/* Detail Panel - 350px, slide in/out */}
      {detailPanelOpen && <DetailPanel />}

      {/* List Create/Edit Modal */}
      <ListForm
        isOpen={listFormOpen}
        onClose={handleCloseListForm}
        editingList={editingList}
      />
    </div>
  );
}
