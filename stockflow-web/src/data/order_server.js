const STORAGE_KEY = 'orders-store';
export const ORDER_STATUS = ['NOT_STARTED', 'IN_PROGRESS', 'COMPLETED'];

export const INITIAL_ORDERS_STORE = [
    {
        id: 1,
        status: 'NOT_STARTED',
        address: '221B Baker Street, London',
        created_at: '2025-01-02T08:00:00.000Z',
        updated_at: '2025-01-02T08:00:00.000Z',
        items: [
            { id: 1, order_id: 1, product_id: 1, product_name: 'Product 1', quantity: 2, unit_price: 12.49 },
            { id: 2, order_id: 1, product_id: 5, product_name: 'Product 5', quantity: 1, unit_price: 199.00 },
        ],
    },
    {
        id: 2,
        status: 'IN_PROGRESS',
        address: '742 Evergreen Terrace',
        created_at: '2025-01-05T10:00:00.000Z',
        updated_at: '2025-01-06T12:30:00.000Z',
        items: [
            { id: 3, order_id: 2, product_id: 3, product_name: 'Product 3', quantity: 4, unit_price: 8.50 },
        ],
    },
];

function getStore() {
    try {
        const raw = localStorage.getItem(STORAGE_KEY);
        return raw ? JSON.parse(raw) : INITIAL_ORDERS_STORE;
    } catch {
        return INITIAL_ORDERS_STORE;
    }
}
function setStore(rows) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(rows));
}

export function validate(order) {
    const issues = [];
    if (!ORDER_STATUS.includes(order.status)) {
        issues.push({ path: ['status'], message: 'Invalid status' });
    }
    if (!order.address || !String(order.address).trim()) {
        issues.push({ path: ['address'], message: 'Address is required' });
    }
    if (!Array.isArray(order.items) || order.items.length === 0) {
        issues.push({ path: ['items'], message: 'At least 1 item' });
    } else {
        order.items.forEach((it, idx) => {
            if (!Number.isInteger(Number(it.product_id)) || Number(it.product_id) <= 0) {
                issues.push({ path: ['items', idx, 'product_id'], message: 'product_id must be positive int' });
            }
            const pn = String(it.product_name ?? '').trim();
            if (!pn) {
                issues.push({ path: ['items', idx, 'product_name'], message: 'product_name is required' });
            } else if (pn.length > 200) {
                issues.push({ path: ['items', idx, 'product_name'], message: 'product_name too long (max 200)' });
            }
            if (!Number.isInteger(Number(it.quantity)) || Number(it.quantity) <= 0) {
                issues.push({ path: ['items', idx, 'quantity'], message: 'quantity must be positive int' });
            }
            if (!Number.isFinite(Number(it.unit_price)) || Number(it.unit_price) < 0) {
                issues.push({ path: ['items', idx, 'unit_price'], message: 'unit_price must be ≥ 0' });
            }
        });
    }
    return { issues };
}

export async function getMany({ paginationModel, filterModel, sortModel }) {
    let rows = getStore().slice();

    if (filterModel?.items?.length) {
        for (const { field, value, operator } of filterModel.items) {
            if (!field || value == null || value === '') continue;
            const q = String(value).toLowerCase();
            rows = rows.filter(r => {
                const v = r[field];
                const s = String(v ?? '').toLowerCase();
                if (operator === 'equals') return s === q;
                return s.includes(q);
            });
        }
    }

    if (sortModel?.length) {
        rows.sort((a, b) => {
            for (const { field, sort } of sortModel) {
                const av = a[field], bv = b[field];
                if (av < bv) return sort === 'asc' ? -1 : 1;
                if (av > bv) return sort === 'asc' ? 1 : -1;
            }
            return 0;
        });
    }

    const page = paginationModel?.page ?? 0;
    const pageSize = paginationModel?.pageSize ?? 10;
    const start = page * pageSize, end = start + pageSize;

    return { items: rows.slice(start, end), itemCount: rows.length };
}

export async function getOne(id) {
    const row = getStore().find(r => r.id === Number(id));
    if (!row) throw new Error('Order not found');
    return row;
}

export async function createOne(data) {
    const store = getStore();
    const { issues } = validate(data);
    if (issues.length) throw new Error(issues[0].message);

    const now = new Date().toISOString();
    const nextId = store.reduce((m, r) => Math.max(m, Number(r.id)), 0) + 1;

    let maxItemId = store.flatMap(o => o.items ?? []).reduce((m, i) => Math.max(m, i.id || 0), 0);
    const items = (data.items || []).map(it => {
        const pn = String(it.product_name ?? '').trim();
        return {
            id: ++maxItemId,
            order_id: nextId,
            product_id: Number(it.product_id),
            product_name: pn,
            quantity: Number(it.quantity),
            unit_price: Number(it.unit_price),
        };
    });

    const row = {
        id: nextId,
        status: data.status,
        address: data.address,
        created_at: now,
        updated_at: now,
        items,
    };
    setStore([...store, row]);
    return row;
}

export async function updateOne(id, data) {
    const store = getStore();
    const intId = Number(id);
    let updated = null;

    const next = store.map((row) => {
        if (row.id !== intId) return row;

        const draft = {
            ...row,
            status: data.status ?? row.status,
            address: data.address ?? row.address,
            items: Array.isArray(data.items) ? data.items : row.items,
        };
        const { issues } = validate(draft);
        if (issues.length) throw new Error(issues[0].message);

        let maxItemId = store.flatMap(o => o.items ?? []).reduce((m, i) => Math.max(m, i.id || 0), 0);
        draft.items = draft.items.map(it => {
            const pn = String(it.product_name ?? '').trim();
            return {
                id: it.id ?? ++maxItemId,
                order_id: intId,
                product_id: Number(it.product_id),
                product_name: pn,
                quantity: Number(it.quantity),
                unit_price: Number(it.unit_price),
            };
        });

        updated = { ...draft, updated_at: new Date().toISOString() };
        return updated;
    });

    if (!updated) throw new Error('Order not found');
    setStore(next);
    return updated;
}

export async function deleteOne(id) {
    const store = getStore();
    const intId = Number(id);
    const next = store.filter(r => r.id !== intId);
    if (next.length === store.length) throw new Error('Order not found');
    setStore(next);
}
