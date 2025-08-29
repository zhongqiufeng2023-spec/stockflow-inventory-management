import * as React from 'react';
import {
  Box,
  Card,
  CardHeader,
  CardContent,
  Stack,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Button,
  CssBaseline,
} from '@mui/material';
import AppTheme from '../shared-theme/AppTheme';

export default function SettingsPage(props) {
  const [language, setLanguage] = React.useState('en');
  const [timezone, setTimezone] = React.useState('Asia/Shanghai');
  const [dateFormat, setDateFormat] = React.useState('YYYY-MM-DD');

  const handleChange = (setter) => (event) => {
    setter(event.target.value);
  };

  const handleSave = () => {
    console.log('Saving settings:', { language, timezone, dateFormat });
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
        <CardHeader title="Settings" />
        <CardContent>
          <Stack spacing={3}>
            <FormControl fullWidth>
              <InputLabel id="lang-label">Language</InputLabel>
              <Select
                labelId="lang-label"
                value={language}
                label="Language"
                onChange={handleChange(setLanguage)}
              >
                <MenuItem value="en">English</MenuItem>
                <MenuItem value="zh">中文</MenuItem>
              </Select>
            </FormControl>

            <FormControl fullWidth>
              <InputLabel id="tz-label">Time Zone</InputLabel>
              <Select
                labelId="tz-label"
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
              <InputLabel id="df-label">Date Format</InputLabel>
              <Select
                labelId="df-label"
                value={dateFormat}
                label="Date Format"
                onChange={handleChange(setDateFormat)}
              >
                <MenuItem value="YYYY-MM-DD">YYYY-MM-DD</MenuItem>
                <MenuItem value="DD/MM/YYYY">DD/MM/YYYY</MenuItem>
                <MenuItem value="MM/DD/YYYY">MM/DD/YYYY</MenuItem>
              </Select>
            </FormControl>

            <Box sx={{ display: 'flex', justifyContent: 'flex-end' }}>
              <Button variant="contained" onClick={handleSave}>
                Save
              </Button>
            </Box>
          </Stack>
        </CardContent>
      </Card>
    </AppTheme>
  );
}
