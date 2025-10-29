import * as React from 'react';
import PropTypes from 'prop-types';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import FormGroup from '@mui/material/FormGroup';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useNavigate } from 'react-router-dom';
import Grid from '@mui/material/Grid';

function InventoryForm(props) {
  const {
    formState,
    onFieldChange,
    onSubmit,
    onReset,
    submitButtonLabel,
    backButtonPath,
  } = props;

  const formValues = formState.values;
  const formErrors = formState.errors;

  const navigate = useNavigate();
  const [isSubmitting, setIsSubmitting] = React.useState(false);

  const handleSubmit = React.useCallback(async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    try {
      await onSubmit(formValues);
    } finally {
      setIsSubmitting(false);
    }
  }, [formValues, onSubmit]);

  const handleIntFieldChange = React.useCallback((e) => {
    const { name, value } = e.target;
    onFieldChange(name, value === '' ? null : parseInt(value, 10));
  }, [onFieldChange]);

  const handleTextFieldChange = React.useCallback((e) => {
    const { name, value } = e.target;
    onFieldChange(name, value);
  }, [onFieldChange]);

  const handleReset = React.useCallback(() => {
    if (onReset) onReset(formValues);
  }, [formValues, onReset]);

  const handleBack = React.useCallback(() => {
    navigate(backButtonPath ?? '/home/inventory');
  }, [navigate, backButtonPath]);

  return (
    <Box
      component="form"
      onSubmit={handleSubmit}
      noValidate
      autoComplete="off"
      onReset={handleReset}
      sx={{ width: '100%' }}
    >
      <FormGroup>
        <Grid container spacing={2} sx={{ mb: 2, width: '100%' }}>
          <Grid size={{ xs: 12, sm: 6 }} sx={{ display: 'flex' }}>
            <TextField
              type="number"
              value={formValues.product_id ?? ''}
              onChange={handleIntFieldChange}
              name="product_id"
              label="Product ID"
              error={!!formErrors.product_id}
              helperText={formErrors.product_id ?? ' '}
              slotProps={{ htmlInput: { step: 1, min: 1 } }}
              fullWidth
              disabled
            />
          </Grid>

          <Grid size={{ xs: 12, sm: 6 }} sx={{ display: 'flex' }}>
            <TextField
              value={formValues.product_name ?? ''}
              onChange={handleTextFieldChange}
              name="product_name"
              label="Product Name"
              error={!!formErrors.product_name}
              helperText={formErrors.product_name ?? ' '}
              fullWidth
              disabled
            />
          </Grid>

          <Grid size={{ xs: 12, sm: 6 }} sx={{ display: 'flex' }}>
            <TextField
              type="number"
              value={formValues.reorder_point ?? ''}
              onChange={handleIntFieldChange}
              name="reorder_point"
              label="Reorder point"
              error={!!formErrors.reorder_point}
              helperText={formErrors.reorder_point ?? ' '}
              slotProps={{ htmlInput: { step: 1, min: 0 } }}
              fullWidth
            />
          </Grid>

          <Grid size={{ xs: 12, sm: 6 }} sx={{ display: 'flex' }}>
            <TextField
              type="number"
              value={formValues.safety_level ?? ''}
              onChange={handleIntFieldChange}
              name="safety_level"
              label="Safety level"
              error={!!formErrors.safety_level}
              helperText={formErrors.safety_level ?? ' '}
              slotProps={{ htmlInput: { step: 1, min: 0 } }}
              fullWidth
            />
          </Grid>

          <Grid size={{ xs: 12, sm: 6 }} sx={{ display: 'flex' }}>
            <TextField
              type="number"
              value={formValues.stock_amount ?? ''}
              onChange={handleIntFieldChange}
              name="stock_amount"
              label="Stock amount"
              error={!!formErrors.stock_amount}
              helperText={formErrors.stock_amount ?? ' '}
              slotProps={{ htmlInput: { step: 1, min: 0 } }}
              fullWidth
            />
          </Grid>
        </Grid>
      </FormGroup>

      <Stack direction="row" spacing={2} justifyContent="space-between">
        <Button variant="contained" startIcon={<ArrowBackIcon />} onClick={handleBack}>
          Back
        </Button>
        <Button type="submit" variant="contained" size="large" disabled={isSubmitting}>
          {submitButtonLabel}
        </Button>
      </Stack>
    </Box>
  );
}

InventoryForm.propTypes = {
  backButtonPath: PropTypes.string,
  formState: PropTypes.shape({
    errors: PropTypes.shape({
      product_id: PropTypes.string,
      product_name: PropTypes.string,
      reorder_point: PropTypes.string,
      safety_level: PropTypes.string,
      stock_amount: PropTypes.string,
    }).isRequired,
    values: PropTypes.shape({
      product_id: PropTypes.number,
      product_name: PropTypes.string,
      reorder_point: PropTypes.number,
      safety_level: PropTypes.number,
      stock_amount: PropTypes.number,
    }).isRequired,
  }).isRequired,
  onFieldChange: PropTypes.func.isRequired,
  onReset: PropTypes.func,
  onSubmit: PropTypes.func.isRequired,
  submitButtonLabel: PropTypes.string.isRequired,
};

export default InventoryForm;
