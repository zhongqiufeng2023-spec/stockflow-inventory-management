import { http } from './server_tools';

export const ROLES = ['OWNER', 'ADMIN', 'MEMBER'];

function isValidEmail(e) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(e || '').trim());
}

function getCurrentTenantId() {
    const id = sessionStorage.getItem('stockflow_tenant_id');
    if (!id) throw new Error('No current tenant selected');
    return String(id);
}

export function validate(row) {
    const issues = [];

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

export async function getMany({ paginationModel, filterModel, sortModel } = {}) {
    const tenantId = getCurrentTenantId();

    const body = {
        paginationModel: {
            page: Number(paginationModel?.page ?? 0),
            pageSize: Number(paginationModel?.pageSize ?? 10),
        },
        filterModel: {
            items: Array.isArray(filterModel?.items) ? filterModel.items : [],
            quickFilterValues: Array.isArray(filterModel?.quickFilterValues)
                ? filterModel.quickFilterValues
                : [],
        },
        sortModel: Array.isArray(sortModel) ? sortModel : [],
    };

    return http(`/api/tenants/${encodeURIComponent(tenantId)}/access/search`, {
        method: 'POST',
        body,
    });
}

export async function getOne(accessId) {
    const tenantId = getCurrentTenantId();
    const body = {
        paginationModel: { page: 0, pageSize: 1 },
        filterModel: {
            items: [{ field: 'id', value: String(accessId), operator: 'equals' }],
            quickFilterValues: [],
        },
        sortModel: [],
    };
    const data = await http(`/api/tenants/${encodeURIComponent(tenantId)}/access/search`, {
        method: 'POST',
        body,
    });
    const row = data?.items?.[0];
    if (!row) throw new Error('Access row not found');
    return row;
}

export async function createOne(data) {
    const tenantId = getCurrentTenantId();

    const candidate = {
        email: String(data?.email ?? '').trim().toLowerCase(),
        role: String(data?.role ?? '').trim(),
    };
    console.log(candidate)
    const { issues } = validate(candidate);
    if (issues.length) {
        const err = new Error(issues[0].message);
        err.issues = issues;
        throw err;
    }

    return http(`/api/tenants/${encodeURIComponent(tenantId)}/access`, {
        method: 'POST',
        body: candidate,
    });
}

export async function updateOne(accessId, data) {
    const tenantId = getCurrentTenantId();
    const patch = {};
    if (data.role !== undefined) patch.role = String(data.role).trim();

    return http(
        `/api/tenants/${encodeURIComponent(tenantId)}/access/${encodeURIComponent(String(accessId))}`,
        { method: 'PATCH', body: patch }
    );
}


export async function deleteOne(accessId) {
    const tenantId = getCurrentTenantId();
    await http(
        `/api/tenants/${encodeURIComponent(tenantId)}/access/${encodeURIComponent(String(accessId))}`,
        { method: 'DELETE' }
    );

}

