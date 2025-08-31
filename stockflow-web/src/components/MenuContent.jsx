import * as React from 'react';
import List from '@mui/material/List';
import ListItem from '@mui/material/ListItem';
import ListItemButton from '@mui/material/ListItemButton';
import ListItemIcon from '@mui/material/ListItemIcon';
import ListItemText from '@mui/material/ListItemText';
import Stack from '@mui/material/Stack';
import Inventory2RoundedIcon from '@mui/icons-material/Inventory2Rounded';
import AnalyticsRoundedIcon from '@mui/icons-material/AnalyticsRounded';
import PeopleRoundedIcon from '@mui/icons-material/PeopleRounded';
import InventoryRoundedIcon from '@mui/icons-material/InventoryRounded';
import SettingsRoundedIcon from '@mui/icons-material/SettingsRounded';
import InfoRoundedIcon from '@mui/icons-material/InfoRounded';
import HelpRoundedIcon from '@mui/icons-material/HelpRounded';
import SellRoundedIcon from '@mui/icons-material/SellRounded';
import { Link as RouterLink, useLocation, matchPath } from 'react-router-dom';

const items = [
  { key: 'dashboard', text: 'Dashboard', to: '/home', exact: true, group: 'main', icon: <AnalyticsRoundedIcon /> },
  { key: 'product', text: 'Product', to: '/home/product', group: 'main', icon: <SellRoundedIcon /> },
  { key: 'inventory', text: 'Inventory', to: '/home/inventory', group: 'main', icon: <Inventory2RoundedIcon /> },
  { key: 'order', text: 'Order', to: '/home/order', group: 'main', icon: <InventoryRoundedIcon /> },
  { key: 'team', text: 'Team', to: '/home/team', group: 'main', icon: <PeopleRoundedIcon /> },

  { key: 'settings', text: 'Settings', to: '/home/settings', group: 'secondary', icon: <SettingsRoundedIcon /> },
  { key: 'about', text: 'About', to: '/home/about', group: 'secondary', icon: <InfoRoundedIcon /> },
  { key: 'feedback', text: 'Feedback', to: '/home/feedback', group: 'secondary', icon: <HelpRoundedIcon /> },
];

export default function MenuContent({ onNavigate }) {
  const { pathname } = useLocation();

  const selectedKey = React.useMemo(() => {
    const matched = items.filter(it =>
      matchPath({ path: it.to, end: !!it.exact }, pathname)
    );

    matched.sort((a, b) => b.to.length - a.to.length);
    return matched[0]?.key ?? null;
  }, [pathname]);

  const renderList = group => (
    <List dense>
      {items.filter(i => i.group === group).map(item => (
        <ListItem key={item.key} disablePadding sx={{ display: 'block' }}>
          <ListItemButton
            component={RouterLink}
            to={item.to}
            onClick={onNavigate}
            selected={item.key === selectedKey}
            sx={{
              '&.Mui-selected': { bgcolor: 'action.selected' },
              '&.Mui-selected:hover': { bgcolor: 'action.selected' },
            }}
          >
            <ListItemIcon>{item.icon}</ListItemIcon>
            <ListItemText primary={item.text} />
          </ListItemButton>
        </ListItem>
      ))}
    </List>
  );

  return (
    <Stack sx={{ flexGrow: 1, p: 1, justifyContent: 'space-between' }}>
      {renderList('main')}
      {renderList('secondary')}
    </Stack>
  );
}
