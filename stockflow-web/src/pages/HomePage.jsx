import * as React from 'react';
import CssBaseline from '@mui/material/CssBaseline';
import Box from '@mui/material/Box';
import AppNavbar from '../components/AppNavbar';
import SideMenu from '../components/SideMenu';
import AppTheme from '../shared-theme/AppTheme';
import { chartsCustomizations } from '../shared-theme/customizations/charts';
import { dataGridCustomizations } from '../shared-theme/customizations/dataGrid';
import { datePickersCustomizations } from '../shared-theme/customizations/datePickers';
import { treeViewCustomizations } from '../shared-theme/customizations/treeView';
import { Outlet } from 'react-router-dom';

const xThemeComponents = {
    ...chartsCustomizations,
    ...dataGridCustomizations,
    ...datePickersCustomizations,
    ...treeViewCustomizations,
};

export default function HomePage(props) {
    return (
        <AppTheme {...props} themeComponents={xThemeComponents}>
            <CssBaseline enableColorScheme />
            <Box sx={{ display: 'flex' }}>
                <SideMenu />
                <AppNavbar />
                <Outlet />
            </Box>
        </AppTheme>
    );
}