import * as React from 'react';
import {
  Box, Typography, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, Paper, Chip, Stack, Button,
  Select, MenuItem, FormControl, InputLabel, Dialog,
  DialogTitle, DialogContent, DialogActions, TextField
} from '@mui/material';

const mockOrders = [
  {
    id: 1001,
    address: 'Beijing',
    create_at: '2025-08-20T10:00:00Z',
    update_at: '2025-08-21T11:00:00Z',
    total_amount: 350,
    status: 'COMPLETED',
    items: [
      { id: 1, sku: 'TSH-001', quantity: 2, unit_price: 120 },
    ]
  },
  {
    id: 1002,
    address: 'Shanghai',
    create_at: '2025-08-21T12:30:00Z',
    update_at: '2025-08-22T14:00:00Z',
    total_amount: 120,
    status: 'IN_PROGRESS',
    items: [
      { id: 2, sku: 'CAP-002', quantity: 1, unit_price: 120 },
    ]
  },
  {
    id: 1003,
    address: 'Shenzhen',
    create_at: '2025-08-22T15:45:00Z',
    update_at: '2025-08-22T15:45:00Z',
    total_amount: 980,
    status: 'NOT_STARTED',
    items: []
  },
];

const statusMap = {
  NOT_STARTED: { label: 'Not Started', color: 'default' },
  IN_PROGRESS: { label: 'In Progress', color: 'warning' },
  COMPLETED: { label: 'Completed', color: 'success' },
};

export default function OrderPage() {
  const [statusFilter, setStatusFilter] = React.useState('All');
  const [openDialog, setOpenDialog] = React.useState(false);
  const [newOrder, setNewOrder] = React.useState({
    address: '',
    status: 'NOT_STARTED',
  });

  const filteredOrders =
    statusFilter === 'All'
      ? mockOrders
      : mockOrders.filter((order) => order.status === statusFilter);

  const handleOpenDialog = () => setOpenDialog(true);
  const handleCloseDialog = () => {
    setOpenDialog(false);
    setNewOrder({ address: '', status: 'NOT_STARTED' });
  };

  const handleSubmit = () => {
    const newOrderData = {
      ...newOrder,
      create_at: new Date().toISOString(),
      update_at: new Date().toISOString(),
      items: [], //暂不填写商品项
    };
    console.log('新订单提交：', newOrderData);
    handleCloseDialog();
  };

  return (
    <Box sx={{ p: 3 }}>
      <Stack direction="row" justifyContent="space-between" alignItems="center" mb={2}>
        <Typography variant="h5">Order List</Typography>
        <Stack direction="row" spacing={2}>
          <FormControl size="small">
            <InputLabel>Status</InputLabel>
            <Select
              value={statusFilter}
              label="Status"
              onChange={(e) => setStatusFilter(e.target.value)}
              sx={{ width: 160 }}
            >
              <MenuItem value="All">All</MenuItem>
              {Object.keys(statusMap).map((key) => (
                <MenuItem key={key} value={key}>
                  {statusMap[key].label}
                </MenuItem>
              ))}
            </Select>
          </FormControl>
          <Button variant="contained" onClick={handleOpenDialog}>
            + New Order
          </Button>
        </Stack>
      </Stack>

      <TableContainer component={Paper}>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Order ID</TableCell>
              <TableCell>Address</TableCell>
              <TableCell>Created At</TableCell>
              <TableCell>Total Amount</TableCell>
              <TableCell>Status</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {filteredOrders.map((order) => (
              <TableRow key={order.id}>
                <TableCell>{order.id}</TableCell>
                <TableCell>{order.address}</TableCell>
                <TableCell>{new Date(order.create_at).toLocaleString()}</TableCell>
                <TableCell>¥{order.total_amount}</TableCell>
                <TableCell>
                  <Chip
                    label={statusMap[order.status]?.label}
                    color={statusMap[order.status]?.color}
                    size="small"
                  />
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>


      <Dialog open={openDialog} onClose={handleCloseDialog}>
        <DialogTitle>Create New Order</DialogTitle>
        <DialogContent sx={{ pt: 1 }}>
          <Stack spacing={2} sx={{ mt: 1, minWidth: '300px' }}>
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
