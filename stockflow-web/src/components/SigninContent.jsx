import * as React from 'react';
import Box from '@mui/material/Box';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import Inventory2RoundedIcon from '@mui/icons-material/Inventory2Rounded';
import HealthAndSafetyRoundedIcon from '@mui/icons-material/HealthAndSafetyRounded';
import ThumbUpAltRoundedIcon from '@mui/icons-material/ThumbUpAltRounded';
import ElectricalServicesRoundedIcon from '@mui/icons-material/ElectricalServicesRounded';

const items = [
  {
    icon: <Inventory2RoundedIcon sx={{ color: 'text.secondary' }} />,
    title: 'Real-time inventory control',
    description:
      'Inbound/outbound, transfers, and stocktakes sync in seconds with smart low-stock alerts; supports multi-warehouse and multi-store.',
  },
  {
    icon: <HealthAndSafetyRoundedIcon sx={{ color: 'text.secondary' }} />,
    title: 'Secure & reliable',
    description:
      'Database with schema-level multi-tenant isolation, role-based access control, automatic backups, and full audit trails.',
  },
  {
    icon: <ThumbUpAltRoundedIcon sx={{ color: 'text.secondary' }} />,
    title: 'Effortless to use',
    description:
      'Admin signup gets a workspace ready instantly. Invite teammates in one click; barcode/QR operations, Excel bulk import, and mobile-friendly UI.',
  },
  {
    icon: <ElectricalServicesRoundedIcon sx={{ color: 'text.secondary' }} />,
    title: 'Flexible integrations',
    description:
      'Open API & webhooks to connect e-commerce, accounting, and logistics. Built-in support for SKUs, batch/serial numbers, and expiry tracking.',
  },
];

export default function Content() {
  return (
    <Stack
      sx={{ flexDirection: 'column', alignSelf: 'center', gap: 4, maxWidth: 450 }}
    >
      <Box sx={{ display: { xs: 'none', md: 'flex' } }}>
        <Typography
          component="h1"
          variant="h4"
          sx={{ width: '100%', fontSize: 'clamp(2rem, 10vw, 2.15rem)' }}
        >
          StockFlow
        </Typography>
      </Box>
      {items.map((item, index) => (
        <Stack key={index} direction="row" sx={{ gap: 2 }}>
          {item.icon}
          <div>
            <Typography gutterBottom sx={{ fontWeight: 'medium' }}>
              {item.title}
            </Typography>
            <Typography variant="body2" sx={{ color: 'text.secondary' }}>
              {item.description}
            </Typography>
          </div>
        </Stack>
      ))}
    </Stack>
  );
}
