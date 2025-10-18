import * as React from 'react';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import IconButton from '@mui/material/IconButton';
import Stack from '@mui/material/Stack';
import Tooltip from '@mui/material/Tooltip';
import { DataGrid, GridActionsCellItem, gridClasses } from '@mui/x-data-grid';
import RefreshIcon from '@mui/icons-material/Refresh';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import { useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import { useDialogs } from '../hooks/useDialogs/useDialogs';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
  searchMany as getInventory,
  deleteOne as deleteInventoryRow,
} from '../data/inventory_api';
import PageContainer from './PageContainer';
import dayjs from 'dayjs';

const INITIAL_PAGE_SIZE = 10;

export default function InventoryList() {
  const { pathname } = useLocation();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const dialogs = useDialogs();
  const notifications = useNotifications();

  const tenantId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_tenant_id');
    return Number(v ?? '1');
  }, []);

  const [paginationModel, setPaginationModel] = React.useState({
    page: searchParams.get('page') ? Number(searchParams.get('page')) : 0,
    pageSize: searchParams.get('pageSize') ? Number(searchParams.get('pageSize')) : INITIAL_PAGE_SIZE,
  });
  const [filterModel, setFilterModel] = React.useState(
    searchParams.get('filter')
      ? JSON.parse(searchParams.get('filter') ?? '')
      : { items: [], quickFilterValues: [] },
  );
  const [sortModel, setSortModel] = React.useState(
    searchParams.get('sort') ? JSON.parse(searchParams.get('sort') ?? '') : [],
  );

  const [rowsState, setRowsState] = React.useState({ rows: [], rowCount: 0 });
  const [isLoading, setIsLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const handlePaginationModelChange = React.useCallback(
    (model) => {
      setPaginationModel(model);
      searchParams.set('page', String(model.page));
      searchParams.set('pageSize', String(model.pageSize));
      const s = searchParams.toString();
      navigate(`${pathname}${s ? '?' : ''}${s}`);
    },
    [navigate, pathname, searchParams],
  );

  const handleFilterModelChange = React.useCallback(
    (model) => {
      setFilterModel(model);
      if (model.items.length > 0 || (model.quickFilterValues && model.quickFilterValues.length > 0)) {
        searchParams.set('filter', JSON.stringify(model));
      } else {
        searchParams.delete('filter');
      }
      const s = searchParams.toString();
      navigate(`${pathname}${s ? '?' : ''}${s}`);
    },
    [navigate, pathname, searchParams],
  );

  const handleSortModelChange = React.useCallback(
    (model) => {
      setSortModel(model);
      if (model.length > 0) searchParams.set('sort', JSON.stringify(model));
      else searchParams.delete('sort');
      const s = searchParams.toString();
      navigate(`${pathname}${s ? '?' : ''}${s}`);
    },
    [navigate, pathname, searchParams],
  );

  const loadData = React.useCallback(async () => {
    setError(null);
    setIsLoading(true);
    try {
      const listData = await getInventory(tenantId, {
        paginationModel,
        sortModel,
        filterModel,
      });

      const serverRows =
        listData?.rows ??
        listData?.items ??
        listData?.content ??
        [];
      const total =
        listData?.rowCount ??
        listData?.total ??
        listData?.totalElements ??
        serverRows.length;

      const rows = serverRows.map((r) => ({
        id: r.productId,
        productId: r.productId,
        productName: r.productName ?? r.product_name ?? '-',
        reorderPoint: r.reorderPoint ?? 0,
        safetyLevel: r.safetyLevel ?? 0,
        onHand: (r.onHand ?? r.stockAmount ?? 0),
        createdAt: r.createdAt,
        updatedAt: r.updatedAt,
      }));

      setRowsState({ rows, rowCount: Number(total) });
    } catch (e) {
      setError(e);
    }
    setIsLoading(false);
  }, [tenantId, paginationModel, sortModel, filterModel]);

  React.useEffect(() => { loadData(); }, [loadData]);

  const handleRefresh = React.useCallback(() => { if (!isLoading) loadData(); }, [isLoading, loadData]);

  const handleRowClick = React.useCallback(
    ({ row }) => navigate(`/home/inventory/${row.productId}`),
    [navigate],
  );

  const handleRowEdit = React.useCallback(
    (row) => () => navigate(`/home/inventory/${row.productId}/edit`),
    [navigate],
  );

  const handleRowDelete = React.useCallback(
    (row) => async () => {
      const confirmed = await dialogs.confirm(
        `Delete record for Product #${row.productId}?`,
        { title: 'Delete inventory row?', severity: 'error', okText: 'Delete', cancelText: 'Cancel' },
      );
      if (!confirmed) return;

      setIsLoading(true);
      try {
        await deleteInventoryRow(tenantId, row.productId);
        notifications.show('Inventory row deleted.', { severity: 'success', autoHideDuration: 3000 });
        loadData();
      } catch (e) {
        notifications.show(`Failed to delete. Reason: ${e.message}`, { severity: 'error', autoHideDuration: 3000 });
      }
      setIsLoading(false);
    },
    [tenantId, dialogs, notifications, loadData],
  );

  const initialState = React.useMemo(
    () => ({ pagination: { paginationModel: { pageSize: INITIAL_PAGE_SIZE } } }),
    [],
  );
  const safeFmt = (raw) => (raw ? dayjs(raw).format('YYYY-MM-DD HH:mm') : '-');

  const columns = React.useMemo(
    () => [
      { field: 'id', headerName: 'Product ID', minWidth: 110, type: 'number' },
      { field: 'productName', headerName: 'Product Name', minWidth: 200 },
      { field: 'reorderPoint', headerName: 'Reorder Point', minWidth: 120, type: 'number' },
      { field: 'safetyLevel', headerName: 'Safety Level', minWidth: 120, type: 'number' },
      { field: 'onHand', headerName: 'Stock', minWidth: 100, type: 'number' },
      {
        field: 'createdAt',
        headerName: 'Created At',
        minWidth: 180,
        renderCell: (params) => safeFmt(params?.row?.createdAt),
        sortComparator: (_a, _b, p1, p2) =>
          new Date(p1?.row?.createdAt || 0) - new Date(p2?.row?.createdAt || 0),
      },
      {
        field: 'updatedAt',
        headerName: 'Updated At',
        minWidth: 180,
        renderCell: (params) => safeFmt(params?.row?.updatedAt),
        sortComparator: (_a, _b, p1, p2) =>
          new Date(p1?.row?.updatedAt || 0) - new Date(p2?.row?.updatedAt || 0),
      },
      {
        field: 'actions',
        type: 'actions',
        flex: 1,
        align: 'right',
        getActions: ({ row }) => [
          <GridActionsCellItem key="edit" icon={<EditIcon />} label="Edit" onClick={handleRowEdit(row)} />,
          <GridActionsCellItem
            key="delete"
            icon={<DeleteIcon />}
            label="Delete"
            onClick={handleRowDelete(row)}
            sx={{ color: 'error.main' }}
          />,
        ],
      },
    ],
    [handleRowEdit, handleRowDelete],
  );

  return (
    <PageContainer
      title="Inventory Overview"
      breadcrumbs={[{ title: 'Inventory', path: '/home/inventory' }]}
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
            columns={columns.map((c) =>
              c.field === 'actions' || c.type === 'actions'
                ? c
                : { ...c, align: c.align ?? 'left', headerAlign: c.headerAlign ?? 'left' },
            )}
            getRowId={(row) => row.id}
            pagination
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
            onRowClick={handleRowClick}
            loading={isLoading}
            initialState={initialState}
            showToolbar
            pageSizeOptions={[5, INITIAL_PAGE_SIZE, 25]}
            sx={{
              [`& .${gridClasses.columnHeader}, & .${gridClasses.cell}`]: { outline: 'transparent' },
              [`& .${gridClasses.columnHeader}:focus-within, & .${gridClasses.cell}:focus-within`]: { outline: 'none' },
              [`& .${gridClasses.row}:hover`]: { cursor: 'pointer' },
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
