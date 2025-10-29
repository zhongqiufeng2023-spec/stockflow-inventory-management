import * as React from 'react';
import CssBaseline from '@mui/material/CssBaseline';
import Box from '@mui/material/Box';
import AppNavbar from '../components/AppNavbar';
import SideMenu from '../components/SideMenu';
import AppTheme from '../shared-theme/AppTheme';
import { chartsCustomizations } from '../shared-theme/customizations/charts';
import { dataGridCustomizations } from '../shared-theme/customizations/dataGrid';
import { datePickersCustomizations } from '../shared-theme/customizations/datePickers';
import { Outlet } from 'react-router-dom';
import NotificationsProvider from '../hooks/useNotifications/NotificationsProvider';
import DialogsProvider from '../hooks/useDialogs/DialogsProvider';

const xThemeComponents = {
    ...chartsCustomizations,
    ...dataGridCustomizations,
    ...datePickersCustomizations,
};

export default function HomePage(props) {
    return (
        <AppTheme {...props} themeComponents={xThemeComponents}>
            <CssBaseline enableColorScheme />
            <Box sx={{ display: 'flex' }}>
                <SideMenu />
                <NotificationsProvider>
                    <DialogsProvider>
                        <AppNavbar />
                        <Outlet />
                    </DialogsProvider>
                </NotificationsProvider>
            </Box>
        </AppTheme>
    );
}