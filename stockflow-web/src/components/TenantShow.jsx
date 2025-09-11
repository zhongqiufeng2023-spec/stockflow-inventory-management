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
import Grid from '@mui/material/Grid';
import { useNavigate } from 'react-router-dom';

import PageContainer from './PageContainer';
import { getCurrent as getTenant } from '../data/tenant_server';

export default function TenantShow() {
    const navigate = useNavigate();

    const [row, setRow] = React.useState(null);
    const [isLoading, setIsLoading] = React.useState(true);
    const [error, setError] = React.useState(null);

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

    const handleDelete = () => { };

    const handleEdit = React.useCallback(() => {
        navigate('/home/tenant/edit');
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
            return <Alert severity="error">{error.message}</Alert>;
        }
        if (!row) return null;

        return (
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
                    <Button variant="contained" color="error" startIcon={<DeleteIcon />} onClick={handleDelete}>
                        Delete
                    </Button>
                    <Button variant="contained" startIcon={<EditIcon />} onClick={handleEdit}>
                        Edit
                    </Button>
                </Stack>
            </Box>
        );
    }, [isLoading, error, row, handleEdit]);

    return (
        <PageContainer
            title="Tenant"
            breadcrumbs={[{ title: 'Tenant', path: '/home/tenant' }]}
        >
            <Box sx={{ display: 'flex', flex: 1, width: '100%' }}>{content}</Box>
        </PageContainer>
    );
}
