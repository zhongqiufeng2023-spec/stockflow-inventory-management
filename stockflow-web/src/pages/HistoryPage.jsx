import * as React from 'react';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import IconButton from '@mui/material/IconButton';
import Stack from '@mui/material/Stack';
import Tooltip from '@mui/material/Tooltip';
import Chip from '@mui/material/Chip';
import { DataGrid, gridClasses } from '@mui/x-data-grid';
import RefreshIcon from '@mui/icons-material/Refresh';
import { useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import dayjs from 'dayjs';

import PageContainer from '../components/PageContainer';
import { getMany as getHistory } from '../data/history_api';

const INITIAL_PAGE_SIZE = 10;

export default function HistoryPage() {
  const { pathname } = useLocation();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const tenantId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_tenant_id');
    return Number(v ?? '1');
  }, []);
  const tenantName = React.useMemo(
    () => sessionStorage.getItem('stockflow_tenant_name') || `Tenant ${tenantId}`,
    [tenantId]
  );
  const sessionUserId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_user_id');
    return v != null ? Number(v) : null;
  }, []);
  const sessionUserName = React.useMemo(
    () => sessionStorage.getItem('stockflow_user_name') || null,
    []
  );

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

  const _initialSort = searchParams.get('sort')
    ? JSON.parse(searchParams.get('sort') ?? '')
    : [{ field: 'createdAt', sort: 'asc' }];

  const sanitizeSort = (model) =>
    (Array.isArray(model) ? model : []).filter(
      (it) => it && !['operatorId', 'operatorName'].includes(it.field)
    );

  const [sortModel, setSortModel] = React.useState(sanitizeSort(_initialSort));

  const [rowsState, setRowsState] = React.useState({ rows: [], rowCount: 0 });
  const [isLoading, setIsLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const syncSearch = React.useCallback(() => {
    const s = searchParams.toString();
    navigate(`${pathname}${s ? '?' : ''}${s}`);
  }, [navigate, pathname, searchParams]);

  const handlePaginationModelChange = React.useCallback((model) => {
    setPaginationModel(model);
    searchParams.set('page', String(model.page));
    searchParams.set('pageSize', String(model.pageSize));
    syncSearch();
  }, [searchParams, syncSearch]);

  const handleFilterModelChange = React.useCallback((model) => {
    setFilterModel(model);
    if (model.items.length > 0 || (model.quickFilterValues && model.quickFilterValues.length > 0)) {
      searchParams.set('filter', JSON.stringify(model));
    } else {
      searchParams.delete('filter');
    }
    syncSearch();
  }, [searchParams, syncSearch]);

  const handleSortModelChange = React.useCallback((model) => {
    const sanitized = sanitizeSort(model);
    setSortModel(sanitized);
    if (sanitized.length > 0) searchParams.set('sort', JSON.stringify(sanitized));
    else searchParams.delete('sort');
    syncSearch();
  }, [searchParams, syncSearch]);

  const loadData = React.useCallback(async () => {
    setError(null);
    setIsLoading(true);
    try {
      const listData = await getHistory({
        paginationModel,
        sortModel,
        filterModel,
        tenantId,
      });

      const serverRows = Array.isArray(listData?.items) ? listData.items : [];
      const total = Number.isFinite(listData?.itemCount) ? listData.itemCount : serverRows.length;

      const pageStart = paginationModel.page * paginationModel.pageSize;

      const rows = serverRows.map((r, idx) => {
        const orderId =
          r.refOrderId ??
          r.ref_order_id ??
          r.orderId ??
          r.order_id ??
          null;
        const createdAt = r.createdAt ?? r.created_at ?? null;
        const opId =
          r.userId ?? r.user_id ??
          r.operatorUserId ?? r.operator_user_id ??
          r.operatorId ?? r.operator_id ??
          sessionUserId ??
          tenantId;

        const opName =
          r.userName ?? r.user_name ??
          r.operatorUserName ?? r.operator_user_name ??
          r.operatorName ?? r.operator_name ??
          sessionUserName ??
          tenantName;

        return {
          id: `${orderId ?? 'x'}-${createdAt ?? ''}-${idx}`,
          displayId: pageStart + idx + 1,
          orderId,
          toStatus: r.toStatus ?? r.to_status ?? r.status ?? '',
          operatorId: opId,
          operatorName: opName,
          createdAt,
        };
      });

      setRowsState({ rows, rowCount: total });
    } catch (e) {
      setError(e);
    }
    setIsLoading(false);
  }, [paginationModel, sortModel, filterModel, tenantId, tenantName, sessionUserId, sessionUserName]);

  React.useEffect(() => { loadData(); }, [loadData]);

  const handleRefresh = React.useCallback(() => { if (!isLoading) loadData(); }, [isLoading, loadData]);

  const initialState = React.useMemo(
    () => ({ pagination: { paginationModel: { pageSize: INITIAL_PAGE_SIZE } } }),
    [],
  );

  const safeFmt = (raw) => (raw ? dayjs(raw).format('YYYY-MM-DD HH:mm') : '-');

  const StatusChip = ({ value }) => {
    const v = String(value || '');
    const map = {
      NOT_STARTED: { label: 'Not start', color: 'error' },
      IN_PROGRESS: { label: 'In progress', color: 'default' },
      COMPLETED: { label: 'Completed', color: 'success' },
    };
    const cfg = map[v] || { label: v, color: 'default' };
    return <Chip size="small" variant="outlined" color={cfg.color} label={cfg.label} />;
  };

  const columns = React.useMemo(() => [
    { field: 'displayId', headerName: 'ID', minWidth: 80, type: 'number', sortable: false, filterable: false },
    { field: 'orderId', headerName: 'Order ID', minWidth: 110, type: 'number' },
    {
      field: 'toStatus',
      headerName: 'To Status',
      minWidth: 160,
      renderCell: (p) => <StatusChip value={p?.row?.toStatus} />,
      sortComparator: (a, b) => String(a || '').localeCompare(String(b || '')),
    },
    {
      field: 'operatorId',
      headerName: 'Operator ID',
      minWidth: 120,
      type: 'number',
      renderCell: (p) => (p?.row?.operatorId ?? '–'),
      sortable: false,
    },
    {
      field: 'operatorName',
      headerName: 'Operator Name',
      minWidth: 160,
      renderCell: (p) => p?.row?.operatorName ?? 'SYSTEM',
      flex: 1,
      sortable: false,
    },
    {
      field: 'createdAt',
      headerName: 'Created At',
      minWidth: 180,
      renderCell: (p) => safeFmt(p?.row?.createdAt),
      sortComparator: (_a, _b, p1, p2) =>
        new Date(p1?.row?.createdAt || 0) - new Date(p2?.row?.createdAt || 0),
    },
  ], []);

  return (
    <PageContainer
      title="Order Status History"
      breadcrumbs={[
        { title: 'Orders', path: '/home/order' },
        { title: 'Status History', path: '/home/history' },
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
            rowCount={rowsState.rowCount}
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
