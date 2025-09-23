import React from 'react';
import { useLocation, useNavigate } from 'react-router-dom';

const TENANT_ID_KEY = 'stockflow_tenant_id';
const TenantContext = React.createContext(null);

export function TenantProvider({ children, redirectTo = '/home' }) {
    const navigate = useNavigate();
    const { pathname } = useLocation();

    const [tenantId, setTenantIdState] = React.useState(
        () => sessionStorage.getItem(TENANT_ID_KEY) || ''
    );

    const setTenantId = React.useCallback((id) => {
        const v = String(id ?? '');
        setTenantIdState(v);

        if (v) {
            sessionStorage.setItem(TENANT_ID_KEY, v);
        } else {
            sessionStorage.removeItem(TENANT_ID_KEY);
        }

        window.dispatchEvent(new CustomEvent('tenant:change', { detail: v }));
    }, []);

    const onTenantDeleted = React.useCallback(
        (deletedId, candidates = []) => {
            const deleted = String(deletedId);
            if (deleted !== tenantId) return;

            const next = (candidates || [])[0];
            if (next != null) setTenantId(String(next));
            else setTenantId('');

            if (pathname !== redirectTo && pathname !== `${redirectTo}/`) {
                navigate(redirectTo, { replace: true });
            }
        },
        [tenantId, setTenantId, navigate, pathname, redirectTo]
    );

    React.useEffect(() => {
        const onStorage = (e) => {
            if (e.key === TENANT_ID_KEY) setTenantIdState(e.newValue || '');
        };
        const onTenantChange = (e) => {

            const v = String(e.detail ?? '');
            setTenantIdState(v);
        };
        window.addEventListener('storage', onStorage);
        window.addEventListener('tenant:change', onTenantChange);
        return () => {
            window.removeEventListener('storage', onStorage);
            window.removeEventListener('tenant:change', onTenantChange);
        };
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

    const value = React.useMemo(
        () => ({ tenantId, setTenantId, onTenantDeleted }),
        [tenantId, setTenantId, onTenantDeleted]
    );

    return <TenantContext.Provider value={value}>{children}</TenantContext.Provider>;
}

export function useTenant() {
    const ctx = React.useContext(TenantContext);
    if (!ctx) throw new Error('useTenant must be used within <TenantProvider>');
    return ctx;
}

