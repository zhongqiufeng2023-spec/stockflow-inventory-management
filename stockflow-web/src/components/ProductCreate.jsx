import * as React from 'react';
import { useNavigate } from 'react-router';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
   createOne as createProduct,
   validate as validateProduct,
} from '../data/product_api';
import ProductForm from './ProductForm';
import PageContainer from './PageContainer';

const INITIAL_FORM_VALUES = {
  name: '',
  category: 'Market',
  supplier: 'Supplier A',
  price: 0,
};

export default function ProductCreate() {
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

  const setFormValues = React.useCallback((newFormValues) => {
    setFormState((prev) => ({ ...prev, values: newFormValues }));
  }, []);

  const setFormErrors = React.useCallback((newFormErrors) => {
    setFormState((prev) => ({ ...prev, errors: newFormErrors }));
  }, []);

  const handleFormFieldChange = React.useCallback(
    (name, value) => {
      const newValues = { ...formValues, [name]: value };
      setFormValues(newValues);

      const { issues } = validateProduct(newValues);
      setFormErrors({
        ...formErrors,
        [name]: issues?.find((i) => i.path?.[0] === name)?.message,
      });
    },
    [formValues, formErrors, setFormErrors, setFormValues],
  );

  const handleFormReset = React.useCallback(() => {
    setFormValues(INITIAL_FORM_VALUES);
    setFormErrors({});
  }, [setFormValues, setFormErrors]);

  const handleFormSubmit = React.useCallback(async () => {
    const { issues } = validateProduct(formValues);
    if (issues?.length) {
      setFormErrors(Object.fromEntries(issues.map(i => [i.path?.[0], i.message])));
      return;
    }
    setFormErrors({});

    try {

      await createProduct(tenantId, {
        name: formValues.name,
        category: formValues.category,
        supplier: formValues.supplier,
        price: Number(formValues.price),
      });

      notifications.show('Product created successfully.', {
        severity: 'success',
        autoHideDuration: 3000,
      });
      navigate('/home/product');
    } catch (e) {
      notifications.show(`Failed to create product. Reason: ${e.message}`, {
        severity: 'error',
        autoHideDuration: 3000,
      });
      throw e;
    }
  }, [tenantId, formValues, navigate, notifications, setFormErrors]);

  return (
    <PageContainer
      title="New Product"
      breadcrumbs={[{ title: 'Product', path: '/home/product' }, { title: 'New' }]}
    >
      <ProductForm
        formState={formState}
        onFieldChange={handleFormFieldChange}
        onSubmit={handleFormSubmit}
        onReset={handleFormReset}
        submitButtonLabel="Create"
      />
    </PageContainer>
  );
}
