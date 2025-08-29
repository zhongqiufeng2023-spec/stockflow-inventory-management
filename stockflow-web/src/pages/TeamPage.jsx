import * as React from 'react';
import {
  Box,
  Card,
  CardHeader,
  CardContent,
  Stack,
  Avatar,
  Chip,
  IconButton,
  Tooltip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Typography,
  CssBaseline,
} from '@mui/material';
import { DataGrid, GridToolbar } from '@mui/x-data-grid';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import CircleIcon from '@mui/icons-material/Circle';
import AppTheme from '../shared-theme/AppTheme';

const initialTeamMembers = [
  {
    id: 1,
    user: { name: 'Zhang San', email: 'zhangsan@email.com', avatar: 'https://i.pravatar.cc/150?u=1' },
    role: 'OWNER',
    permission: 'Admin',
    tenant: { name: 'StockFlow Team' },
    status: 'Active',
  },
  {
    id: 2,
    user: { name: 'Li Si', email: 'lisi@email.com', avatar: 'https://i.pravatar.cc/150?u=2' },
    role: 'ADMIN',
    permission: 'Editor',
    tenant: { name: 'StockFlow Team' },
    status: 'Active',
  },
  {
    id: 3,
    user: { name: 'Wang Wu', email: 'wangwu@email.com', avatar: 'https://i.pravatar.cc/150?u=3' },
    role: 'MEMBER',
    permission: 'Viewer',
    tenant: { name: 'StockFlow Team' },
    status: 'Inactive',
  },
];

const permissionOptions = ['Admin', 'Editor', 'Viewer'];
const statusDot = { Active: 'success.main', Inactive: 'text.disabled' };
const statusChipColor = { Active: 'success', Inactive: 'default' };

