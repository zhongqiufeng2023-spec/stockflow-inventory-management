import * as React from 'react';
import {
  Box, Typography, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, Paper, Avatar, Chip, IconButton,
  Dialog, DialogTitle, DialogContent, DialogActions,
  Button, FormControl, InputLabel, Select, MenuItem, Stack
} from '@mui/material';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';

const initialTeamMembers = [
  {
    id: 1,
    user: {
      name: 'Zhang San',
      email: 'zhangsan@email.com',
      avatar: 'https://i.pravatar.cc/150?u=1',
    },
    role: 'OWNER',
    permission: 'Admin',
    tenant: { name: 'StockFlow Team' },
    status: 'Active',
  },
  {
    id: 2,
    user: {
      name: 'Li Si',
      email: 'lisi@email.com',
      avatar: 'https://i.pravatar.cc/150?u=2',
    },
    role: 'ADMIN',
    permission: 'Editor',
    tenant: { name: 'StockFlow Team' },
    status: 'Active',
  },
  {
    id: 3,
    user: {
      name: 'Wang Wu',
      email: 'wangwu@email.com',
      avatar: 'https://i.pravatar.cc/150?u=3',
    },
    role: 'MEMBER',
    permission: 'Viewer',
    tenant: { name: 'StockFlow Team' },
    status: 'Inactive',
  },
];

const statusColor = {
  Active: 'success',
  Inactive: 'default',
};

const permissionOptions = ['Admin', 'Editor', 'Viewer'];

export default function TeamPage() {
  const [teamMembers, setTeamMembers] = React.useState(initialTeamMembers);
  const [editingMember, setEditingMember] = React.useState(null);
  const [deletingMember, setDeletingMember] = React.useState(null);
  const [newPermission, setNewPermission] = React.useState('');
  const [statusFilter, setStatusFilter] = React.useState('All');
  const [permissionFilter, setPermissionFilter] = React.useState('All');

  const filteredMembers = teamMembers.filter((member) => {
    const matchStatus =
      statusFilter === 'All' || member.status === statusFilter;
    const matchPermission =
      permissionFilter === 'All' || member.permission === permissionFilter;
    return matchStatus && matchPermission;
  });

  const handleEditClick = (member) => {
    setEditingMember(member);
    setNewPermission(member.permission);
  };

  const handleSaveEdit = () => {
    setTeamMembers((prev) =>
      prev.map((m) =>
        m.id === editingMember.id ? { ...m, permission: newPermission } : m
      )
    );
    setEditingMember(null);
  };

  const handleDeleteConfirm = () => {
    setTeamMembers((prev) =>
      prev.filter((m) => m.id !== deletingMember.id)
    );
    setDeletingMember(null);
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom>
        Team Members
      </Typography>

      <Stack direction="row" spacing={2} sx={{ mb: 2 }}>
        <FormControl size="small">
          <InputLabel>Status</InputLabel>
          <Select
            value={statusFilter}
            label="Status"
            onChange={(e) => setStatusFilter(e.target.value)}
            sx={{ width: 150 }}
          >
            <MenuItem value="All">All</MenuItem>
            <MenuItem value="Active">Active</MenuItem>
            <MenuItem value="Inactive">Inactive</MenuItem>
          </Select>
        </FormControl>

        <FormControl size="small">
          <InputLabel>Permission</InputLabel>
          <Select
            value={permissionFilter}
            label="Permission"
            onChange={(e) => setPermissionFilter(e.target.value)}
            sx={{ width: 150 }}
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

      <TableContainer component={Paper}>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Member</TableCell>
              <TableCell>Role</TableCell>
              <TableCell>Permission</TableCell>
              <TableCell>Status</TableCell>
              <TableCell>Tenant</TableCell>
              <TableCell align="center">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {filteredMembers.map((member) => (
              <TableRow key={member.id}>
                <TableCell>
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                    <Avatar src={member.user.avatar} alt={member.user.name} />
                    <Box>
                      <Typography fontWeight="medium">{member.user.name}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        {member.user.email}
                      </Typography>
                    </Box>
                  </Box>
                </TableCell>
                <TableCell>{member.role}</TableCell>
                <TableCell>{member.permission}</TableCell>
                <TableCell>
                  <Chip
                    label={member.status}
                    color={statusColor[member.status]}
                    size="small"
                  />
                </TableCell>
                <TableCell>{member.tenant.name}</TableCell>
                <TableCell align="center">
                  <IconButton onClick={() => handleEditClick(member)} size="small">
                    <EditIcon fontSize="small" />
                  </IconButton>
                  <IconButton onClick={() => setDeletingMember(member)} size="small">
                    <DeleteIcon fontSize="small" />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={!!editingMember} onClose={() => setEditingMember(null)}>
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

   
      <Dialog open={!!deletingMember} onClose={() => setDeletingMember(null)}>
        <DialogTitle>Remove Member</DialogTitle>
        <DialogContent>
          <Typography>
            Are you sure remove{' '}
            <strong>{deletingMember?.user.name}</strong> from the team?
          </Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeletingMember(null)}>Cancel</Button>
          <Button color="error" variant="contained" onClick={handleDeleteConfirm}>
            Remove
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}
