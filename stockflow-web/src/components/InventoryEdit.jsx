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
} from '../data/inventory_server';

import InventoryForm from './InventoryForm';
import PageContainer from './PageContainer';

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
      setFormErrors(Object.fromEntries(issues.map(i => [i.path?.[0], i.message])));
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
    id: PropTypes.number.isRequired,
    product_id: PropTypes.number.isRequired,
    product_name: PropTypes.string,
    reorder_point: PropTypes.number,
    safety_level: PropTypes.number,
    stock_amount: PropTypes.number,
    created_at: PropTypes.string,
    updated_at: PropTypes.string,
  }).isRequired,
  onSubmit: PropTypes.func.isRequired,
};

export default function InventoryEdit() {
  const { id } = useParams();

  const [row, setRow] = React.useState(null);
  const [isLoading, setIsLoading] = React.useState(true);
  const [error, setError] = React.useState(null);

  const loadData = React.useCallback(async () => {
    setError(null);
    setIsLoading(true);
    try {
      const data = await getInventoryRow(Number(id));
      setRow(data);
    } catch (err) {
      setError(err);
    }
    setIsLoading(false);
  }, [id]);

  React.useEffect(() => { loadData(); }, [loadData]);

  const handleSubmit = React.useCallback(
    async (values) => {
      const updated = await updateInventoryRow(Number(id), values);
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



