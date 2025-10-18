import * as React from 'react';
import { useNavigate } from 'react-router-dom';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
  ORDER_STATUS,
  createOne as createOrder,
  validate as validateOrder,
} from '../data/order_api';
import OrderForm from './OrderForm';
import PageContainer from './PageContainer';

const INITIAL_FORM_VALUES = { status: ORDER_STATUS[0], address: '', items: [] };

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

export default function OrderCreate() {
  const navigate = useNavigate();
  const notifications = useNotifications();
  const tenantId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_tenant_id');
    return Number(v ?? '1');
  }, []);

  const [formState, setFormState] = React.useState(() => ({
    values: INITIAL_FORM_VALUES,
    errors: {},
  }));
  const { values: formValues } = formState;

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
      const { issues } = validateOrder(nextValues) || { issues: [] };
      setFormErrors(issuesToErrorMap(issues));
    },
    [formValues, setFormValues, setFormErrors],
  );

  const handleFormReset = React.useCallback(() => {
    setFormValues(INITIAL_FORM_VALUES);
    setFormErrors({});
  }, [setFormValues, setFormErrors]);

  const handleFormSubmit = React.useCallback(async () => {
    const { issues } = validateOrder(formValues) || { issues: [] };
    if (issues?.length) {
      setFormErrors(issuesToErrorMap(issues));
      return;
    }
    setFormErrors({});

    const payload = {
      address: String(formValues.address ?? '').trim(),
      items: Array.isArray(formValues.items)
        ? formValues.items
            .map((it) => ({
              productId: Number(it.product_id),
              quantity: Number(it.quantity),
            }))
            .filter((it) => Number.isFinite(it.productId) && it.productId > 0 && Number.isInteger(it.quantity) && it.quantity > 0)
        : [],
    };

    try {
      await createOrder(payload, tenantId); 
      notifications.show('Order created successfully.', { severity: 'success', autoHideDuration: 3000 });
      navigate('/home/order');
    } catch (e) {
      notifications.show(`Failed to create order. Reason: ${e.message}`, { severity: 'error', autoHideDuration: 3000 });
      throw e;
    }
  }, [tenantId, formValues, navigate, notifications, setFormErrors]);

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
