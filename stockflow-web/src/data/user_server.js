export const API_BASE =
  (typeof process !== 'undefined' && process.env?.REACT_APP_API_BASE) ||
  'http://localhost:8080';

export function getToken() {
  return localStorage.getItem('stockflow_jwt_token');
}

export function setToken(token) {
  if (token) localStorage.setItem('stockflow_jwt_token', token);
  else localStorage.removeItem('stockflow_jwt_token');
}

export async function http(path, { method = 'GET', headers = {}, body } = {}) {
  const h = { ...headers };
  let payload = body;

  if (body !== undefined && !(body instanceof FormData)) {
    h['Content-Type'] = h['Content-Type'] || 'application/json';
    payload = JSON.stringify(body);
  }

  const token = localStorage.getItem('stockflow_jwt_token');
  if (token) h['Authorization'] = `Bearer ${token}`;

  const res = await fetch(API_BASE + path, { method, headers: h, body: payload });

  const ct = res.headers.get('content-type') || '';
  const isJson = /\bjson\b/i.test(ct);

  const data = isJson ? await res.json().catch(() => null) : null;

  if (!res.ok) {
    const msg =
      data?.detail ||
      data?.message ||
      data?.error ||
      data?.title ||
      res.statusText ||
      `HTTP ${res.status}`;

    const err = Object.assign(new Error(msg), { status: res.status, data });
    throw err;
  }

  return data;
}

export function registerApi(req) {
  return http('/api/auth/register', { method: 'POST', body: req });
}

export async function loginApi(req) {
  const resp = await http('/api/auth/login', { method: 'POST', body: req });
  setToken(resp.token);
  return resp;
}

export function listMyTenants() {
  return http('/api/tenants', { method: 'GET' });
}
