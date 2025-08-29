import * as React from 'react';
import {
  Box,
  Card,
  CardHeader,
  CardContent,
  Typography,
  Button,
  Stack,
  CssBaseline,
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import AppTheme from '../shared-theme/AppTheme';

export default function LogoutPage(props) {
  const navigate = useNavigate();

  const handleConfirmLogout = () => {
    navigate('/login');
  };

  const handleCancel = () => {
    navigate(-1);
  };

  return (
    <AppTheme {...props}>
      <CssBaseline enableColorScheme />
      <Box
        sx={{
          minHeight: '100vh',
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'center',
          p: 2,
        }}
      >
        <Card
          sx={{
            maxWidth: 400,
            width: '100%',
            flex: 1,
            display: 'flex',
            flexDirection: 'column',
          }}
        >
          <CardHeader title="Confirm Logout" />
          <CardContent>
            <Typography variant="body1" gutterBottom>
              Are you sure log out?
            </Typography>
            <Stack spacing={2} direction="row" justifyContent="flex-end" mt={2}>
              <Button variant="outlined" onClick={handleCancel}>
                Cancel
              </Button>
              <Button variant="contained" color="error" onClick={handleConfirmLogout}>
                Log out
              </Button>
            </Stack>
          </CardContent>
        </Card>
      </Box>
    </AppTheme>
  );
}
