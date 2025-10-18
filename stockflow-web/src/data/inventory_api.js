import { http } from './server_tools';

const OP_MAP = {
  contains: 'like',
  equals: 'eq',
  '!=': 'ne',
  isAnyOf: 'in',
  startsWith: 'like',
  endsWith: 'like',
  '=': 'eq',
  is: 'eq',
  '>': 'gt',
  '<': 'lt',
  '>=': 'gte',
  '<=': 'lte',
  isEmpty: 'isEmpty',
  isNotEmpty: 'isNotEmpty',
};

const FIELD_MAP = {
  id: 'productId',
  product_id: 'productId',
  onHand: 'stockAmount',
  stock_amount: 'stockAmount',
  created_at: 'createdAt',
  updated_at: 'updatedAt',
};

function toSearchReq({ paginationModel, filterModel, sortModel }) {
  const page = Number(paginationModel?.page ?? 0);
  const pageSize = Number(paginationModel?.pageSize ?? 20);

  const items = [];
  const quickFilterValues = [];

  const norm = (v) => {
    if (v && typeof v === 'object') {
      if (typeof v.toISOString === 'function') return v.toISOString();
      if (v.$d && typeof v.$d.toISOString === 'function') return v.$d.toISOString();
    }
    return v;
  };

  if (Array.isArray(filterModel?.items)) {
    for (const it of filterModel.items) {
      if (!it) continue;
      const rawField = it.field;
      const field = FIELD_MAP[rawField] || rawField;
      const uiOp = it.operator;
      const value = norm(it.value);
      if (!field || value === undefined || value === null || value === '') continue;
      const operator = OP_MAP[uiOp] || uiOp;
      items.push({ field, operator, value });
    }
  }

  if (Array.isArray(filterModel?.quickFilterValues)) {
    for (const t of filterModel.quickFilterValues) {
      const v = String(t ?? '').trim();
      if (v) quickFilterValues.push(v);
    }
  }

  const sorts = Array.isArray(sortModel)
    ? sortModel.map((s) => ({ field: FIELD_MAP[s.field] || s.field, sort: s.sort || 'asc' }))
    : [];

  return {
    paginationModel: { page, pageSize },
    filterModel: { items, quickFilterValues },
    sortModel: sorts,
  };
}

export function validate(row) {
  const issues = [];
  if (!Number.isInteger(Number(row.product_id)) || Number(row.product_id) <= 0) {
    issues.push({ message: 'product_id is required', path: ['product_id'] });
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

export async function searchMany(tenantId, { paginationModel, sortModel, filterModel }) {
  const body = toSearchReq({ paginationModel, filterModel, sortModel });
  const data = await http.post(`/api/tenants/${tenantId}/inventories/search`, body);
  const rows = data?.rows ?? data?.items ?? data?.content ?? [];
  const rowCount = 
  data?.itemCount ??        
  data?.rowCount ?? 
  data?.total ?? 
  data?.totalElements ?? 
  rows.length;
  return { rows, rowCount: Number(rowCount) };
}

export async function getOne(tenantId, id) {
  return http.get(`/api/tenants/${tenantId}/inventories/${id}`);
}

export async function createOne(tenantId, data) {
  const body = {
    productId: Number(data.product_id ?? data.productId),
    reorderPoint: Number(data.reorder_point ?? data.reorderPoint ?? 0),
    safetyLevel: Number(data.safety_level ?? data.safetyLevel ?? 0),
    stockAmount: Number(data.stock_amount ?? data.stockAmount ?? 0),
  };
  return http.post(`/api/tenants/${tenantId}/inventories`, body);
}

export async function updateOne(tenantId, id, data) {
  const body = {
    productId: Number(data.product_id ?? data.productId ?? id),
    reorderPoint: Number(data.reorder_point ?? data.reorderPoint ?? 0),
    safetyLevel: Number(data.safety_level ?? data.safetyLevel ?? 0),
    stockAmount: Number(data.stock_amount ?? data.stockAmount ?? 0),
  };
  return http.put(`/api/tenants/${tenantId}/inventories/${id}`, body);
}

export async function deleteOne(tenantId, id) {
  return http.delete(`/api/tenants/${tenantId}/inventories/${id}`);
}
