import * as React from 'react';
import {
  Box,
  Card,
  CardHeader,
  CardContent,
  Stack,
  TextField,
  Button,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  CssBaseline,
} from '@mui/material';
import AppTheme from '../shared-theme/AppTheme';

export default function AddAccountPage(props) {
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
    //替换POST请求
  };

  return (
    <AppTheme {...props}>
      <CssBaseline enableColorScheme />
      <Card
        sx={{
          maxWidth: 600,
          mx: 'auto',
          mt: 4,
          flex: 1,
          display: 'flex',
          flexDirection: 'column',
        }}
      >
        <CardHeader title="Add Another Account" />
        <CardContent>
          <Box component="form" onSubmit={handleSubmit}>
            <Stack spacing={3}>
              <TextField
                label="Full Name"
                placeholder="e.g., Li Si"
                fullWidth
                value={form.name}
                onChange={handleChange('name')}
              />
              <TextField
                label="Email"
                type="email"
                placeholder="lisi@email.com"
                fullWidth
                value={form.email}
                onChange={handleChange('email')}
              />
              <FormControl fullWidth>
                <InputLabel id="role-label">Role</InputLabel>
                <Select
                  labelId="role-label"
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
                <InputLabel id="permission-label">Permission</InputLabel>
                <Select
                  labelId="permission-label"
                  value={form.permission}
                  label="Permission"
                  onChange={handleChange('permission')}
                >
                  <MenuItem value="Admin">Admin</MenuItem>
                  <MenuItem value="Editor">Editor</MenuItem>
                  <MenuItem value="Viewer">Viewer</MenuItem>
                </Select>
              </FormControl>
              <Box sx={{ display: 'flex', justifyContent: 'flex-end' }}>
                <Button type="submit" variant="contained">
                  Add Account
                </Button>
              </Box>
            </Stack>
          </Box>
        </CardContent>
      </Card>
    </AppTheme>
  );
}
