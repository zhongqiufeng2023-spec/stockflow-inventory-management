import * as React from 'react';
import PropTypes from 'prop-types';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import CircularProgress from '@mui/material/CircularProgress';

import useNotifications from '../hooks/useNotifications/useNotifications';
import {
    getCurrent as getTenant,
    updateCurrent as updateTenant,
    validate as validateTenant,
} from '../data/tenant_server';

import TenantForm from './TenantForm';
import PageContainer from './PageContainer';

function TenantEditForm({ initialValues, onSubmit }) {
    const notifications = useNotifications();

    const [formState, setFormState] = React.useState({
        values: initialValues,
        errors: {},
    });

    const setFormValues = React.useCallback((values) => {
        setFormState((prev) => ({ ...prev, values }));
    }, []);
    const setFormErrors = React.useCallback((errors) => {
        setFormState((prev) => ({ ...prev, errors }));
    }, []);

    const handleFieldChange = React.useCallback((name, value) => {
        const next = { ...formState.values, [name]: value };
        setFormValues(next);

        const { issues } = validateTenant ? validateTenant(next) : { issues: [] };
        setFormErrors({
            ...formState.errors,
            [name]: issues?.find((i) => i.path?.[0] === name)?.message,
        });
    }, [formState.values, formState.errors, setFormValues, setFormErrors]);

    const handleSubmit = React.useCallback(async () => {
        const { issues } = validateTenant ? validateTenant(formState.values) : { issues: [] };
        if (issues?.length) {
            setFormErrors(Object.fromEntries(issues.map(i => [i.path?.[0], i.message])));
            return;
        }
        setFormErrors({});

        try {
            const updated = await onSubmit(formState.values);
            if (updated) {
                const id = String(updated.id ?? sessionStorage.getItem('stockflow_tenant_id') ?? '');
                const name = updated.name ?? formState.values.name ?? '';
                window.dispatchEvent(new CustomEvent('tenant:updated', { detail: { id, name } }));
            }

            notifications.show('Tenant updated successfully.', { severity: 'success', autoHideDuration: 3000 });
            window.history.back();
        } catch (e) {
            notifications.show(`Failed to update tenant. Reason: ${e.message}`, { severity: 'error', autoHideDuration: 3000 });
            throw e;
        }
    }, [formState.values, onSubmit, notifications, setFormErrors]);

    return (
        <TenantForm
            formState={formState}
            onFieldChange={handleFieldChange}
            onSubmit={handleSubmit}
            submitButtonLabel="Save"
            backButtonPath="/home/tenant"
        />
    );
}

TenantEditForm.propTypes = {
    initialValues: PropTypes.shape({
        name: PropTypes.string,
        description: PropTypes.string,
    }).isRequired,
    onSubmit: PropTypes.func.isRequired,
};

export default function TenantEdit() {
    const [row, setRow] = React.useState(null);
    const [isLoading, setIsLoading] = React.useState(true);
    const [error, setError] = React.useState(null);

    const loadData = React.useCallback(async () => {
        setError(null);
        setIsLoading(true);
        try {
            const data = await getTenant();
            setRow({ name: data.name ?? '', description: data.description ?? '' });
        } catch (e) {
            setError(e);
        }
        setIsLoading(false);
    }, []);

    React.useEffect(() => { loadData(); }, [loadData]);

    const handleSubmit = React.useCallback(async (values) => {
        const updated = await updateTenant(values);
        setRow({ name: updated.name ?? '', description: updated.description ?? '' });
        return updated;
    }, []);

    const content = React.useMemo(() => {
        if (isLoading) {
            return (
                <Box sx={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', m: 1 }}>
                    <CircularProgress />
                </Box>
            );
        }
        if (error) {
            return <Alert severity="error">{error.message}</Alert>;
        }
        return row ? <TenantEditForm initialValues={row} onSubmit={handleSubmit} /> : null;
    }, [isLoading, error, row, handleSubmit]);

    return (
        <PageContainer
            title="Edit Tenant"
            breadcrumbs={[{ title: 'Tenant', path: '/home/tenant' }, { title: 'Edit' }]}
        >
            <Box sx={{ display: 'flex', flex: 1, width: '100%' }}>{content}</Box>
        </PageContainer>
    );
}

