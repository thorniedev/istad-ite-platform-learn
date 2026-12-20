import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import {
    Smartphone, Monitor, Globe, Trash2, Search,
    RefreshCw, AlertTriangle, CheckCircle2, ShieldAlert
} from 'lucide-react';
import axios from 'axios';

export default function AdminSessions() {
    const { t } = useTranslation();
    const [sessions, setSessions] = useState([]);
    const [loading, setLoading] = useState(true);
    const [search, setSearch] = useState('');
    const [actionMsg, setActionMsg] = useState({ type: '', text: '' });

    const loadSessions = () => {
        setLoading(true);
        axios.get('/api/v1/admin/sessions')
            .then(res => setSessions(res.data || []))
            .catch(() => setActionMsg({ type: 'error', text: 'Failed to load active sessions' }))
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        const controller = new AbortController();

        axios
            .get('/api/v1/admin/sessions', { signal: controller.signal })
            .then((res) => setSessions(res.data || []))
            .catch((err) => {
                if (err.code !== 'ERR_CANCELED') {
                    setActionMsg({ type: 'error', text: 'Failed to load active sessions' });
                }
            })
            .finally(() => {
                if (!controller.signal.aborted) setLoading(false);
            });

        return () => controller.abort();
    }, []);

    const handleTerminate = async (sessionId, principal) => {
        if (!confirm(`Are you sure you want to terminate this session for user @${principal}? The user will be immediately logged out.`)) return;

        try {
            await axios.delete(`/api/v1/admin/sessions/${sessionId}?targetUser=${principal}`);
            setActionMsg({ type: 'success', text: `Session terminated for @${principal}` });
            setSessions(prev => prev.filter(s => s.id !== sessionId));
            setTimeout(() => setActionMsg({ type: '', text: '' }), 4000);
        } catch (err) {
            alert('Failed to terminate session: ' + (err.response?.data?.message || err.message));
        }
    };

    const handleTerminateAllForUser = async (principal) => {
        if (!confirm(`Are you sure you want to terminate ALL active sessions for @${principal}?`)) return;

        try {
            await axios.delete(`/api/v1/admin/sessions/user/${principal}`);
            setActionMsg({ type: 'success', text: `All sessions terminated for @${principal}` });
            setSessions(prev => prev.filter(s => s.principal !== principal));
            setTimeout(() => setActionMsg({ type: '', text: '' }), 4000);
        } catch (err) {
            alert('Failed to terminate user sessions: ' + (err.response?.data?.message || err.message));
        }
    };

    const filteredSessions = sessions.filter(s =>
        (s.principal && s.principal.toLowerCase().includes(search.toLowerCase())) ||
        (s.displayName && s.displayName.toLowerCase().includes(search.toLowerCase())) ||
        (s.ip && s.ip.includes(search)) ||
        (s.os && s.os.toLowerCase().includes(search.toLowerCase())) ||
        (s.browser && s.browser.toLowerCase().includes(search.toLowerCase()))
    );

    const formatDate = (isoStr) => {
        if (!isoStr) return 'Active now';
        const d = new Date(isoStr);
        return d.toLocaleDateString() + ' ' + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    };

    return (
        <div className="max-w-6xl mx-auto space-y-6">
            {/* Header */}
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                        <Smartphone className="w-6 h-6 text-indigo-600" />
                        Active User Sessions
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        Inspect, monitor, and revoke live OAuth 2.1 user sessions across all client applications.
                    </p>
                </div>
                <button
                    type="button"
                    onClick={loadSessions}
                    disabled={loading}
                    className="inline-flex h-9 items-center gap-1.5 rounded-lg border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 px-3 text-xs font-medium text-slate-700 dark:text-slate-200 shadow-sm hover:bg-slate-50 dark:hover:bg-slate-800 hover:border-slate-300 dark:hover:border-slate-600 active:scale-[0.98] disabled:opacity-50 transition"
                >
                    <RefreshCw className={`w-3.5 h-3.5 text-slate-500 dark:text-slate-400 ${loading ? 'animate-spin' : ''}`} />
                    <span>Refresh</span>
                </button>
            </div>

            {/* Notification alert */}
            {actionMsg.text && (
                <div className={`p-4 rounded-xl flex items-center gap-3 text-xs font-medium border ${
                    actionMsg.type === 'success'
                        ? 'bg-emerald-50 text-emerald-800 border-emerald-200 dark:bg-emerald-950/40 dark:text-emerald-300 dark:border-emerald-800'
                        : 'bg-red-50 text-red-800 border-red-200 dark:bg-red-950/40 dark:text-red-300 dark:border-red-800'
                }`}>
                    {actionMsg.type === 'success' ? <CheckCircle2 className="w-4 h-4 shrink-0" /> : <AlertTriangle className="w-4 h-4 shrink-0" />}
                    <span>{actionMsg.text}</span>
                </div>
            )}

            {/* Metrics cards */}
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
                <div className="bg-white dark:bg-slate-950 p-5 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                    <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Total Active Sessions</span>
                    <p className="text-2xl font-bold text-slate-800 dark:text-slate-100 mt-2">{sessions.length}</p>
                    <p className="text-xs text-slate-400 mt-1">Live in Redis store</p>
                </div>
                <div className="bg-white dark:bg-slate-950 p-5 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                    <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Active Users</span>
                    <p className="text-2xl font-bold text-indigo-600 dark:text-indigo-400 mt-2">
                        {new Set(sessions.map(s => s.principal)).size}
                    </p>
                    <p className="text-xs text-slate-400 mt-1">Distinct authenticated accounts</p>
                </div>
                <div className="bg-white dark:bg-slate-950 p-5 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                    <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Security State</span>
                    <p className="text-2xl font-bold text-emerald-600 dark:text-emerald-400 mt-2">Enforced</p>
                    <p className="text-xs text-slate-400 mt-1">Redis distributed session cluster</p>
                </div>
            </div>

            {/* Search Input */}
            <div className="relative">
                <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
                <input
                    type="text"
                    placeholder="Search sessions by username, name, IP address, OS, or browser..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    className="w-full pl-9 pr-4 py-2 text-xs bg-white dark:bg-slate-950 border border-slate-200 dark:border-slate-800 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                />
            </div>

            {/* Sessions Table */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm overflow-hidden">
                <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse text-xs">
                        <thead>
                        <tr className="border-b border-slate-100 dark:border-slate-800 text-slate-400 font-semibold uppercase tracking-wider bg-slate-50/50 dark:bg-slate-900/50">
                            <th className="py-3 px-5">User</th>
                            <th className="py-3 px-4">Platform & Browser</th>
                            <th className="py-3 px-4">IP & Location</th>
                            <th className="py-3 px-4">Session Started</th>
                            <th className="py-3 px-4">Last Active</th>
                            <th className="py-3 px-4 text-right">Actions</th>
                        </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                        {loading ? (
                            <tr>
                                <td colSpan="6" className="p-8 text-center text-slate-400">Loading active sessions...</td>
                            </tr>
                        ) : filteredSessions.length === 0 ? (
                            <tr>
                                <td colSpan="6" className="p-8 text-center text-slate-400">No active user sessions found.</td>
                            </tr>
                        ) : (
                            filteredSessions.map((sess) => (
                                <tr key={sess.id} className="hover:bg-slate-50/80 dark:hover:bg-slate-900/50 transition">
                                    {/* User */}
                                    <td className="py-3.5 px-5">
                                        <div className="flex items-center space-x-3">
                                            <div className="w-8 h-8 rounded-full bg-indigo-100 dark:bg-indigo-950 text-indigo-700 dark:text-indigo-400 font-bold flex items-center justify-center text-xs shrink-0">
                                                {(sess.displayName || sess.principal).slice(0, 2).toUpperCase()}
                                            </div>
                                            <div>
                                                <div className="flex items-center gap-1.5">
                                                    <span className="font-semibold text-slate-800 dark:text-slate-200">{sess.displayName}</span>
                                                    {sess.isCurrent && (
                                                        <span className="px-1.5 py-0.2 rounded text-[10px] font-bold bg-indigo-100 text-indigo-700">You</span>
                                                    )}
                                                </div>
                                                <span className="text-[11px] text-slate-400">@{sess.principal}</span>
                                            </div>
                                        </div>
                                    </td>

                                    {/* Platform & Browser */}
                                    <td className="py-3.5 px-4">
                                        <div className="flex items-center space-x-2">
                                            {sess.deviceType === 'mobile' ? (
                                                <Smartphone className="w-4 h-4 text-slate-400" />
                                            ) : (
                                                <Monitor className="w-4 h-4 text-slate-400" />
                                            )}
                                            <div>
                                                <p className="font-medium text-slate-700 dark:text-slate-300">{sess.browser}</p>
                                                <p className="text-[11px] text-slate-400">{sess.os}</p>
                                            </div>
                                        </div>
                                    </td>

                                    {/* IP & Location */}
                                    <td className="py-3.5 px-4">
                                        <p className="font-mono text-slate-700 dark:text-slate-300 text-[11px]">{sess.ip}</p>
                                        <p className="text-[11px] text-slate-400">{sess.location}</p>
                                    </td>

                                    {/* Session Started */}
                                    <td className="py-3.5 px-4 text-slate-500">
                                        {formatDate(sess.creationTime)}
                                    </td>

                                    {/* Last Active */}
                                    <td className="py-3.5 px-4">
                                        <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200 dark:bg-emerald-950/60 dark:text-emerald-300 dark:border-emerald-800">
                                            <span className="w-1.5 h-1.5 rounded-full mr-1.5 bg-emerald-500 animate-pulse"></span>
                                            {formatDate(sess.lastAccessedTime)}
                                        </span>
                                    </td>

                                    {/* Actions */}
                                    <td className="py-3.5 px-4 text-right">
                                        <div className="flex items-center justify-end space-x-2">
                                            <button
                                                onClick={() => handleTerminate(sess.id, sess.principal)}
                                                className="px-2.5 py-1 text-xs font-semibold rounded-lg bg-red-50 text-red-600 hover:bg-red-100 dark:bg-red-950/60 dark:text-red-300 transition"
                                                title="Revoke and destroy this session"
                                            >
                                                Revoke
                                            </button>
                                            <button
                                                onClick={() => handleTerminateAllForUser(sess.principal)}
                                                className="px-2.5 py-1 text-xs font-semibold rounded-lg bg-slate-100 text-slate-600 hover:bg-slate-200 dark:bg-slate-800 dark:text-slate-300 transition"
                                                title="Revoke all sessions for this user"
                                            >
                                                Revoke All
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            ))
                        )}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
}