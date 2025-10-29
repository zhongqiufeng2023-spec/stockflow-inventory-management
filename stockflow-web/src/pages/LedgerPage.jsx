import * as React from 'react';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import IconButton from '@mui/material/IconButton';
import Stack from '@mui/material/Stack';
import Tooltip from '@mui/material/Tooltip';
import { DataGrid, gridClasses } from '@mui/x-data-grid';
import RefreshIcon from '@mui/icons-material/Refresh';
import { useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import dayjs from 'dayjs';
import PageContainer from '../components/PageContainer';
import * as api from '../data/stock_ledger_api';

const INITIAL_PAGE_SIZE = 10;

function pick(obj, ...paths) {
  for (const p of paths) {
    if (!p) continue;
    let v;
    if (p.includes('.')) v = p.split('.').reduce((o, k) => (o == null ? undefined : o[k]), obj);
    else v = obj?.[p];
    if (v !== undefined && v !== null && v !== '') return v;
  }
  return undefined;
}

function normalizeRow(raw, idx) {
  const productId = pick(
    raw,
    'productId', 'product_id', 'pid',
    'product.id', 'product.product_id',
    'productSnapshot.id', 'productSnapshot.product_id'
  );

  const productName = pick(
    raw,
    'productName', 'product_name', 'pname',
    'product.name', 'product.product_name',
    'productSnapshot.name', 'productSnapshot.product_name'
  );

  const refOrderId = pick(raw, 'refOrderId', 'ref_order_id', 'orderId', 'order_id');
  const operatorId = pick(
    raw,
    'userId', 'user_id',
    'operatorUserId', 'operator_user_id',
    'operatorId', 'operator_id',
    'created_by_id', 'create_by_id'
  );

  const operatorName = pick(
    raw,
    'userName', 'user_name',
    'operatorUserName', 'operator_user_name',
    'operatorName', 'operator_name',
    'created_by_name', 'create_by_name'
  );

  const createdAt = pick(raw, 'createdAt', 'created_at');
  const quantityDelta = pick(raw, 'quantityDelta', 'quantity_delta');

  return {
    id: raw?.id ?? raw?.ledgerId ?? raw?.entryId ?? `${productId ?? 'x'}-${createdAt ?? ''}-${idx}`,
    productId,
    productName,
    refOrderId,
    operatorId,
    operatorName,
    createdAt,
    quantityDelta,
  };
}

export default function LedgerPage() {
  const { pathname } = useLocation();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const tenantId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_tenant_id');
    return Number(v ?? '1');
  }, []);
  const tenantName = React.useMemo(() => {
    const n = sessionStorage.getItem('stockflow_tenant_name');
    return n && n.trim() ? n : `Tenant ${tenantId}`;
  }, [tenantId]);
  const sessionUserId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_user_id');
    return v != null && v !== '' ? Number(v) : null;
  }, []);
  const sessionUserName = React.useMemo(() => {
    const n = sessionStorage.getItem('stockflow_user_name');
    return n && n.trim() ? n : null;
  }, []);

  const [paginationModel, setPaginationModel] = React.useState({
    page: searchParams.get('page') ? Number(searchParams.get('page')) : 0,
    pageSize: searchParams.get('pageSize')
      ? Number(searchParams.get('pageSize'))
      : INITIAL_PAGE_SIZE,
  });
  const [filterModel, setFilterModel] = React.useState(
    searchParams.get('filter')
      ? JSON.parse(searchParams.get('filter') ?? '')
      : { items: [] },
  );
  const [sortModel, setSortModel] = React.useState(
    searchParams.get('sort') ? JSON.parse(searchParams.get('sort') ?? '') : [],
  );

  const [rowsState, setRowsState] = React.useState({ rows: [], rowCount: 0 });
  const [isLoading, setIsLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const syncSearch = React.useCallback(() => {
    const s = searchParams.toString();
    navigate(`${pathname}${s ? '?' : ''}${s}`);
  }, [navigate, pathname, searchParams]);

  const handlePaginationModelChange = React.useCallback(
    (model) => {
      setPaginationModel(model);
      searchParams.set('page', String(model.page));
      searchParams.set('pageSize', String(model.pageSize));
      syncSearch();
    },
    [searchParams, syncSearch],
  );

  const handleFilterModelChange = React.useCallback(
    (model) => {
      setFilterModel(model);
      if (model.items.length > 0 || (model.quickFilterValues && model.quickFilterValues.length > 0)) {
        searchParams.set('filter', JSON.stringify(model));
      } else {
        searchParams.delete('filter');
      }
      syncSearch();
    },
    [searchParams, syncSearch],
  );

  const handleSortModelChange = React.useCallback(
    (model) => {
      setSortModel(model);
      if (model.length > 0) searchParams.set('sort', JSON.stringify(model));
      else searchParams.delete('sort');
      syncSearch();
    },
    [searchParams, syncSearch],
  );

  const loadData = React.useCallback(async () => {
    setError(null);
    setIsLoading(true);
    try {
      const res = await api.searchMany(tenantId, { paginationModel, sortModel, filterModel });
      const rows = (res.rows || []).map((r, idx) => normalizeRow(r, idx));
      setRowsState({ rows, rowCount: res.rowCount ?? rows.length });
    } catch (e) {
      setError(e);
    }
    setIsLoading(false);
  }, [tenantId, paginationModel, sortModel, filterModel]);

  React.useEffect(() => { loadData(); }, [loadData]);

  const handleRefresh = React.useCallback(() => { if (!isLoading) loadData(); }, [isLoading, loadData]);

  const initialState = React.useMemo(
    () => ({ pagination: { paginationModel: { pageSize: INITIAL_PAGE_SIZE } } }),
    [],
  );

  const safeFmt = (raw) => (raw ? dayjs(raw).format('YYYY-MM-DD HH:mm') : '-');

  const renderDelta = (v) => {
    const n = Number(v || 0);
    const color = n > 0 ? 'success.main' : n < 0 ? 'error.main' : 'text.secondary';
    const sign = n > 0 ? '+' : '';
    return (
      <Box sx={{ fontVariantNumeric: 'tabular-nums', fontWeight: 700, color }}>
        {sign}{n}
      </Box>
    );
  };

  const columns = React.useMemo(() => [
    { field: 'id', headerName: 'ID', minWidth: 90, type: 'number' },
    { field: 'productId', headerName: 'Product ID', minWidth: 100, type: 'number' },
    { field: 'productName', headerName: 'Product Name', minWidth: 220, flex: 1 },
    { field: 'refOrderId', headerName: 'Ref Order ID', minWidth: 150, type: 'number', renderCell: (p) => p.value ?? '-' },
    {
      field: 'operatorId',
      headerName: 'Operator ID',
      minWidth: 130,
      type: 'number',
      valueGetter: (p) => p?.row?.operatorId ?? sessionUserId ?? tenantId,
      renderCell: (p) => (p?.value ?? '-'),
      sortable: false,
    },
    {
      field: 'operatorName',
      headerName: 'Operator Name',
      minWidth: 160,
      flex: 1,
      valueGetter: (p) => p?.row?.operatorName ?? sessionUserName ?? tenantName ?? 'SYSTEM',
      renderCell: (p) => (p?.value ?? 'SYSTEM'),
      sortable: false,
    },

    {
      field: 'createdAt',
      headerName: 'Created At',
      minWidth: 180,
      renderCell: (p) => safeFmt(p.value),
      sortable: true,
      sortComparator: (_a, _b, p1, p2) =>
        new Date(p1?.row?.createdAt || 0) - new Date(p2?.row?.createdAt || 0),
    },
    {
      field: 'quantityDelta',
      headerName: 'Δ Quantity',
      minWidth: 130,
      type: 'number',
      renderCell: (p) => renderDelta(p.value),
      sortComparator: (a, b) => Number(a) - Number(b),
    },
  ], [sessionUserId, sessionUserName, tenantId, tenantName]);

  return (
    <PageContainer
      title="Stock Ledger Overview"
      breadcrumbs={[
        { title: 'Inventory', path: '/home/inventory' },
        { title: 'Stock Ledger', path: '/home/ledger' },
      ]}
      actions={
        <Stack direction="row" alignItems="center" spacing={1}>
          <Tooltip title="Reload data" placement="right" enterDelay={1000}>
            <div>
              <IconButton size="small" aria-label="refresh" onClick={handleRefresh}>
                <RefreshIcon />
              </IconButton>
            </div>
          </Tooltip>
        </Stack>
      }
    >
      <Box sx={{ flex: 1, width: '100%' }}>
        {error ? (
          <Box sx={{ flexGrow: 1 }}>
            <Alert severity="error">{error.message}</Alert>
          </Box>
        ) : (
          <DataGrid
            rows={rowsState.rows}
            rowCount={Number.isFinite(rowsState.rowCount) ? rowsState.rowCount : rowsState.rows.length}
            rowsLoadingMode="server"
            columns={columns.map((c) => ({ ...c, align: c.align ?? 'left', headerAlign: c.headerAlign ?? 'left' }))}
            getRowId={(row) => row.id}
            pagination
            showToolbar
            sortingMode="server"
            filterMode="server"
            paginationMode="server"
            paginationModel={paginationModel}
            onPaginationModelChange={handlePaginationModelChange}
            sortModel={sortModel}
            onSortModelChange={handleSortModelChange}
            filterModel={filterModel}
            onFilterModelChange={handleFilterModelChange}
            disableRowSelectionOnClick
            loading={isLoading}
            disableColumnFilter
            initialState={initialState}
            pageSizeOptions={[5, INITIAL_PAGE_SIZE, 25]}
            sx={{
              [`& .${gridClasses.columnHeader}, & .${gridClasses.cell}`]: { outline: 'transparent' },
              [`& .${gridClasses.columnHeader}:focus-within, & .${gridClasses.cell}:focus-within`]: { outline: 'none' },
              [`& .${gridClasses.row}:hover`]: { cursor: 'default' },
            }}
            slotProps={{
              loadingOverlay: { variant: 'circular-progress', noRowsVariant: 'circular-progress' },
              baseIconButton: { size: 'small' },
            }}
          />
        )}
      </Box>
    </PageContainer>
  );
}
