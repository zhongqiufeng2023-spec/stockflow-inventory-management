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
  Paper,
} from '@mui/material';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import CircleIcon from '@mui/icons-material/Circle';
import AddOutlinedIcon from '@mui/icons-material/AddOutlined';

const statusMap = {
  NOT_STARTED: { label: 'Not Started', dot: 'grey.500' },
  IN_PROGRESS: { label: 'In Progress', dot: 'warning.main' },
  COMPLETED: { label: 'Completed', dot: 'success.main' },
};

const mockOrders = [
  {
    id: 1001,
    address: 'Beijing',
    create_at: '2025-08-20T10:00:00Z',
    update_at: '2025-08-21T11:00:00Z',
    total_amount: 350,
    status: 'COMPLETED',
  },
  {
    id: 1002,
    address: 'Shanghai',
    create_at: '2025-08-21T12:30:00Z',
    update_at: '2025-08-22T14:00:00Z',
    total_amount: 120,
    status: 'IN_PROGRESS',
  },
  {
    id: 1003,
    address: 'Shenzhen',
    create_at: '2025-08-22T15:45:00Z',
    update_at: '2025-08-22T15:45:00Z',
    total_amount: 980,
    status: 'NOT_STARTED',
  },
];

export default function OrderPage() {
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
    };
    setOrders((prev) => [newOrderData, ...prev]);
    handleCloseDialog();
  };

  const handleDelete = (id) => {
    setOrders((prev) => prev.filter((o) => o.id !== id));
  };

  return (
    <Box sx={{ flex: 1, p: 2, bgcolor: 'grey.50' }}>
      <CssBaseline />
      <Paper sx={{ p: 3, borderRadius: 2, maxWidth: '100%', mx: 'auto' }} elevation={0}>
        <Card sx={{ boxShadow: 'none' }}>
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
          <CardContent>
            <Box sx={{ overflowX: 'auto' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                <thead>
                  <tr>
                    <th style={{ textAlign: 'left', padding: '12px' }}>Order ID</th>
                    <th style={{ textAlign: 'left', padding: '12px' }}>Address</th>
                    <th style={{ textAlign: 'left', padding: '12px' }}>Created At</th>
                    <th style={{ textAlign: 'left', padding: '12px' }}>Total Amount</th>
                    <th style={{ textAlign: 'left', padding: '12px' }}>Status</th>
                    <th style={{ textAlign: 'center', padding: '12px' }}>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredOrders.map((order) => (
                    <tr key={order.id}>
                      <td style={{ padding: '12px' }}>{order.id}</td>
                      <td style={{ padding: '12px' }}>{order.address}</td>
                      <td style={{ padding: '12px' }}>
                        {new Date(order.create_at).toLocaleString()}
                      </td>
                      <td style={{ padding: '12px' }}>¥{order.total_amount}</td>
                      <td style={{ padding: '12px' }}>
                        <Stack direction="row" spacing={1} alignItems="center">
                          <CircleIcon sx={{ fontSize: 12, color: statusMap[order.status]?.dot }} />
                          {statusMap[order.status]?.label}
                        </Stack>
                      </td>
                      <td style={{ textAlign: 'center', padding: '12px' }}>
                        <Tooltip title="Delete">
                          <IconButton
                            size="small"
                            color="error"
                            onClick={() => handleDelete(order.id)}
                          >
                            <DeleteOutlineIcon />
                          </IconButton>
                        </Tooltip>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </Box>
          </CardContent>
        </Card>
      </Paper>

      <Dialog open={openDialog} onClose={handleCloseDialog} maxWidth="sm" fullWidth>
        <DialogTitle>Create New Order</DialogTitle>
        <DialogContent sx={{ pt: 1 }}>
          <Stack spacing={2} sx={{ mt: 1 }}>
            <TextField
              label="Address"
              fullWidth
              size="small"
              value={newOrder.address}
              onChange={(e) => setNewOrder({ ...newOrder, address: e.target.value })}
            />
            <FormControl size="small">
              <InputLabel>Status</InputLabel>
              <Select
                value={newOrder.status}
                label="Status"
                onChange={(e) => setNewOrder({ ...newOrder, status: e.target.value })}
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
    </Box>
  );
}
