import React from 'react';
import {
  Box,
  Typography,
  TextField,
  Button,
  Paper,
  Stack,
  FormControl,
  FormLabel,
  MenuItem,
  Select,
  InputLabel,
} from '@mui/material';

export default function AddAccountPage() {
  const [form, setForm] = React.useState({
    name: '',
    email: '',
    role: '',
    permission: '',
  });

  const handleChange = (field) => (event) => {
    setForm((prev) => ({ ...prev, [field]: event.target.value }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    console.log('Submitted account:', form);
    // TODO: 替换后端POST请求
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom>
        Add Another Account
      </Typography>
      <Paper sx={{ p: 3, mt: 2, maxWidth: 500 }}>
        <form onSubmit={handleSubmit}>
          <Stack spacing={2}>
            <FormControl fullWidth>
              <FormLabel>Name</FormLabel>
              <TextField
                placeholder="e.g., Li Si"
                value={form.name}
                onChange={handleChange('name')}
              />
            </FormControl>
            <FormControl fullWidth>
              <FormLabel>Email</FormLabel>
              <TextField
                type="email"
                placeholder="lisi@email.com"
                value={form.email}
                onChange={handleChange('email')}
              />
            </FormControl>
            <FormControl fullWidth>
              <InputLabel>Role</InputLabel>
              <Select
                value={form.role}
                label="Role"
                onChange={handleChange('role')}
              >
                <MenuItem value="OWNER">Owner</MenuItem>
                <MenuItem value="ADMIN">Admin</MenuItem>
                <MenuItem value="MEMBER">Member</MenuItem>
              </Select>
            </FormControl>
            <FormControl fullWidth>
              <InputLabel>Permission</InputLabel>
              <Select
                value={form.permission}
                label="Permission"
                onChange={handleChange('permission')}
              >
                <MenuItem value="Admin">Admin</MenuItem>
                <MenuItem value="Editor">Editor</MenuItem>
                <MenuItem value="Viewer">Viewer</MenuItem>
              </Select>
            </FormControl>
            <Button type="submit" variant="contained">
              Add Account
            </Button>
          </Stack>
        </form>
      </Paper>
    </Box>
  );
}
