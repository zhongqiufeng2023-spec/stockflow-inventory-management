import * as React from 'react';
import MenuItem from '@mui/material/MenuItem';
import ListItemText from '@mui/material/ListItemText';
import ListItemIcon from '@mui/material/ListItemIcon';
import ListSubheader from '@mui/material/ListSubheader';
import Select, { selectClasses } from '@mui/material/Select';
import Divider from '@mui/material/Divider';
import AddRoundedIcon from '@mui/icons-material/AddRounded';
import { listMyTenants } from '../data/user_server';
import CircularProgress from '@mui/material/CircularProgress';
import AddTenantDialog from './AddTenantDialog';
import { useTenant } from '../context/TenantContext';

export default function SelectContent() {
  const { tenantId, setTenantId } = useTenant();
  const [tenants, setTenants] = React.useState([]);
  const [loading, setLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const [selectOpen, setSelectOpen] = React.useState(false);

  const [openAdd, setOpenAdd] = React.useState(false);
  const queuedOpenAdd = React.useRef(false);
  const justOpenedRef = React.useRef(false);

  React.useEffect(() => {
    let mounted = true;
    (async () => {
      try {
        setLoading(true);
        setError(null);
        const rows = await listMyTenants();
        if (!mounted) return;
        setTenants(Array.isArray(rows) ? rows : []);
      } catch (e) {
        if (mounted) setError(e);
      } finally {
        if (mounted) setLoading(false);
      }
    })();
    return () => { mounted = false; };
  }, []);

  React.useEffect(() => {
    if (!tenantId && tenants.length > 0) {
      const firstId = String(tenants[0].id);
      setTenantId(firstId);
    }
  }, [tenantId, tenants, setTenantId]);

  const handleChange = (event) => {
    const v = event.target.value;
    if (v === '__add__') { return; }
    setTenantId(v);
  };

  const handleAddClick = (e) => {
    e.stopPropagation();
    queuedOpenAdd.current = true;
    setSelectOpen(false);
  };

  const handleSelectClose = () => {
    setSelectOpen(false);
    if (queuedOpenAdd.current) {
      queuedOpenAdd.current = false;
      setTimeout(() => {
        justOpenedRef.current = true;
        setOpenAdd(true);
        setTimeout(() => { justOpenedRef.current = false; }, 0);
      }, 0);
    }
  };

  const handleCreated = (t) => {
    const id = String(t.id);
    setTenants(prev => (prev.some(x => String(x.id) === id) ? prev : [{ id: t.id, name: t.name }, ...prev]));
    setTenantId(id)
    sessionStorage.setItem('stockflow_tenant_id', id);
  };

  return (
    <>
      <Select
        labelId="company-select"
        id="company-simple-select"
        value={tenantId}
        onChange={handleChange}
        open={selectOpen}
        onOpen={() => setSelectOpen(true)}
        onClose={handleSelectClose}
        displayEmpty
        inputProps={{ 'aria-label': 'Select tenant' }}
        fullWidth
        MenuProps={{ PaperProps: { sx: { maxHeight: 360 } } }}
        sx={{
          maxHeight: 56,
          width: 215,
          [`& .${selectClasses.select}`]: {
            display: 'flex',
            alignItems: 'center',
            gap: '2px',
            pl: 1,
          },
        }}
        renderValue={(val) => {
          if (!val) return 'Select tenant';
          const t = tenants.find(x => String(x.id) === String(val));
          return t?.name ?? 'Select tenant';
        }}
      >
        <ListSubheader sx={{ pt: 0 }}>Current Tenants</ListSubheader>

        {loading && (
          <MenuItem disabled>
            <ListItemIcon><CircularProgress size={16} /></ListItemIcon>
            <ListItemText primary="Loading..." />
          </MenuItem>
        )}

        {!loading && !error && tenants.length === 0 && (
          <MenuItem disabled>
            <ListItemText primary="No tenants" />
          </MenuItem>
        )}

        {!loading && !error && tenants.map((t) => {
          const id = String(t.id);
          return (
            <MenuItem key={id} value={id}>
              <ListItemText primary={t.name} />
            </MenuItem>
          );
        })}

        <Divider sx={{ mx: -1 }} />
        <MenuItem onClick={handleAddClick}>
          <ListItemIcon><AddRoundedIcon /></ListItemIcon>
          <ListItemText primary="Add Tenant" />
        </MenuItem>
      </Select>

      <AddTenantDialog
        open={openAdd}
        onClose={(e, reason) => {
          if (reason === 'backdropClick' && justOpenedRef.current) return;
          setOpenAdd(false);
        }}
        onCreated={handleCreated}
      />
    </>
  );
}
