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
} from '../data/product_server';
import ProductForm from './ProductForm';
import PageContainer from './PageContainer';

/* --------- 子组件：包一层校验/提交逻辑 --------- */
function ProductEditForm({ initialValues, onSubmit }) {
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
      notifications.show(`Failed to edit product. Reason: ${e.message}`, {
        severity: 'error',
        autoHideDuration: 3000,
      });
      throw e;
    }
  }, [formState.values, onSubmit, notifications, navigate, setFormErrors]);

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

/* ---------------- 页面：加载 + 渲染 ---------------- */
export default function ProductEdit() {
  const { id } = useParams(); // 路由：/home/product/:id

  const [product, setProduct] = React.useState(null);
  const [isLoading, setIsLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const loadData = React.useCallback(async () => {
    setError(null);
    setIsLoading(true);
    try {
      const data = await getProduct(Number(id));
      setProduct(data);
    } catch (err) {
      setError(err);
    }
    setIsLoading(false);
  }, [id]);

  React.useEffect(() => {
    loadData();
  }, [loadData]);

  const handleSubmit = React.useCallback(
    async (values) => {
      await updateProduct(Number(id), values);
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
    return product ? (
      <ProductEditForm initialValues={product} onSubmit={handleSubmit} />
    ) : null;
  }, [isLoading, error, product, handleSubmit]);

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
