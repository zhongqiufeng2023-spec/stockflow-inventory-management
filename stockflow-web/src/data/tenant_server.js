export const INITIAL_TENANT = {
    id: 1,
    name: 'Demo Tenant',
    description: 'This is your tenant description.',
    created_at: '2025-01-01T00:00:00.000Z',
    updated_at: '2025-01-01T00:00:00.000Z',
};

const STORAGE_KEY = 'tenant-store';

export function getTenantStore() {
    try {
        const raw = localStorage.getItem(STORAGE_KEY);
        const obj = raw ? JSON.parse(raw) : INITIAL_TENANT;
        if (!obj || typeof obj !== 'object') return INITIAL_TENANT;

        return {
            id: Number(obj.id) || INITIAL_TENANT.id,
            name: String(obj.name ?? '').trim(),
            description: String(obj.description ?? ''),
            created_at: obj.created_at ?? INITIAL_TENANT.created_at,
            updated_at: obj.updated_at ?? INITIAL_TENANT.updated_at,
        };
    } catch {
        return INITIAL_TENANT;
    }
}

export function setTenantStore(row) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(row));
}

export function validate(row) {
    const issues = [];
    const name = String(row?.name ?? '').trim();
    const description = String(row?.description ?? '');

    if (!name) {
        issues.push({ message: 'Tenant name is required', path: ['name'] });
    } else if (name.length > 120) {
        issues.push({ message: 'Tenant name is too long (max 120)', path: ['name'] });
    }

    if (description.length > 4000) {
        issues.push({ message: 'Description is too long (max 4000)', path: ['description'] });
    }

    return { issues };
}

export async function getCurrent() {
    return getTenantStore();
}

export async function getOne(_id) {
    return getTenantStore();
}

export async function updateCurrent(partial) {
    const curr = getTenantStore();

    const next = {
        ...curr,
        ...(partial.name !== undefined ? { name: String(partial.name).trim() } : {}),
        ...(partial.description !== undefined ? { description: String(partial.description) } : {}),
        updated_at: new Date().toISOString(),
    };

    const { issues } = validate(next);
    if (issues.length) {
        const err = new Error(issues[0].message);
        err.issues = issues;
        throw err;
    }

    setTenantStore(next);
    return next;
}

export async function updateOne(_id, partial) {
    return updateCurrent(partial);
}

export function resetTenant() {
    setTenantStore({ ...INITIAL_TENANT, updated_at: new Date().toISOString() });
}
