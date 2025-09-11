export const INITIAL_INVENTORY_STORE = [
    {
        id: 1,
        product_id: 1,
        product_name: 'Product 1',
        reorder_point: 20,
        safety_level: 50,
        stock_amount: 120,
        created_at: '2025-01-01T00:00:00.000Z',
        updated_at: '2025-01-10T00:00:00.000Z',
    },
    {
        id: 2,
        product_id: 2,
        product_name: 'Product 2',
        reorder_point: 15,
        safety_level: 40,
        stock_amount: 60,
        created_at: '2025-01-02T00:00:00.000Z',
        updated_at: '2025-01-11T00:00:00.000Z',
    },
    {
        id: 3,
        product_id: 3,
        product_name: 'Product 3',
        reorder_point: 30,
        safety_level: 80,
        stock_amount: 200,
        created_at: '2025-01-03T00:00:00.000Z',
        updated_at: '2025-01-12T00:00:00.000Z',
    },
    {
        id: 4,
        product_id: 4,
        product_name: 'Product 4',
        reorder_point: 10,
        safety_level: 25,
        stock_amount: 40,
        created_at: '2025-01-04T00:00:00.000Z',
        updated_at: '2025-01-13T00:00:00.000Z',
    },
    {
        id: 5,
        product_id: 5,
        product_name: 'Product 5',
        reorder_point: 5,
        safety_level: 15,
        stock_amount: 8,
        created_at: '2025-01-05T00:00:00.000Z',
        updated_at: '2025-01-14T00:00:00.000Z',
    },
    {
        id: 6,
        product_id: 6,
        product_name: 'Product 6',
        reorder_point: 12,
        safety_level: 30,
        stock_amount: 45,
        created_at: '2025-01-06T00:00:00.000Z',
        updated_at: '2025-01-15T00:00:00.000Z',
    },
    {
        id: 7,
        product_id: 8,
        product_name: 'Product 8',
        reorder_point: 50,
        safety_level: 120,
        stock_amount: 300,
        created_at: '2025-01-07T00:00:00.000Z',
        updated_at: '2025-01-16T00:00:00.000Z',
    },
    {
        id: 8,
        product_id: 9,
        product_name: 'Product 9',
        reorder_point: 18,
        safety_level: 40,
        stock_amount: 22,
        created_at: '2025-01-08T00:00:00.000Z',
        updated_at: '2025-01-17T00:00:00.000Z',
    },
];

const STORAGE_KEY = 'inventory-store';

export function getInventoryStore() {
    try {
        const raw = localStorage.getItem(STORAGE_KEY);
        return raw ? JSON.parse(raw) : INITIAL_INVENTORY_STORE;
    } catch {
        return INITIAL_INVENTORY_STORE;
    }
}

export function setInventoryStore(rows) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(rows));
}

export async function getMany({ paginationModel, filterModel, sortModel }) {
    const store = getInventoryStore();
    let filtered = store.slice();

    if (filterModel?.items?.length) {
        for (const { field, value, operator } of filterModel.items) {
            if (!field || value == null || value === '') continue;

            filtered = filtered.filter((row) => {
                const v = row[field];
                const sV = String(v ?? '').toLowerCase();
                const sQuery = String(value).toLowerCase();

                switch (operator) {
                    case 'contains': return sV.includes(sQuery);
                    case 'equals': return v === value;
                    case 'startsWith': return sV.startsWith(sQuery);
                    case 'endsWith': return sV.endsWith(sQuery);
                    case '>': return v > value;
                    case '<': return v < value;
                    default: return true;
                }
            });
        }
    }

    if (filterModel?.quickFilterValues?.length) {
        const terms = filterModel.quickFilterValues.map(t => String(t).trim().toLowerCase()).filter(Boolean);
        if (terms.length) {
            filtered = filtered.filter((row) => {
                const hay = Object.values(row).join(' ').toLowerCase();
                return terms.every((t) => hay.includes(t));
            });
        }
    }

    if (sortModel?.length) {
        filtered.sort((a, b) => {
            for (const { field, sort } of sortModel) {
                if (a[field] < b[field]) return sort === 'asc' ? -1 : 1;
                if (a[field] > b[field]) return sort === 'asc' ? 1 : -1;
            }
            return 0;
        });
    }

    const page = paginationModel?.page ?? 0;
    const pageSize = paginationModel?.pageSize ?? 10;
    const start = page * pageSize;
    const end = start + pageSize;

    return {
        items: filtered.slice(start, end),
        itemCount: filtered.length,
    };
}

