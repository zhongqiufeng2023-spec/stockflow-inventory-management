import { http } from './server_tools';

export async function getConversation(tenantId, { start = 0, end = -1 } = {}) {
    if (!tenantId) throw new Error('tenantId is required');
    return await http(`/api/tenants/${tenantId}/agent/conversation?start=${start}&end=${end}`);
}

export async function clearConversation(tenantId) {
    if (!tenantId) throw new Error('tenantId is required');
    await http(`/api/tenants/${tenantId}/agent/clear`, { method: 'POST' });
    return { ok: true };
}

export async function sendMessage(tenantId, text) {
    if (!tenantId) throw new Error('tenantId is required');
    const { reply } = await http(`/api/tenants/${tenantId}/agent/chat`, {
        method: 'POST',
        body: { text },
    });
    return reply;
}

