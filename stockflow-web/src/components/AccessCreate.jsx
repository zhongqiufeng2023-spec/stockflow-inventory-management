import * as React from 'react';
import PropTypes from 'prop-types';
import Box from '@mui/material/Box';
import Button from '@mui/material/Button';
import FormGroup from '@mui/material/FormGroup';
import Stack from '@mui/material/Stack';
import TextField from '@mui/material/TextField';
import MenuItem from '@mui/material/MenuItem';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import Grid from '@mui/material/Grid';
import Alert from '@mui/material/Alert';
import { useNavigate } from 'react-router-dom';

import useNotifications from '../hooks/useNotifications/useNotifications';
import {
    createOne as createAccessRow,
    validate as validateAccess,
} from '../data/access_server';
import PageContainer from './PageContainer';

const ROLE_OPTIONS = ['OWNER', 'ADMIN', 'MEMBER'];

const INITIAL_FORM_VALUES = {
    email: '',
    role: 'MEMBER',
};

function AccessCreateForm(props) {
    const {
        formState,
        onFieldChange,
        onSubmit,
        onReset,
        submitButtonLabel,
        backButtonPath,
        roleOptions = ROLE_OPTIONS,
    } = props;

    const navigate = useNavigate();
    const [isSubmitting, setIsSubmitting] = React.useState(false);

    const handleSubmit = React.useCallback(async (e) => {
        e.preventDefault();
        setIsSubmitting(true);
        try {
            await onSubmit(formState.values);
        } finally {
            setIsSubmitting(false);
        }
    }, [formState.values, onSubmit]);

    const handleBack = React.useCallback(() => {
        navigate(backButtonPath ?? '/home/team');
    }, [navigate, backButtonPath]);

    const handleTextChange = React.useCallback((e) => {
        const { name, value } = e.target;
        onFieldChange(name, value);
    }, [onFieldChange]);

    const handleRoleChange = React.useCallback((e) => {
        onFieldChange('role', e.target.value);
    }, [onFieldChange]);

    const { values, errors } = formState;

    return (
        <Box
            component="form"
            onSubmit={handleSubmit}
            noValidate
            autoComplete="off"
            onReset={() => onReset && onReset(values)}
            sx={{ width: '100%' }}
        >
            <FormGroup>
                <Grid container spacing={2} sx={{ mb: 2, width: '100%' }}>
                    <Grid item xs={12} sm={6} sx={{ display: 'flex' }}>
                        <TextField
                            type="email"
                            name="email"
                            label="Email"
                            value={values.email ?? ''}
                            onChange={handleTextChange}
                            error={!!errors.email}
                            helperText={errors.email ?? ' '}
                            fullWidth
                        />
                    </Grid>

                    <Grid item xs={12} sm={6} sx={{ display: 'flex' }}>
                        <TextField
                            select
                            name="role"
                            label="Role"
                            value={values.role ?? 'MEMBER'}
                            onChange={handleRoleChange}
                            error={!!errors.role}
                            helperText={errors.role ?? ' '}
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

AccessCreateForm.propTypes = {
    backButtonPath: PropTypes.string,
    roleOptions: PropTypes.arrayOf(PropTypes.string),
    formState: PropTypes.shape({
        values: PropTypes.shape({
            name: PropTypes.string,
            email: PropTypes.string,
            role: PropTypes.string,
        }).isRequired,
        errors: PropTypes.shape({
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

export default function AccessCreate() {
    const navigate = useNavigate();
    const notifications = useNotifications();

    const [formState, setFormState] = React.useState(() => ({
        values: INITIAL_FORM_VALUES,
        errors: {},
    }));
    const [submitError, setSubmitError] = React.useState(null); // ⬅️ 新增：提交时的 HTTP 错误

    const formValues = formState.values;
    const formErrors = formState.errors;

    const setFormValues = React.useCallback((next) => {
        setFormState((prev) => ({ ...prev, values: next }));
    }, []);

    const setFormErrors = React.useCallback((next) => {
        setFormState((prev) => ({ ...prev, errors: next }));
    }, []);

    // 输入时做单字段校验 & 清掉提交级错误
    const handleFormFieldChange = React.useCallback(
        (name, value) => {
            const nextValues = { ...formValues, [name]: value };
            setFormValues(nextValues);

            const { issues } = validateAccess({ email: nextValues.email, role: nextValues.role });
            setFormErrors({
                ...formErrors,
                [name]: issues?.find((i) => i.path?.[0] === name)?.message,
            });

            if (submitError) setSubmitError(null);
        },
        [formValues, formErrors, setFormValues, setFormErrors, submitError]
    );

    const handleFormReset = React.useCallback(() => {
        setFormValues(INITIAL_FORM_VALUES);
        setFormErrors({});
        setSubmitError(null);
    }, [setFormValues, setFormErrors]);

    const handleFormSubmit = React.useCallback(async () => {
        const { issues } = validateAccess({ email: formValues.email, role: formValues.role });
        if (issues?.length) {
            setFormErrors(Object.fromEntries(issues.map(i => [i.path?.[0], i.message])));
            return;
        }
        setFormErrors({});
        setSubmitError(null);

        try {
            await createAccessRow(formValues);
            notifications.show('Member created successfully.', {
                severity: 'success',
                autoHideDuration: 3000,
            });
            navigate('/home/access');
        } catch (e) {
            const msg = e?.message || 'Failed to create member';
            setSubmitError(msg);
        }
    }, [formValues, navigate, notifications, setFormErrors]);

    return (
        <PageContainer
            title="New Member"
            breadcrumbs={[{ title: 'Access', path: '/home/access' }, { title: 'New' }]}
        >

            {submitError && (
                <Alert
                    severity="error"
                    onClose={() => setSubmitError(null)}
                    sx={{ mb: 2 }}
                >
                    {submitError}
                </Alert>
            )}

            <AccessCreateForm
                formState={formState}
                onFieldChange={handleFormFieldChange}
                onSubmit={handleFormSubmit}
                onReset={handleFormReset}
                submitButtonLabel="Add Member"
                backButtonPath="/home/access"
            />
        </PageContainer>
    );
}
