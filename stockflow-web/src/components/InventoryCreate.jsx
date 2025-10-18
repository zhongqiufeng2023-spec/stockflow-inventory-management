import * as React from 'react';
import { useNavigate } from 'react-router-dom';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
  createOne as createInventoryRow,
  updateOne as updateInventoryRow,
  validate as validateInventory,
} from '../data/inventory_api';
import InventoryForm from './InventoryForm';
import PageContainer from './PageContainer';
import { resolveProduct } from '../data/product_api';

const INITIAL_FORM_VALUES = {
  product_id: null,
  product_name: '',
  reorder_point: 0,
  safety_level: 0,
  stock_amount: 0,
};

export default function InventoryCreate() {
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
  const formValues = formState.values;
  const formErrors = formState.errors;

  const setFormValues = React.useCallback((next) => {
    setFormState((prev) => ({ ...prev, values: next }));
  }, []);

  const setFormErrors = React.useCallback((next) => {
    setFormState((prev) => ({ ...prev, errors: next }));
  }, []);

  const resolveTimerRef = React.useRef(null);
  const scheduleResolve = React.useCallback(() => {
    if (resolveTimerRef.current) clearTimeout(resolveTimerRef.current);
    resolveTimerRef.current = setTimeout(async () => {
      const id = formValues.product_id;
      const name = formValues.product_name;
      const hasId = Number.isInteger(Number(id)) && Number(id) > 0;
      const hasName = String(name ?? '').trim().length > 0;
      if (!hasId && !hasName) return;

      const p = await resolveProduct({ id, name });
      if (p) {
        setFormValues((prev) => ({
          ...prev,
          product_id: p.id,
          product_name: p.name,
        }));
      }
    }, 500); 
  }, [formValues.product_id, formValues.product_name, setFormValues]);

  const handleFormFieldChange = React.useCallback(
    (name, value) => {
      const nextValues = { ...formValues, [name]: value };
      setFormValues(nextValues);
      const { issues } = validateInventory(nextValues);
      setFormErrors({
        ...formErrors,
        [name]: issues?.find((i) => i.path?.[0] === name)?.message,
      });

      if (name === 'product_id' || name === 'product_name') {
        scheduleResolve();
      }
    },
    [formValues, formErrors, setFormValues, setFormErrors, scheduleResolve]
  );

  React.useEffect(() => {
    return () => {
      if (resolveTimerRef.current) clearTimeout(resolveTimerRef.current);
    };
  }, []);

  const handleFormReset = React.useCallback(() => {
    setFormValues(INITIAL_FORM_VALUES);
    setFormErrors({});
  }, [setFormValues, setFormErrors]);

  const handleFormSubmit = React.useCallback(async () => {
    const { issues } = validateInventory(formValues);
    if (issues?.length) {
      setFormErrors(Object.fromEntries(issues.map((i) => [i.path?.[0], i.message])));
      return;
    }
    setFormErrors({});

    const v = formValues;
    const payload = {
      product_id: v.product_id,
      product_name: v.product_name,
      reorder_point: v.reorder_point,
      safety_level: v.safety_level,
      stock_amount: v.stock_amount,
    };

    try {
      await createInventoryRow(tenantId, payload);
      notifications.show('Inventory row created successfully.', {
        severity: 'success',
        autoHideDuration: 3000,
      });
      navigate('/home/inventory');
    } catch (e1) {
      try {
        await updateInventoryRow(tenantId, Number(v.product_id), payload);
        notifications.show('Inventory existed — updated with new values.', {
          severity: 'success',
          autoHideDuration: 3000,
        });
        navigate('/home/inventory');
      } catch (_e2) {
        notifications.show(`Failed to save inventory. Reason: ${e1?.message || 'Unknown error'}`, {
          severity: 'error',
          autoHideDuration: 3000,
        });
        throw e1;
      }
    }
  }, [tenantId, formValues, navigate, notifications, setFormErrors]);

  return (
    <PageContainer
      title="New Inventory Row"
      breadcrumbs={[{ title: 'Inventory', path: '/home/inventory' }, { title: 'New' }]}
    >
      <InventoryForm
        formState={formState}
        onFieldChange={handleFormFieldChange}
        onSubmit={handleFormSubmit}
        onReset={handleFormReset}
        submitButtonLabel="Create"
      />
    </PageContainer>
  );
}
