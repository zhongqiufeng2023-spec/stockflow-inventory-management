import * as React from 'react';
import { useNavigate } from 'react-router-dom';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
  createOne as createInventoryRow,
  validate as validateInventory,
} from '../data/inventory_server';
import InventoryForm from './InventoryForm';
import PageContainer from './PageContainer';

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

  const handleFormFieldChange = React.useCallback(
    (name, value) => {
      const nextValues = { ...formValues, [name]: value };
      setFormValues(nextValues);

      const { issues } = validateInventory(nextValues);
      setFormErrors({
        ...formErrors,
        [name]: issues?.find((i) => i.path?.[0] === name)?.message,
      });
    },
    [formValues, formErrors, setFormValues, setFormErrors]
  );

  const handleFormReset = React.useCallback(() => {
    setFormValues(INITIAL_FORM_VALUES);
    setFormErrors({});
  }, [setFormValues, setFormErrors]);

  const handleFormSubmit = React.useCallback(async () => {
    const { issues } = validateInventory(formValues);
    if (issues?.length) {
      setFormErrors(Object.fromEntries(issues.map(i => [i.path?.[0], i.message])));
      return;
    }
    setFormErrors({});

    try {
      await createInventoryRow(formValues);
      notifications.show('Inventory row created successfully.', {
        severity: 'success',
        autoHideDuration: 3000,
      });
      navigate('/home/inventory');
    } catch (e) {
      notifications.show(`Failed to create inventory row. Reason: ${e.message}`, {
        severity: 'error',
        autoHideDuration: 3000,
      });
      throw e;
    }
  }, [formValues, navigate, notifications, setFormErrors]);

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



