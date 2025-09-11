export const INITIAL_ACCESS = [
    { id: 1, name: 'Alice', email: 'alice@example.com', role: 'OWNER' },
    { id: 2, name: 'Bob', email: 'bob@example.com', role: 'ADMIN' },
    { id: 3, name: 'Carol', email: 'carol@example.com', role: 'MEMBER' },
    { id: 4, name: 'Dave', email: 'dave@example.com', role: 'MEMBER' },
];

export const ROLES = ['OWNER', 'ADMIN', 'MEMBER'];

const STORAGE_KEY = 'access-store';

function isValidEmail(e) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(e);
}

export function getAccessStore() {
    try {
        const raw = localStorage.getItem(STORAGE_KEY);
        const data = raw ? JSON.parse(raw) : INITIAL_ACCESS;
        return Array.isArray(data)
            ? data.map(r => ({ email: '', ...r }))
            : INITIAL_ACCESS;
    } catch {
        return INITIAL_ACCESS;
    }
}

export function setAccessStore(rows) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(rows));
}

export async function getMany({ paginationModel, filterModel, sortModel }) {
    const store = getAccessStore();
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
                    case 'equals': return String(v) === String(value);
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

export async function getOne(accessId) {
    const store = getAccessStore();
    const row = store.find((r) => r.id === Number(accessId));
    if (!row) throw new Error('Access row not found');
    return row;
}

export function createOne(data) {
    const store = getAccessStore();

    const name = String(data?.name ?? '').trim();
    const email = String(data?.email ?? '').trim().toLowerCase();
    const role = String(data?.role ?? '').trim();

    if (!name) throw new Error('name is required');
    if (!email) throw new Error('email is required');
    if (!isValidEmail(email)) throw new Error('email is invalid');
    if (!ROLES.includes(role)) throw new Error(`role must be one of: ${ROLES.join(', ')}`);

    if (store.some(r => String(r.email ?? '').toLowerCase() === email)) {
        throw new Error('email already exists');
    }

    const nextId = store.reduce((m, r) => Math.max(m, Number(r.id)), 0) + 1;
    const newRow = { id: nextId, name, email, role };

    setAccessStore([...store, newRow]);
    return newRow;
}

export async function updateOne(accessId, data) {
    const store = getAccessStore();
    const idNum = Number(accessId);
    let updated = null;

    const next = store.map((row) => {
        if (row.id !== idNum) return row;

        let name = row.name;
        let email = row.email;
        let role = row.role;

        if (data.name != null) {
            const n = String(data.name).trim();
            if (!n) throw new Error('name is required');
            name = n;
        }

        if (data.email != null) {
            const e = String(data.email).trim().toLowerCase();
            if (!e) throw new Error('email is required');
            if (!isValidEmail(e)) throw new Error('email is invalid');
            if (e !== String(row.email ?? '').toLowerCase()
                && store.some(r => String(r.email ?? '').toLowerCase() === e)) {
                throw new Error('email already exists');
            }
            email = e;
        }

        if (data.role != null) {
            const r = String(data.role).trim();
            if (!ROLES.includes(r)) throw new Error(`role must be one of: ${ROLES.join(', ')}`);
            role = r;
        }

        updated = { ...row, name, email, role };
        return updated;
    });

    if (!updated) throw new Error('Access row not found');
    setAccessStore(next);
    return updated;
}

export async function deleteOne(accessId) {
    const store = getAccessStore();
    const idNum = Number(accessId);
    const next = store.filter((r) => r.id !== idNum);
    if (next.length === store.length) throw new Error('Access row not found');
    setAccessStore(next);
}

export function validate(row) {
    const issues = [];

    if (!row || String(row.name ?? '').trim() === '') {
        issues.push({ message: 'name is required', path: ['name'] });
    }
    const e = String(row?.email ?? '').trim();
    if (!e) {
        issues.push({ message: 'email is required', path: ['email'] });
    } else if (!isValidEmail(e)) {
        issues.push({ message: 'email is invalid', path: ['email'] });
    }

    if (!row || !ROLES.includes(String(row.role ?? '').trim())) {
        issues.push({ message: `role must be one of: ${ROLES.join(', ')}`, path: ['role'] });
    }

    return { issues };
}
