import React from 'react';
import { useNavigate } from 'react-router-dom';
import {
    Box, Paper, Typography, Divider, Stack, Button,
    CircularProgress, Dialog, DialogTitle, DialogContent, DialogActions, Snackbar, Grid
} from '@mui/material';
import MuiAlert from '@mui/material/Alert';
import DeleteIcon from '@mui/icons-material/Delete';
import EditIcon from '@mui/icons-material/Edit';

import PageContainer from './PageContainer';
import { getCurrent, deleteCurrentTenant } from '../data/tenant_server';
import { listMyTenants } from '../data/user_server';
import { useTenant } from '../context/TenantContext';

export default function TenantShow() {
    const navigate = useNavigate();
    const { tenantId, onTenantDeleted } = useTenant();

    const [row, setRow] = React.useState(null);
    const [isLoading, setIsLoading] = React.useState(true);
    const [error, setError] = React.useState(null);

    const [confirmOpen, setConfirmOpen] = React.useState(false);
    const [busy, setBusy] = React.useState(false);

    const [snack, setSnack] = React.useState({ open: false, severity: 'info', message: '' });
    const showSnack = React.useCallback((severity, message) => {
        setSnack({ open: true, severity, message });
    }, []);
    const closeSnack = React.useCallback((_e, reason) => {
        if (reason === 'clickaway') return;
        setSnack(s => ({ ...s, open: false }));
    }, []);

    const loadData = React.useCallback(async () => {
        setError(null);
        setIsLoading(true);
        try {
            const data = await getCurrent()
            setRow(data);
        } catch (e) {
            setError(e);
        }
        setIsLoading(false);
    }, []);

    React.useEffect(() => { loadData(); }, [loadData]);

    const handleOpenConfirm = React.useCallback(() => setConfirmOpen(true), []);
    const handleCloseConfirm = React.useCallback(() => { if (!busy) setConfirmOpen(false); }, [busy]);

    const onConfirmDelete = React.useCallback(async () => {
        if (!row) return;
        try {
            setBusy(true);

            let candidates = [];
            try {
                const list = await listMyTenants();
                candidates = (list || [])
                    .map(r => String(r.id))
                    .filter(id => id !== String(tenantId));
            } catch { }

            await deleteCurrentTenant();

            onTenantDeleted(String(tenantId), candidates);

            window.dispatchEvent(new CustomEvent('tenant:removed', { detail: { id: String(tenantId) } }));

            setConfirmOpen(false);
            showSnack('success', 'Tenant deleted');
        } catch (e) {
            showSnack('error', e?.message || 'Delete failed');
        } finally {
            setBusy(false);
        }
    }, [row, tenantId, onTenantDeleted, showSnack]);

    const handleEdit = React.useCallback(() => {
        navigate('/home/tenant/edit');
    }, [navigate]);

    let content;
    if (isLoading) {
        content = (
            <Box sx={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', m: 1 }}>
                <CircularProgress />
            </Box>
        );
    } else if (error) {
        content = <MuiAlert severity="error">{error.message}</MuiAlert>;
    } else if (row) {
        content = (
            <Box sx={{ flexGrow: 1, width: '100%' }}>
                <Grid container spacing={2} sx={{ width: '100%' }}>
                    <Grid size={{ xs: 12 }}>
                        <Paper sx={{ px: 2, py: 1 }}>
                            <Typography variant="overline">Tenant Name</Typography>
                            <Typography variant="body1" sx={{ mb: 1 }}>{row.name || '-'}</Typography>
                        </Paper>
                    </Grid>

                    <Grid size={{ xs: 12 }}>
                        <Paper sx={{ px: 2, py: 1 }}>
                            <Typography variant="overline">Description</Typography>
                            <Typography variant="body1" sx={{ whiteSpace: 'pre-wrap', mb: 1 }}>
                                {row.description || '-'}
                            </Typography>
                        </Paper>
                    </Grid>
                </Grid>

                <Divider sx={{ my: 3 }} />
                <Stack direction="row" spacing={2} justifyContent="space-between">
                    <Button
                        variant="contained"
                        color="error"
                        startIcon={<DeleteIcon />}
                        onClick={handleOpenConfirm}
                    >
                        Delete
                    </Button>
                    <Button variant="contained" startIcon={<EditIcon />} onClick={handleEdit}>
                        Edit
                    </Button>
                </Stack>

                <Dialog open={confirmOpen} onClose={handleCloseConfirm} maxWidth="xs" fullWidth>
                    <DialogTitle>Delete tenant</DialogTitle>
                    <DialogContent>
                        <Typography variant="body2" sx={{ mb: 1 }}>
                            This action cannot be undone. Are you sure you want to delete&nbsp;
                            <b>{row?.name}</b>?
                        </Typography>
                        {busy && (
                            <Stack direction="row" spacing={1} alignItems="center" sx={{ mt: 1 }}>
                                <CircularProgress size={18} />
                                <Typography variant="caption">Deleting…</Typography>
                            </Stack>
                        )}
                    </DialogContent>
                    <DialogActions>
                        <Button onClick={handleCloseConfirm} disabled={busy}>Cancel</Button>
                        <Button
                            onClick={onConfirmDelete}
                            disabled={busy}
                        >
                            Delete
                        </Button>
                    </DialogActions>
                </Dialog>
            </Box>
        );
    } else {
        content = null;
    }

    return (
        <PageContainer title="Tenant" breadcrumbs={[{ title: 'Tenant', path: '/home/tenant' }]}>
            <Box sx={{ display: 'flex', flex: 1, width: '100%' }}>{content}</Box>

            <Snackbar
                open={snack.open}
                autoHideDuration={3000}
                onClose={closeSnack}
                anchorOrigin={{ vertical: 'top', horizontal: 'center' }}
            >
                <MuiAlert onClose={closeSnack} severity={snack.severity} variant="filled" sx={{ width: '100%' }}>
                    {snack.message}
                </MuiAlert>
            </Snackbar>
        </PageContainer>
    );
}
