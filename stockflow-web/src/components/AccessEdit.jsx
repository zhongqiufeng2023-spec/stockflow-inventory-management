import * as React from 'react';
import PropTypes from 'prop-types';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import CircularProgress from '@mui/material/CircularProgress';
import { useNavigate, useParams } from 'react-router-dom';

import useNotifications from '../hooks/useNotifications/useNotifications';
import {
    getOne as getAccessRow,
    updateOne as updateAccessRow,
    validate as validateAccess,
} from '../data/access_server';

import AccessForm from './AccessForm';
import PageContainer from './PageContainer';

function AccessEditForm({ initialValues, onSubmit }) {
    const navigate = useNavigate();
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

    const handleFormFieldChange = React.useCallback(
        (name, value) => {
            const newValues = { ...formState.values, [name]: value };
            setFormValues(newValues);

            const { issues } = validateAccess(newValues);
            setFormErrors({
                ...formState.errors,
                [name]: issues?.find((i) => i.path?.[0] === name)?.message,
            });
        },
        [formState.values, formState.errors, setFormErrors, setFormValues]
    );

    const handleFormReset = React.useCallback(() => {
        setFormValues(initialValues);
        setFormErrors({});
    }, [initialValues, setFormErrors, setFormValues]);

    const handleFormSubmit = React.useCallback(async () => {
        const { issues } = validateAccess(formState.values);
        if (issues?.length) {
            setFormErrors(Object.fromEntries(issues.map(i => [i.path?.[0], i.message])));
            return;
        }
        setFormErrors({});

        try {
            await onSubmit({ role: formState.values.role });
            notifications.show('Member updated successfully.', {
                severity: 'success',
                autoHideDuration: 3000,
            });
            navigate('/home/access');
        } catch (e) {
            notifications.show(`Failed to update member. Reason: ${e.message}`, {
                severity: 'error',
                autoHideDuration: 3000,
            });
            throw e;
        }
    }, [formState.values, onSubmit, notifications, navigate, setFormErrors]);

    return (
        <AccessForm
            formState={formState}
            onFieldChange={handleFormFieldChange}
            onSubmit={handleFormSubmit}
            onReset={handleFormReset}
            submitButtonLabel="Save"
            backButtonPath="/home/access"
        />
    );
}

AccessEditForm.propTypes = {
    initialValues: PropTypes.shape({
        id: PropTypes.number.isRequired,
        name: PropTypes.string.isRequired,
        email: PropTypes.string.isRequired,
        role: PropTypes.string.isRequired,
    }).isRequired,
    onSubmit: PropTypes.func.isRequired,
};

export default function AccessEdit() {
    const { id } = useParams();

    const [row, setRow] = React.useState(null);
    const [isLoading, setIsLoading] = React.useState(true);
    const [error, setError] = React.useState(null);

    const loadData = React.useCallback(async () => {
        setError(null);
        setIsLoading(true);
        try {
            const data = await getAccessRow(Number(id));
            setRow(data);
        } catch (err) {
            setError(err);
        }
        setIsLoading(false);
    }, [id]);

    React.useEffect(() => { loadData(); }, [loadData]);

    const handleSubmit = React.useCallback(
        async (partial) => {
            const updated = await updateAccessRow(Number(id), partial);
            setRow(updated);
        },
        [id]
    );

    const content = React.useMemo(() => {
        if (isLoading) {
            return (
                <Box sx={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', m: 1 }}>
                    <CircularProgress />
                </Box>
            );
        }
        if (error) {
            return (
                <Box sx={{ flexGrow: 1 }}>
                    <Alert severity="error">{error.message}</Alert>
                </Box>
            );
        }
        return row ? <AccessEditForm initialValues={row} onSubmit={handleSubmit} /> : null;
    }, [isLoading, error, row, handleSubmit]);

    return (
        <PageContainer
            title={`Edit Member #${id}`}
            breadcrumbs={[
                { title: 'Access', path: '/home/access' },
                { title: `Member #${id}`, path: `/home/access/${id}` },
                { title: 'Edit' },
            ]}
        >
            <Box sx={{ display: 'flex', flex: 1 }}>{content}</Box>
        </PageContainer>
    );
}
