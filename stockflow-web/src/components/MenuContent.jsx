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
import WorkHistoryRoundedIcon from '@mui/icons-material/WorkHistoryRounded';
import ShowChartRoundedIcon from '@mui/icons-material/ShowChartRounded';
import SellRoundedIcon from '@mui/icons-material/SellRounded';
import CorporateFareRoundedIcon from '@mui/icons-material/CorporateFareRounded';
import { Link as RouterLink, useLocation, matchPath } from 'react-router-dom';
import SupportAgentRoundedIcon from '@mui/icons-material/SupportAgentRounded';

const items = [
  { key: 'dashboard', text: 'Dashboard', to: '/home', exact: true, group: 'main', icon: <AnalyticsRoundedIcon /> },
  { key: 'agent', text: 'Agent', to: '/home/agent', group: 'main', icon: <SupportAgentRoundedIcon /> },
  { key: 'product', text: 'Product', to: '/home/product', group: 'main', icon: <SellRoundedIcon /> },
  { key: 'inventory', text: 'Inventory', to: '/home/inventory', group: 'main', icon: <Inventory2RoundedIcon /> },
  { key: 'order', text: 'Order', to: '/home/order', group: 'main', icon: <InventoryRoundedIcon /> },
  { key: 'ledger', text: 'Ledger', to: '/home/ledger', group: 'main', icon: <ShowChartRoundedIcon /> },
  { key: 'history', text: 'History', to: '/home/history', group: 'main', icon: <WorkHistoryRoundedIcon /> },


  { key: 'access', text: 'Access', to: '/home/access', group: 'secondary', icon: <PeopleRoundedIcon /> },
  { key: 'tenant', text: 'Tenant', to: '/home/tenant', group: 'secondary', icon: <CorporateFareRoundedIcon /> },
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
