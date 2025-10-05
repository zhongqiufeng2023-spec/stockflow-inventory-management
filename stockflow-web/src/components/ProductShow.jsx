import * as React from 'react';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import CircularProgress from '@mui/material/CircularProgress';
import Divider from '@mui/material/Divider';
import Paper from '@mui/material/Paper';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import Grid from '@mui/material/Grid';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import { useNavigate, useParams } from 'react-router-dom';

import { useDialogs } from '../hooks/useDialogs/useDialogs';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
  getOne as getProduct,
  deleteOne as deleteProduct,
} from '../data/product_api';
import PageContainer from './PageContainer';

const fmtMoney = (n) =>
  new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(
    Number(n || 0)
  );

export default function ProductShow() {
  const { id } = useParams();
  const navigate = useNavigate();
  const dialogs = useDialogs();
  const notifications = useNotifications();

  const tenantId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_tenant_id');
    return Number(v ?? '1');
  }, []);

  const [product, setProduct] = React.useState(null);
  const [isLoading, setIsLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const loadData = React.useCallback(async () => {
    setError(null);
    setIsLoading(true);
    try {
      const data = await getProduct(tenantId, Number(id));
      setProduct(data);
    } catch (e) {
      setError(e);
    }
    setIsLoading(false);
  }, [tenantId, id]);

  React.useEffect(() => {
    loadData();
  }, [loadData]);

  const handleEdit = React.useCallback(() => {
    navigate(`/home/product/${id}/edit`);
  }, [navigate, id]);

  const handleDelete = React.useCallback(async () => {
    if (!product) return;
    const ok = await dialogs.confirm(`Delete ${product.name}?`, {
      title: 'Delete product?',
      severity: 'error',
      okText: 'Delete',
      cancelText: 'Cancel',
    });
    if (!ok) return;

    setIsLoading(true);
    try {
      await deleteProduct(tenantId, Number(id));
      notifications.show('Product deleted successfully.', {
        severity: 'success',
        autoHideDuration: 3000,
      });
      navigate('/home/product');
    } catch (e) {
      notifications.show(`Failed to delete product. Reason: ${e.message}`, {
        severity: 'error',
        autoHideDuration: 3000,
      });
    }
    setIsLoading(false);
  }, [tenantId, product, dialogs, id, navigate, notifications]);

  const handleBack = React.useCallback(() => {
    navigate('/home/product');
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
    return product ? (
      <Box sx={{ flexGrow: 1, width: '100%' }}>
        <Grid container spacing={2} sx={{ width: '100%' }}>
          <Grid item xs={12} sm={6}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">ID</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>
                {product.id}
              </Typography>
            </Paper>
          </Grid>

          <Grid item xs={12} sm={6}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Name</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>
                {product.name}
              </Typography>
            </Paper>
          </Grid>

          <Grid item xs={12} sm={6}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Category</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>
                {product.category}
              </Typography>
            </Paper>
          </Grid>

          <Grid item xs={12} sm={6}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Supplier</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>
                {product.supplier}
              </Typography>
            </Paper>
          </Grid>

          <Grid item xs={12} sm={6}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Price</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>
                {fmtMoney(product.price)}
              </Typography>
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
  }, [isLoading, error, product, handleBack, handleEdit, handleDelete]);

  const pageTitle = `Product #${id}`;

  return (
    <PageContainer
      title={pageTitle}
      breadcrumbs={[
        { title: 'Product', path: '/home/product' },
        { title: pageTitle },
      ]}
    >
      <Box sx={{ display: 'flex', flex: 1, width: '100%' }}>{content}</Box>
    </PageContainer>
  );
}