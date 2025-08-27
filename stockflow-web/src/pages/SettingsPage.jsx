import React from 'react';
import {
  Box,
  Typography,
  FormControl,
  InputLabel,
  MenuItem,
  Select,
  Paper,
  Stack,
} from '@mui/material';

export default function SettingsPage() {
  const [language, setLanguage] = React.useState('en');
  const [timezone, setTimezone] = React.useState('Asia/Shanghai');
  const [dateFormat, setDateFormat] = React.useState('YYYY-MM-DD');

  const handleChange = (setter) => (event) => {
    setter(event.target.value);
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom>
        Settings
      </Typography>

      <Paper sx={{ p: 3, maxWidth: 500, mt: 2 }}>
        <Stack spacing={3}>
          <FormControl fullWidth>
            <InputLabel>Language</InputLabel>
            <Select
              value={language}
              label="Language"
              onChange={handleChange(setLanguage)}
            >
              <MenuItem value="en">English</MenuItem>
              <MenuItem value="zh">中文</MenuItem>
            </Select>
          </FormControl>

          <FormControl fullWidth>
            <InputLabel>Time Zone</InputLabel>
            <Select
              value={timezone}
              label="Time Zone"
              onChange={handleChange(setTimezone)}
            >
              <MenuItem value="Asia/Shanghai">Asia/Shanghai (GMT+8)</MenuItem>
              <MenuItem value="Asia/Tokyo">Asia/Tokyo (GMT+9)</MenuItem>
              <MenuItem value="America/New_York">America/New York (GMT-4)</MenuItem>
              <MenuItem value="Europe/London">Europe/London (GMT+0)</MenuItem>
            </Select>
          </FormControl>

          <FormControl fullWidth>
            <InputLabel>Date Format</InputLabel>
            <Select
              value={dateFormat}
              label="Date Format"
              onChange={handleChange(setDateFormat)}
            >
              <MenuItem value="YYYY-MM-DD">YYYY-MM-DD</MenuItem>
              <MenuItem value="DD/MM/YYYY">DD/MM/YYYY</MenuItem>
              <MenuItem value="MM/DD/YYYY">MM/DD/YYYY</MenuItem>
            </Select>
          </FormControl>
        </Stack>
      </Paper>
    </Box>
  );
}
