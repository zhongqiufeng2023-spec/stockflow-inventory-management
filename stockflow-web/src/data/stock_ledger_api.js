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
  const pageSize = Number(paginationModel?.pageSize ?? 10);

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

export async function searchMany(tenantId, { paginationModel, filterModel, sortModel }) {
  const body = toSearchReq({ paginationModel, filterModel, sortModel });
  const data = await http(`/tenants/${encodeURIComponent(String(tenantId))}/stock-ledger/search`, {
    method: "POST",
    body,
  });
  const rows = data?.items ?? data?.content ?? [];
  const rowCount =
    data?.itemCount ??
    data?.totalElements ??
    rows.length;

  return { rows, rowCount };
}

export async function getOne(tenantId, id) {
  return await http(
    `/tenants/${encodeURIComponent(String(tenantId))}/stock-ledger/${encodeURIComponent(String(id))}`
  );
}
