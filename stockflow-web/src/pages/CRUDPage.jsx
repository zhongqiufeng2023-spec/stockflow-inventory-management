import * as React from 'react';
import NotificationsProvider from '../hooks/useNotifications/NotificationsProvider';
import DialogsProvider from '../hooks/useDialogs/DialogsProvider';
import { Outlet } from 'react-router-dom';

export default function CRUDPage(props) {
  return (
    <NotificationsProvider>
      <DialogsProvider>
        <Outlet />
      </DialogsProvider>
    </NotificationsProvider>
  );
}
