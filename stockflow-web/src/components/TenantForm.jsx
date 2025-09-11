import * as React from 'react';
import PropTypes from 'prop-types';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import FormGroup from '@mui/material/FormGroup';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import Grid from '@mui/material/Grid';
import { useNavigate } from 'react-router-dom';

function TenantForm(props) {
    const {
        formState,
        onFieldChange,
        onSubmit,
        submitButtonLabel,
        backButtonPath,
    } = props;

    const { values, errors } = formState;
    const navigate = useNavigate();
    const [isSubmitting, setIsSubmitting] = React.useState(false);

    const handleTextChange = React.useCallback((e) => {
        const { name, value } = e.target;
        onFieldChange(name, value);
    }, [onFieldChange]);

    const handleBack = React.useCallback(() => {
        navigate(backButtonPath ?? '/home/tenant');
    }, [navigate, backButtonPath]);

    const handleSubmit = React.useCallback(async (e) => {
        e.preventDefault();
        setIsSubmitting(true);
        try {
            await onSubmit(values);
        } finally {
            setIsSubmitting(false);
        }
    }, [values, onSubmit]);

    return (
        <Box
            component="form"
            onSubmit={handleSubmit}
            noValidate
            autoComplete="off"
            sx={{ width: '100%' }}
        >
            <FormGroup>
                <Grid container spacing={2} sx={{ mb: 2, width: '100%' }}>
                    <Grid size={{ xs: 12 }} sx={{ display: 'flex' }}>
                        <TextField
                            name="name"
                            label="Tenant Name"
                            value={values.name ?? ''}
                            onChange={handleTextChange}
                            error={!!errors.name}
                            helperText={errors.name ?? ' '}
                            fullWidth
                            autoFocus
                        />
                    </Grid>

                    <Grid size={{ xs: 12 }} sx={{ display: 'flex' }}>
                        <TextField
                            name="description"
                            label="Description"
                            value={values.description ?? ''}
                            onChange={handleTextChange}
                            error={!!errors.description}
                            helperText={errors.description ?? ' '}
                            fullWidth
                            multiline
                            minRows={5}
                        />
                    </Grid>
                </Grid>
            </FormGroup>

            <Stack direction="row" spacing={2} justifyContent="space-between">
                <Button variant="contained" startIcon={<ArrowBackIcon />} onClick={handleBack}>
                    Back
                </Button>
                <Stack direction="row" spacing={2}>
                    <Button type="submit" variant="contained" size="large" disabled={isSubmitting}>
                        {submitButtonLabel}
                    </Button>
                </Stack>
            </Stack>
        </Box>
    );
}

TenantForm.propTypes = {
    backButtonPath: PropTypes.string,
    formState: PropTypes.shape({
        values: PropTypes.shape({
            name: PropTypes.string,
            description: PropTypes.string,
        }).isRequired,
        errors: PropTypes.object.isRequired,
    }).isRequired,
    onFieldChange: PropTypes.func.isRequired,
    onReset: PropTypes.func,
    onSubmit: PropTypes.func.isRequired,
    submitButtonLabel: PropTypes.string.isRequired,
};

export default TenantForm;
