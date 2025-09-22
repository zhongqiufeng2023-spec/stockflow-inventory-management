import React from 'react';
import { useLocation, useNavigate } from 'react-router-dom';

const TENANT_ID_KEY = 'stockflow_tenant_id';
const TenantContext = React.createContext(null);

export function TenantProvider({ children, redirectTo = '/home' }) {
    const navigate = useNavigate();
    const { pathname } = useLocation();

    const [tenantId, setTenantIdState] = React.useState(() =>
        sessionStorage.getItem(TENANT_ID_KEY) || ''
    );

    const setTenantId = React.useCallback((id) => {
        const v = String(id ?? '');
        setTenantIdState(v);
        sessionStorage.setItem(TENANT_ID_KEY, v);
        window.dispatchEvent(new CustomEvent('tenant:change', { detail: v }));
    }, []);

    React.useEffect(() => {
        const onStorage = (e) => {
            if (e.key === TENANT_ID_KEY) setTenantIdState(e.newValue || '');
        };
        window.addEventListener('storage', onStorage);
        return () => window.removeEventListener('storage', onStorage);
    }, []);

    const prevIdRef = React.useRef(tenantId);
    React.useEffect(() => {
        if (!tenantId) return;
        if (prevIdRef.current !== tenantId) {
            prevIdRef.current = tenantId;
            if (pathname !== redirectTo && pathname !== `${redirectTo}/`) {
                navigate(redirectTo, { replace: true });
            }
        }
    }, [tenantId, pathname, redirectTo, navigate]);

    const value = React.useMemo(() => ({ tenantId, setTenantId }), [tenantId, setTenantId]);
    return <TenantContext.Provider value={value}>{children}</TenantContext.Provider>;
}

export function useTenant() {
    const ctx = React.useContext(TenantContext);
    if (!ctx) throw new Error('useTenant must be used within <TenantProvider>');
    return ctx;
}
