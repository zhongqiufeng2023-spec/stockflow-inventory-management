export const INITIAL_ORDER_STATUS_HISTORY = [
    { id: 1, ref_order_id: 1001, created_by_id: 1, created_at: '2025-08-01T09:00:00.000Z', to_status: 'NOT_START' },
    { id: 2, ref_order_id: 1001, created_by_id: 2, created_at: '2025-08-01T11:30:00.000Z', to_status: 'IN_PROGRESS' },
    { id: 3, ref_order_id: 1001, created_by_id: 3, created_at: '2025-08-02T15:10:00.000Z', to_status: 'COMPLETED' },

    { id: 4, ref_order_id: 1002, created_by_id: 2, created_at: '2025-08-02T08:45:00.000Z', to_status: 'NOT_START' },
    { id: 5, ref_order_id: 1002, created_by_id: 2, created_at: '2025-08-02T12:00:00.000Z', to_status: 'IN_PROGRESS' },
    { id: 6, ref_order_id: 1002, created_by_id: 4, created_at: '2025-08-03T10:20:00.000Z', to_status: 'COMPLETED' },

    { id: 7, ref_order_id: 1003, created_by_id: 1, created_at: '2025-08-03T09:05:00.000Z', to_status: 'NOT_START' },
    { id: 8, ref_order_id: 1003, created_by_id: 5, created_at: '2025-08-03T16:40:00.000Z', to_status: 'IN_PROGRESS' },

    { id: 9, ref_order_id: 1004, created_by_id: 3, created_at: '2025-08-04T10:15:00.000Z', to_status: 'NOT_START' },
    { id: 10, ref_order_id: 1004, created_by_id: 3, created_at: '2025-08-05T09:30:00.000Z', to_status: 'IN_PROGRESS' },
    { id: 11, ref_order_id: 1004, created_by_id: 3, created_at: '2025-08-05T18:55:00.000Z', to_status: 'COMPLETED' },

    { id: 12, ref_order_id: 1005, created_by_id: 2, created_at: '2025-08-06T08:10:00.000Z', to_status: 'NOT_START' },
    { id: 13, ref_order_id: 1005, created_by_id: 6, created_at: '2025-08-06T14:25:00.000Z', to_status: 'IN_PROGRESS' },

    { id: 14, ref_order_id: 1006, created_by_id: 4, created_at: '2025-08-07T11:05:00.000Z', to_status: 'NOT_START' },
    { id: 15, ref_order_id: 1006, created_by_id: 4, created_at: '2025-08-07T17:45:00.000Z', to_status: 'IN_PROGRESS' },
    { id: 16, ref_order_id: 1006, created_by_id: 5, created_at: '2025-08-08T13:15:00.000Z', to_status: 'COMPLETED' },

    { id: 17, ref_order_id: 1007, created_by_id: 1, created_at: '2025-08-09T09:25:00.000Z', to_status: 'NOT_START' },
    { id: 18, ref_order_id: 1007, created_by_id: 2, created_at: '2025-08-09T15:00:00.000Z', to_status: 'IN_PROGRESS' },

    { id: 19, ref_order_id: 1008, created_by_id: 3, created_at: '2025-08-10T10:55:00.000Z', to_status: 'NOT_START' },
    { id: 20, ref_order_id: 1008, created_by_id: 3, created_at: '2025-08-10T18:35:00.000Z', to_status: 'IN_PROGRESS' },
    { id: 21, ref_order_id: 1008, created_by_id: 6, created_at: '2025-08-11T12:05:00.000Z', to_status: 'COMPLETED' },

    { id: 22, ref_order_id: 1009, created_by_id: 2, created_at: '2025-08-12T09:40:00.000Z', to_status: 'NOT_START' },

    { id: 23, ref_order_id: 1010, created_by_id: 5, created_at: '2025-08-13T08:20:00.000Z', to_status: 'NOT_START' },
    { id: 24, ref_order_id: 1010, created_by_id: 5, created_at: '2025-08-13T16:45:00.000Z', to_status: 'IN_PROGRESS' },
];

function rowsBase() {
    return INITIAL_ORDER_STATUS_HISTORY.map(r => ({ ...r }));
}

export async function getMany({ paginationModel, filterModel, sortModel }) {
    let rows = rowsBase();

    if (filterModel?.items?.length) {
        for (const { field, value, operator } of filterModel.items) {
            if (!field || value == null || value === '') continue;

            rows = rows.filter((row) => {
                const v = row[field];
                const sv = String(v ?? '').toLowerCase();
                const sq = String(value).toLowerCase();

                switch (operator) {
                    case 'contains': return sv.includes(sq);
                    case 'equals': return v === value;
                    case 'startsWith': return sv.startsWith(sq);
                    case 'endsWith': return sv.endsWith(sq);
                    case '>': return Number(v) > Number(value);
                    case '<': return Number(v) < Number(value);
                    case '>=': return Number(v) >= Number(value);
                    case '<=': return Number(v) <= Number(value);
                    case 'onOrAfter': return new Date(v).getTime() >= new Date(value).getTime();
                    case 'onOrBefore': return new Date(v).getTime() <= new Date(value).getTime();
                    default: return true;
                }
            });
        }
    }

    if (filterModel?.quickFilterValues?.length) {
        const terms = filterModel.quickFilterValues
            .map((t) => String(t).trim().toLowerCase())
            .filter(Boolean);
        if (terms.length) {
            rows = rows.filter((row) => {
                const hay = Object.values(row).join(' ').toLowerCase();
                return terms.every((t) => hay.includes(t));
            });
        }
    }

    if (sortModel?.length) {
        rows.sort((a, b) => {
            for (const { field, sort } of sortModel) {
                const va = a[field], vb = b[field];
                if (va < vb) return sort === 'asc' ? -1 : 1;
                if (va > vb) return sort === 'asc' ? 1 : -1;
            }
            return 0;
        });
    }

    const page = paginationModel?.page ?? 0;
    const pageSize = paginationModel?.pageSize ?? 10;
    const start = page * pageSize;
    const end = start + pageSize;

    return { items: rows.slice(start, end), itemCount: rows.length };
}

export async function getOne(id) {
    const row = rowsBase().find((r) => r.id === Number(id));
    if (!row) throw new Error('Order status history not found');
    return row;
}
