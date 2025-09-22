import { http } from "./server_tools";

export function registerApi(req) {
  return http('/api/auth/register', { method: 'POST', body: req });
}

export async function loginApi(req) {
  const resp = await http('/api/auth/login', { method: 'POST', body: req });
  const id = resp?.id != null ? String(resp.id) : '';
  const name = resp?.name != null ? String(resp.name) : '';
  const email = resp?.email != null ? String(resp.email) : '';

  sessionStorage.setItem('stockflow_user_id', id);
  sessionStorage.setItem('stockflow_user_name', name);
  sessionStorage.setItem('stockflow_user_email', email);
  return resp;
}

export function listMyTenants() {
  return http('/api/tenants', { method: 'GET' });
}

export function logoutApi() {
  return http('/api/auth/logout', { method: 'POST' });
}


