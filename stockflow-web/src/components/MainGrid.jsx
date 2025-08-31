import * as React from 'react';
import Grid from '@mui/material/Grid';
import Box from '@mui/material/Box';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import Copyright from '../components/Copyright';
import ChartStockByStatus from './ChartStockByStatus';
import CustomizedDataGrid from './CustomizedDataGrid';
import OrderValueByCategoriesChart from './OrderValueByCategoriesChart';
import OrderAmountByCategoriesChart from './OrderAmountByCategoriesChart';
import CustomDatePicker from './CustomDatePicker';


export default function MainGrid() {
  return (
    <Box sx={{ width: '100%', maxWidth: { sm: '100%', md: '1700px' } }}>
      <Stack
        direction="row"
        sx={{
          display: { xs: 'none', md: 'flex' },
          width: '100%',
          alignItems: { xs: 'flex-start', md: 'center' },
          justifyContent: 'space-between',
          maxWidth: { sm: '100%', md: '1700px' },
          pt: 1.5,
        }}
        spacing={2}
      >
        <Typography component="h2" variant="h6" sx={{ mb: 2 }}>
          Dashboard Overview
        </Typography>
        <Stack direction="row" sx={{ gap: 1 }}>
          <CustomDatePicker />
        </Stack>
      </Stack>
      <br />
      <Grid
        container
        spacing={2}
        columns={12}
        sx={{ mb: (theme) => theme.spacing(2) }}
      >
        <Grid size={{ xs: 12, md: 6 }}>
          <OrderAmountByCategoriesChart />
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <OrderValueByCategoriesChart />
        </Grid>
      </Grid>
      <Typography component="h2" variant="h6" sx={{ mb: 2 }}>
        Stock Details
      </Typography>
      <Grid container spacing={2} columns={12}>
        <Grid size={{ xs: 12, lg: 9 }}>
          <CustomizedDataGrid />
        </Grid>
        <Grid size={{ xs: 12, lg: 3 }}>
          <Stack gap={2} direction={{ xs: 'column', sm: 'row', lg: 'column' }}>
            <ChartStockByStatus />
          </Stack>
        </Grid>
      </Grid>
      <Copyright sx={{ my: 4 }} />
    </Box>
  );
}
