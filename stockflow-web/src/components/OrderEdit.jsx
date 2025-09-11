import * as React from 'react';
import PropTypes from 'prop-types';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import CircularProgress from '@mui/material/CircularProgress';
import { useNavigate, useParams } from 'react-router-dom';

import useNotifications from '../hooks/useNotifications/useNotifications';
import {
    getOne as getOrder,
    updateOne as updateOrder,
    validate as validateOrder,
} from '../data/order_server';

import OrderForm from './OrderForm';
import PageContainer from './PageContainer';

function issuesToErrorMap(issues = []) {
    const errors = {};
    for (const i of issues) {
        const path = i.path || [];
        const msg = i.message;
        if (path[0] === 'items' && Number.isInteger(path[1])) {
            const idx = path[1];
            const field = path[2] || '_';
            if (!errors.items) errors.items = [];
            if (!errors.items[idx]) errors.items[idx] = {};
            errors.items[idx][field] = msg;
        } else if (path[0]) {
            errors[path[0]] = msg;
        }
    }
    return errors;
}

function OrderEditForm({ initialValues, onSubmit }) {
    const navigate = useNavigate();
    const notifications = useNotifications();

    const [formState, setFormState] = React.useState({
        values: initialValues,
        errors: {},
    });


    React.useEffect(() => {
        setFormState({ values: initialValues, errors: {} });
    }, [initialValues]);

    const setFormValues = React.useCallback((values) => {
        setFormState((prev) => ({ ...prev, values }));
    }, []);
    const setFormErrors = React.useCallback((errors) => {
        setFormState((prev) => ({ ...prev, errors }));
    }, []);

    const handleFieldChange = React.useCallback(
        (name, value) => {
            const nextValues = { ...formState.values, [name]: value };
            setFormValues(nextValues);

            const { issues } = validateOrder(nextValues) || { issues: [] };
            setFormErrors(issuesToErrorMap(issues));
        },
        [formState.values, setFormValues, setFormErrors]
    );

    const handleReset = React.useCallback(() => {
        setFormValues(initialValues);
        setFormErrors({});
    }, [initialValues, setFormValues, setFormErrors]);

    const handleSubmit = React.useCallback(async () => {
        const { issues } = validateOrder(formState.values) || { issues: [] };
        if (issues?.length) {
            setFormErrors(issuesToErrorMap(issues));
            return;
        }
        setFormErrors({});

        try {
            await onSubmit(formState.values);
            notifications.show('Order edited successfully.', {
                severity: 'success',
                autoHideDuration: 3000,
            });
            navigate('/home/order');
        } catch (e) {
            notifications.show(`Failed to edit order. Reason: ${e.message}`, {
                severity: 'error',
                autoHideDuration: 3000,
            });
            throw e;
        }
    }, [formState.values, onSubmit, notifications, navigate, setFormErrors]);

    return (
        <OrderForm
            formState={formState}
            onFieldChange={handleFieldChange}
            onSubmit={handleSubmit}
            onReset={handleReset}
            submitButtonLabel="Save"
            backButtonPath="/home/order"
        />
    );
}

OrderEditForm.propTypes = {
    initialValues: PropTypes.shape({
        id: PropTypes.number,
        status: PropTypes.string,
        address: PropTypes.string,
        items: PropTypes.arrayOf(
            PropTypes.shape({
                id: PropTypes.number,
                product_id: PropTypes.number,
                product_name: PropTypes.string,
                quantity: PropTypes.number,
                unit_price: PropTypes.number,
            })
        ),
        created_at: PropTypes.string,
        updated_at: PropTypes.string,
    }).isRequired,
    onSubmit: PropTypes.func.isRequired,
};

export default function OrderEdit() {
    const { id } = useParams();

    const [order, setOrder] = React.useState(null);
    const [isLoading, setIsLoading] = React.useState(true);
    const [error, setError] = React.useState(null);

    const loadData = React.useCallback(async () => {
        setError(null);
        setIsLoading(true);
        try {
            const data = await getOrder(Number(id));
            setOrder(data);
        } catch (e) {
            setError(e);
        }
        setIsLoading(false);
    }, [id]);

    React.useEffect(() => {
        loadData();
    }, [loadData]);

    const handleSubmit = React.useCallback(
        async (values) => {
            const updated = await updateOrder(Number(id), values);
            setOrder(updated);
        },
        [id]
    );

    const content = React.useMemo(() => {
        if (isLoading) {
            return (
                <Box
                    sx={{
                        flex: 1,
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        m: 1,
                    }}
                >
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
        return order ? <OrderEditForm initialValues={order} onSubmit={handleSubmit} /> : null;
    }, [isLoading, error, order, handleSubmit]);

    return (
        <PageContainer
            title={`Edit Order #${id}`}
            breadcrumbs={[
                { title: 'Order', path: '/home/order' },
                { title: `Order #${id}`, path: `/home/order/${id}` },
                { title: 'Edit' },
            ]}
        >
            <Box sx={{ display: 'flex', flex: 1 }}>{content}</Box>
        </PageContainer>
    );
}

