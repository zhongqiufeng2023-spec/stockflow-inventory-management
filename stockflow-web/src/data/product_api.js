import { http } from "./server_tools";

const OP_MAP = {
  contains: "like",
  equals: "eq",
  "!=": "ne",
  isAnyOf: "in",
  startsWith: "like",
  endsWith: "like",
  "=": "eq",
  is: "eq",
  ">": "gt",
  "<": "lt",
  ">=": "gte",
  "<=": "lte",
};

function toSearchReq({ paginationModel, filterModel, sortModel }) {
  const page = Number(paginationModel?.page ?? 0);
  const pageSize = Number(paginationModel?.pageSize ?? 20);

  const items = [];
  const quickFilterValues = [];

  if (Array.isArray(filterModel?.items)) {
    for (const it of filterModel.items) {
      if (!it) continue;
      const field = it.field;
      const uiOp = it.operator;
      const value = it.value;
      if (!field || value === undefined || value === null || value === "") continue;
      const op = OP_MAP[uiOp] || uiOp;
      items.push({ field, operator: op, value });
    }
  }

  if (Array.isArray(filterModel?.quickFilterValues)) {
    for (const t of filterModel.quickFilterValues) {
      const v = String(t ?? "").trim();
      if (v) quickFilterValues.push(v);
    }
  }

  const sorts = Array.isArray(sortModel)
    ? sortModel.map((s) => ({ field: s.field, sort: s.sort || "asc" }))
    : [];

  return {
    paginationModel: { page, pageSize },
    filterModel: { items, quickFilterValues },
    sortModel: sorts,
  };
}

function sessionTenantId() {
  try {
    const raw = sessionStorage.getItem('stockflow_tenant_id');
    const n = Number(raw);
    return Number.isFinite(n) && n > 0 ? n : 11;
  } catch {
    return 11;
  }
}

export async function searchMany(tenantId, { paginationModel, filterModel, sortModel }) {
  const body = toSearchReq({ paginationModel, filterModel, sortModel });
  const data = await http(
    `/tenants/${encodeURIComponent(String(tenantId))}/products/search`,
    { method: 'POST', body }
  );
  return {
    rows: data?.items ?? [],
    rowCount: (data?.itemCount ?? data?.total ?? 0),
  };
}

export async function getOne(tenantId, id) {
  return await http(`/tenants/${encodeURIComponent(String(tenantId))}/products/${encodeURIComponent(String(id))}`);
}

export async function createOne(tenantId, payload) {
  return await http(`/tenants/${encodeURIComponent(String(tenantId))}/products`, {
    method: "POST",
    body: payload,
  });
}

export async function updateOne(tenantId, id, version, payload) {
  return await http(`/tenants/${encodeURIComponent(String(tenantId))}/products/${encodeURIComponent(String(id))}?version=${encodeURIComponent(String(version ?? 0))}`, {
    method: "PUT",
    body: payload,
  });
}

export async function deleteOne(tenantId, id) {
  await http(`/tenants/${encodeURIComponent(String(tenantId))}/products/${encodeURIComponent(String(id))}`, {
    method: "DELETE",
  });
}

export function validate(product) {
  const issues = [];
  if (!product?.name) issues.push({ message: "Name is required", path: ["name"] });
  if (!product?.category) issues.push({ message: "Category is required", path: ["category"] });
  if (!product?.supplier) issues.push({ message: "Supplier is required", path: ["supplier"] });
  if (product?.price == null || product?.price === "") {
    issues.push({ message: "Price is required", path: ["price"] });
  } else if (Number(product.price) < 0) {
    issues.push({ message: "Price must be positive", path: ["price"] });
  }
  return { issues };
}

async function searchOneByNameExact(name, tenantId) {
  const body = {
    paginationModel: { page: 0, pageSize: 1 },
    filterModel: { items: [{ field: 'name', operator: 'eq', value: String(name).trim() }], quickFilterValues: [] },
    sortModel: [],
  };
  const data = await http(`/tenants/${encodeURIComponent(String(tenantId))}/products/search`, {
    method: 'POST',
    body,
  });
  const items = data?.items ?? data?.content ?? [];
  return Array.isArray(items) && items.length ? items[0] : null;
}

export async function resolveProduct({ id, name }, tenantId) {
  const tid = Number.isFinite(Number(tenantId)) ? Number(tenantId) : sessionTenantId();
  const nid = Number(id);
  if (Number.isInteger(nid) && nid > 0) {
    try {
      const p = await getOne(tid, nid);
      if (p?.id) return { id: p.id, name: p.name, price: p.price };
    } catch {}
  }
  const nm = String(name ?? '').trim();
  if (nm) {
    const p = await searchOneByNameExact(nm, tid);
    if (p?.id) return { id: p.id, name: p.name, price: p.price };
  }
  return null;
}
