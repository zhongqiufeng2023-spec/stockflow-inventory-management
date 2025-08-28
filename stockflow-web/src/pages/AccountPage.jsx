import * as React from 'react';
import {
  Box,
  Typography,
  TextField,
  Stack,
  Paper,
  Button,
} from '@mui/material';

export default function AccountPage() {
  const [name, setName] = React.useState('Riley Carter');
  const [email, setEmail] = React.useState('riley@email.com');
  const [phone, setPhone] = React.useState('123-456-7890');

  const handleSave = () => {
    console.log('Saving user info:', { name, email, phone });
    //调用API更新信息
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom>
        My Account
      </Typography>

      <Paper sx={{ p: 3, maxWidth: 500 }}>
        <Stack spacing={2}>
          <TextField
            label="Full Name"
            fullWidth
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
          <TextField
            label="Email"
            fullWidth
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
          <TextField
            label="Phone Number"
            fullWidth
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
          />
          <Button variant="contained" onClick={handleSave}>
            Save Changes
          </Button>
        </Stack>
      </Paper>
    </Box>
  );
}
