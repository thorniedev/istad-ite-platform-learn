import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import {
    ShieldCheck, CheckCircle2, AlertCircle, KeyRound, Eye, EyeOff,
    Info, Smartphone, Mail, Lock, X, RefreshCw
} from 'lucide-react';
import axios from 'axios';

export default function SecurityPassword() {
    const { t } = useTranslation();

    // Password State
    const [currentPassword, setCurrentPassword] = useState('');
    const [newPassword, setNewPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [showCurrent, setShowCurrent] = useState(false);
    const [showNew, setShowNew] = useState(false);
    const [showConfirm, setShowConfirm] = useState(false);
    const [statusMessage, setStatusMessage] = useState({ type: '', text: '' });
    const [loading, setLoading] = useState(false);

    // 2FA State
    const [twoFactorEnabled, setTwoFactorEnabled] = useState(false);
    const [show2faModal, setShow2faModal] = useState(false);
    const [otpCode, setOtpCode] = useState('');
    const [otpSending, setOtpSending] = useState(false);
    const [otpVerifying, setOtpVerifying] = useState(false);
    const [otpError, setOtpError] = useState('');

    useEffect(() => {
        axios.get('/api/v1/auth/2fa/status')
            .then(res => setTwoFactorEnabled(!!res.data?.twoFactorEnabled))
            .catch(() => {});
    }, []);

    const handlePasswordChange = async (e) => {
        e.preventDefault();
        if (newPassword !== confirmPassword) {
            setStatusMessage({ type: 'error', text: 'New passwords do not match.' });
            return;
        }
        if (newPassword.length < 8) {
            setStatusMessage({ type: 'error', text: 'Password must be at least 8 characters long.' });
            return;
        }

        setLoading(true);
        setStatusMessage({ type: '', text: '' });

        try {
            await axios.post('/api/v1/account/password', {
                currentPassword,
                newPassword,
                confirmPassword
            });
            setStatusMessage({ type: 'success', text: 'Password changed successfully.' });
            setCurrentPassword('');
            setNewPassword('');
            setConfirmPassword('');
        } catch (err) {
            setStatusMessage({
                type: 'error',
                text: err.response?.data?.detail || err.response?.data?.message || 'Failed to change password. Please verify your current password.'
            });
        } finally {
            setLoading(false);
        }
    };

    const handleStartEnable2fa = async () => {
        if (otpSending) return;
        setOtpSending(true);
        setOtpError('');
        setOtpCode(''); // Clear old code so stale code isn't submitted
        try {
            await axios.post('/api/v1/auth/2fa/send');
            setShow2faModal(true);
        } catch (err) {
            setOtpError('Failed to send verification email. Please check your mail settings.');
        } finally {
            setOtpSending(false);
        }
    };

    const handleConfirmEnable2fa = async (e) => {
        e.preventDefault();
        if (!otpCode || otpCode.length !== 6) {
            setOtpError('Please enter the 6-digit verification code.');
            return;
        }

        setOtpVerifying(true);
        setOtpError('');
        try {
            const res = await axios.post('/api/v1/auth/2fa/enable', { code: otpCode });
            if (res.data?.success) {
                setTwoFactorEnabled(true);
                setShow2faModal(false);
                setOtpCode('');
                setStatusMessage({ type: 'success', text: 'Two-Factor Authentication is now enabled on your account!' });
            }
        } catch (err) {
            setOtpError(
                err.response?.data?.error ||
                err.response?.data?.detail ||
                err.response?.data?.message ||
                'Invalid or expired code. Please try again.'
            );
        } finally {
            setOtpVerifying(false);
        }
    };

    const handleDisable2fa = async () => {
        if (!confirm('Are you sure you want to disable Two-Factor Authentication? Your account will be less secure.')) {
            return;
        }
        try {
            await axios.post('/api/v1/auth/2fa/disable');
            setTwoFactorEnabled(false);
            setStatusMessage({ type: 'success', text: 'Two-Factor Authentication has been disabled.' });
        } catch {
            alert('Failed to disable 2FA');
        }
    };

    return (
        <div className="max-w-4xl mx-auto space-y-8">
            <div>
                <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                    {t('security.title', 'Password & security')}
                </h1>
                <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                    Manage your credentials, 2-step verification, and authentication settings.
                </p>
            </div>

            {/* Notification alert */}
            {statusMessage.text && (
                <div className={`p-4 rounded-xl text-xs font-semibold flex items-center space-x-2 border ${
                    statusMessage.type === 'success'
                        ? 'bg-emerald-50 border-emerald-200 text-emerald-700 dark:bg-emerald-950/40 dark:border-emerald-800 dark:text-emerald-300'
                        : 'bg-red-50 border-red-200 text-red-700 dark:bg-red-950/40 dark:border-red-800 dark:text-red-300'
                }`}>
                    {statusMessage.type === 'success' ? <CheckCircle2 className="w-4 h-4 shrink-0" /> : <AlertCircle className="w-4 h-4 shrink-0" />}
                    <span>{statusMessage.text}</span>
                </div>
            )}

            {/* Two-Factor Authentication Card */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                    <div className="flex items-start space-x-4">
                        <div className={`p-3 rounded-2xl ${
                            twoFactorEnabled
                                ? 'bg-emerald-50 text-emerald-600 dark:bg-emerald-950/50 dark:text-emerald-400 border border-emerald-200 dark:border-emerald-800'
                                : 'bg-indigo-50 text-indigo-600 dark:bg-indigo-950/50 dark:text-indigo-400 border border-indigo-200 dark:border-indigo-800'
                        }`}>
                            <Smartphone className="w-6 h-6" />
                        </div>
                        <div>
                            <div className="flex items-center gap-2">
                                <h2 className="text-base font-bold text-slate-800 dark:text-slate-100">
                                    2-Step Verification (Two-Factor Auth)
                                </h2>
                                <span className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold ${
                                    twoFactorEnabled
                                        ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-900/60 dark:text-emerald-300'
                                        : 'bg-slate-100 text-slate-600 dark:bg-slate-800 dark:text-slate-400'
                                }`}>
                                    {twoFactorEnabled ? 'ENABLED' : 'OFF'}
                                </span>
                            </div>
                            <p className="text-xs text-slate-500 dark:text-slate-400 mt-1 max-w-xl leading-relaxed">
                                {twoFactorEnabled
                                    ? 'Your account is protected. We will require a 6-digit one-time code sent to your email whenever you sign in.'
                                    : 'Add an extra layer of defense. Protect your account from unauthorized access by requiring an email verification code at sign in.'}
                            </p>
                        </div>
                    </div>

                    <div className="sm:self-center shrink-0">
                        {twoFactorEnabled ? (
                            <button
                                type="button"
                                onClick={handleDisable2fa}
                                className="px-4 py-2 text-xs font-semibold rounded-xl border border-red-200 text-red-600 hover:bg-red-50 dark:border-red-900 dark:text-red-400 dark:hover:bg-red-950/30 transition"
                            >
                                Turn off
                            </button>
                        ) : (
                            <button
                                type="button"
                                disabled={otpSending}
                                onClick={handleStartEnable2fa}
                                className="px-5 py-2 text-xs font-semibold rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white shadow-sm transition disabled:opacity-50"
                            >
                                {otpSending ? 'Sending code...' : 'Enable 2-Step Verification'}
                            </button>
                        )}
                    </div>
                </div>
            </div>

            {/* Password Change Form */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm space-y-6">
                <div>
                    <h2 className="text-base font-semibold text-slate-800 dark:text-slate-100">Change password</h2>
                    <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                        Enter your current password followed by your new password.
                    </p>
                </div>

                <form onSubmit={handlePasswordChange} className="space-y-4 max-w-lg">
                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                            Current password
                        </label>
                        <div className="relative">
                            <input
                                type={showCurrent ? 'text' : 'password'}
                                required
                                value={currentPassword}
                                onChange={(e) => setCurrentPassword(e.target.value)}
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none pr-10"
                            />
                            <button
                                type="button"
                                onClick={() => setShowCurrent(!showCurrent)}
                                className="absolute right-3 top-2.5 text-slate-400 hover:text-slate-600"
                            >
                                {showCurrent ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                            </button>
                        </div>
                    </div>

                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                            New password
                        </label>
                        <div className="relative">
                            <input
                                type={showNew ? 'text' : 'password'}
                                required
                                minLength={8}
                                value={newPassword}
                                onChange={(e) => setNewPassword(e.target.value)}
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none pr-10"
                            />
                            <button
                                type="button"
                                onClick={() => setShowNew(!showNew)}
                                className="absolute right-3 top-2.5 text-slate-400 hover:text-slate-600"
                            >
                                {showNew ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                            </button>
                        </div>
                        <p className="text-[11px] text-slate-400 mt-1">Must be at least 8 characters long.</p>
                    </div>

                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                            Confirm new password
                        </label>
                        <div className="relative">
                            <input
                                type={showConfirm ? 'text' : 'password'}
                                required
                                minLength={8}
                                value={confirmPassword}
                                onChange={(e) => setConfirmPassword(e.target.value)}
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none pr-10"
                            />
                            <button
                                type="button"
                                onClick={() => setShowConfirm(!showConfirm)}
                                className="absolute right-3 top-2.5 text-slate-400 hover:text-slate-600"
                            >
                                {showConfirm ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                            </button>
                        </div>
                    </div>

                    <div className="pt-2">
                        <button
                            type="submit"
                            disabled={loading}
                            className="px-6 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl shadow-sm transition disabled:opacity-50"
                        >
                            {loading ? 'Changing...' : 'Change password'}
                        </button>
                    </div>
                </form>
            </div>

            {/* OTP Verification Modal */}
            {show2faModal && (
                <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
                    <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 max-w-md w-full p-6 shadow-2xl space-y-5 animate-in fade-in zoom-in-95 duration-150">
                        <div className="flex items-center justify-between border-b border-slate-100 dark:border-slate-800 pb-3">
                            <div className="flex items-center space-x-2.5">
                                <Mail className="w-5 h-5 text-indigo-600" />
                                <h3 className="font-bold text-slate-800 dark:text-slate-100 text-sm">Verify your email</h3>
                            </div>
                            <button onClick={() => setShow2faModal(false)} className="text-slate-400 hover:text-slate-600 p-1">
                                <X className="w-4 h-4" />
                            </button>
                        </div>

                        <p className="text-xs text-slate-600 dark:text-slate-400 leading-relaxed">
                            We've sent a 6-digit verification code to your registered email. Enter it below to activate 2-step verification.
                        </p>

                        {otpError && (
                            <div className="p-3 bg-red-50 dark:bg-red-950/40 border border-red-200 dark:border-red-900 rounded-xl text-xs text-red-600 dark:text-red-300 font-medium flex items-center gap-2">
                                <AlertCircle className="w-4 h-4 shrink-0" />
                                <span>{otpError}</span>
                            </div>
                        )}

                        <form onSubmit={handleConfirmEnable2fa} className="space-y-4">
                            <div>
                                <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                                    6-Digit Verification Code
                                </label>
                                <input
                                    type="text"
                                    required
                                    maxLength={6}
                                    autoFocus
                                    placeholder="123456"
                                    value={otpCode}
                                    onChange={(e) => setOtpCode(e.target.value.replace(/\D/g, ''))}
                                    className="w-full text-center tracking-widest text-xl font-mono font-bold py-2.5 bg-slate-50 dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                                />
                            </div>

                            <div className="flex items-center justify-between text-xs pt-1">
                                <button
                                    type="button"
                                    onClick={handleStartEnable2fa}
                                    disabled={otpSending}
                                    className="text-indigo-600 hover:text-indigo-700 font-medium flex items-center gap-1"
                                >
                                    <RefreshCw className={`w-3.5 h-3.5 ${otpSending ? 'animate-spin' : ''}`} />
                                    <span>Resend code</span>
                                </button>
                                <span className="text-slate-400 text-[11px]">Expires in 5 minutes</span>
                            </div>

                            <div className="flex justify-end gap-2.5 pt-3">
                                <button
                                    type="button"
                                    onClick={() => setShow2faModal(false)}
                                    className="px-4 py-2 text-xs font-semibold border rounded-xl hover:bg-slate-50 dark:hover:bg-slate-900"
                                >
                                    Cancel
                                </button>
                                <button
                                    type="submit"
                                    disabled={otpVerifying || otpCode.length !== 6}
                                    className="px-5 py-2 text-xs font-semibold rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white shadow-sm transition disabled:opacity-50"
                                >
                                    {otpVerifying ? 'Verifying...' : 'Turn on 2FA'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}