import { http } from './server_tools';

export const ORDER_STATUS = ['NOT_STARTED', 'IN_PROGRESS', 'COMPLETED'];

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

function readProductId(it) {
  return toNum(
    it?.product_id ??
      it?.productId ??
      it?.product?.id ??
      it?.product?.product_id ??
      it?.pid ??
      it?.id_product
  );
}

function readQuantity(it) {
  return toNum(it?.quantity ?? it?.qty);
}

function readUnitPrice(it) {
  return toNum(it?.unit_price ?? it?.unitPrice ?? it?.price);
}

function toOrderPayload(values) {
  const rawItems = Array.isArray(values?.items) ? values.items : [];
  const items = rawItems
    .map((it) => {
      const productId = readProductId(it);
      const quantity = readQuantity(it);
      const unitPrice = readUnitPrice(it);
      return { productId, quantity, unitPrice };
    })
    .filter(
      (it) =>
        Number.isInteger(it.productId) &&
        it.productId > 0 &&
        Number.isInteger(it.quantity) &&
        it.quantity > 0 &&
        (it.unitPrice == null || (Number.isFinite(it.unitPrice) && it.unitPrice >= 0))
    );

  if (items.length === 0) {
    throw new Error('No valid items in order payload');
  }

  return {
    status: values?.status ?? 'NOT_STARTED',
    address: String(values?.address ?? '').trim(),
    items,
  };
}

function isStatusOnly(v) {
  return v && Object.keys(v).length === 1 && Object.prototype.hasOwnProperty.call(v, 'status');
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
      const pid = readProductId(it);
      if (!Number.isInteger(pid) || pid <= 0) {
        issues.push({ path: ['items', idx, 'product_id'], message: 'product_id must be positive int' });
      }
      const qty = readQuantity(it);
      if (!Number.isInteger(qty) || qty <= 0) {
        issues.push({ path: ['items', idx, 'quantity'], message: 'quantity must be positive int' });
      }
      const up = readUnitPrice(it);
      if (!(up == null || (Number.isFinite(up) && up >= 0))) {
        issues.push({ path: ['items', idx, 'unit_price'], message: 'unit_price must be ≥ 0' });
      }
    });
  }
  return { issues };
}

export async function getMany({ tenantId, paginationModel, filterModel, sortModel }) {
  const tid = toNum(tenantId) ?? sessionTenantId();
  const body = toSearchReq({ paginationModel, filterModel, sortModel });
  const data = await http(`/tenants/${encodeURIComponent(String(tid))}/orders/search`, {
    method: 'POST',
    body,
  });
  const items = Array.isArray(data?.items) ? data.items : data?.content ?? [];
  const itemCount = Number.isFinite(data?.itemCount) ? data.itemCount : data?.totalElements ?? items.length;
  return { items, itemCount };
}

export async function getOne(a, b) {
  const sid = sessionTenantId();
  const A = toNum(a);
  const B = toNum(b);
  let tenantId, id;
  if (A === sid) {
    tenantId = A;
    id = B;
  } else if (B === sid) {
    tenantId = B;
    id = A;
  } else {
    tenantId = A ?? sid;
    id = B;
  }
  if (id == null) throw new Error("getOne: invalid 'id'");
  return await http(`/tenants/${tenantId}/orders/${id}`, { method: 'GET' });
}

export async function createOne(a, b) {
  let tid, payload;
  if (typeof a === 'number') {
    tid = toNum(a) ?? sessionTenantId();
    payload = b;
  } else {
    payload = a;
    tid = toNum(b) ?? sessionTenantId();
  }
  const body = toOrderPayload(payload);
  return await http(`/tenants/${tid}/orders`, { method: 'POST', body });
}

function extractIdFromUrl() {
  try {
    const path = (typeof window !== 'undefined' && window.location && window.location.pathname) || '';
    const m = path.match(/\/order\/(\d+)/i);
    return m ? toNum(m[1]) : null;
  } catch {
    return null;
  }
}

export async function updateOne(a, b, c) {
  let tid = sessionTenantId();
  let id = null;
  let body = null;

  if (typeof c !== 'undefined') {
    if (typeof a === 'number' && typeof b === 'object') {
      id = toNum(a);
      body = isStatusOnly(b) ? { status: String(b.status || '').toUpperCase() } : toOrderPayload(b);
      tid = toNum(c) ?? tid;
    } else {
      tid = toNum(a) ?? tid;
      id = toNum(b);
      body = isStatusOnly(c) ? { status: String(c.status || '').toUpperCase() } : toOrderPayload(c);
    }
  } else {
    id = toNum(a);
    body = isStatusOnly(b) ? { status: String(b.status || '').toUpperCase() } : toOrderPayload(b);
  }

  if (id == null) id = extractIdFromUrl();
  if (id == null) throw new Error("updateOne: invalid 'id' (got NaN/undefined)");

  return await http(`/tenants/${tid}/orders/${id}`, { method: 'PUT', body });
}

export async function deleteOne(a, b) {
  const sid = sessionTenantId();
  const A = toNum(a);
  const B = toNum(b);
  let tenantId, id;
  if (A === sid) {
    tenantId = A;
    id = B;
  } else if (B === sid) {
    tenantId = B;
    id = A;
  } else {
    tenantId = A ?? sid;
    id = B;
  }
  if (id == null) id = extractIdFromUrl();
  if (id == null) throw new Error("deleteOne: invalid 'id'");
  await http(`/tenants/${tenantId}/orders/${id}`, { method: 'DELETE' });
}
