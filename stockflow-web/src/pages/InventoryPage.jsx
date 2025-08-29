import * as React from 'react';
import {
  Box,
  Card,
  CardHeader,
  CardContent,
  Button,
  IconButton,
  Tooltip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Stack,
  CssBaseline,
} from '@mui/material';
import { DataGrid, GridToolbar } from '@mui/x-data-grid';
import AddOutlinedIcon from '@mui/icons-material/AddOutlined';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import CircleIcon from '@mui/icons-material/Circle';
import AppTheme from '../shared-theme/AppTheme';

const STATUS_COLOR = {
  ADEQUATE: 'success.main',
  NORMAL: 'warning.main',
  SHORTAGE: 'error.main',
};
const STATUS_LABEL = {
  ADEQUATE: 'Adequate',
  NORMAL: 'Normal',
  SHORTAGE: 'Shortage',
};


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

export default function InventoryPage(props) {
  const [rows, setRows] = React.useState(initialInventory);
  const [editOpen, setEditOpen] = React.useState(false);
  const [editModel, setEditModel] = React.useState({});


  const handleCreate = () => {
    setEditModel({
      sku: '',
      product_name: '',
      status: 'NORMAL',
      quantity: 0,
      provider_name: '',
      daily_sales_volume: 0,
    });
    setEditOpen(true);
  };

  const handleEdit = (row) => {
    setEditModel({ ...row });
    setEditOpen(true);
  };

  const handleDelete = (sku) => {
    setRows((prev) => prev.filter((r) => r.sku !== sku));
  };

  const handleSave = () => {
    setRows((prev) => {
      const exists = prev.find((r) => r.sku === editModel.sku);
      if (exists) {
        return prev.map((r) => (r.sku === editModel.sku ? editModel : r));
      }
      return [editModel, ...prev];
    });
    setEditOpen(false);
  };

  const columns = [
    { field: 'sku', headerName: 'SKU', flex: 1, minWidth: 140 },
    { field: 'product_name', headerName: 'Product Name', flex: 1.5, minWidth: 200 },
    {
      field: 'status',
      headerName: 'Status',
      flex: 1,
      minWidth: 140,
      renderCell: (params) => (
        <Stack direction="row" alignItems="center" spacing={1}>
          <CircleIcon sx={{ fontSize: 12, color: STATUS_COLOR[params.value] }} />
          {STATUS_LABEL[params.value]}
        </Stack>
      ),
    },
    { field: 'quantity', headerName: 'Inventory Qty', type: 'number', flex: 1, minWidth: 120 },
    { field: 'provider_name', headerName: 'Provider', flex: 1, minWidth: 160 },
    { field: 'daily_sales_volume', headerName: 'Daily Sales', type: 'number', flex: 1, minWidth: 120 },
    {
      field: 'actions',
      headerName: 'Actions',
      sortable: false,
      filterable: false,
      minWidth: 120,
      renderCell: (params) => (
        <Stack direction="row" spacing={1}>
          <Tooltip title="Edit">
            <IconButton size="small" onClick={() => handleEdit(params.row)}>
              <EditOutlinedIcon />
            </IconButton>
          </Tooltip>
          <Tooltip title="Delete">
            <IconButton size="small" color="error" onClick={() => handleDelete(params.row.sku)}>
              <DeleteOutlineIcon />
            </IconButton>
          </Tooltip>
        </Stack>
      ),
    },
  ];

  return (
    <AppTheme {...props}>
      <CssBaseline enableColorScheme />
      <Card sx={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
        <CardHeader
          title="Inventory"
          action={
            <Button
              variant="contained"
              startIcon={<AddOutlinedIcon />}
              onClick={handleCreate}
            >
              Create
            </Button>
          }
        />
        <CardContent sx={{ flex: 1, display: 'flex' }}>
          <Box sx={{ flex: 1, width: '100%' }}>
            <DataGrid
              rows={rows}
              columns={columns}
              getRowId={(r) => r.sku}
              disableRowSelectionOnClick
              pageSizeOptions={[5, 10, 25]}
              initialState={{
                pagination: { paginationModel: { pageSize: 10 } },
              }}
              slots={{ toolbar: GridToolbar }}
              slotProps={{
                toolbar: { showQuickFilter: true, quickFilterProps: { debounceMs: 300 } },
              }}
              sx={{ width: '100%', flex: 1 }}
            />
          </Box>
        </CardContent>


        <Dialog
          open={editOpen}
          onClose={() => setEditOpen(false)}
          maxWidth="sm"
          fullWidth
        >
          <DialogTitle>{editModel?.sku ? 'Edit Item' : 'New Item'}</DialogTitle>
          <DialogContent>
            <Stack spacing={2} sx={{ mt: 1 }}>
              <TextField
                label="SKU"
                value={editModel.sku}
                onChange={(e) => setEditModel({ ...editModel, sku: e.target.value })}
              />
              <TextField
                label="Product Name"
                value={editModel.product_name}
                onChange={(e) =>
                  setEditModel({ ...editModel, product_name: e.target.value })
                }
              />
              <TextField
                label="Status"
                value={editModel.status}
                onChange={(e) =>
                  setEditModel({ ...editModel, status: e.target.value })
                }
              />
              <TextField
                label="Quantity"
                type="number"
                value={editModel.quantity}
                onChange={(e) =>
                  setEditModel({ ...editModel, quantity: Number(e.target.value) })
                }
              />
              <TextField
                label="Provider"
                value={editModel.provider_name}
                onChange={(e) =>
                  setEditModel({ ...editModel, provider_name: e.target.value })
                }
              />
              <TextField
                label="Daily Sales"
                type="number"
                value={editModel.daily_sales_volume}
                onChange={(e) =>
                  setEditModel({
                    ...editModel,
                    daily_sales_volume: Number(e.target.value),
                  })
                }
              />
            </Stack>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setEditOpen(false)}>Cancel</Button>
            <Button variant="contained" onClick={handleSave}>
              Save
            </Button>
          </DialogActions>
        </Dialog>
      </Card>
    </AppTheme>
  );
}
