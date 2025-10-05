import * as React from 'react';
import PropTypes from 'prop-types';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import CircularProgress from '@mui/material/CircularProgress';
import { useNavigate, useParams } from 'react-router-dom';
import useNotifications from '../hooks/useNotifications/useNotifications';
import {
  getOne as getProduct,
  updateOne as updateProduct,
  validate as validateProduct,
} from '../data/product_api';
import ProductForm from './ProductForm';
import PageContainer from './PageContainer';

function ProductEditForm({ initialValues,version,onSubmit }) {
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

      const { issues } = validateProduct(newValues);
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
    const { issues } = validateProduct(formState.values);
    if (issues?.length) {
      setFormErrors(Object.fromEntries(issues.map(i => [i.path?.[0], i.message])));
      return;
    }
    setFormErrors({});

    try {
      await onSubmit(formState.values);
      notifications.show('Product edited successfully.', {
        severity: 'success',
        autoHideDuration: 3000,
      });
      navigate('/home/product');
    } catch (e) {
      const msg = e?.response?.status === 409
        ? 'Version conflict, please refresh and try again.'
        : `Failed to edit product. Reason: ${e.message}`;
      notifications.show(msg, { severity: 'error', autoHideDuration: 3000 });
      throw e;
    }
  }, [formState.values,version, onSubmit, notifications, navigate, setFormErrors]);

  return (
    <ProductForm
      formState={formState}
      onFieldChange={handleFormFieldChange}
      onSubmit={handleFormSubmit}
      onReset={handleFormReset}
      submitButtonLabel="Save"
      backButtonPath="/home/product"
    />
  );
}

ProductEditForm.propTypes = {
  initialValues: PropTypes.shape({
    id: PropTypes.number,
    name: PropTypes.string,
    category: PropTypes.string,
    supplier: PropTypes.string,
    price: PropTypes.number,
  }).isRequired,
  onSubmit: PropTypes.func.isRequired,
};

export default function ProductEdit() {
  const { id } = useParams();

    const tenantId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_tenant_id');
    return Number(v ?? '1');
  }, []);

  const [product, setProduct] = React.useState(null);
  const [version, setVersion] = React.useState(0);
  const [isLoading, setIsLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const loadData = React.useCallback(async () => {
    setError(null);
    setIsLoading(true);
    try {
      const data = await getProduct(tenantId, Number(id));
      setProduct({
        name: data.name,
        category: data.category,
        supplier: data.supplier,
        price: data.price,
      });
      setVersion(data.version ?? 0);
    } catch (err) {
      setError(err);
    }
    setIsLoading(false);
  }, [tenantId, id]);

  React.useEffect(() => {
    loadData();
  }, [loadData]);

  const handleSubmit = React.useCallback(
    async (values, ver) => {
      await updateProduct(tenantId, Number(id), ver ?? version, {
        name: values.name,
        category: values.category,
        supplier: values.supplier,
        price: Number(values.price),
      });
    },
    [tenantId, id, version]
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
    return product ? (
      <ProductEditForm initialValues={product} version={version} onSubmit={handleSubmit} />
    ) : null;
  }, [isLoading, error, product, version, handleSubmit]);

  return (
    <PageContainer
      title={`Edit Product #${id}`}
      breadcrumbs={[
        { title: 'Product', path: '/home/product' },
        { title: `Product #${id}`, path: `/home/product/${id}` },
        { title: 'Edit' },
      ]}
    >
      <Box sx={{ display: 'flex', flex: 1 }}>{content}</Box>
    </PageContainer>
  );
}