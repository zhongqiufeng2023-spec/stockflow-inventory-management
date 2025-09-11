import * as React from 'react';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import CircularProgress from '@mui/material/CircularProgress';
import Divider from '@mui/material/Divider';
import Grid from '@mui/material/Grid';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useNavigate, useParams } from 'react-router-dom';
import PageContainer from './PageContainer';
import { useDialogs } from '../hooks/useDialogs/useDialogs';
import useNotifications from '../hooks/useNotifications/useNotifications';
import { getOne as getOrder, deleteOne as deleteOrder } from '../data/order_server';
import dayjs from 'dayjs';

const fmtMoney = (n) =>
    new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(Number(n || 0));


export default function OrderShow() {
    const { id } = useParams();
    const navigate = useNavigate();

    const dialogs = useDialogs();
    const notifications = useNotifications();

    const [order, setOrder] = React.useState(null);
    const [isLoading, setIsLoading] = React.useState(true);
    const [error, setError] = React.useState(null);

    const loadData = React.useCallback(async () => {
        setError(null);
        setIsLoading(true);
        try {
            const data = await getOrder(Number(id));
            setOrder(data);
        } catch (e) {
            setError(e);
        }
        setIsLoading(false);
    }, [id]);

    React.useEffect(() => {
        loadData();
    }, [loadData]);

    const handleEdit = React.useCallback(() => {
        navigate(`/home/order/${id}/edit`);
    }, [navigate, id]);

    const handleDelete = React.useCallback(async () => {
        if (!order) return;

        const ok = await dialogs.confirm(`Delete order #${order.id}?`, {
            title: 'Delete order?',
            severity: 'error',
            okText: 'Delete',
            cancelText: 'Cancel',
        });
        if (!ok) return;

        setIsLoading(true);
        try {
            await deleteOrder(order.id);
            notifications.show('Order deleted successfully.', {
                severity: 'success',
                autoHideDuration: 3000,
            });
            navigate('/home/order');
        } catch (e) {
            notifications.show(`Failed to delete order. Reason: ${e.message}`, {
                severity: 'error',
                autoHideDuration: 3000,
            });
        }
        setIsLoading(false);
    }, [order, dialogs, navigate, notifications]);

    const handleBack = React.useCallback(() => {
        navigate('/home/order');
    }, [navigate]);

    const calcTotal = (row) => {
        if (!Array.isArray(row?.items)) return 0;
        return row.items.reduce(
            (sum, it) => sum + Number(it?.quantity || 0) * Number(it?.unit_price || 0),
            0,
        );
    };

    return (
        <PageContainer
            title={`Order #${id}`}
            breadcrumbs={[{ title: 'Order', path: '/home/order' }, { title: `Order #${id}` }]}
        >
            <Box sx={{ display: 'flex', flex: 1, width: '100%' }}>
                {isLoading ? (
                    <Box sx={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', m: 1 }}>
                        <CircularProgress />
                    </Box>
                ) : error ? (
                    <Box sx={{ flexGrow: 1 }}>
                        <Alert severity="error">{error.message}</Alert>
                    </Box>
                ) : order ? (
                    <Box sx={{ flexGrow: 1, width: '100%' }}>
                        <Grid container spacing={2} sx={{ width: '100%' }}>
                            <Grid size={{ xs: 12, sm: 3 }}>
                                <Paper sx={{ px: 2, py: 1 }}>
                                    <Typography variant="overline">ID</Typography>
                                    <Typography variant="body1" sx={{ mb: 1 }}>{order.id}</Typography>
                                </Paper>
                            </Grid>
                            <Grid size={{ xs: 12, sm: 3 }}>
                                <Paper sx={{ px: 2, py: 1 }}>
                                    <Typography variant="overline">STATUS</Typography>
                                    <Typography variant="body1" sx={{ mb: 1 }}>{order.status}</Typography>
                                </Paper>
                            </Grid>
                            <Grid size={{ xs: 12, sm: 4 }}>
                                <Paper sx={{ px: 2, py: 1 }}>
                                    <Typography variant="overline">ADDRESS</Typography>
                                    <Typography variant="body1" sx={{ mb: 1 }}>{order.address}</Typography>
                                </Paper>
                            </Grid>
                            <Grid size={{ xs: 12, sm: 2 }}>
                                <Paper sx={{ px: 2, py: 1 }}>
                                    <Typography variant="overline">TOTAL</Typography>
                                    <Typography variant="body1" sx={{ mb: 1 }}>{fmtMoney(calcTotal(order))}</Typography>
                                </Paper>
                            </Grid>

                            <Grid size={{ xs: 12 }}>
                                <Paper sx={{ px: 2, py: 1 }}>
                                    <Typography variant="overline">ITEMS</Typography>
                                    <Box
                                        component="table"
                                        sx={{
                                            width: '100%',
                                            borderCollapse: 'collapse',
                                            mt: 1,
                                            '& th, & td': { textAlign: 'left', padding: '8px' },
                                            '& th': { opacity: 0.7, fontWeight: 600 },
                                        }}
                                    >
                                        <thead>
                                            <tr>
                                                <th>Product ID</th>
                                                <th>Product Name</th>
                                                <th>Quantity</th>
                                                <th>Unit Price</th>
                                                <th>Subtotal</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            {Array.isArray(order.items) && order.items.length > 0 ? (
                                                order.items.map((it, i) => (
                                                    <tr key={i}>
                                                        <td>{it.product_id}</td>
                                                        <td>{it.product_name || '-'}</td>
                                                        <td>{it.quantity}</td>
                                                        <td>{fmtMoney(it.unit_price)}</td>
                                                        <td>{fmtMoney(Number(it.quantity) * Number(it.unit_price))}</td>
                                                    </tr>
                                                ))
                                            ) : (
                                                <tr>
                                                    <td colSpan={5} style={{ opacity: 0.6 }}>
                                                        No items
                                                    </td>
                                                </tr>
                                            )}
                                        </tbody>
                                    </Box>
                                </Paper>
                            </Grid>

                            <Grid size={{ xs: 12, sm: 6 }}>
                                <Paper sx={{ px: 2, py: 1 }}>
                                    <Typography variant="overline">CREATED AT</Typography>
                                    <Typography variant="body1" sx={{ mb: 1 }}>{order.created_at ? dayjs(order.created_at).format('YYYY-MM-DD HH:mm') : '-'}</Typography>
                                </Paper>
                            </Grid>
                            <Grid size={{ xs: 12, sm: 6 }}>
                                <Paper sx={{ px: 2, py: 1 }}>
                                    <Typography variant="overline">UPDATED AT</Typography>
                                    <Typography variant="body1" sx={{ mb: 1 }}>{order.updated_at ? dayjs(order.updated_at).format('YYYY-MM-DD HH:mm') : '-'}</Typography>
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
                ) : null}
            </Box>
        </PageContainer>
    );
}



