import * as React from 'react';
import PropTypes from 'prop-types';
import Alert from '@mui/material/Alert';
import Box from '@mui/material/Box';
import CircularProgress from '@mui/material/CircularProgress';
import { useNavigate, useParams } from 'react-router-dom';

import useNotifications from '../hooks/useNotifications/useNotifications';
import {
  getOne as getInventoryRow,
  updateOne as updateInventoryRow,
  validate as validateInventory,
} from '../data/inventory_api';

import InventoryForm from './InventoryForm';
import PageContainer from './PageContainer';

function normalize(row) {
  const read = (obj, ...keys) => {
    for (const k of keys) {
      if (obj?.[k] !== undefined && obj?.[k] !== null) return obj[k];
    }
    return undefined;
  };

  const product_id = read(row, 'product_id', 'productId', 'product?.id') ?? (row?.product?.id ?? null);
  const product_name = read(row, 'product_name', 'productName') ?? (row?.product?.name ?? '');
  const reorder_point = read(row, 'reorder_point', 'reorderPoint', 'reorder_point_amount') ?? 0;
  const safety_level = read(row, 'safety_level', 'safetyLevel', 'safety_stock') ?? 0;

  const stock_amount =
    read(
      row,
      'stock_amount',
      'stockAmount',
      'stock_on_hand',
      'stockOnHand',
      'stock',
      'quantity',
      'onHand'
    ) ?? 0;

  const created_at = read(row, 'created_at', 'createdAt') ?? null;
  const updated_at = read(row, 'updated_at', 'updatedAt') ?? null;

  return {
    id: row?.id ?? null,
    product_id,
    product_name,
    reorder_point,
    safety_level,
    stock_amount,
    created_at,
    updated_at,
  };
}

function InventoryEditForm({ initialValues, onSubmit }) {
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

  const handleFormFieldChange = React.useCallback(
    (name, value) => {
      const newValues = { ...formState.values, [name]: value };
      setFormValues(newValues);
      const { issues } = validateInventory(newValues);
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
    const { issues } = validateInventory(formState.values);
    if (issues?.length) {
      setFormErrors(Object.fromEntries(issues.map((i) => [i.path?.[0], i.message])));
      return;
    }
    setFormErrors({});
    try {
      await onSubmit(formState.values);
      notifications.show('Inventory row edited successfully.', {
        severity: 'success',
        autoHideDuration: 3000,
      });
      navigate('/home/inventory');
    } catch (e) {
      notifications.show(`Failed to edit inventory. Reason: ${e.message}`, {
        severity: 'error',
        autoHideDuration: 3000,
      });
      throw e;
    }
  }, [formState.values, onSubmit, notifications, navigate, setFormErrors]);

  return (
    <InventoryForm
      formState={formState}
      onFieldChange={handleFormFieldChange}
      onSubmit={handleFormSubmit}
      onReset={handleFormReset}
      submitButtonLabel="Save"
      backButtonPath="/home/inventory"
    />
  );
}

InventoryEditForm.propTypes = {
  initialValues: PropTypes.shape({
    id: PropTypes.number,
    product_id: PropTypes.oneOfType([PropTypes.number, PropTypes.string]),
    product_name: PropTypes.string,
    reorder_point: PropTypes.oneOfType([PropTypes.number, PropTypes.string]),
    safety_level: PropTypes.oneOfType([PropTypes.number, PropTypes.string]),
    stock_amount: PropTypes.oneOfType([PropTypes.number, PropTypes.string]),
    created_at: PropTypes.any,
    updated_at: PropTypes.any,
  }).isRequired,
  onSubmit: PropTypes.func.isRequired,
};

export default function InventoryEdit() {
  const { id } = useParams();

  const tenantId = React.useMemo(() => {
    const v = sessionStorage.getItem('stockflow_tenant_id');
    return Number(v ?? '1');
  }, []);

  const [row, setRow] = React.useState(null);
  const [isLoading, setIsLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const loadData = React.useCallback(async () => {
    setError(null);
    setIsLoading(true);
    try {
      const data = await getInventoryRow(tenantId, Number(id));
      setRow(normalize(data));
    } catch (err) {
      setError(err);
    }
    setIsLoading(false);
  }, [tenantId, id]);

  React.useEffect(() => { loadData(); }, [loadData]);

  const handleSubmit = React.useCallback(
    async (values) => {
      const payload = {
        product_id: values.product_id,
        product_name: values.product_name,
        reorder_point: values.reorder_point,
        safety_level: values.safety_level,
        stock_amount: values.stock_amount,
      };
      const updated = await updateInventoryRow(tenantId, Number(values.product_id), payload);
      setRow(normalize(updated));
    },
    [tenantId]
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
    return row ? (
      <InventoryEditForm initialValues={row} onSubmit={handleSubmit} />
    ) : null;
  }, [isLoading, error, row, handleSubmit]);

  return (
    <PageContainer
      title={`Edit Inventory #${id}`}
      breadcrumbs={[
        { title: 'Inventory', path: '/home/inventory' },
        { title: `Row #${id}`, path: `/home/inventory/${id}` },
        { title: 'Edit' },
      ]}
    >
      <Box sx={{ display: 'flex', flex: 1 }}>{content}</Box>
    </PageContainer>
  );
}
