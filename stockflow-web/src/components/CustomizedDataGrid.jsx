import * as React from 'react';
import { DataGrid } from '@mui/x-data-grid';
import Chip from '@mui/material/Chip';
import { SparkLineChart } from '@mui/x-charts/SparkLineChart';

function getDaysInMonth(month, year) {
  const date = new Date(year, month, 0);
  const monthName = date.toLocaleDateString('en-US', {
    month: 'short',
  });
  const daysInMonth = date.getDate();
  const days = [];
  let i = 1;
  while (days.length < daysInMonth) {
    days.push(`${monthName} ${i}`);
    i += 1;
  }
  return days;
}

function renderSparklineCell(params) {
  const data = getDaysInMonth(4, 2024);
  const { value, colDef } = params;

  if (!value || value.length === 0) {
    return null;
  }

  return (
    <div style={{ display: 'flex', alignItems: 'center', height: '100%' }}>
      <SparkLineChart
        data={value}
        width={colDef.computedWidth || 100}
        height={32}
        plotType="bar"
        showHighlight
        showTooltip
        color="hsl(210, 98%, 42%)"
        xAxis={{
          scaleType: 'band',
          data,
        }}
      />
    </div>
  );
}

function renderStatus(status) {
  const colors = {
    Adequate: 'success',
    Normal: 'default',
    Shortage: 'error',
  };

  return <Chip label={status} color={colors[status]} size="small" />;
}

export const columns = [
  { field: 'sku', headerName: 'SKU', flex: 1.5, minWidth: 50 },
  { field: 'itemName', headerName: 'Item Name', flex: 1.5, minWidth: 100 },
  {
    field: 'status',
    headerName: 'Status',
    flex: 1,
    minWidth: 80,
    renderCell: (params) => renderStatus(params.value),
  },
  {
    field: 'quantity',
    headerName: 'Quantity',
    headerAlign: 'right',
    align: 'right',
    flex: 1,
    minWidth: 50,
  },
  {
    field: 'provider',
    headerName: 'Provider',
    headerAlign: 'right',
    align: 'right',
    flex: 1,
    minWidth: 100,
  },
  {
    field: 'orderDailySales',
    headerName: 'Order Daily Sales',
    flex: 1,
    minWidth: 150,
    renderCell: renderSparklineCell,
  },
];

export const rows = [
  {
    id: 1,
    sku: 'TSH-A01-BLK-M',
    itemName: 'Classic Tee · Black · M',
    status: 'Adequate',
    quantity: 420,
    provider: 'Apex Apparel',
    orderDailySales: [
      12, 14, 10, 9, 11, 13, 15, 16, 14, 12,
      18, 20, 17, 16, 19, 21, 18, 17, 22, 24,
      23, 21, 20, 18, 19, 22, 25, 24, 23, 21
    ],
  },
  {
    id: 2,
    sku: 'SOCK-LOWCUT-WHT-L',
    itemName: 'Low-Cut Socks · White · L',
    status: 'Normal',
    quantity: 85,
    provider: 'Apex Apparel',
    orderDailySales: [
      3, 2, 4, 3, 5, 4, 6, 5, 4, 5,
      6, 7, 8, 7, 9, 10, 9, 8, 11, 12,
      10, 9, 8, 7, 6, 7, 8, 7, 6, 5
    ],
  },
  {
    id: 3,
    sku: 'MUG-420-SS',
    itemName: 'Stainless Mug · 420ml',
    status: 'Shortage',
    quantity: 12,
    provider: 'Pacific Housewares',
    orderDailySales: [
      8, 7, 6, 8, 9, 10, 11, 12, 13, 12,
      14, 16, 15, 14, 15, 17, 18, 16, 17, 19,
      18, 17, 16, 15, 14, 16, 18, 17, 16, 15
    ],
  },
  {
    id: 4,
    sku: 'RICE-5KG-JS',
    itemName: 'Jasmine Rice · 5kg',
    status: 'Adequate',
    quantity: 320,
    provider: 'Golden Grain',
    orderDailySales: [
      20, 18, 19, 17, 18, 20, 22, 23, 21, 20,
      19, 18, 21, 23, 22, 21, 24, 25, 24, 23,
      22, 21, 20, 21, 23, 24, 26, 25, 24, 23
    ],
  },
  {
    id: 5,
    sku: 'USB-C-1M',
    itemName: 'USB-C Cable · 1m',
    status: 'Normal',
    quantity: 140,
    provider: 'ByteWorks',
    orderDailySales: [
      6, 5, 6, 7, 6, 8, 9, 8, 7, 8,
      9, 10, 9, 8, 10, 11, 10, 9, 12, 13,
      12, 11, 10, 9, 10, 11, 12, 11, 10, 9
    ],
  },
];


export default function CustomizedDataGrid() {
  return (
    <DataGrid
      rows={rows}
      columns={columns.map(c => ({ ...c, align: 'left', headerAlign: 'left' }))}
      getRowClassName={(params) =>
        params.indexRelativeToCurrentPage % 2 === 0 ? 'even' : 'odd'
      }
      sx={{
        '& .MuiDataGrid-columnHeader, & .MuiDataGrid-cell': { justifyContent: 'flex-start' },
      }}
      initialState={{
        pagination: { paginationModel: { pageSize: 20 } },
      }}
      pageSizeOptions={[10, 20, 50]}
      disableColumnResize
      density="compact"
      slotProps={{
        filterPanel: {
          filterFormProps: {
            logicOperatorInputProps: {
              variant: 'outlined',
              size: 'small',
            },
            columnInputProps: {
              variant: 'outlined',
              size: 'small',
              sx: { mt: 'auto' },
            },
            operatorInputProps: {
              variant: 'outlined',
              size: 'small',
              sx: { mt: 'auto' },
            },
            valueInputProps: {
              InputComponentProps: {
                variant: 'outlined',
                size: 'small',
              },
            },
          },
        },
      }}
    />
  );
}
