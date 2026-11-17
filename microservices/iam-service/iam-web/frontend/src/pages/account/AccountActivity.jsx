import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Clock, ShieldCheck, AlertTriangle, Monitor, CheckCircle2, XCircle } from 'lucide-react';
import axios from 'axios';

export default function AccountActivity() {
    const { t } = useTranslation();
    const [activeTab, setActiveTab] = useState('history');
    const [showDeactivateModal, setShowDeactivateModal] = useState(false);
    const [deactivating, setDeactivating] = useState(false);

    const [loginHistory, setLoginHistory] = useState([]);
    const [auditTrail, setAuditTrail] = useState([]);

    const loadActivity = () => {
        axios.get('/api/v1/account/activity')
            .then(res => {
                setLoginHistory(res.data.loginHistory || []);
                setAuditTrail(res.data.auditLogs || []);
            })
            .catch(() => {});
    };

    useEffect(() => {
        loadActivity();
    }, []);

    const handleDeactivate = async () => {
        setDeactivating(true);
        try {
            await axios.post('/api/v1/account/deactivate');
            window.location.href = '/logout';
        } catch {
            alert('Failed to deactivate account.');
            setDeactivating(false);
            setShowDeactivateModal(false);
        }
    };

    const formatDate = (isoStr) => {
        if (!isoStr) return 'Recently';
        const d = new Date(isoStr);
        return d.toLocaleDateString() + ' ' + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    };

    return (
        <div className="max-w-4xl mx-auto space-y-8">
            <div>
                <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                    {t('nav.activity', 'Account activity')}
                </h1>
                <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                    Monitor login attempts, security events, and audit records for your account.
                </p>
            </div>

            {/* Navigation Tabs */}
            <div className="border-b border-slate-200 dark:border-slate-800 flex space-x-6 text-sm">
                <button
                    onClick={() => setActiveTab('history')}
                    className={`pb-3 font-semibold transition ${
                        activeTab === 'history'
                            ? 'text-indigo-600 border-b-2 border-indigo-600'
                            : 'text-slate-500 hover:text-slate-800'
                    }`}
                >
                    Login History ({loginHistory.length})
                </button>
                <button
                    onClick={() => setActiveTab('audit')}
                    className={`pb-3 font-semibold transition ${
                        activeTab === 'audit'
                            ? 'text-indigo-600 border-b-2 border-indigo-600'
                            : 'text-slate-500 hover:text-slate-800'
                    }`}
                >
                    Security Audit Trail ({auditTrail.length})
                </button>
            </div>

            {/* Tab 1: Login History */}
            {activeTab === 'history' && (
                <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm overflow-hidden">
                    <div className="p-5 border-b border-slate-100 dark:border-slate-800">
                        <h2 className="text-sm font-bold text-slate-800 dark:text-slate-100">Recent sign-in attempts</h2>
                        <p className="text-xs text-slate-400 mt-0.5">Successful and failed sign-in events with IP and device.</p>
                    </div>

                    <div className="divide-y divide-slate-100 dark:divide-slate-800">
                        {loginHistory.length === 0 && (
                            <div className="p-8 text-center text-xs text-slate-400">
                                No recent login records yet.
                            </div>
                        )}
                        {loginHistory.map((item, idx) => (
                            <div key={item.uuid || idx} className="p-4 flex items-center justify-between">
                                <div className="flex items-center space-x-3.5">
                                    <div className="w-10 h-10 rounded-xl bg-slate-100 dark:bg-slate-800 flex items-center justify-center text-slate-600 dark:text-slate-300">
                                        <Monitor className="w-5 h-5" />
                                    </div>
                                    <div>
                                        <div className="flex items-center space-x-2">
                                            <p className="text-xs font-bold text-slate-800 dark:text-slate-200">
                                                {item.browser} on {item.os}
                                            </p>
                                            {item.success ? (
                                                <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200">
                                                    <CheckCircle2 className="w-3 h-3 mr-1" /> Success
                                                </span>
                                            ) : (
                                                <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-semibold bg-red-50 text-red-700 border border-red-200">
                                                    <XCircle className="w-3 h-3 mr-1" /> Failed ({item.failureReason || 'Auth error'})
                                                </span>
                                            )}
                                        </div>
                                        <p className="text-[11px] text-slate-400 mt-0.5">
                                            {item.ipAddress} · {item.location}
                                        </p>
                                    </div>
                                </div>
                                <span className="text-xs text-slate-400">{formatDate(item.timestamp)}</span>
                            </div>
                        ))}
                    </div>
                </div>
            )}

            {/* Tab 2: Security Audit Trail */}
            {activeTab === 'audit' && (
                <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm space-y-4">
                    <h2 className="text-sm font-bold text-slate-800 dark:text-slate-100">Security event log</h2>
                    <div className="divide-y divide-slate-100 dark:divide-slate-800">
                        {auditTrail.length === 0 && (
                            <div className="py-8 text-center text-xs text-slate-400">
                                No security events recorded yet.
                            </div>
                        )}
                        {auditTrail.map((item, idx) => (
                            <div key={item.uuid || idx} className="py-3.5 flex items-center justify-between text-xs">
                                <div>
                                    <p className="font-semibold text-slate-800 dark:text-slate-200">{item.action}</p>
                                    <p className="text-[11px] text-slate-400">Actor: {item.actor} · Category: {item.category}</p>
                                </div>
                                <span className="text-slate-400">{formatDate(item.timestamp)}</span>
                            </div>
                        ))}
                    </div>
                </div>
            )}

            {/* Danger Zone: Account Deactivation */}
            <div className="bg-red-50/40 dark:bg-red-950/20 border border-red-200 dark:border-red-900/50 rounded-2xl p-6 shadow-sm">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                    <div>
                        <h3 className="text-sm font-bold text-red-700 dark:text-red-400 flex items-center space-x-1.5">
                            <AlertTriangle className="w-4 h-4" />
                            <span>Account Deactivation</span>
                        </h3>
                        <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                            Requesting account deactivation disables login access across all ISTAD applications.
                        </p>
                    </div>
                    <button
                        onClick={() => setShowDeactivateModal(true)}
                        className="px-4 py-2 border border-red-300 text-red-600 hover:bg-red-100/50 text-xs font-semibold rounded-xl transition self-start"
                    >
                        Request deactivation
                    </button>
                </div>
            </div>

            {/* Deactivation Modal */}
            {showDeactivateModal && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4 z-50">
                    <div className="bg-white dark:bg-slate-950 rounded-2xl p-6 max-w-md w-full border border-slate-200 dark:border-slate-800 space-y-4 shadow-xl">
                        <h2 className="text-base font-bold text-slate-800 dark:text-slate-100">Deactivate your account?</h2>
                        <p className="text-xs text-slate-500 leading-relaxed">
                            Are you sure you want to deactivate your account? You will be signed out immediately and access will be locked.
                        </p>
                        <div className="flex justify-end space-x-3 pt-2">
                            <button
                                onClick={() => setShowDeactivateModal(false)}
                                className="px-4 py-2 text-xs font-semibold border rounded-lg hover:bg-slate-50 dark:hover:bg-slate-900"
                            >
                                Cancel
                            </button>
                            <button
                                onClick={handleDeactivate}
                                disabled={deactivating}
                                className="px-4 py-2 text-xs font-semibold bg-red-600 text-white rounded-lg hover:bg-red-700 disabled:opacity-50"
                            >
                                {deactivating ? 'Deactivating...' : 'Confirm deactivation'}
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}