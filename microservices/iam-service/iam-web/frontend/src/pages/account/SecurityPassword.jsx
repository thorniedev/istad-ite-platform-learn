import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ShieldCheck, CheckCircle2, AlertCircle, KeyRound, Eye, EyeOff, Info } from 'lucide-react';
import axios from 'axios';

export default function SecurityPassword() {
    const { t } = useTranslation();

    const [currentPassword, setCurrentPassword] = useState('');
    const [newPassword, setNewPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [showCurrent, setShowCurrent] = useState(false);
    const [showNew, setShowNew] = useState(false);
    const [showConfirm, setShowConfirm] = useState(false);
    const [statusMessage, setStatusMessage] = useState({ type: '', text: '' });
    const [loading, setLoading] = useState(false);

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

    return (
        <div className="max-w-4xl mx-auto space-y-8">
            <div>
                <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                    {t('security.title', 'Password & security')}
                </h1>
                <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                    {t('security.subtitle', 'Use a strong password that you do not use anywhere else.')}
                </p>
            </div>

            {/* Top Card: Security Checkup */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
                <div className="flex items-center space-x-4 mb-6">
                    <div className="w-12 h-12 rounded-full border-4 border-indigo-600 flex items-center justify-center font-bold text-indigo-600 dark:text-indigo-400 text-sm">
                        4/5
                    </div>
                    <div>
                        <h2 className="text-base font-semibold text-slate-800 dark:text-slate-100">
                            {t('security.checkupTitle', 'Security checkup')}
                        </h2>
                        <div className="flex items-center text-xs text-amber-600 dark:text-amber-400 font-medium mt-0.5">
                            <Info className="w-3.5 h-3.5 mr-1" />
                            {t('security.checkupBadge', 'Ensure your password is unique and not shared.')}
                        </div>
                    </div>
                </div>

                <div className="divide-y divide-slate-100 dark:divide-slate-800">
                    <div className="py-3.5 flex items-center justify-between">
                        <div className="flex items-center space-x-3">
                            <KeyRound className="w-4 h-4 text-emerald-500" />
                            <div>
                                <p className="text-sm font-medium text-slate-800 dark:text-slate-200">Password protection</p>
                                <p className="text-xs text-slate-500">Requires current password verification.</p>
                            </div>
                        </div>
                        <CheckCircle2 className="w-4 h-4 text-emerald-500" />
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

                {statusMessage.text && (
                    <div className={`p-4 rounded-xl text-xs font-semibold flex items-center space-x-2 border ${
                        statusMessage.type === 'success'
                            ? 'bg-emerald-50 border-emerald-200 text-emerald-700'
                            : 'bg-red-50 border-red-200 text-red-700'
                    }`}>
                        {statusMessage.type === 'success' ? <CheckCircle2 className="w-4 h-4" /> : <AlertCircle className="w-4 h-4" />}
                        <span>{statusMessage.text}</span>
                    </div>
                )}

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
        </div>
    );
}