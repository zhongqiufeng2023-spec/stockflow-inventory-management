// src/components/OrderCreate.jsx
import * as React from 'react';
import { useNavigate } from 'react-router-dom';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
    ORDER_STATUS,
    createOne as createOrder,
    validate as validateOrder,
} from '../data/order_server';
import OrderForm from './OrderForm';
import PageContainer from './PageContainer';

const INITIAL_FORM_VALUES = {
    status: ORDER_STATUS[0],
    address: '',
    items: [],
};

export default function OrderCreate() {
    const navigate = useNavigate();
    const notifications = useNotifications();

    const [formState, setFormState] = React.useState(() => ({
        values: INITIAL_FORM_VALUES,
        errors: {},
    }));
    const { values: formValues, errors: formErrors } = formState;

    const setFormValues = React.useCallback((values) => {
        setFormState((prev) => ({ ...prev, values }));
    }, []);
    const setFormErrors = React.useCallback((errors) => {
        setFormState((prev) => ({ ...prev, errors }));
    }, []);

    const handleFormFieldChange = React.useCallback(
        (name, value) => {
            const nextValues = { ...formValues, [name]: value };
            setFormValues(nextValues);

            const { issues } = validateOrder(nextValues);
            setFormErrors({
                ...formErrors,
                [name]: issues?.find((i) => i.path?.[0] === name)?.message,
            });
        },
        [formValues, formErrors, setFormValues, setFormErrors],
    );

    const handleFormReset = React.useCallback(() => {
        setFormValues(INITIAL_FORM_VALUES);
        setFormErrors({});
    }, [setFormValues, setFormErrors]);

    const handleFormSubmit = React.useCallback(async () => {
        const { issues } = validateOrder(formValues);
        if (issues?.length) {
            setFormErrors(Object.fromEntries(issues.map((i) => [i.path?.[0], i.message])));
            return;
        }
        setFormErrors({});

        try {
            await createOrder(formValues);
            notifications.show('Order created successfully.', {
                severity: 'success',
                autoHideDuration: 3000,
            });
            navigate('/home/order');
        } catch (e) {
            notifications.show(`Failed to create order. Reason: ${e.message}`, {
                severity: 'error',
                autoHideDuration: 3000,
            });
            throw e;
        }
    }, [formValues, navigate, notifications, setFormErrors]);

    return (
        <PageContainer
            title="New Order"
            breadcrumbs={[{ title: 'Order', path: '/home/order' }, { title: 'New' }]}
        >
            <OrderForm
                formState={formState}
                onFieldChange={handleFormFieldChange}
                onSubmit={handleFormSubmit}
                onReset={handleFormReset}
                submitButtonLabel="Create"
            />
        </PageContainer>
    );
}

