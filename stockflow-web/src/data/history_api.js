import { http } from './server_tools';

const OP_MAP = {
  contains: 'contains',
  startsWith: 'startswith',
  endsWith: 'endswith',
  equals: 'eq',
  '=': 'eq',
  is: 'eq',
  '!=': 'ne',
  '>': 'gt',
  '<': 'lt',
  '>=': 'gte',
  '<=': 'lte',
  isAnyOf: 'in',
};

const toNum = (x) => {
  const n = Number(x);
  return Number.isFinite(n) ? n : null;
};

function sessionTenantId() {
  const raw = sessionStorage.getItem('stockflow_tenant_id');
  const n = Number(raw);
  return Number.isFinite(n) && n > 0 ? n : 11;
}

function toSearchReq({ paginationModel, filterModel, sortModel }) {
  const page = Number(paginationModel?.page ?? 0);
  const pageSize = Number(paginationModel?.pageSize ?? 10);

  const items = [];
  const quickFilterValues = [];

  if (Array.isArray(filterModel?.items)) {
    for (const it of filterModel.items) {
      if (!it) continue;
      const field = it.field;
      const uiOp = it.operator;
      const value = it.value;
      if (!field || value === undefined || value === null || value === '') continue;
      const op = OP_MAP[uiOp] || uiOp;
      items.push({ field, operator: op, value });
    }
  }

  if (Array.isArray(filterModel?.quickFilterValues)) {
    for (const t of filterModel.quickFilterValues) {
      const v = String(t ?? '').trim();
      if (v) quickFilterValues.push(v);
    }
  }

  const sorts = Array.isArray(sortModel)
    ? sortModel.map((s) => ({ field: s.field, sort: s.sort || 'asc' }))
    : [];

  return {
    paginationModel: { page, pageSize },
    filterModel: { items, quickFilterValues },
    sortModel: sorts,
  };
}

export async function getMany({ paginationModel, filterModel, sortModel, tenantId }) {
  const tid = toNum(tenantId) ?? sessionTenantId();
  const body = toSearchReq({ paginationModel, filterModel, sortModel });

  const data = await http(`/tenants/${encodeURIComponent(String(tid))}/order-status-history/search`, {
    method: 'POST',
    body,
  });

  const items = Array.isArray(data?.content) ? data.content : (data?.items ?? []);
  const itemCount = Number.isFinite(data?.totalElements)
    ? data.totalElements
    : (Number.isFinite(data?.itemCount) ? data.itemCount : items.length);

  return { items, itemCount };
}

export async function getOne(id, tenantId) {
  const tid = toNum(tenantId) ?? sessionTenantId();
  const nid = toNum(id);
  if (nid == null) throw new Error("getOne: invalid 'id'");
  return await http(`/tenants/${encodeURIComponent(String(tid))}/order-status-history/${encodeURIComponent(String(nid))}`, {
    method: 'GET',
  });
}
