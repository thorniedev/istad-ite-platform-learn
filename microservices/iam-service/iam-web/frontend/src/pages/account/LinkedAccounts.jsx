import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Link2, CheckCircle2, AlertCircle, ExternalLink } from 'lucide-react';
import axios from 'axios';

export default function LinkedAccounts() {
    const { t } = useTranslation();

    const [providers, setProviders] = useState([
        { id: 'google', name: 'Google', connected: false, account: null, iconColor: 'text-red-500', authUrl: '/oauth2/authorization/google' },
        { id: 'github', name: 'GitHub', connected: false, account: null, iconColor: 'text-slate-800 dark:text-slate-200', authUrl: '/oauth2/authorization/github' },
        { id: 'facebook', name: 'Facebook', connected: false, account: null, iconColor: 'text-blue-600', authUrl: '/oauth2/authorization/facebook' },
        { id: 'telegram', name: 'Telegram', connected: false, account: null, iconColor: 'text-sky-500', authUrl: '/login' }
    ]);

    const [message, setMessage] = useState({ type: '', text: '' });

    const loadSocialAccounts = () => {
        axios.get('/api/v1/account/social-accounts')
            .then(res => {
                const linked = res.data || [];
                setProviders(prev => prev.map(p => {
                    const match = linked.find(item => item.provider.toLowerCase() === p.id.toLowerCase());
                    if (match) {
                        return {
                            ...p,
                            connected: true,
                            account: match.email || match.username || match.displayName || 'Connected'
                        };
                    }
                    return { ...p, connected: false, account: null };
                }));
            })
            .catch(() => {});
    };

    useEffect(() => {
        loadSocialAccounts();
    }, []);

    const handleUnlink = async (providerId) => {
        if (!confirm(`Are you sure you want to unlink your ${providerId} account?`)) return;

        try {
            await axios.delete(`/api/v1/account/social-accounts/${providerId}`);
            setMessage({ type: 'success', text: `${providerId} account unlinked successfully.` });
            loadSocialAccounts();
            setTimeout(() => setMessage({ type: '', text: '' }), 4000);
        } catch (err) {
            setMessage({
                type: 'error',
                text: err.response?.data?.detail || err.response?.data?.message || `Failed to unlink ${providerId}.`
            });
        }
    };

    return (
        <div className="max-w-4xl mx-auto space-y-8">
            <div>
                <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                    {t('nav.linkedAccounts', 'Linked accounts')}
                </h1>
                <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                    Connect external accounts to sign in to ISTAD with one click and synchronize profile info.
                </p>
            </div>

            {message.text && (
                <div className={`p-3 text-xs font-semibold rounded-xl flex items-center space-x-2 border ${
                    message.type === 'success'
                        ? 'bg-emerald-50 border-emerald-200 text-emerald-700'
                        : 'bg-red-50 border-red-200 text-red-700'
                }`}>
                    {message.type === 'success' ? <CheckCircle2 className="w-4 h-4" /> : <AlertCircle className="w-4 h-4" />}
                    <span>{message.text}</span>
                </div>
            )}

            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm divide-y divide-slate-100 dark:divide-slate-800">
                {providers.map((p) => (
                    <div key={p.id} className="py-4 first:pt-0 last:pb-0 flex items-center justify-between">
                        <div className="flex items-center space-x-4">
                            <div className="w-10 h-10 rounded-xl bg-slate-100 dark:bg-slate-800 flex items-center justify-center font-bold text-base">
                                <span className={p.iconColor}>{p.name[0]}</span>
                            </div>
                            <div>
                                <div className="flex items-center space-x-2">
                                    <h3 className="text-sm font-bold text-slate-800 dark:text-slate-200">{p.name}</h3>
                                    {p.connected ? (
                                        <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200">
                                            <CheckCircle2 className="w-3 h-3 mr-1 text-emerald-500" /> Connected
                                        </span>
                                    ) : (
                                        <span className="px-2 py-0.5 rounded-full text-[10px] font-medium bg-slate-100 text-slate-500">
                                            Not linked
                                        </span>
                                    )}
                                </div>
                                <p className="text-xs text-slate-400 mt-0.5">
                                    {p.connected ? p.account : `Link your ${p.name} account to enable SSO sign-in.`}
                                </p>
                            </div>
                        </div>

                        <div>
                            {p.connected ? (
                                <button
                                    onClick={() => handleUnlink(p.id)}
                                    className="px-3.5 py-1.5 border border-red-200 text-red-600 hover:bg-red-50 text-xs font-semibold rounded-lg transition"
                                >
                                    Unlink
                                </button>
                            ) : (
                                <a
                                    href={p.authUrl}
                                    className="px-3.5 py-1.5 bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 text-xs font-semibold rounded-lg transition inline-flex items-center space-x-1"
                                >
                                    <span>Link</span>
                                    <ExternalLink className="w-3 h-3" />
                                </a>
                            )}
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
}