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
import { getMany as getHistory } from '../data/history_server';

const INITIAL_PAGE_SIZE = 10;

export default function HistoryPage() {
    const { pathname } = useLocation();
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();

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
            const listData = await getHistory({ paginationModel, sortModel, filterModel });
            setRowsState({ rows: listData.items, rowCount: listData.itemCount });
        } catch (e) {
            setError(e);
        }
        setIsLoading(false);
    }, [paginationModel, sortModel, filterModel]);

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
            NOT_START: { label: 'Not start', color: 'error' },
            IN_PROGRESS: { label: 'In progress', color: 'default' },
            COMPLETED: { label: 'Completed', color: 'success' },
        };
        const cfg = map[v] || { label: v, color: 'default' };
        return <Chip size="small" variant="outlined" color={cfg.color} label={cfg.label} />;
    };

    const columns = React.useMemo(() => [
        { field: 'id', headerName: 'ID', minWidth: 80, type: 'number' },

        { field: 'ref_order_id', headerName: 'Order ID', minWidth: 110, type: 'number' },

        {
            field: 'to_status',
            headerName: 'To Status',
            minWidth: 160,
            renderCell: (p) => <StatusChip value={p?.row?.to_status} />,
            sortComparator: (a, b) => String(a || '').localeCompare(String(b || '')),
        },

        {
            field: 'created_by_id',
            headerName: 'Operator ID',
            minWidth: 120,
            type: 'number',
            renderCell: (p) => p?.row?.created_by_id ?? '-',
        },

        {
            field: 'created_by_name',
            headerName: 'Operator Name',
            minWidth: 120,
            renderCell: (p) => p?.row?.created_by_name ?? 'SYSTEM',
            flex: 1,
        },

        {
            field: 'created_at',
            headerName: 'Created At',
            minWidth: 180,
            renderCell: (p) => safeFmt(p?.row?.created_at),
            sortComparator: (_a, _b, p1, p2) =>
                new Date(p1?.row?.created_at || 0) - new Date(p2?.row?.created_at || 0),
        },
    ], []);

    return (
        <PageContainer
            title="Order Status History"
            breadcrumbs={[
                { title: 'Orders', path: '/home/order' },
                { title: 'Status History', path: '/home/order-status-history' },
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
