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

  const refreshTenants = React.useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const rows = await listMyTenants();
      setTenants(Array.isArray(rows) ? rows : []);
    } catch (e) {
      setError(e);
    } finally {
      setLoading(false);
    }
  }, []);

  React.useEffect(() => {
    let mounted = true;
    (async () => {
      await refreshTenants();
      if (!mounted) return;
    })();
    return () => { mounted = false; };
  }, [refreshTenants]);

  React.useEffect(() => {
    const onRemoved = (e) => {
      const removedId = String(e.detail?.id ?? '');
      if (!removedId) return;
      setTenants(prev => prev.filter(x => String(x.id) !== removedId));
      refreshTenants();
    };
    window.addEventListener('tenant:removed', onRemoved);
    return () => window.removeEventListener('tenant:removed', onRemoved);
  }, [refreshTenants]);

  const normTenants = React.useMemo(
    () => tenants.map(t => ({ id: String(t.id), name: t.name })),
    [tenants]
  );
  const hasCurrent = React.useMemo(
    () => normTenants.some(t => t.id === String(tenantId || '')),
    [normTenants, tenantId]
  );

  const selectValue = hasCurrent ? String(tenantId) : '';

  React.useEffect(() => {
    const onUpdated = (e) => {
      const id = String(e.detail?.id ?? '');
      const name = e.detail?.name ?? '';
      if (!id || !name) return;
      setTenants(prev =>
        prev.map(x => String(x.id) === id ? { ...x, name } : x)
      );
    };
    window.addEventListener('tenant:updated', onUpdated);
    return () => window.removeEventListener('tenant:updated', onUpdated);
  }, []);

  React.useEffect(() => {
    if (loading) return;
    const current = String(tenantId || '');
    const ids = normTenants.map(t => t.id);
    if (!current || !ids.includes(current)) {
      setTenantId(ids[0] ?? '');
    }
  }, [loading, tenantId, normTenants, setTenantId]);

  const handleChange = (event) => {
    const v = event.target.value;
    if (v === '__add__') return;
    setTenantId(String(v));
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

  const handleCreated = React.useCallback((t) => {
    const id = String(t.id);
    setTenants(prev => {
      const exists = prev.some(x => String(x.id) === id);
      if (exists) {
        return prev.map(x => String(x.id) === id ? { ...x, name: t.name } : x);
      }
      return [{ id, name: t.name }, ...prev];
    });
    setTenantId(id);
    refreshTenants();
  }, [setTenantId, refreshTenants]);

  return (
    <>
      <Select
        labelId="company-select"
        id="company-simple-select"
        value={selectValue}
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
          const t = normTenants.find(x => x.id === String(val));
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

        {!loading && !error && normTenants.length === 0 && (
          <MenuItem disabled>
            <ListItemText primary="No tenants" />
          </MenuItem>
        )}

        {!loading && !error && normTenants.map((t) => (
          <MenuItem key={t.id} value={t.id}>
            <ListItemText primary={t.name} />
          </MenuItem>
        ))}

        <Divider sx={{ mx: -1 }} />
        <MenuItem value="__add__" onClick={handleAddClick}>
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
