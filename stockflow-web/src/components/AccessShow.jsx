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
import DeleteIcon from '@mui/icons-material/Delete';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useNavigate, useParams } from 'react-router-dom';
import Grid from '@mui/material/Grid';

import { useDialogs } from '../hooks/useDialogs/useDialogs';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
    getOne as getAccessRow,
    deleteOne as deleteAccessRow,
} from '../data/access_server';
import PageContainer from './PageContainer';

export default function AccessShow() {
    const { id } = useParams();
    const navigate = useNavigate();
    const dialogs = useDialogs();
    const notifications = useNotifications();

    const [row, setRow] = React.useState(null);
    const [isLoading, setIsLoading] = React.useState(true);
    const [error, setError] = React.useState(null);

    const loadData = React.useCallback(async () => {
        setError(null);
        setIsLoading(true);
        try {
            const data = await getAccessRow(Number(id));
            setRow(data);
        } catch (e) {
            setError(e);
        }
        setIsLoading(false);
    }, [id]);

    React.useEffect(() => {
        loadData();
    }, [loadData]);

    const handleEdit = React.useCallback(() => {
        navigate(`/home/access/${id}/edit`);
    }, [navigate, id]);

    const handleDelete = React.useCallback(async () => {
        if (!row) return;
        const ok = await dialogs.confirm(
            `Remove ${row.name} (${row.email}) from team?`,
            {
                title: 'Delete member?',
                severity: 'error',
                okText: 'Delete',
                cancelText: 'Cancel',
            }
        );
        if (!ok) return;

        setIsLoading(true);
        try {
            await deleteAccessRow(Number(id));
            notifications.show('Member deleted.', {
                severity: 'success',
                autoHideDuration: 3000,
            });
            navigate('/home/access');
        } catch (e) {
            notifications.show(`Failed to delete. Reason: ${e.message}`, {
                severity: 'error',
                autoHideDuration: 3000,
            });
        }
        setIsLoading(false);
    }, [row, id, navigate, notifications, dialogs]);

    const handleBack = React.useCallback(() => {
        navigate('/home/access');
    }, [navigate]);

    const content = React.useMemo(() => {
        if (isLoading) {
            return (
                <Box sx={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', m: 1 }}>
                    <CircularProgress />
                </Box>
            );
        }
        if (error) {
            return (
                <Box sx={{ flexGrow: 1 }}>
                    <Alert severity="error">{error.message}</Alert>
                </Box>
            );
        }

        return row ? (
            <Box sx={{ flexGrow: 1, width: '100%' }}>
                <Grid container spacing={2} sx={{ width: '100%' }}>
                    <Grid size={{ xs: 12, sm: 6 }}>
                        <Paper sx={{ px: 2, py: 1 }}>
                            <Typography variant="overline">ID</Typography>
                            <Typography variant="body1" sx={{ mb: 1 }}>{row.id}</Typography>
                        </Paper>
                    </Grid>
                    <Grid size={{ xs: 12, sm: 6 }}>
                        <Paper sx={{ px: 2, py: 1 }}>
                            <Typography variant="overline">Name</Typography>
                            <Typography variant="body1" sx={{ mb: 1 }}>{row.name}</Typography>
                        </Paper>
                    </Grid>
                    <Grid size={{ xs: 12, sm: 6 }}>
                        <Paper sx={{ px: 2, py: 1 }}>
                            <Typography variant="overline">Email</Typography>
                            <Typography variant="body1" sx={{ mb: 1 }}>{row.email}</Typography>
                        </Paper>
                    </Grid>
                    <Grid size={{ xs: 12, sm: 6 }}>
                        <Paper sx={{ px: 2, py: 1 }}>
                            <Typography variant="overline">Role</Typography>
                            <Typography variant="body1" sx={{ mb: 1 }}>{row.role}</Typography>
                        </Paper>
                    </Grid>
                </Grid>

                <Divider sx={{ my: 3 }} />
                <Stack direction="row" spacing={2} justifyContent="space-between">
                    <Button variant="contained" startIcon={<ArrowBackIcon />} onClick={handleBack}>
                        Back
                    </Button>
                    <Stack direction="row" spacing={2}>
                        <Button variant="contained" startIcon={<EditIcon />} onClick={handleEdit}>
                            Edit
                        </Button>
                        <Button variant="contained" color="error" startIcon={<DeleteIcon />} onClick={handleDelete}>
                            Delete
                        </Button>
                    </Stack>
                </Stack>
            </Box>
        ) : null;
    }, [isLoading, error, row, handleBack, handleEdit, handleDelete]);

    return (
        <PageContainer
            title={`Member #${id}`}
            breadcrumbs={[
                { title: 'Access', path: '/home/access' },
                { title: `Member #${id}` },
            ]}
        >
            <Box sx={{ display: 'flex', flex: 1, width: '100%' }}>{content}</Box>
        </PageContainer>
    );
}
