const PRODUCT_NAMES = {
    1: 'Smart Bulb A19',
    2: 'Wi-Fi Plug Mini',
    3: 'Cotton Bath Towel',
    4: 'Arabica Coffee Beans 500g',
    5: 'Robot Vacuum V1',
    6: 'Chef Knife 8"',
    7: 'Cat Litter 10kg',
    8: 'A4 Notebook 200 Sheets',
    9: 'Shampoo 500ml',
    10: 'Yoga Mat 6mm',
    11: 'Building Blocks Set',
    12: 'HDMI Cable 2m',
};

export const INITIAL_STOCK_LEDGER = [
    { id: 1, product_id: 1, ref_order_id: 1001, create_by_id: 1, created_at: '2025-08-01T09:00:00.000Z', quantity_delta: 5 },
    { id: 2, product_id: 2, ref_order_id: null, create_by_id: 2, created_at: '2025-08-01T10:30:00.000Z', quantity_delta: -2 },
    { id: 3, product_id: 3, ref_order_id: null, create_by_id: 3, created_at: '2025-08-02T08:15:00.000Z', quantity_delta: 3 },
    { id: 4, product_id: 4, ref_order_id: null, create_by_id: 4, created_at: '2025-08-02T13:45:00.000Z', quantity_delta: -1 },
    { id: 5, product_id: 5, ref_order_id: 1005, create_by_id: 5, created_at: '2025-08-03T11:20:00.000Z', quantity_delta: 7 },
    { id: 6, product_id: 6, ref_order_id: null, create_by_id: 6, created_at: '2025-08-03T16:05:00.000Z', quantity_delta: -4 },
    { id: 7, product_id: 7, ref_order_id: null, create_by_id: 1, created_at: '2025-08-04T09:50:00.000Z', quantity_delta: 6 },
    { id: 8, product_id: 8, ref_order_id: null, create_by_id: 2, created_at: '2025-08-04T14:10:00.000Z', quantity_delta: -3 },
    { id: 9, product_id: 9, ref_order_id: null, create_by_id: 3, created_at: '2025-08-05T10:00:00.000Z', quantity_delta: 2 },
    { id: 10, product_id: 10, ref_order_id: 1010, create_by_id: 4, created_at: '2025-08-05T15:25:00.000Z', quantity_delta: -5 },
    { id: 11, product_id: 11, ref_order_id: null, create_by_id: 5, created_at: '2025-08-06T12:40:00.000Z', quantity_delta: 4 },
    { id: 12, product_id: 12, ref_order_id: null, create_by_id: 6, created_at: '2025-08-06T18:55:00.000Z', quantity_delta: -1 },
    { id: 13, product_id: 1, ref_order_id: 1013, create_by_id: 1, created_at: '2025-08-07T09:15:00.000Z', quantity_delta: 8 },
    { id: 14, product_id: 2, ref_order_id: null, create_by_id: 2, created_at: '2025-08-07T17:30:00.000Z', quantity_delta: -2 },
    { id: 15, product_id: 3, ref_order_id: null, create_by_id: 3, created_at: '2025-08-08T08:05:00.000Z', quantity_delta: 5 },
    { id: 16, product_id: 4, ref_order_id: null, create_by_id: 4, created_at: '2025-08-08T13:45:00.000Z', quantity_delta: -6 },
    { id: 17, product_id: 5, ref_order_id: null, create_by_id: 5, created_at: '2025-08-09T11:00:00.000Z', quantity_delta: 1 },
    { id: 18, product_id: 6, ref_order_id: null, create_by_id: 6, created_at: '2025-08-09T16:20:00.000Z', quantity_delta: -3 },
    { id: 19, product_id: 7, ref_order_id: 1019, create_by_id: 1, created_at: '2025-08-10T10:35:00.000Z', quantity_delta: 9 },
    { id: 20, product_id: 8, ref_order_id: null, create_by_id: 2, created_at: '2025-08-10T14:55:00.000Z', quantity_delta: -2 },
    { id: 21, product_id: 9, ref_order_id: null, create_by_id: 3, created_at: '2025-08-11T09:25:00.000Z', quantity_delta: 3 },
    { id: 22, product_id: 10, ref_order_id: null, create_by_id: 4, created_at: '2025-08-11T15:05:00.000Z', quantity_delta: -4 },
    { id: 23, product_id: 11, ref_order_id: null, create_by_id: 5, created_at: '2025-08-12T12:15:00.000Z', quantity_delta: 6 },
    { id: 24, product_id: 12, ref_order_id: null, create_by_id: 6, created_at: '2025-08-12T19:40:00.000Z', quantity_delta: -1 },
    { id: 25, product_id: 1, ref_order_id: null, create_by_id: 1, created_at: '2025-08-13T09:45:00.000Z', quantity_delta: 2 },
    { id: 26, product_id: 2, ref_order_id: null, create_by_id: 2, created_at: '2025-08-13T16:10:00.000Z', quantity_delta: -2 },
    { id: 27, product_id: 3, ref_order_id: 1027, create_by_id: 3, created_at: '2025-08-14T08:30:00.000Z', quantity_delta: 7 },
    { id: 28, product_id: 4, ref_order_id: null, create_by_id: 4, created_at: '2025-08-14T13:55:00.000Z', quantity_delta: -3 },
    { id: 29, product_id: 5, ref_order_id: null, create_by_id: 5, created_at: '2025-08-15T11:05:00.000Z', quantity_delta: 4 },
    { id: 30, product_id: 6, ref_order_id: 1030, create_by_id: 6, created_at: '2025-08-15T17:25:00.000Z', quantity_delta: -5 },
];

function rowsBase() {
    return INITIAL_STOCK_LEDGER.map((r) => ({
        ...r,
        product_name: PRODUCT_NAMES[r.product_id] ?? `#${r.product_id}`,
    }));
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
    if (!row) throw new Error('Ledger entry not found');
    return row;
}

