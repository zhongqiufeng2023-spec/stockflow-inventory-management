import * as React from 'react';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import CircularProgress from '@mui/material/CircularProgress';
import Divider from '@mui/material/Divider';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import EditIcon from '@mui/icons-material/Edit';
import SaveIcon from '@mui/icons-material/Save';
import CloseIcon from '@mui/icons-material/Close';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import Grid from '@mui/material/Grid';
import TextField from '@mui/material/TextField';

import useNotifications from '../hooks/useNotifications/useNotifications';
import { useDialogs } from '../hooks/useDialogs/useDialogs';
import {
    getCurrent as getTenant,
    updateCurrent as updateTenant,
    validate as validateTenant,
} from '../data/tenant_server';
import PageContainer from '../components/PageContainer';

export default function TenantPage() {
    const notifications = useNotifications();
    const dialogs = useDialogs();

    const [row, setRow] = React.useState(null);
    const [isLoading, setIsLoading] = React.useState(true);
    const [error, setError] = React.useState(null);

    const [isEditing, setIsEditing] = React.useState(false);
    const [formValues, setFormValues] = React.useState({ name: '', description: '' });
    const [formErrors, setFormErrors] = React.useState({});

    const loadData = React.useCallback(async () => {
        setError(null);
        setIsLoading(true);
        try {
            const data = await getTenant();
            setRow(data);
        } catch (e) {
            setError(e);
        }
        setIsLoading(false);
    }, []);

    React.useEffect(() => { loadData(); }, [loadData]);

    const startEdit = React.useCallback(() => {
        if (!row) return;
        setFormValues({ name: row.name ?? '', description: row.description ?? '' });
        setFormErrors({});
        setIsEditing(true);
    }, [row]);

    const cancelEdit = React.useCallback(async () => {
        if (!isEditing) return;
        // 如果有改动，给个确认
        const changed =
            (row?.name ?? '') !== (formValues.name ?? '') ||
            (row?.description ?? '') !== (formValues.description ?? '');
        if (changed) {
            const ok = await dialogs.confirm('Discard your changes?', {
                title: 'Cancel editing?',
                okText: 'Discard',
                cancelText: 'Stay',
                severity: 'warning',
            });
            if (!ok) return;
        }
        setIsEditing(false);
        setFormErrors({});
    }, [isEditing, formValues, row, dialogs]);

    const handleFieldChange = React.useCallback((e) => {
        const { name, value } = e.target;
        const next = { ...formValues, [name]: value };
        setFormValues(next);

        const { issues } = validateTenant ? validateTenant(next) : { issues: [] };
        setFormErrors({
            ...formErrors,
            [name]: issues?.find((i) => i.path?.[0] === name)?.message,
        });
    }, [formValues, formErrors]);

    const handleSave = React.useCallback(async () => {
        const { issues } = validateTenant ? validateTenant(formValues) : { issues: [] };
        if (issues?.length) {
            setFormErrors(Object.fromEntries(issues.map(i => [i.path?.[0], i.message])));
            return;
        }
        setFormErrors({});
        setIsLoading(true);
        try {
            // 只提交变更字段也可以：{ name: formValues.name, description: formValues.description }
            const updated = await updateTenant(formValues); // 或 updateOne(id, partial)
            setRow(updated);
            setIsEditing(false);
            notifications.show('Tenant updated successfully.', { severity: 'success', autoHideDuration: 3000 });
        } catch (e) {
            notifications.show(`Failed to update tenant. Reason: ${e.message}`, { severity: 'error', autoHideDuration: 3000 });
        }
        setIsLoading(false);
    }, [formValues, notifications]);

    const handleBack = React.useCallback(() => {
        // 看你路由设计：如果本页入口是 /home/tenant，就回到设置页或主页
        // 这里保留占位，你也可以删掉 Back 按钮
        window.history.back();
    }, []);

    const content = React.useMemo(() => {
        if (isLoading && !row && !error) {
            return (
                <Box sx={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', m: 1 }}>
                    <CircularProgress />
                </Box>
            );
        }
        if (error) {
            return <Alert severity="error">{error.message}</Alert>;
        }
        if (!row) return null;

        return (
            <Box sx={{ flexGrow: 1, width: '100%' }}>
                <Grid container spacing={2} sx={{ width: '100%' }}>
                    {/* Tenant Name */}
                    <Grid size={{ xs: 12, sm: 6 }}>
                        <Paper sx={{ px: 2, py: 1, display: 'flex', flexDirection: 'column', gap: 1 }}>
                            <Typography variant="overline">Tenant Name</Typography>
                            {isEditing ? (
                                <TextField
                                    name="name"
                                    value={formValues.name}
                                    onChange={handleFieldChange}
                                    error={!!formErrors.name}
                                    helperText={formErrors.name ?? ' '}
                                    fullWidth
                                    autoFocus
                                />
                            ) : (
                                <Typography variant="body1" sx={{ mb: 1 }}>{row.name || '-'}</Typography>
                            )}
                        </Paper>
                    </Grid>

                    {/* Description */}
                    <Grid size={{ xs: 12, sm: 6 }}>
                        <Paper sx={{ px: 2, py: 1, display: 'flex', flexDirection: 'column', gap: 1 }}>
                            <Typography variant="overline">Description</Typography>
                            {isEditing ? (
                                <TextField
                                    name="description"
                                    value={formValues.description}
                                    onChange={handleFieldChange}
                                    error={!!formErrors.description}
                                    helperText={formErrors.description ?? ' '}
                                    fullWidth
                                    multiline
                                    minRows={3}
                                />
                            ) : (
                                <Typography variant="body1" sx={{ whiteSpace: 'pre-wrap', mb: 1 }}>
                                    {row.description || '-'}
                                </Typography>
                            )}
                        </Paper>
                    </Grid>
                </Grid>

                <Divider sx={{ my: 3 }} />

                {/* Actions */}
                {isEditing ? (
                    <Stack direction="row" spacing={2} justifyContent="space-between">
                        <Button variant="contained" startIcon={<ArrowBackIcon />} onClick={handleBack}>
                            Back
                        </Button>
                        <Stack direction="row" spacing={2}>
                            <Button startIcon={<CloseIcon />} onClick={cancelEdit}>
                                Cancel
                            </Button>
                            <Button variant="contained" startIcon={<SaveIcon />} onClick={handleSave} disabled={isLoading}>
                                Save
                            </Button>
                        </Stack>
                    </Stack>
                ) : (
                    <Stack direction="row" spacing={2} justifyContent="space-between">
                        <Button variant="contained" startIcon={<ArrowBackIcon />} onClick={handleBack}>
                            Back
                        </Button>
                        <Button variant="contained" startIcon={<EditIcon />} onClick={startEdit}>
                            Edit
                        </Button>
                    </Stack>
                )}
            </Box>
        );
    }, [isLoading, error, row, isEditing, formValues, formErrors, handleFieldChange, handleBack, cancelEdit, handleSave, startEdit]);

    return (
        <PageContainer
            title="Tenant"
            breadcrumbs={[
                { title: 'Tenant', path: '/home/tenant' },
            ]}
        >
            <Box sx={{ display: 'flex', flex: 1, width: '100%' }}>
                {content}
            </Box>
        </PageContainer>
    );
}
