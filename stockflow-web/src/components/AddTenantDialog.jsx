import * as React from 'react';
import {
    Dialog, DialogTitle, DialogContent, DialogActions,
    TextField, Button, Stack, Alert, CircularProgress
} from '@mui/material';
import { createTenantApi } from '../data/tenant_server';



export default function AddTenantDialog({ open, onClose, onCreated }) {
    const [name, setName] = React.useState('');
    const [desc, setDesc] = React.useState('');
    const [loading, setLoading] = React.useState(false);
    const [err, setErr] = React.useState('');

    const reset = () => { setName(''); setDesc(''); setErr(''); };

    const handleSave = async () => {
        if (!name.trim()) { setErr('Name is required'); return; }
        try {
            setLoading(true); setErr('');
            const created = await createTenantApi({ name: name.trim(), description: desc.trim() });
            onCreated(created);
            reset();
            onClose();
        } catch (e) {
            setErr(e?.data?.message || e?.message || 'Create failed');
        } finally {
            setLoading(false);
        }
    };

    const handleClose = (_e, reason) => {
        if (loading && (reason === 'backdropClick' || reason === 'escapeKeyDown')) return;
        reset();
        onClose();
    };

    return (
        <Dialog open={open} onClose={handleClose} fullWidth maxWidth="xs">
            <DialogTitle>Add Tenant</DialogTitle>
            <DialogContent dividers>
                <Stack spacing={2}>
                    {err && <Alert severity="error">{err}</Alert>}
                    <TextField
                        label="Name" value={name} onChange={(e) => setName(e.target.value)}
                        autoFocus required
                    />
                    <TextField
                        label="Description" value={desc} onChange={(e) => setDesc(e.target.value)}
                        multiline minRows={3}
                    />
                </Stack>
            </DialogContent>
            <DialogActions>
                <Button onClick={handleClose} disabled={loading}>Cancel</Button>
                <Button onClick={handleSave} variant="contained" disabled={loading}>
                    {loading && <CircularProgress size={16} sx={{ mr: 1 }} />}
                    Create
                </Button>
            </DialogActions>
        </Dialog>
    );
}
