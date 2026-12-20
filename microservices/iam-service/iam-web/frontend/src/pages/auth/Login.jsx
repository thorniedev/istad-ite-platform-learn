import { useState } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useForm } from 'react-hook-form';
import { User } from 'lucide-react';
import AuthLayout, { Alert, Field, PasswordField, SubmitButton } from '../../components/auth/AuthLayout';
import SocialLogin from '../../components/auth/SocialLogin.jsx';

export default function Login() {
    const { t } = useTranslation();
    const [searchParams] = useSearchParams();
    const error = searchParams.get('error');
    const logout = searchParams.get('logout');
    const registered = searchParams.get('registered');
    const verified = searchParams.get('verified');
    const unverifiedUser = searchParams.get('username');
    const reset = searchParams.get('reset');

    const [submitting, setSubmitting] = useState(false);

    const {
        register,
        handleSubmit,
        formState: { errors }
    } = useForm({ mode: 'onBlur' });

    // Validation passed -> do a real (native) POST so Spring Security handles it
    const onValid = () => {
        setSubmitting(true);
    };

    return (
        <AuthLayout
            title={t('auth.signInTitle', 'Sign in')}
            subtitle={t('auth.signInSubtitle', 'Sign in with your ISTAD Identity to continue')}
            footer={
                <>
                    {t('auth.noAccount', "Don't have an account?")}{' '}
                    <Link to="/register" className="font-semibold text-indigo-600 dark:text-indigo-400 hover:underline">
                        {t('auth.createAccountLink', 'Create an account')}
                    </Link>
                </>
            }
        >
            {registered && (
                <Alert type="success">{t('auth.registrationSuccess', 'Account created successfully! Please sign in.')}</Alert>
            )}
            {verified && (
                <Alert type="success">{t('auth.emailVerifiedSuccess', 'Email verified successfully! You can now sign in.')}</Alert>
            )}
            {reset && (
                <Alert type="success">{t('auth.passwordResetSuccess', 'Password reset successfully! Please sign in.')}</Alert>
            )}
            {error === 'unverified' && (
                <Alert type="error">
                    <span>{t('auth.unverifiedAlert', 'Your email is not verified yet.')} </span>
                    <Link
                        to={`/verify-email${unverifiedUser ? `?email=${encodeURIComponent(unverifiedUser)}` : ''}`}
                        className="font-bold underline ml-1 hover:text-red-900 dark:hover:text-white"
                    >
                        {t('auth.verifyNow', 'Verify now')}
                    </Link>
                </Alert>
            )}

            {error === 'locked' && (
                <Alert type="error">
                    {t('auth.accountLocked', 'Your account is temporarily locked due to too many failed login attempts. Please try again later.')}
                </Alert>
            )}

            {error && error !== 'unverified' && error !== 'locked' && (
                <Alert type="error">
                    {error === 'true' ? t('auth.invalidCredentials', 'Incorrect username or password.') : error.replace(/\+/g, ' ')}
                </Alert>
            )}

            {logout !== null && <Alert type="info">{t('auth.signedOut', 'You have been signed out.')}</Alert>}

            <form method="POST" action="/login" onSubmit={handleSubmit(onValid)} noValidate className="space-y-4">
                {/* If Spring CSRF is enabled, add a hidden _csrf input here */}
                <Field
                    label={t('auth.usernameOrEmail', 'Username or email')}
                    icon={User}
                    type="text"
                    autoComplete="username"
                    autoFocus
                    placeholder={t('auth.usernameOrEmailPlaceholder', 'Enter your username or email')}
                    error={errors.username?.message}
                    {...register('username', {
                        required: t('auth.usernameRequired', 'Enter your username or email'),
                        minLength: { value: 3, message: t('auth.usernameMin', 'Must be at least 3 characters') }
                    })}
                />
                <PasswordField
                    label={t('auth.password', 'Password')}
                    labelRight={
                        <Link to="/forgot-password" className="text-xs font-medium text-indigo-600 dark:text-indigo-400 hover:underline">
                            {t('auth.forgotPassword', 'Forgot password?')}
                        </Link>
                    }
                    autoComplete="current-password"
                    placeholder="••••••••"
                    error={errors.password?.message}
                    {...register('password', {
                        required: t('auth.passwordRequired', 'Enter your password'),
                        minLength: { value: 1, message: t('auth.passwordRequired', 'Enter your password') }
                    })}
                />

                <SubmitButton loading={submitting}>
                    {submitting ? t('auth.signingIn', 'Signing in...') : t('auth.signInBtn', 'Sign in')}
                </SubmitButton>
            </form>

            <SocialLogin />
        </AuthLayout>
    );
}