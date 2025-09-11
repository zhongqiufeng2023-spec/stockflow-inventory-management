import * as React from 'react';
import PropTypes from 'prop-types';
import {
    Box,
    Button,
    FormControl,
    FormHelperText,
    FormGroup,
    InputLabel,
    MenuItem,
    Select,
    Stack,
    TextField,
    Paper,
    Typography,
} from '@mui/material';
import Grid from '@mui/material/Grid';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import AddIcon from '@mui/icons-material/Add';
import DeleteIcon from '@mui/icons-material/Delete';
import { useNavigate } from 'react-router-dom';
import { ORDER_STATUS } from '../data/order_server';

function ItemsEditor({ value = [], onChange = () => { }, error }) {
    const items = value;

    const change = (idx, key, v) => {
        const next = items.map((it, i) => (i === idx ? { ...it, [key]: v } : it));
        onChange(next);
    };
    const addRow = () =>
        onChange([
            ...(items || []),
            { product_id: '', product_name: '', quantity: 1, unit_price: 0 },
        ]);
    const delRow = (idx) => onChange(items.filter((_, i) => i !== idx));

    const INPUT_H = 40;
    const fieldProps = {
        size: 'small',
        fullWidth: true,
        sx: { '& .MuiOutlinedInput-root': { height: INPUT_H } },
    };

    const itemErrors = Array.isArray(error) ? error : [];
    const listError = !Array.isArray(error) ? error : null;
    const getErr = (idx, key) => itemErrors?.[idx]?.[key];

    return (
        <Stack spacing={1} sx={{ width: '100%' }}>
            {items.map((it, idx) => (
                <Box
                    key={idx}
                    sx={{
                        display: 'grid',
                        gridTemplateColumns: { xs: '1fr', sm: '1fr 1fr 1fr 1fr auto' },
                        columnGap: 1,
                        rowGap: 1,
                        alignItems: 'center',
                        width: '100%',
                    }}
                >
                    <TextField
                        label="Product ID"
                        type="number"
                        value={it.product_id ?? ''}
                        onChange={(e) =>
                            change(
                                idx,
                                'product_id',
                                e.target.value === '' ? '' : Number(e.target.value),
                            )
                        }
                        error={!!getErr(idx, 'product_id')}
                        helperText={getErr(idx, 'product_id') ?? ' '}
                        {...fieldProps}
                    />
                    <TextField
                        label="Product Name"
                        value={it.product_name ?? ''}
                        onChange={(e) => change(idx, 'product_name', e.target.value)}
                        error={!!getErr(idx, 'product_name')}
                        helperText={getErr(idx, 'product_name') ?? ' '}
                        {...fieldProps}
                    />
                    <TextField
                        label="Quantity"
                        type="number"
                        value={it.quantity ?? ''}
                        slotProps={{ htmlInput: { min: 1, step: 1 } }}
                        onChange={(e) =>
                            change(
                                idx,
                                'quantity',
                                e.target.value === '' ? '' : Number(e.target.value),
                            )
                        }
                        error={!!getErr(idx, 'quantity')}
                        helperText={getErr(idx, 'quantity') ?? ' '}
                        {...fieldProps}
                    />
                    <TextField
                        label="Unit Price"
                        type="number"
                        value={it.unit_price ?? ''}
                        slotProps={{ htmlInput: { min: 0, step: 0.01 } }}
                        onChange={(e) =>
                            change(
                                idx,
                                'unit_price',
                                e.target.value === '' ? '' : Number(e.target.value),
                            )
                        }
                        error={!!getErr(idx, 'unit_price')}
                        helperText={getErr(idx, 'unit_price') ?? ' '}
                        {...fieldProps}
                    />
                    <Button
                        variant="outlined"
                        color="error"
                        startIcon={<DeleteIcon />}
                        onClick={() => delRow(idx)}
                        sx={{ height: INPUT_H, minWidth: 96, alignItems: 'center' }}
                    >
                        Del
                    </Button>
                </Box>
            ))}

            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, pb: 0 }}>
                <Button
                    variant="outlined"
                    startIcon={<AddIcon />}
                    onClick={addRow}
                    sx={{
                        height: INPUT_H,
                        borderStyle: items.length === 0 ? 'dashed' : 'solid',
                    }}
                >
                    Add item
                </Button>
                {listError ? (
                    <FormHelperText error sx={{ m: 0 }}>
                        {listError}
                    </FormHelperText>
                ) : null}
            </Box>
        </Stack>
    );
}

