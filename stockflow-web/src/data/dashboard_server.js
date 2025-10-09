import { http } from './server_tools';

export async function sendDashboardDate(req) {
  const tenantId = sessionStorage.getItem('stockflow_tenant_id');
  if (!tenantId) throw new Error('No current tenant selected');
  const body = { year: Number(req?.year), month: Number(req?.month) };
  return http(`/tenants/${encodeURIComponent(String(tenantId))}/dashboard/date`, {
    method: 'POST',
    body,
  });
}

export async function fetchOrdersSeries(req) {
  const tenantId = sessionStorage.getItem('stockflow_tenant_id');
  if (!tenantId) throw new Error('No current tenant selected');
  const body = { year: Number(req?.year), month: Number(req?.month) };
  return http(`/tenants/${encodeURIComponent(String(tenantId))}/dashboard/orders-series`, {
    method: 'POST',
    body,
  });
}

export async function fetchOrderValues(req) {
  const tenantId = sessionStorage.getItem('stockflow_tenant_id');
  if (!tenantId) throw new Error('No current tenant selected');
  const body = { year: Number(req?.year), month: Number(req?.month) };
  return http(`/tenants/${encodeURIComponent(String(tenantId))}/dashboard/order-values`, {
    method: 'POST',
    body,
  });
}

export async function fetchStockStatus() {
  const tenantId = sessionStorage.getItem('stockflow_tenant_id');
  if (!tenantId) throw new Error('No current tenant selected');
  return http(`/tenants/${encodeURIComponent(String(tenantId))}/dashboard/stock-status`, {
    method: 'GET',
  });
}


