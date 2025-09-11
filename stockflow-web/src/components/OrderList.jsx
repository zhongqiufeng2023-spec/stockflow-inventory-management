import * as React from 'react';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import IconButton from '@mui/material/IconButton';
import Stack from '@mui/material/Stack';
import Tooltip from '@mui/material/Tooltip';
import { DataGrid, GridActionsCellItem, gridClasses } from '@mui/x-data-grid';
import AddIcon from '@mui/icons-material/Add';
import RefreshIcon from '@mui/icons-material/Refresh';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import { useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import { useDialogs } from '../hooks/useDialogs/useDialogs';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
    getMany as getOrders,
    deleteOne as deleteOrder,
} from '../data/order_server';
import PageContainer from './PageContainer';
import dayjs from 'dayjs';

const INITIAL_PAGE_SIZE = 10;
export default function OrderList() {
    const { pathname } = useLocation();
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();

    const dialogs = useDialogs();
    const notifications = useNotifications();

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
        setSortModel(model);
        if (model.length > 0) searchParams.set('sort', JSON.stringify(model));
        else searchParams.delete('sort');
        syncSearch();
    }, [searchParams, syncSearch]);

    const loadData = React.useCallback(async () => {
        setError(null);
        setIsLoading(true);
        try {
            const listData = await getOrders({ paginationModel, sortModel, filterModel });
            setRowsState({ rows: listData.items, rowCount: listData.itemCount });
        } catch (e) {
            setError(e);
        }
        setIsLoading(false);
    }, [paginationModel, sortModel, filterModel]);

    React.useEffect(() => { loadData(); }, [loadData]);

    const handleRefresh = React.useCallback(() => { if (!isLoading) loadData(); }, [isLoading, loadData]);

    const handleRowClick = React.useCallback(
        ({ row }) => navigate(`/home/order/${row.id}`),
        [navigate],
    );

    const handleCreateClick = React.useCallback(() => navigate('/home/order/new'), [navigate]);

    const handleRowEdit = React.useCallback(
        (row) => () => navigate(`/home/order/${row.id}/edit`),
        [navigate],
    );

    const handleRowDelete = React.useCallback(
        (row) => async () => {
            const ok = await dialogs.confirm(
                `Delete order #${row.id}?`,
                { title: 'Delete order?', severity: 'error', okText: 'Delete', cancelText: 'Cancel' },
            );
            if (!ok) return;

            setIsLoading(true);
            try {
                await deleteOrder(row.id);
                notifications.show('Order deleted.', { severity: 'success', autoHideDuration: 3000 });
                loadData();
            } catch (e) {
                notifications.show(`Failed to delete. Reason: ${e.message}`, { severity: 'error', autoHideDuration: 3000 });
            }
            setIsLoading(false);
        },
        [dialogs, notifications, loadData],
    );

    const initialState = React.useMemo(
        () => ({ pagination: { paginationModel: { pageSize: INITIAL_PAGE_SIZE } } }),
        [],
    );

    const fmtMoney = (n) =>
        new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' })
            .format(Number(n || 0));
    const calcTotal = (row) => {
        if (Array.isArray(row?.items)) {
            return row.items.reduce(
                (sum, it) => sum + Number(it.quantity || 0) * Number(it.unit_price || 0),
                0
            );
        }
        return Number(row?.total_amount || 0);
    };
    const safeFmt = (raw) => (raw ? dayjs(raw).format('YYYY-MM-DD HH:mm') : '-');
    const columns = React.useMemo(
        () => [
            { field: 'id', headerName: 'ID', minWidth: 80, type: 'number' },
            { field: 'status', headerName: 'Status', minWidth: 120 },
            { field: 'address', headerName: 'Address', minWidth: 200, flex: 1 },

            {
                field: 'items_count',
                headerName: 'Items',
                minWidth: 90,
                type: 'number',
                renderCell: (params) => {
                    const row = params?.row || {};
                    const n = Array.isArray(row.items) ? row.items.length : (row.items_count ?? 0);
                    return String(n);
                },
            },

            {
                field: 'total_amount',
                headerName: 'Total',
                minWidth: 120,
                type: 'number',
                renderCell: (params) => fmtMoney(calcTotal(params?.row)),
            },
            {
                field: 'created_at',
                headerName: 'Created At',
                minWidth: 180,
                renderCell: (params) => safeFmt(params?.row?.created_at),
                sortComparator: (_a, _b, p1, p2) =>
                    new Date(p1?.row?.created_at || 0) - new Date(p2?.row?.created_at || 0),
            },
            {
                field: 'updated_at',
                headerName: 'Updated At',
                minWidth: 180,
                renderCell: (params) => safeFmt(params?.row?.updated_at),
                sortComparator: (_a, _b, p1, p2) =>
                    new Date(p1?.row?.updated_at || 0) - new Date(p2?.row?.updated_at || 0),
            },
            {
                field: 'actions',
                type: 'actions',
                flex: 1,
                align: 'right',
                getActions: ({ row }) => [
                    <GridActionsCellItem key="edit" icon={<EditIcon />} label="Edit" onClick={handleRowEdit(row)} />,
                    <GridActionsCellItem key="delete" icon={<DeleteIcon />} label="Delete" onClick={handleRowDelete(row)} sx={{ color: 'error.main' }} />,
                ],
            },
        ],
        [handleRowEdit, handleRowDelete],
    );

    return (
        <PageContainer
            title="Orders Overview"
            breadcrumbs={[{ title: 'Order', path: '/home/order' }]}
            actions={
                <Stack direction="row" alignItems="center" spacing={1}>
                    <Tooltip title="Reload data" placement="right" enterDelay={1000}>
                        <div>
                            <IconButton size="small" aria-label="refresh" onClick={handleRefresh}>
                                <RefreshIcon />
                            </IconButton>
                        </div>
                    </Tooltip>
                    <Button variant="contained" onClick={handleCreateClick} startIcon={<AddIcon />}>
                        Create
                    </Button>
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
                            (c.field === 'actions' || c.type === 'actions')
                                ? c
                                : { ...c, align: c.align ?? 'left', headerAlign: c.headerAlign ?? 'left' }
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



