import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Mail, ArrowRight } from 'lucide-react';
import axios from 'axios';
import AuthLayout, { Alert, Field, PasswordField, SubmitButton } from '../../components/auth/AuthLayout';

export default function ForgotPassword() {
    const navigate = useNavigate();
    const [step, setStep] = useState(1); // 1 = email, 2 = code + new password
    const [email, setEmail] = useState('');
    const [code, setCode] = useState('');
    const [newPassword, setNewPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [loading, setLoading] = useState(false);
    const [errorMsg, setErrorMsg] = useState('');
    const [infoMsg, setInfoMsg] = useState('');

    const handleSendCode = async (e) => {
        e.preventDefault();
        setLoading(true);
        setErrorMsg('');
        try {
            const res = await axios.post('/api/v1/auth/forgot-password', { email: email.trim() });
            setInfoMsg(res.data?.message || 'Reset code sent! Check your inbox.');
            setStep(2);
        } catch (err) {
            setErrorMsg(err.response?.data?.detail || err.response?.data?.message || 'Failed to send reset code.');
        } finally {
            setLoading(false);
        }
    };

    const handleReset = async (e) => {
        e.preventDefault();
        if (newPassword !== confirmPassword) {
            setErrorMsg('Passwords do not match.');
            return;
        }
        setLoading(true);
        setErrorMsg('');
        try {
            await axios.post('/api/v1/auth/reset-password', {
                email: email.trim(),
                code: code.trim(),
                newPassword,
                confirmPassword
            });
            navigate('/login?reset=true');
        } catch (err) {
            setErrorMsg(err.response?.data?.detail || err.response?.data?.message || 'Failed to reset password.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <AuthLayout
            title={step === 1 ? 'Forgot password?' : 'Reset your password'}
            subtitle={step === 1
                ? 'Enter your email address and we will send you a 6-digit reset code'
                : `Enter the code sent to ${email} and choose a new password`}
            footer={
                <>
                    Remember your password?{' '}
                    <Link to="/login" className="font-semibold text-indigo-600 hover:underline">Sign in</Link>
                </>
            }
        >
            {errorMsg && <Alert type="error">{errorMsg}</Alert>}
            {infoMsg && <Alert type="info">{infoMsg}</Alert>}

            {step === 1 ? (
                <form onSubmit={handleSendCode} className="space-y-4">
                    <Field
                        label="Email address"
                        icon={Mail}
                        type="email"
                        required
                        autoFocus
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                        placeholder="chanthorn@gmail.com"
                    />
                    <SubmitButton loading={loading}>
                        {loading ? 'Sending...' : 'Send Reset Code'}
                        {!loading && <ArrowRight className="w-4 h-4" />}
                    </SubmitButton>
                </form>
            ) : (
                <form onSubmit={handleReset} className="space-y-4">
                    <Field
                        label="6-Digit Reset Code"
                        type="text"
                        maxLength={6}
                        required
                        autoFocus
                        value={code}
                        onChange={(e) => setCode(e.target.value.replace(/\D/g, ''))}
                        placeholder="123456"
                    />
                    <PasswordField
                        label="New Password"
                        required
                        value={newPassword}
                        onChange={(e) => setNewPassword(e.target.value)}
                        placeholder="••••••••"
                    />
                    <PasswordField
                        label="Confirm New Password"
                        required
                        value={confirmPassword}
                        onChange={(e) => setConfirmPassword(e.target.value)}
                        placeholder="••••••••"
                    />
                    <SubmitButton loading={loading}>
                        {loading ? 'Resetting...' : 'Reset Password'}
                        {!loading && <ArrowRight className="w-4 h-4" />}
                    </SubmitButton>
                </form>
            )}
        </AuthLayout>
    );
}