import * as React from 'react';
import { Box, Typography, Button, Stack, Paper } from '@mui/material';
import { useNavigate } from 'react-router-dom';

export default function LogoutPage() {
  const navigate = useNavigate();

  const handleConfirmLogout = () => {
    
    navigate('/login'); 
  };

  const handleCancel = () => {
    navigate(-1); 
  };

  return (
    <Box sx={{ minHeight: '100vh', display: 'flex', justifyContent: 'center', alignItems: 'center', p: 2 }}>
      <Paper elevation={3} sx={{ p: 4, maxWidth: 400, width: '100%' }}>
        <Typography variant="h6" gutterBottom>
          Are you sure you want to log out?
        </Typography>
        <Stack spacing={2} direction="row" justifyContent="flex-end" mt={2}>
          <Button variant="outlined" onClick={handleCancel}>
            Cancel
          </Button>
          <Button variant="contained" color="error" onClick={handleConfirmLogout}>
            Log out
          </Button>
        </Stack>
      </Paper>
    </Box>
  );
}
