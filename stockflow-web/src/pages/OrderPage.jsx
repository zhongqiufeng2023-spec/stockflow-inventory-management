import * as React from 'react';
import {
  Box,
  Card,
  CardHeader,
  CardContent,
  Button,
  Stack,
  IconButton,
  Tooltip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  CssBaseline,
} from '@mui/material';
import { DataGrid } from '@mui/x-data-grid';
import AddOutlinedIcon from '@mui/icons-material/AddOutlined';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import CircleIcon from '@mui/icons-material/Circle';
import AppTheme from '../shared-theme/AppTheme';

const statusMap = {
  NOT_STARTED: { label: 'Not Started', color: 'default', dot: 'text.disabled' },
  IN_PROGRESS: { label: 'In Progress', color: 'warning', dot: 'warning.main' },
  COMPLETED: { label: 'Completed', color: 'success', dot: 'success.main' },
};

const mockOrders = [
  {
    id: 1001,
    address: 'Beijing',
    create_at: '2025-08-20T10:00:00Z',
    update_at: '2025-08-21T11:00:00Z',
    total_amount: 350,
    status: 'COMPLETED',
    items: [{ id: 1, sku: 'TSH-001', quantity: 2, unit_price: 120 }],
  },
  {
    id: 1002,
    address: 'Shanghai',
    create_at: '2025-08-21T12:30:00Z',
    update_at: '2025-08-22T14:00:00Z',
    total_amount: 120,
    status: 'IN_PROGRESS',
    items: [{ id: 2, sku: 'CAP-002', quantity: 1, unit_price: 120 }],
  },
  {
    id: 1003,
    address: 'Shenzhen',
    create_at: '2025-08-22T15:45:00Z',
    update_at: '2025-08-22T15:45:00Z',
    total_amount: 980,
    status: 'NOT_STARTED',
    items: [],
  },
];

export default function OrderPage(props) {
  const [orders, setOrders] = React.useState(mockOrders);
  const [statusFilter, setStatusFilter] = React.useState('All');
  const [openDialog, setOpenDialog] = React.useState(false);
  const [newOrder, setNewOrder] = React.useState({
    address: '',
    status: 'NOT_STARTED',
  });

  const filteredOrders =
    statusFilter === 'All'
      ? orders
      : orders.filter((order) => order.status === statusFilter);

  const handleOpenDialog = () => setOpenDialog(true);
  const handleCloseDialog = () => {
    setOpenDialog(false);
    setNewOrder({ address: '', status: 'NOT_STARTED' });
  };

  const handleSubmit = () => {
    const newOrderData = {
      id: Date.now(),
      ...newOrder,
      create_at: new Date().toISOString(),
      update_at: new Date().toISOString(),
      total_amount: 0,
      items: [],
    };
    setOrders((prev) => [newOrderData, ...prev]);
    handleCloseDialog();
  };

  const handleDelete = (id) => {
    setOrders((prev) => prev.filter((o) => o.id !== id));
  };

  const columns = [
    { field: 'id', headerName: 'Order ID', flex: 1, minWidth: 100 },
    { field: 'address', headerName: 'Address', flex: 1, minWidth: 120 },
    {
      field: 'create_at',
      headerName: 'Created At',
      flex: 1.2,
      minWidth: 160,
      valueFormatter: (params) =>
        new Date(params.value).toLocaleString(),
    },
    {
      field: 'total_amount',
      headerName: 'Total Amount',
      flex: 1,
      minWidth: 120,
      valueFormatter: (params) => `¥${params.value}`,
    },
    {
      field: 'status',
      headerName: 'Status',
      flex: 1,
      minWidth: 140,
      renderCell: (params) => {
        const map = statusMap[params.value];
        return (
          <Stack direction="row" alignItems="center" spacing={1}>
            <CircleIcon sx={{ fontSize: 12, color: map?.dot }} />
            {map?.label}
          </Stack>
        );
      },
    },
    {
      field: 'actions',
      headerName: 'Actions',
      minWidth: 100,
      sortable: false,
      filterable: false,
      renderCell: (params) => (
        <Tooltip title="Delete">
          <IconButton
            size="small"
            color="error"
            onClick={() => handleDelete(params.row.id)}
          >
            <DeleteOutlineIcon />
          </IconButton>
        </Tooltip>
      ),
    },
  ];

  return (
    <AppTheme {...props}>
      <CssBaseline enableColorScheme />
      <Card sx={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
        <CardHeader
          title="Orders"
          action={
            <Stack direction="row" spacing={2} alignItems="center">
              <FormControl size="small" sx={{ minWidth: 160 }}>
                <InputLabel>Status</InputLabel>
                <Select
                  value={statusFilter}
                  label="Status"
                  onChange={(e) => setStatusFilter(e.target.value)}
                >
                  <MenuItem value="All">All</MenuItem>
                  {Object.keys(statusMap).map((key) => (
                    <MenuItem key={key} value={key}>
                      {statusMap[key].label}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
              <Button
                variant="contained"
                startIcon={<AddOutlinedIcon />}
                onClick={handleOpenDialog}
              >
                New Order
              </Button>
            </Stack>
          }
        />
        <CardContent sx={{ flex: 1, display: 'flex' }}>
          <Box sx={{ flex: 1, width: '100%' }}>
            <DataGrid
              rows={filteredOrders}
              columns={columns}
              getRowId={(r) => r.id}
              disableRowSelectionOnClick
              pageSizeOptions={[5, 10, 25]}
              initialState={{
                pagination: { paginationModel: { pageSize: 5 } },
              }}
              sx={{ width: '100%', flex: 1 }}
            />
          </Box>
        </CardContent>

        <Dialog open={openDialog} onClose={handleCloseDialog} maxWidth="sm" fullWidth>
          <DialogTitle>Create New Order</DialogTitle>
          <DialogContent sx={{ pt: 1 }}>
            <Stack spacing={2} sx={{ mt: 1 }}>
              <TextField
                label="Address"
                fullWidth
                size="small"
                value={newOrder.address}
                onChange={(e) =>
                  setNewOrder({ ...newOrder, address: e.target.value })
                }
              />
              <FormControl size="small">
                <InputLabel>Status</InputLabel>
                <Select
                  value={newOrder.status}
                  label="Status"
                  onChange={(e) =>
                    setNewOrder({ ...newOrder, status: e.target.value })
                  }
                >
                  {Object.keys(statusMap).map((key) => (
                    <MenuItem key={key} value={key}>
                      {statusMap[key].label}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
            </Stack>
          </DialogContent>
          <DialogActions>
            <Button onClick={handleCloseDialog}>Cancel</Button>
            <Button onClick={handleSubmit} variant="contained">
              Submit
            </Button>
          </DialogActions>
        </Dialog>
      </Card>
    </AppTheme>
  );
}
