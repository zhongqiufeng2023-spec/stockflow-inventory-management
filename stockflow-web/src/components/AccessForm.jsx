import * as React from 'react';
import PropTypes from 'prop-types';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import FormGroup from '@mui/material/FormGroup';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import MenuItem from '@mui/material/MenuItem';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useNavigate } from 'react-router-dom';
import Grid from '@mui/material/Grid';

const DEFAULT_ROLE_OPTIONS = ['OWNER', 'ADMIN', 'MEMBER'];

function AccessForm(props) {
    const {
        formState,
        onFieldChange,
        onSubmit,
        onReset,
        submitButtonLabel,
        backButtonPath,
        roleOptions = DEFAULT_ROLE_OPTIONS,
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

    const handleReset = React.useCallback(() => {
        if (onReset) onReset(formValues);
    }, [formValues, onReset]);

    const handleBack = React.useCallback(() => {
        navigate(backButtonPath ?? '/home/team');
    }, [navigate, backButtonPath]);

    const handleRoleChange = React.useCallback((e) => {
        onFieldChange('role', e.target.value);
    }, [onFieldChange]);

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
                            value={formValues.id ?? ''}
                            name="id"
                            label="ID"
                            helperText=" "
                            fullWidth
                            disabled
                        />
                    </Grid>

                    <Grid size={{ xs: 12, sm: 6 }} sx={{ display: 'flex' }}>
                        <TextField
                            value={formValues.name ?? ''}
                            name="name"
                            label="Name"
                            helperText=" "
                            fullWidth
                            disabled
                        />
                    </Grid>

                    <Grid size={{ xs: 12, sm: 6 }} sx={{ display: 'flex' }}>
                        <TextField
                            type="email"
                            value={formValues.email ?? ''}
                            name="email"
                            label="Email"
                            helperText=" "
                            fullWidth
                            disabled
                        />
                    </Grid>

                    <Grid size={{ xs: 12, sm: 6 }} sx={{ display: 'flex' }}>
                        <TextField
                            select
                            value={formValues.role ?? ''}
                            onChange={handleRoleChange}
                            name="role"
                            label="Role"
                            error={!!formErrors.role}
                            helperText={formErrors.role ?? ' '}
                            fullWidth
                        >
                            {roleOptions.map((r) => (
                                <MenuItem key={r} value={r}>{r}</MenuItem>
                            ))}
                        </TextField>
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

AccessForm.propTypes = {
    backButtonPath: PropTypes.string,
    roleOptions: PropTypes.arrayOf(PropTypes.string),
    formState: PropTypes.shape({
        errors: PropTypes.shape({
            role: PropTypes.string,
        }).isRequired,
        values: PropTypes.shape({
            id: PropTypes.number,
            name: PropTypes.string,
            email: PropTypes.string,
            role: PropTypes.string,
        }).isRequired,
    }).isRequired,
    onFieldChange: PropTypes.func.isRequired,
    onReset: PropTypes.func,
    onSubmit: PropTypes.func.isRequired,
    submitButtonLabel: PropTypes.string.isRequired,
};

export default AccessForm;
