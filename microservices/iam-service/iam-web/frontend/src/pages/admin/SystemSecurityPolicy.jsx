import { useState, useEffect, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { ShieldAlert, CheckCircle2, AlertCircle, Save, Lock, Sliders, RefreshCw } from 'lucide-react';
import { api, getApiError } from '../../lib/api';

const DEFAULT_POLICY = {
    minPasswordLength: 8,
    requireUppercase: true,
    requireLowercase: true,
    requireNumbers: true,
    requireSpecialChars: true,
    maxFailedAttempts: 5,
    lockoutDurationMinutes: 15,
    passwordExpiryDays: 90
};

export default function SystemSecurityPolicy() {
    const [policy, setPolicy] = useState(DEFAULT_POLICY);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [message, setMessage] = useState({ type: '', text: '' });
    const timerRef = useRef(null);

    // const loadPolicy = async () => {
    //     setLoading(true);
    //     try {
    //         const res = await axios.get('/api/v1/admin/security/policy');
    //         if (res.data) setPolicy(res.data);
    //     } catch (err) {
    //         console.error('Failed to load security policy', err);
    //     } finally {
    //         setLoading(false);
    //     }
    // };

    useEffect(() => {
        const controller = new AbortController();
        api
            .get('/api/v1/admin/security/policy', { signal: controller.signal })
            .then((res) => {
                if (res.data) setPolicy(res.data);
            })
            .catch((err) => {
                if (err.code !== 'ERR_CANCELED') {
                    setMessage({ type: 'error', text: getApiError(err, 'Failed to load security policy.') });
                }
            })
            .finally(() => {
                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            });

        return () => {
            controller.abort();
            clearTimeout(timerRef.current);
        };
    }, []);

    const handleNumberChange = (field, raw) => {
        if (raw === '') {
            setPolicy((prev) => ({ ...prev, [field]: '' }));
            return;
        }
        const parsed = Number.parseInt(raw, 10);
        if (!Number.isNaN(parsed)) {
            setPolicy((prev) => ({ ...prev, [field]: parsed }));
        }
    };

    const handleSave = async (e) => {
        e.preventDefault();
        setSaving(true);
        setMessage({ type: '', text: '' });
        clearTimeout(timerRef.current);

        const payload = {
            ...policy,
            minPasswordLength: Number.parseInt(policy.minPasswordLength, 10) || 8,
            maxFailedAttempts: policy.maxFailedAttempts === '' ? 5 : Number(policy.maxFailedAttempts),
            lockoutDurationMinutes: policy.lockoutDurationMinutes === '' ? 15 : Number(policy.lockoutDurationMinutes),
            passwordExpiryDays: policy.passwordExpiryDays === '' ? 0 : Number(policy.passwordExpiryDays),
        };

        try {
            const res = await api.put('/api/v1/admin/security/policy', payload);
            setPolicy(res.data);
            setMessage({ type: 'success', text: 'System Security & Password Policy saved successfully.' });
            timerRef.current = setTimeout(() => setMessage({ type: '', text: '' }), 4000);
        } catch (err) {
            setMessage({
                type: 'error',
                text: getApiError(err, 'Failed to update security policy.'),
            });
        } finally {
            setSaving(false);
        }
    };

    if (loading) {
        return (
            <div className="h-64 flex items-center justify-center">
                <RefreshCw className="w-6 h-6 animate-spin text-indigo-600" />
            </div>
        );
    }

    return (
        <form onSubmit={handleSave} className="max-w-4xl mx-auto space-y-8">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                        <Lock className="w-6 h-6 text-indigo-600" />
                        <span>System Security & Password Policy</span>
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        Configure global password complexity, brute-force lockout rules, and credentials rotation for all users.
                    </p>
                </div>
                <button
                    type="submit"
                    disabled={saving}
                    className="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white text-xs font-semibold rounded-xl shadow transition flex items-center space-x-2 self-start"
                >
                    <Save className="w-4 h-4" />
                    <span>{saving ? 'Saving...' : 'Save Changes'}</span>
                </button>
            </div>

            {message.text && (
                <div
                    className={`p-4 text-xs font-semibold rounded-xl flex items-center space-x-2 border ${
                        message.type === 'success'
                            ? 'bg-emerald-50 border-emerald-200 text-emerald-700 dark:bg-emerald-950/50 dark:border-emerald-800 dark:text-emerald-300'
                            : 'bg-red-50 border-red-200 text-red-700 dark:bg-red-950/50 dark:border-red-800 dark:text-red-300'
                    }`}
                >
                    {message.type === 'success' ? <CheckCircle2 className="w-4 h-4" /> : <AlertCircle className="w-4 h-4" />}
                    <span>{message.text}</span>
                </div>
            )}

            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm space-y-6">
                <div className="border-b border-slate-100 dark:border-slate-800 pb-3">
                    <h2 className="text-sm font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                        <Sliders className="w-4 h-4 text-indigo-600" />
                        Password Complexity Requirements
                    </h2>
                    <p className="text-xs text-slate-400 mt-0.5">Enforced on user registration and password updates.</p>
                </div>

                <div className="space-y-4">
                    <div>
                        <div className="flex items-center justify-between mb-1.5">
                            <label className="text-xs font-semibold text-slate-700 dark:text-slate-300">
                                Minimum Password Length
                            </label>
                            <span className="text-xs font-bold text-indigo-600 dark:text-indigo-400">
                {policy.minPasswordLength} characters
              </span>
                        </div>
                        <input
                            type="range"
                            min="6"
                            max="32"
                            value={policy.minPasswordLength}
                            onChange={(e) => handleNumberChange('minPasswordLength', e.target.value)}
                            className="w-full accent-indigo-600"
                        />
                        <div className="flex justify-between text-[10px] text-slate-400">
                            <span>6 chars</span>
                            <span>12 (Recommended)</span>
                            <span>32 chars</span>
                        </div>
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-2">
                        <label className="flex items-center space-x-3 p-3.5 rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-50/50 dark:bg-slate-900/50 cursor-pointer">
                            <input
                                type="checkbox"
                                checked={policy.requireUppercase}
                                onChange={(e) => setPolicy((prev) => ({ ...prev, requireUppercase: e.target.checked }))}
                                className="w-4 h-4 rounded text-indigo-600 accent-indigo-600"
                            />
                            <div>
                                <p className="text-xs font-bold text-slate-700 dark:text-slate-200">Require Uppercase</p>
                                <p className="text-[11px] text-slate-400">Must include at least one letter [A-Z]</p>
                            </div>
                        </label>

                        <label className="flex items-center space-x-3 p-3.5 rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-50/50 dark:bg-slate-900/50 cursor-pointer">
                            <input
                                type="checkbox"
                                checked={policy.requireLowercase}
                                onChange={(e) => setPolicy((prev) => ({ ...prev, requireLowercase: e.target.checked }))}
                                className="w-4 h-4 rounded text-indigo-600 accent-indigo-600"
                            />
                            <div>
                                <p className="text-xs font-bold text-slate-700 dark:text-slate-200">Require Lowercase</p>
                                <p className="text-[11px] text-slate-400">Must include at least one letter [a-z]</p>
                            </div>
                        </label>

                        <label className="flex items-center space-x-3 p-3.5 rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-50/50 dark:bg-slate-900/50 cursor-pointer">
                            <input
                                type="checkbox"
                                checked={policy.requireNumbers}
                                onChange={(e) => setPolicy((prev) => ({ ...prev, requireNumbers: e.target.checked }))}
                                className="w-4 h-4 rounded text-indigo-600 accent-indigo-600"
                            />
                            <div>
                                <p className="text-xs font-bold text-slate-700 dark:text-slate-200">Require Numbers</p>
                                <p className="text-[11px] text-slate-400">Must include at least one digit [0-9]</p>
                            </div>
                        </label>

                        <label className="flex items-center space-x-3 p-3.5 rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-50/50 dark:bg-slate-900/50 cursor-pointer">
                            <input
                                type="checkbox"
                                checked={policy.requireSpecialChars}
                                onChange={(e) => setPolicy((prev) => ({ ...prev, requireSpecialChars: e.target.checked }))}
                                className="w-4 h-4 rounded text-indigo-600 accent-indigo-600"
                            />
                            <div>
                                <p className="text-xs font-bold text-slate-700 dark:text-slate-200">Require Special Symbols</p>
                                <p className="text-[11px] text-slate-400">Must include symbols like !@#$%^&amp;*</p>
                            </div>
                        </label>
                    </div>
                </div>
            </div>

            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm space-y-6">
                <div className="border-b border-slate-100 dark:border-slate-800 pb-3">
                    <h2 className="text-sm font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                        <ShieldAlert className="w-4 h-4 text-amber-500" />
                        Account Lockout & Brute-Force Protection
                    </h2>
                    <p className="text-xs text-slate-400 mt-0.5">Mitigates credential stuffing and password guessing attacks.</p>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-3 gap-6">
                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1.5">
                            Max Failed Login Attempts
                        </label>
                        <input
                            type="number"
                            min="3"
                            max="20"
                            value={policy.maxFailedAttempts}
                            onChange={(e) => handleNumberChange('maxFailedAttempts', e.target.value)}
                            className="w-full px-3.5 py-2 text-sm bg-slate-50 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                        <p className="text-[10px] text-slate-400 mt-1">Lock account after N failures.</p>
                    </div>

                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1.5">
                            Lockout Duration (Minutes)
                        </label>
                        <input
                            type="number"
                            min="1"
                            max="1440"
                            value={policy.lockoutDurationMinutes}
                            onChange={(e) => handleNumberChange('lockoutDurationMinutes', e.target.value)}
                            className="w-full px-3.5 py-2 text-sm bg-slate-50 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                        <p className="text-[10px] text-slate-400 mt-1">Duration before automatic unlock.</p>
                    </div>

                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1.5">
                            Password Expiry (Days)
                        </label>
                        <input
                            type="number"
                            min="0"
                            max="365"
                            value={policy.passwordExpiryDays}
                            onChange={(e) => handleNumberChange('passwordExpiryDays', e.target.value)}
                            className="w-full px-3.5 py-2 text-sm bg-slate-50 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                        <p className="text-[10px] text-slate-400 mt-1">0 disables mandatory rotation.</p>
                    </div>
                </div>
            </div>
        </form>
    );
}