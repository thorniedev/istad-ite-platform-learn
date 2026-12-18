import React, { useState, useEffect } from 'react';
import { useSearchParams, useNavigate, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Mail, ArrowRight, RefreshCw, CheckCircle2 } from 'lucide-react';
import axios from 'axios';
import AuthLayout, { Alert, SubmitButton } from '../../components/auth/AuthLayout';

export default function VerifyEmail() {
    const { t } = useTranslation();
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();

    const email = searchParams.get('email') || '';
    const [code, setCode] = useState('');
    const [loading, setLoading] = useState(false);
    const [resending, setResending] = useState(false);
    const [countdown, setCountdown] = useState(60);
    const [errorMsg, setErrorMsg] = useState('');
    const [successMsg, setSuccessMsg] = useState('');

    useEffect(() => {
        let timer;
        if (countdown > 0) {
            timer = setTimeout(() => setCountdown(countdown - 1), 1000);
        }
        return () => clearTimeout(timer);
    }, [countdown]);

    const handleVerify = async (e) => {
        e.preventDefault();
        if (code.trim().length !== 6) {
            setErrorMsg(t('auth.enter6Digits', 'Please enter the 6-digit code.'));
            return;
        }

        setLoading(true);
        setErrorMsg('');
        try {
            await axios.post('/api/v1/auth/verify-email', {
                email: email.trim(),
                code: code.trim()
            });
            navigate('/login?verified=true');
        } catch (err) {
            setErrorMsg(
                err.response?.data?.message ||
                t('auth.invalidCode', 'Invalid or expired verification code. Please try again.')
            );
        } finally {
            setLoading(false);
        }
    };

    const handleResend = async () => {
        if (countdown > 0 || resending || !email) return;

        setResending(true);
        setErrorMsg('');
        setSuccessMsg('');
        try {
            const res = await axios.post('/api/v1/auth/resend-verification', {
                email: email.trim()
            });
            setSuccessMsg(res.data?.message || t('auth.codeResent', 'A new verification code has been sent.'));
            setCountdown(60);
        } catch (err) {
            setErrorMsg(err.response?.data?.message || t('auth.resendFailed', 'Failed to resend code.'));
        } finally {
            setResending(false);
        }
    };

    return (
        <AuthLayout
            title={t('auth.verifyEmailTitle', 'Verify your email')}
            subtitle={t('auth.verifyEmailSubtitle', 'Enter the 6-digit verification code sent to your inbox')}
            footer={
                <>
                    {t('auth.alreadyVerified', 'Back to sign in?')}{' '}
                    <Link to="/login" className="font-semibold text-indigo-600 dark:text-indigo-400 hover:underline">
                        {t('auth.signInLink', 'Sign in')}
                    </Link>
                </>
            }
        >
            {errorMsg && <Alert type="error">{errorMsg}</Alert>}
            {successMsg && <Alert type="success">{successMsg}</Alert>}

            {/* Email Banner */}
            <div className="flex items-center gap-3 p-3.5 bg-slate-50 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl">
                <div className="p-2 rounded-lg bg-indigo-50 dark:bg-indigo-950/50 text-indigo-600 dark:text-indigo-400">
                    <Mail className="w-5 h-5" />
                </div>
                <div className="min-w-0 flex-1">
                    <p className="text-xs text-slate-500 dark:text-slate-400">{t('auth.codeSentTo', 'Code sent to')}</p>
                    <p className="text-sm font-semibold text-slate-800 dark:text-slate-200 truncate">{email || 'your email'}</p>
                </div>
            </div>

            <form onSubmit={handleVerify} className="space-y-4">
                <div>
                    <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1.5">
                        {t('auth.sixDigitCode', '6-Digit Verification Code')}
                    </label>
                    <input
                        type="text"
                        maxLength={6}
                        autoFocus
                        value={code}
                        onChange={(e) => setCode(e.target.value.replace(/\D/g, ''))}
                        placeholder="••••••"
                        className="w-full text-center tracking-[0.5em] text-2xl font-mono font-bold py-3 bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"
                    />
                </div>

                <SubmitButton loading={loading}>
                    {loading ? t('auth.verifying', 'Verifying...') : t('auth.verifyBtn', 'Verify Email')}
                    {!loading && <ArrowRight className="w-4 h-4" />}
                </SubmitButton>
            </form>

            {/* Resend Cooldown Section */}
            <div className="text-center pt-2">
                <button
                    type="button"
                    onClick={handleResend}
                    disabled={countdown > 0 || resending}
                    className="inline-flex items-center gap-1.5 text-xs font-medium text-slate-500 dark:text-slate-400 hover:text-indigo-600 dark:hover:text-indigo-400 disabled:opacity-50 transition"
                >
                    <RefreshCw className={`w-3.5 h-3.5 ${resending ? 'animate-spin' : ''}`} />
                    <span>
                        {countdown > 0
                            ? `${t('auth.resendIn', 'Resend code in')} ${countdown}s`
                            : t('auth.resendCode', "Didn't receive code? Resend")}
                    </span>
                </button>
            </div>
        </AuthLayout>
    );
}