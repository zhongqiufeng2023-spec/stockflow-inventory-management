import * as React from 'react';
import {
  Box,
  Card,
  CardHeader,
  CardContent,
  Stack,
  TextField,
  Button,
  CssBaseline,
} from '@mui/material';
import AppTheme from '../shared-theme/AppTheme';

export default function AccountPage(props) {
  const [name, setName] = React.useState('Riley Carter');
  const [email, setEmail] = React.useState('riley@email.com');
  const [phone, setPhone] = React.useState('123-456-7890');

  const handleSave = () => {
    console.log('Saving user info:', { name, email, phone });
    //调用API更新
  };

  return (
    <AppTheme {...props}>
      <CssBaseline enableColorScheme />
      <Card sx={{ maxWidth: 600, mx: 'auto', mt: 4, flex: 1, display: 'flex', flexDirection: 'column' }}>
        <CardHeader title="My Account" />
        <CardContent>
          <Stack spacing={3}>
            <TextField
              label="Full Name"
              fullWidth
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
            <TextField
              label="Email"
              fullWidth
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
            <TextField
              label="Phone Number"
              fullWidth
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
            />
            <Box sx={{ display: 'flex', justifyContent: 'flex-end' }}>
              <Button variant="contained" onClick={handleSave}>
                Save Changes
              </Button>
            </Box>
          </Stack>
        </CardContent>
      </Card>
    </AppTheme>
  );
}