ItemsEditor.propTypes = {
    value: PropTypes.array,
    onChange: PropTypes.func,
    error: PropTypes.oneOfType([PropTypes.string, PropTypes.array]),
};

export default function OrderForm({
    formState = { values: { status: ORDER_STATUS[0], address: '', items: [] }, errors: {} },
    onFieldChange = () => { },
    onSubmit,
    onReset,
    submitButtonLabel,
    backButtonPath,
}) {
    const values =
        formState?.values ?? { status: ORDER_STATUS[0], address: '', items: [] };
    const errors = formState?.errors ?? {};

    const navigate = useNavigate();
    const [isSubmitting, setIsSubmitting] = React.useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setIsSubmitting(true);
        try {
            await onSubmit?.(values);
        } finally {
            setIsSubmitting(false);
        }
    };

    const handleBack = () => navigate(backButtonPath ?? '/home/order');

    return (
        <Box
            component="form"
            onSubmit={handleSubmit}
            onReset={() => onReset?.(values)}
            noValidate
            sx={{ width: '100%' }}
        >
            <FormGroup>
                <Grid container spacing={2} sx={{ mb: 2, width: '100%' }}>
                    <Grid xs={12} sm={6} sx={{ display: 'flex' }}>
                        <FormControl error={!!errors.status} fullWidth>
                            <InputLabel id="order-status-label">Status</InputLabel>
                            <Select
                                labelId="order-status-label"
                                label="Status"
                                value={values.status ?? ORDER_STATUS[0]}
                                onChange={(e) => onFieldChange('status', e.target.value)}
                            >
                                {ORDER_STATUS.map((s) => (
                                    <MenuItem key={s} value={s}>
                                        {s}
                                    </MenuItem>
                                ))}
                            </Select>
                            <FormHelperText>{errors.status ?? ' '}</FormHelperText>
                        </FormControl>
                    </Grid>

                    <Grid xs={12} sm={6} sx={{ display: 'flex' }}>
                        <TextField
                            label="Address"
                            value={values.address ?? ''}
                            onChange={(e) => onFieldChange('address', e.target.value)}
                            error={!!errors.address}
                            helperText={errors.address ?? ' '}
                            fullWidth
                        />
                    </Grid>
                </Grid>

                <Paper variant="outlined" sx={{ p: 2, width: '100%', mb: 1 }}>
                    <Typography variant="overline" sx={{ display: 'block', mb: 1 }}>
                        ITEMS
                    </Typography>
                    <ItemsEditor
                        value={values.items || []}
                        onChange={(next) => onFieldChange('items', next)}
                        error={errors.items}
                    />
                </Paper>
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

OrderForm.propTypes = {
    formState: PropTypes.shape({
        values: PropTypes.shape({
            status: PropTypes.string,
            address: PropTypes.string,
            items: PropTypes.arrayOf(
                PropTypes.shape({
                    product_id: PropTypes.oneOfType([PropTypes.number, PropTypes.string]),
                    product_name: PropTypes.string,
                    quantity: PropTypes.oneOfType([PropTypes.number, PropTypes.string]),
                    unit_price: PropTypes.oneOfType([PropTypes.number, PropTypes.string]),
                })
            ),
        }),
        errors: PropTypes.object,
    }),
    onFieldChange: PropTypes.func,
    onSubmit: PropTypes.func.isRequired,
    onReset: PropTypes.func,
    submitButtonLabel: PropTypes.string.isRequired,
    backButtonPath: PropTypes.string,
};







