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
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useNavigate, useParams } from 'react-router-dom';
import Grid from '@mui/material/Grid';
import dayjs from 'dayjs';
import { getOne as getInventoryRow } from '../data/inventory_api';
import PageContainer from './PageContainer';

function normalize(row) {
  const read = (obj, ...keys) => {
    for (const k of keys) {
      if (obj?.[k] !== undefined && obj?.[k] !== null) return obj[k];
    }
    return undefined;
  };

  return {
    product_id:
      read(row, 'product_id', 'productId', 'product?.id') ??
      (row?.product?.id ?? null),
    product_name:
      read(row, 'product_name', 'productName') ??
      (row?.product?.name ?? ''),
    reorder_point: read(row, 'reorder_point', 'reorderPoint') ?? 0,
    safety_level: read(row, 'safety_level', 'safetyLevel') ?? 0,
    stock_amount: read(row, 'stock_amount', 'stockAmount', 'onHand') ?? 0,
    created_at: read(row, 'created_at', 'createdAt') ?? null,
    updated_at: read(row, 'updated_at', 'updatedAt') ?? null,
  };
}

export default function InventoryShow() {
  const { id } = useParams();
  const navigate = useNavigate();

  const tenantId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_tenant_id');
    return Number(v ?? '1');
  }, []);

  const [row, setRow] = React.useState(null);
  const [isLoading, setIsLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const loadData = React.useCallback(async () => {
    setError(null);
    setIsLoading(true);
    try {
      const data = await getInventoryRow(tenantId, Number(id));
      setRow(normalize(data));
    } catch (e) {
      setError(e);
    }
    setIsLoading(false);
  }, [tenantId, id]);

  React.useEffect(() => { loadData(); }, [loadData]);

  const handleEdit = React.useCallback(() => {
    navigate(`/home/inventory/${id}/edit`);
  }, [navigate, id]);

  const handleBack = React.useCallback(() => {
    navigate('/home/inventory');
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
              <Typography variant="overline">Product ID</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>{row.product_id}</Typography>
            </Paper>
          </Grid>

          <Grid size={{ xs: 12, sm: 6 }}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Product Name</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>{row.product_name || '-'}</Typography>
            </Paper>
          </Grid>

          <Grid size={{ xs: 12, sm: 6 }}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Reorder point</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>{row.reorder_point}</Typography>
            </Paper>
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Safety level</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>{row.safety_level}</Typography>
            </Paper>
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Stock amount</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>{row.stock_amount}</Typography>
            </Paper>
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Created At</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>
                {row.created_at ? dayjs(row.created_at).format('YYYY-MM-DD HH:mm') : '-'}
              </Typography>
            </Paper>
          </Grid>
          <Grid size={{ xs: 12, sm: 6 }}>
            <Paper sx={{ px: 2, py: 1 }}>
              <Typography variant="overline">Updated At</Typography>
              <Typography variant="body1" sx={{ mb: 1 }}>
                {row.updated_at ? dayjs(row.updated_at).format('YYYY-MM-DD HH:mm') : '-'}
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
          </Stack>
        </Stack>
      </Box>
    ) : null;
  }, [isLoading, error, row, handleBack, handleEdit]);

  return (
    <PageContainer
      title={`Inventory #${id}`}
      breadcrumbs={[
        { title: 'Inventory', path: '/home/inventory' },
        { title: `Row #${id}` },
      ]}
    >
      <Box sx={{ display: 'flex', flex: 1, width: '100%' }}>{content}</Box>
    </PageContainer>
  );
}
