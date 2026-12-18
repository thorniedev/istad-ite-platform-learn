import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShieldCheck, ArrowRight, RefreshCw } from 'lucide-react';
import axios from 'axios';
import AuthLayout, { Alert, SubmitButton } from '../../components/auth/AuthLayout';

export default function VerifyTwoFactor() {
    const navigate = useNavigate();
    const [maskedEmail, setMaskedEmail] = useState('');
    const [code, setCode] = useState('');
    const [loading, setLoading] = useState(false);
    const [resending, setResending] = useState(false);
    const [countdown, setCountdown] = useState(60);
    const [errorMsg, setErrorMsg] = useState('');
    const [successMsg, setSuccessMsg] = useState('');

    useEffect(() => {
        axios.get('/api/v1/auth/2fa/pending')
            .then(res => setMaskedEmail(res.data?.email || 'your email'))
            .catch(() => navigate('/login', { replace: true }));
    }, [navigate]);

    useEffect(() => {
        if (countdown <= 0) return;
        const timer = setTimeout(() => setCountdown(c => c - 1), 1000);
        return () => clearTimeout(timer);
    }, [countdown]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (code.trim().length !== 6) {
            setErrorMsg('Please enter the 6-digit verification code.');
            return;
        }
        setLoading(true);
        setErrorMsg('');
        try {
            const res = await axios.post('/api/v1/auth/2fa/verify-login', { code: code.trim() });
            window.location.href = res.data?.redirectUrl || '/account/overview';
        } catch (err) {
            setErrorMsg(err.response?.data?.message || 'Invalid or expired 2FA code.');
            if (err.response?.status === 401) {
                setTimeout(() => navigate('/login', { replace: true }), 1500);
            }
        } finally {
            setLoading(false);
        }
    };

    const handleResend = async () => {
        if (countdown > 0 || resending) return;
        setResending(true);
        setErrorMsg('');
        setSuccessMsg('');
        try {
            const res = await axios.post('/api/v1/auth/2fa/resend-login');
            setSuccessMsg(res.data?.message || 'A new 2FA code has been sent.');
            setCountdown(60);
        } catch (err) {
            setErrorMsg(err.response?.data?.message || 'Failed to resend code.');
        } finally {
            setResending(false);
        }
    };

    return (
        <AuthLayout
            title="Two-Factor Authentication"
            subtitle="Enter the 6-digit security code sent to your email to complete sign in"
            footer={<Link to="/login" className="font-semibold text-indigo-600 hover:underline">Back to Sign in</Link>}
        >
            {errorMsg && <Alert type="error">{errorMsg}</Alert>}
            {successMsg && <Alert type="success">{successMsg}</Alert>}

            <div className="flex items-center gap-3 p-3.5 bg-slate-50 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl">
                <div className="p-2 rounded-lg bg-indigo-50 dark:bg-indigo-950/50 text-indigo-600">
                    <ShieldCheck className="w-5 h-5" />
                </div>
                <div className="min-w-0 flex-1">
                    <p className="text-xs text-slate-500">Verification code sent to</p>
                    <p className="text-sm font-semibold text-slate-800 dark:text-slate-200 truncate">{maskedEmail || '...'}</p>
                </div>
            </div>

            <form onSubmit={handleSubmit} className="space-y-4">
                <input
                    type="text"
                    maxLength={6}
                    autoFocus
                    value={code}
                    onChange={(e) => setCode(e.target.value.replace(/\D/g, ''))}
                    placeholder="••••••"
                    className="w-full text-center tracking-[0.5em] text-2xl font-mono font-bold py-3 bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                />
                <SubmitButton loading={loading}>
                    {loading ? 'Verifying...' : 'Verify & Sign In'}
                    {!loading && <ArrowRight className="w-4 h-4" />}
                </SubmitButton>
            </form>

            <div className="text-center pt-2">
                <button
                    type="button"
                    onClick={handleResend}
                    disabled={countdown > 0 || resending}
                    className="inline-flex items-center gap-1.5 text-xs font-medium text-slate-500 hover:text-indigo-600 disabled:opacity-50"
                >
                    <RefreshCw className={`w-3.5 h-3.5 ${resending ? 'animate-spin' : ''}`} />
                    <span>{countdown > 0 ? `Resend code in ${countdown}s` : "Didn't receive code? Resend"}</span>
                </button>
            </div>
        </AuthLayout>
    );
}