export default function TeamPage(props) {
  const [teamMembers, setTeamMembers] = React.useState(initialTeamMembers);
  const [editingMember, setEditingMember] = React.useState(null);
  const [deletingMember, setDeletingMember] = React.useState(null);
  const [newPermission, setNewPermission] = React.useState('');
  const [statusFilter, setStatusFilter] = React.useState('All');
  const [permissionFilter, setPermissionFilter] = React.useState('All');

  const filtered = React.useMemo(() => {
    return teamMembers.filter((m) => {
      const matchStatus = statusFilter === 'All' || m.status === statusFilter;
      const matchPerm = permissionFilter === 'All' || m.permission === permissionFilter;
      return matchStatus && matchPerm;
    });
  }, [teamMembers, statusFilter, permissionFilter]);

  const handleEditClick = (member) => {
    setEditingMember(member);
    setNewPermission(member.permission);
  };

  const handleSaveEdit = () => {
    setTeamMembers((prev) =>
      prev.map((m) => (m.id === editingMember.id ? { ...m, permission: newPermission } : m)),
    );
    setEditingMember(null);
  };

  const handleDeleteConfirm = () => {
    setTeamMembers((prev) => prev.filter((m) => m.id !== deletingMember.id));
    setDeletingMember(null);
  };

  const columns = [
    {
      field: 'user',
      headerName: 'Member',
      flex: 1.6,
      minWidth: 240,
      sortable: false,
      renderCell: (params) => {
        const u = params.row.user || {};
        return (
          <Stack direction="row" spacing={1} alignItems="center" overflow="hidden">
            <Avatar src={u.avatar} alt={u.name} />
            <Box sx={{ minWidth: 0 }}>
              <Typography fontWeight={500} noWrap>
                {u.name}
              </Typography>
              <Typography variant="body2" color="text.secondary" noWrap>
                {u.email}
              </Typography>
            </Box>
          </Stack>
        );
      },
    },
    { field: 'role', headerName: 'Role', flex: 0.8, minWidth: 120 },
    { field: 'permission', headerName: 'Permission', flex: 0.9, minWidth: 120 },
    {
      field: 'status',
      headerName: 'Status',
      flex: 0.9,
      minWidth: 120,
      renderCell: (params) => (
        <Stack direction="row" spacing={1} alignItems="center">
          <CircleIcon sx={{ fontSize: 12, color: statusDot[params.row.status] }} />
          <Chip
            label={params.row.status}
            size="small"
            color={statusChipColor[params.row.status]}
          />
        </Stack>
      ),
    },
    {
      field: 'tenant',
      headerName: 'Tenant',
      flex: 1,
      minWidth: 140,
      renderCell: (params) => params.row.tenant?.name || '',
    },
    {
      field: 'actions',
      headerName: 'Actions',
      sortable: false,
      filterable: false,
      minWidth: 120,
      renderCell: (params) => (
        <Stack direction="row" spacing={1}>
          <Tooltip title="Edit permission">
            <IconButton size="small" onClick={() => handleEditClick(params.row)}>
              <EditIcon fontSize="small" />
            </IconButton>
          </Tooltip>
          <Tooltip title="Remove member">
            <IconButton size="small" color="error" onClick={() => setDeletingMember(params.row)}>
              <DeleteIcon fontSize="small" />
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
          title="Team Members"
          action={
            <Stack direction="row" spacing={2} alignItems="center">
              <FormControl size="small" sx={{ minWidth: 150 }}>
                <InputLabel>Status</InputLabel>
                <Select
                  value={statusFilter}
                  label="Status"
                  onChange={(e) => setStatusFilter(e.target.value)}
                >
                  <MenuItem value="All">All</MenuItem>
                  <MenuItem value="Active">Active</MenuItem>
                  <MenuItem value="Inactive">Inactive</MenuItem>
                </Select>
              </FormControl>

              <FormControl size="small" sx={{ minWidth: 150 }}>
                <InputLabel>Permission</InputLabel>
                <Select
                  value={permissionFilter}
                  label="Permission"
                  onChange={(e) => setPermissionFilter(e.target.value)}
                >
                  <MenuItem value="All">All</MenuItem>
                  {permissionOptions.map((perm) => (
                    <MenuItem key={perm} value={perm}>
                      {perm}
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
            </Stack>
          }
        />
        <CardContent sx={{ flex: 1, display: 'flex' }}>
          <Box sx={{ flex: 1, width: '100%' }}>
            <DataGrid
              rows={filtered}
              columns={columns}
              getRowId={(r) => r.id}
              disableRowSelectionOnClick
              pageSizeOptions={[5, 10, 25]}
              initialState={{ pagination: { paginationModel: { pageSize: 10 } } }}
              slots={{ toolbar: GridToolbar }}
              slotProps={{ toolbar: { showQuickFilter: true, quickFilterProps: { debounceMs: 300 } } }}
              sx={{ width: '100%', flex: 1 }}
            />
          </Box>
        </CardContent>

        <Dialog open={!!editingMember} onClose={() => setEditingMember(null)} maxWidth="xs" fullWidth>
          <DialogTitle>Edit Member Permission</DialogTitle>
          <DialogContent>
            <FormControl fullWidth size="small" sx={{ mt: 1 }}>
              <InputLabel>Permission</InputLabel>
              <Select
                value={newPermission}
                label="Permission"
                onChange={(e) => setNewPermission(e.target.value)}
              >
                {permissionOptions.map((perm) => (
                  <MenuItem key={perm} value={perm}>
                    {perm}
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setEditingMember(null)}>Cancel</Button>
            <Button variant="contained" onClick={handleSaveEdit}>
              Save
            </Button>
          </DialogActions>
        </Dialog>

        <Dialog open={!!deletingMember} onClose={() => setDeletingMember(null)} maxWidth="xs" fullWidth>
          <DialogTitle>Remove Member</DialogTitle>
          <DialogContent>
            <Typography>
              Are you sure remove <strong>{deletingMember?.user?.name}</strong> from the team?
            </Typography>
          </DialogContent>
          <DialogActions>
            <Button onClick={() => setDeletingMember(null)}>Cancel</Button>
            <Button color="error" variant="contained" onClick={handleDeleteConfirm}>
              Remove
            </Button>
          </DialogActions>
        </Dialog>
      </Card>
    </AppTheme>
  );
}
