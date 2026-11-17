import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Smartphone, Monitor, Globe, LogOut, CheckCircle2, AlertCircle } from 'lucide-react';
import axios from 'axios';

export default function ActiveSessions() {
    const { t } = useTranslation();

    const [sessions, setSessions] = useState([]);
    const [loading, setLoading] = useState(true);
    const [notice, setNotice] = useState({ type: '', text: '' });

    const fetchSessions = () => {
        axios.get('/api/v1/account/sessions')
            .then(res => {
                setSessions(res.data || []);
            })
            .catch(() => {
                // Keep local state if error
            })
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        fetchSessions();
    }, []);

    const terminateSession = async (sessionId) => {
        try {
            await axios.delete(`/api/v1/account/sessions/${sessionId}`);
            setNotice({ type: 'success', text: 'Device session terminated successfully.' });
            setSessions(prev => prev.filter(s => s.id !== sessionId));
            setTimeout(() => setNotice({ type: '', text: '' }), 3000);
        } catch {
            setNotice({ type: 'error', text: 'Failed to terminate session.' });
        }
    };

    const terminateAllOtherSessions = async () => {
        if (!confirm('Log out from all other devices?')) return;
        try {
            await axios.delete('/api/v1/account/sessions');
            setNotice({ type: 'success', text: 'All other sessions have been terminated.' });
            fetchSessions();
            setTimeout(() => setNotice({ type: '', text: '' }), 3000);
        } catch {
            setNotice({ type: 'error', text: 'Failed to terminate other sessions.' });
        }
    };

    return (
        <div className="max-w-4xl mx-auto space-y-8">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                        {t('nav.sessions', 'Active sessions')}
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        Active devices logged in to your account, stored and tracked via Redis.
                    </p>
                </div>
                {sessions.some(s => !s.isCurrent) && (
                    <button
                        onClick={terminateAllOtherSessions}
                        className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white text-xs font-semibold rounded-lg shadow transition flex items-center space-x-1.5 self-start"
                    >
                        <LogOut className="w-3.5 h-3.5" />
                        <span>Log out from all other devices</span>
                    </button>
                )}
            </div>

            {notice.text && (
                <div className={`p-3 text-xs font-semibold rounded-xl flex items-center space-x-2 border ${
                    notice.type === 'success'
                        ? 'bg-emerald-50 border-emerald-200 text-emerald-700'
                        : 'bg-red-50 border-red-200 text-red-700'
                }`}>
                    {notice.type === 'success' ? <CheckCircle2 className="w-4 h-4" /> : <AlertCircle className="w-4 h-4" />}
                    <span>{notice.text}</span>
                </div>
            )}

            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 divide-y divide-slate-100 dark:divide-slate-800 shadow-sm">
                {sessions.length === 0 && !loading && (
                    <div className="p-8 text-center text-xs text-slate-400">
                        No active sessions found.
                    </div>
                )}

                {sessions.map((sess) => (
                    <div key={sess.id} className="p-6 flex items-center justify-between">
                        <div className="flex items-center space-x-4">
                            <div className="w-12 h-12 rounded-xl bg-slate-100 dark:bg-slate-800 flex items-center justify-center text-slate-600 dark:text-slate-300">
                                {sess.deviceType === 'mobile' ? (
                                    <Smartphone className="w-6 h-6" />
                                ) : (
                                    <Monitor className="w-6 h-6" />
                                )}
                            </div>
                            <div>
                                <div className="flex items-center space-x-2">
                                    <h3 className="text-sm font-bold text-slate-800 dark:text-slate-200">
                                        {sess.browser} on {sess.os}
                                    </h3>
                                    {sess.isCurrent && (
                                        <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200 flex items-center">
                                            <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 mr-1"></span>
                                            This device
                                        </span>
                                    )}
                                </div>
                                <div className="flex items-center space-x-2 text-xs text-slate-400 mt-1">
                                    <span>{sess.ip}</span>
                                    <span>•</span>
                                    <span className="flex items-center">
                                        <Globe className="w-3 h-3 mr-1" />
                                        {sess.location}
                                    </span>
                                    <span>•</span>
                                    <span className={sess.isCurrent ? "text-emerald-600 font-semibold" : ""}>
                                        {sess.lastActivity}
                                    </span>
                                </div>
                            </div>
                        </div>

                        {!sess.isCurrent && (
                            <button
                                onClick={() => terminateSession(sess.id)}
                                className="px-3.5 py-1.5 border border-red-200 text-red-600 hover:bg-red-50 dark:hover:bg-red-950/20 text-xs font-semibold rounded-lg transition"
                            >
                                Terminate
                            </button>
                        )}
                    </div>
                ))}
            </div>
        </div>
    );
}