export async function getOne(inventoryId) {
    const store = getInventoryStore();
    const row = store.find((r) => r.id === Number(inventoryId));
    if (!row) throw new Error('Inventory row not found');
    return row;
}

export function createOne(data) {
    const store = getInventoryStore();

    const pid = Number(data?.product_id);
    if (!Number.isInteger(pid) || pid <= 0) throw new Error('product_id is required');

    if (store.some((r) => r.product_id === pid)) {
        throw new Error('This product already has an inventory row');
    }
    if (data.reorder_point == null) throw new Error('Reorder point is required');
    if (data.safety_level == null) throw new Error('Safety level is required');

    const product_name = String(data.product_name ?? '').trim();
    if (!product_name) throw new Error('product_name is required');

    const now = new Date().toISOString();
    const nextId = store.reduce((m, r) => Math.max(m, Number(r.id)), 0) + 1;

    const newRow = {
        id: nextId,
        product_id: pid,
        product_name,
        reorder_point: Number(data.reorder_point) || 0,
        safety_level: Number(data.safety_level) || 0,
        stock_amount: Number(data.stock_amount) || 0,
        created_at: now,
        updated_at: now,
    };

    setInventoryStore([...store, newRow]);
    return newRow;
}

export async function updateOne(inventoryId, data) {
    const store = getInventoryStore();
    const idNum = Number(inventoryId);
    let updated = null;

    const next = store.map((row) => {
        if (row.id !== idNum) return row;

        let nextRow = { ...row };

        if (data.product_id != null) {
            const newPid = Number(data.product_id);
            if (!Number.isInteger(newPid) || newPid <= 0) {
                throw new Error('product_id must be a positive integer');
            }
            if (newPid !== row.product_id && store.some((r) => r.product_id === newPid)) {
                throw new Error('This product already has an inventory row');
            }
            nextRow.product_id = newPid;
        }

        if (data.product_name != null) {
            const pn = String(data.product_name).trim();
            if (!pn) throw new Error('product_name is required');
            nextRow.product_name = pn;
        }

        updated = {
            ...nextRow,
            reorder_point: data.reorder_point != null ? Number(data.reorder_point) : nextRow.reorder_point,
            safety_level: data.safety_level != null ? Number(data.safety_level) : nextRow.safety_level,
            stock_amount: data.stock_amount != null ? Number(data.stock_amount) : nextRow.stock_amount,
            updated_at: new Date().toISOString(),
        };
        return updated;
    });

    if (!updated) throw new Error('Inventory row not found');
    setInventoryStore(next);
    return updated;
}

export async function deleteOne(inventoryId) {
    const store = getInventoryStore();
    const idNum = Number(inventoryId);
    const next = store.filter((r) => r.id !== idNum);
    if (next.length === store.length) throw new Error('Inventory row not found');
    setInventoryStore(next);
}

export function validate(row) {
    const issues = [];

    if (!Number.isInteger(Number(row.product_id)) || Number(row.product_id) <= 0) {
        issues.push({ message: 'product_id is required', path: ['product_id'] });
    }

    const product_name = String(row?.product_name ?? '').trim();
    if (!product_name) {
        issues.push({ message: 'Product name is required', path: ['product_name'] });
    } else if (product_name.length > 200) {
        issues.push({ message: 'Product name is too long (max 200)', path: ['product_name'] });
    }

    if (row.reorder_point == null || row.reorder_point === '') {
        issues.push({ message: 'Reorder point is required', path: ['reorder_point'] });
    } else if (!Number.isFinite(Number(row.reorder_point)) || Number(row.reorder_point) < 0) {
        issues.push({ message: 'Reorder point must be a non-negative number', path: ['reorder_point'] });
    }

    if (row.safety_level == null || row.safety_level === '') {
        issues.push({ message: 'Safety level is required', path: ['safety_level'] });
    } else if (!Number.isFinite(Number(row.safety_level)) || Number(row.safety_level) < 0) {
        issues.push({ message: 'Safety level must be a non-negative number', path: ['safety_level'] });
    }

    if (row.stock_amount != null && row.stock_amount !== '' &&
        (!Number.isFinite(Number(row.stock_amount)) || Number(row.stock_amount) < 0)) {
        issues.push({ message: 'Stock amount must be a non-negative number', path: ['stock_amount'] });
    }

    return { issues };
}


