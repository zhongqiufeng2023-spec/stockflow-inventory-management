import * as React from 'react';
import { DataGrid } from '@mui/x-data-grid';
import Chip from '@mui/material/Chip';
import { SparkLineChart } from '@mui/x-charts/SparkLineChart';
import { fetchStockStatus } from '../data/dashboard_server';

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
    adequate: 'success',
    normal: 'warning',
    shortage: 'error',
  };

  const labels = {
    adequate: 'Adequate',
    normal: 'Normal',
    shortage: 'Shortage',
  };

  return <Chip label={labels[status] || status} color={colors[status] || 'default'} size="small" />;
}

export const columns = [
  { field: 'id', headerName: 'ID', flex: 1.5, minWidth: 50 },
  { field: 'productName', headerName: 'Product Name', flex: 1.5, minWidth: 100 },
  {
    field: 'category',
    headerName: 'Category',
    flex: 1,
    minWidth: 100,
  },
  {
    field: 'status',
    headerName: 'Status',
    flex: 1,
    minWidth: 80,
    renderCell: (params) => renderStatus(params.value),
  },
  {
    field: 'stockAmount',
    headerName: 'Stock Amount',
    headerAlign: 'right',
    align: 'right',
    flex: 1,
    minWidth: 50,
  },
];

// Default rows - will be replaced by real data
export const defaultRows = [];


export default function CustomizedDataGrid() {
  const [rows, setRows] = React.useState(defaultRows);
  const [loading, setLoading] = React.useState(true);

  const fetchData = React.useCallback(async () => {
    const tenantId = sessionStorage.getItem('stockflow_tenant_id');
    if (!tenantId) {
      setRows(defaultRows);
      setLoading(false);
      return;
    }
    
    try {
      setLoading(true);
      const resp = await fetchStockStatus();
      console.log('[CustomizedDataGrid] Received response:', resp);
      
      const stockItems = resp?.items || [];
      const gridRows = stockItems.map(item => ({
        id: item.id,
        productName: item.productName,
        category: item.category,
        status: item.status,
        stockAmount: item.stockAmount,
      }));
      
      setRows(gridRows);
    } catch (error) {
      console.error('Failed to fetch stock status:', error);
      setRows(defaultRows);
    } finally {
      setLoading(false);
    }
  }, []);

  React.useEffect(() => {
    fetchData();
  }, [fetchData]);

  React.useEffect(() => {
    const onAuthChange = () => {
      fetchData();
    };
    window.addEventListener('tenant:change', onAuthChange);
    window.addEventListener('auth:change', onAuthChange);
    return () => {
      window.removeEventListener('tenant:change', onAuthChange);
      window.removeEventListener('auth:change', onAuthChange);
    };
  }, [fetchData]);

  return (
    <DataGrid
      rows={rows}
      columns={columns.map(c => ({ ...c, align: 'left', headerAlign: 'left' }))}
      loading={loading}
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
