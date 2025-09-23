import { http } from "./server_tools";

const STORAGE_KEY = 'stockflow_current_tenant';

function getTenantStore() {
    try {
        const raw = localStorage.getItem(STORAGE_KEY);
        return raw ? JSON.parse(raw) : null;
    } catch {
        return null;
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
    const id = sessionStorage.getItem('stockflow_tenant_id');
    if (!id) {
        throw new Error('No current tenant selected');
    }
    const data = await http(`/api/tenants/${encodeURIComponent(String(id))}`, { method: 'GET' });
    if (data) setTenantStore(data);
    return data;
}

export async function createTenantApi(body) {
    const candidate = {
        name: String(body?.name ?? '').trim(),
        description: String(body?.description ?? ''),
    };
    const { issues } = validate(candidate);
    if (issues.length) {
        const err = new Error(issues[0].message);
        err.issues = issues;
        throw err;
    }
    return http('/api/tenants', { method: 'POST', body: candidate });
}

export async function getOne(_id) {
    if (_id == null) throw new Error('tenant id is required');
    return http(`/api/tenants/${encodeURIComponent(String(_id))}`, { method: 'GET' });
}

export async function updateCurrent(partial) {
    let id = sessionStorage.getItem('stockflow_tenant_id');
    if (!id) {
        const cached = getTenantStore();
        if (cached?.id != null) id = String(cached.id);
    }
    if (!id) throw new Error('No current tenant selected');

    const norm = {
        ...(partial.name !== undefined ? { name: String(partial.name).trim() } : {}),
        ...(partial.description !== undefined ? { description: String(partial.description) } : {}),
    };


    const curr = getTenantStore() || {};
    const candidate = { name: curr.name, description: curr.description, ...norm };
    const { issues } = validate(candidate);
    if (issues.length) {
        const err = new Error(issues[0].message);
        err.issues = issues;
        throw err;
    }

    const updated = await http(`/api/tenants/${encodeURIComponent(String(id))}`, {
        method: 'PATCH',
        body: norm,
    });

    if (updated) setTenantStore(updated);
    return updated;
}


export async function updateOne(_id, partial) {
    if (_id == null) throw new Error('tenant id is required');

    const norm = {
        ...(partial.name !== undefined ? { name: String(partial.name).trim() } : {}),
        ...(partial.description !== undefined ? { description: String(partial.description) } : {}),
    };

    return http(`/api/tenants/${encodeURIComponent(String(_id))}`, {
        method: 'PATCH',
        body: norm,
    });
}

export async function deleteCurrentTenant() {
    const id = sessionStorage.getItem('stockflow_tenant_id');
    if (!id) throw new Error('No current tenant selected');

    await http(`/api/tenants/${encodeURIComponent(String(id))}`, { method: 'DELETE' });
    return true;
}


