import * as React from 'react';
import {
  Box, Typography, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, Paper, Chip, TextField, Stack,
  IconButton, Dialog, DialogTitle, DialogContent, DialogActions, Button
} from '@mui/material';
import EditIcon from '@mui/icons-material/Edit';

const initialInventory = [
  {
    sku: 'TSH-A01-BLK-M',
    product_name: 'Classic Tee · Black · M',
    status: 'ADEQUATE',  
    quantity: 420,
    provider_name: 'Apex Apparel',
    daily_sales_volume: 42,
  },
  {
    sku: 'SOCK-LOWCUT-WHT-L',
    product_name: 'Low-Cut Socks · White · L',
    status: 'NORMAL',
    quantity: 85,
    provider_name: 'Apex Apparel',
    daily_sales_volume: 12,
  },
  {
    sku: 'MUG-420-SS',
    product_name: 'Stainless Mug · 420ml',
    status: 'SHORTAGE',
    quantity: 12,
    provider_name: 'Pacific Houseware',
    daily_sales_volume: 18,
  },
];

const statusColor = {
  ADEQUATE: 'success',
  NORMAL: 'warning',
  SHORTAGE: 'error',
};

const statusLabel = {
  ADEQUATE: 'Adequate',
  NORMAL: 'Normal',
  SHORTAGE: 'Shortage',
};

export default function InventoryPage() {
  const [inventory, setInventory] = React.useState(initialInventory);
  const [searchTerm, setSearchTerm] = React.useState('');
  const [editingItem, setEditingItem] = React.useState(null);
  const [editQuantity, setEditQuantity] = React.useState('');

  
  const filteredInventory = inventory.filter((item) =>
    item.sku.toLowerCase().includes(searchTerm.toLowerCase()) ||
    item.product_name.toLowerCase().includes(searchTerm.toLowerCase())
  );

  const handleEditClick = (item) => {
    setEditingItem(item);
    setEditQuantity(item.quantity);
  };

  const handleEditSave = () => {
    setInventory((prev) =>
      prev.map((item) =>
        item.sku === editingItem.sku ? { ...item, quantity: Number(editQuantity) } : item
      )
    );
    setEditingItem(null);
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom>
        Inventory Overview
      </Typography>

      <Stack direction="row" spacing={2} sx={{ mb: 2 }}>
        <TextField
          label="Search by SKU or Name"
          variant="outlined"
          size="small"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          sx={{ width: 300 }}
        />
      </Stack>

      <TableContainer component={Paper}>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>SKU</TableCell>
              <TableCell>Product Name</TableCell>
              <TableCell>Status</TableCell>
              <TableCell>Inventory Quantity</TableCell>
              <TableCell>Provider</TableCell>
              <TableCell>Daily Sales</TableCell>
              <TableCell align="center">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {filteredInventory.map((item) => (
              <TableRow key={item.sku}>
                <TableCell>{item.sku}</TableCell>
                <TableCell>{item.product_name}</TableCell>
                <TableCell>
                  <Chip
                    label={statusLabel[item.status]}
                    color={statusColor[item.status]}
                    size="small"
                  />
                </TableCell>
                <TableCell>{item.quantity}</TableCell>
                <TableCell>{item.provider_name}</TableCell>
                <TableCell>{item.daily_sales_volume}</TableCell>
                <TableCell align="center">
                  <IconButton onClick={() => handleEditClick(item)} size="small">
                    <EditIcon fontSize="small" />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

     
      <Dialog open={!!editingItem} onClose={() => setEditingItem(null)}>
        <DialogTitle>Edit Inventory Quantity</DialogTitle>
        <DialogContent>
          <TextField
            label="Quantity"
            type="number"
            fullWidth
            size="small"
            sx={{ mt: 1 }}
            value={editQuantity}
            onChange={(e) => setEditQuantity(e.target.value)}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setEditingItem(null)}>Cancel</Button>
          <Button onClick={handleEditSave} variant="contained">
            Save
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
