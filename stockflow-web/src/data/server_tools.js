export const API_BASE =
    (typeof process !== 'undefined' && process.env?.REACT_APP_API_BASE) ||
    'http://localhost:8080';

export async function http(path, { method = 'GET', headers = {}, body } = {}) {
    const h = { ...headers };
    let payload = body;

    if (body !== undefined && !(body instanceof FormData)) {
        h['Content-Type'] = h['Content-Type'] || 'application/json';
        payload = JSON.stringify(body);
    }

    const res = await fetch(API_BASE + path, {
        method,
        headers: h,
        body: payload,
        credentials: 'include',
    });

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

http.get = (path, opts) =>
    http(path, { ...(opts || {}), method: 'GET' }); 

http.post = (path, bodyOrOpts) => {             
    if (bodyOrOpts && typeof bodyOrOpts === 'object' &&
        ('body' in bodyOrOpts || 'headers' in bodyOrOpts || 'method' in bodyOrOpts)) {
        return http(path, { ...bodyOrOpts, method: 'POST' });
    }
    return http(path, { method: 'POST', body: bodyOrOpts });
};

http.put = (path, bodyOrOpts) => {               
    if (bodyOrOpts && typeof bodyOrOpts === 'object' &&
        ('body' in bodyOrOpts || 'headers' in bodyOrOpts || 'method' in bodyOrOpts)) {
        return http(path, { ...bodyOrOpts, method: 'PUT' });
    }
    return http(path, { method: 'PUT', body: bodyOrOpts });
};

http.delete = (path, opts) =>
    http(path, { ...(opts || {}), method: 'DELETE' }); 
