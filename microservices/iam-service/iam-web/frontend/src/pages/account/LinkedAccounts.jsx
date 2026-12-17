import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { CheckCircle2, AlertCircle, ExternalLink, Globe } from 'lucide-react';
import axios from 'axios';

// Official SVG Brand Logos
const SocialLogo = ({ provider }) => {
    switch (provider?.toLowerCase()) {
        case 'google':
            return (
                <svg className="w-5 h-5" viewBox="0 0 24 24">
                    <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
                    <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
                    <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.06H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.94l2.85-2.22.81-.63z"/>
                    <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.06l3.66 2.84c.87-2.6 3.3-4.52 6.16-4.52z"/>
                </svg>
            );
        case 'github':
            return (
                <svg className="w-5 h-5 fill-current text-slate-800 dark:text-slate-100" viewBox="0 0 24 24">
                    <path fillRule="evenodd" clipRule="evenodd" d="M12 2C6.477 2 2 6.484 2 12.017c0 4.425 2.865 8.18 6.839 9.504.5.092.682-.217.682-.483 0-.237-.008-.868-.013-1.703-2.782.605-3.369-1.343-3.369-1.343-.454-1.158-1.11-1.466-1.11-1.466-.908-.62.069-.608.069-.608 1.003.07 1.53 1.032 1.53 1.032.892 1.53 2.341 1.088 2.91.832.092-.647.35-1.088.636-1.338-2.22-.253-4.555-1.113-4.555-4.951 0-1.093.39-1.988 1.029-2.688-.103-.253-.446-1.272.098-2.65 0 0 .84-.27 2.75 1.026A9.564 9.564 0 0112 6.844c.85.004 1.705.115 2.504.337 1.909-1.296 2.747-1.027 2.747-1.027.546 1.379.202 2.398.1 2.651.64.7 1.028 1.595 1.028 2.688 0 3.848-2.339 4.695-4.566 4.943.359.309.678.92.678 1.855 0 1.338-.012 2.419-.012 2.747 0 .268.18.58.688.482A10.019 10.019 0 0022 12.017C22 6.484 17.522 2 12 2z"/>
                </svg>
            );
        case 'facebook':
            return (
                <svg className="w-5 h-5" viewBox="0 0 24 24">
                    <path fill="#1877F2" d="M24 12.073c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.47h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.47h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z"/>
                </svg>
            );
        case 'telegram':
            return (
                <svg className="w-5 h-5" viewBox="0 0 24 24">
                    <path fill="#2AABEE" d="M12 0C5.373 0 0 5.373 0 12s5.373 12 12 12 12-5.373 12-12S18.627 0 12 0zm5.894 8.221l-1.97 9.28c-.145.658-.537.818-1.084.508l-3-2.21-1.446 1.394c-.16.16-.295.295-.605.295l.213-3.053 5.56-5.023c.242-.213-.054-.333-.373-.121l-6.871 4.326-2.962-.924c-.643-.204-.657-.643.136-.953l11.57-4.458c.538-.196 1.006.128.832.943z"/>
                </svg>
            );
        default:
            return <Globe className="w-5 h-5 text-indigo-600" />;
    }
};

export default function LinkedAccounts() {
    const { t } = useTranslation();

    const [providers, setProviders] = useState([
        { id: 'google', name: 'Google', connected: false, account: null, authUrl: '/oauth2/authorization/google' },
        { id: 'github', name: 'GitHub', connected: false, account: null, authUrl: '/oauth2/authorization/github' },
        { id: 'facebook', name: 'Facebook', connected: false, account: null, authUrl: '/oauth2/authorization/facebook' },
        { id: 'telegram', name: 'Telegram', connected: false, account: null, authUrl: '/login' }
    ]);

    const [message, setMessage] = useState({ type: '', text: '' });

    const loadSocialAccounts = () => {
        axios.get('/api/v1/account/social-accounts')
            .then(res => {
                const linked = res.data || [];
                setProviders(prev => prev.map(p => {
                    const match = linked.find(item => item.provider?.toLowerCase() === p.id.toLowerCase());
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
            .catch(err => {
                console.error("Failed to load linked accounts:", err);
            });
    };

    // const loadSocialAccounts = () => {
    //     axios.get('/api/v1/account/social-accounts')
    //         .then(res => {
    //             const linked = res.data || [];
    //             setProviders(prev => prev.map(p => {
    //                 const match = linked.find(item => item.provider.toLowerCase() === p.id.toLowerCase());
    //                 if (match) {
    //                     return {
    //                         ...p,
    //                         connected: true,
    //                         account: match.email || match.username || match.displayName || 'Connected'
    //                     };
    //                 }
    //                 return { ...p, connected: false, account: null };
    //             }));
    //         })
    //         .catch(() => {});
    // };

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
                        ? 'bg-emerald-50 border-emerald-200 text-emerald-700 dark:bg-emerald-950/50 dark:border-emerald-800 dark:text-emerald-300'
                        : 'bg-red-50 border-red-200 text-red-700 dark:bg-red-950/50 dark:border-red-800 dark:text-red-300'
                }`}>
                    {message.type === 'success' ? <CheckCircle2 className="w-4 h-4" /> : <AlertCircle className="w-4 h-4" />}
                    <span>{message.text}</span>
                </div>
            )}

            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm divide-y divide-slate-100 dark:divide-slate-800">
                {providers.map((p) => (
                    <div key={p.id} className="py-4 first:pt-0 last:pb-0 flex items-center justify-between">
                        <div className="flex items-center space-x-4">
                            <div className="w-11 h-11 rounded-xl bg-slate-50 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 flex items-center justify-center shrink-0 shadow-2xs">
                                <SocialLogo provider={p.id} />
                            </div>
                            <div>
                                <div className="flex items-center space-x-2">
                                    <h3 className="text-sm font-bold text-slate-800 dark:text-slate-200">{p.name}</h3>
                                    {p.connected ? (
                                        <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200 dark:bg-emerald-950/60 dark:text-emerald-300 dark:border-emerald-800">
                                            <CheckCircle2 className="w-3 h-3 mr-1 text-emerald-500" /> Connected
                                        </span>
                                    ) : (
                                        <span className="px-2 py-0.5 rounded-full text-[10px] font-medium bg-slate-100 dark:bg-slate-800 text-slate-500 dark:text-slate-400">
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
                                    className="px-3.5 py-1.5 border border-red-200 dark:border-red-900 text-red-600 dark:text-red-400 hover:bg-red-50 dark:hover:bg-red-950/40 text-xs font-semibold rounded-lg transition"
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


// import React, { useState, useEffect } from 'react';
// import { useTranslation } from 'react-i18next';
// import { Link2, CheckCircle2, AlertCircle, ExternalLink } from 'lucide-react';
// import axios from 'axios';
//
// export default function LinkedAccounts() {
//     const { t } = useTranslation();
//
//     const [providers, setProviders] = useState([
//         { id: 'google', name: 'Google', connected: false, account: null, iconColor: 'text-red-500', authUrl: '/oauth2/authorization/google' },
//         { id: 'github', name: 'GitHub', connected: false, account: null, iconColor: 'text-slate-800 dark:text-slate-200', authUrl: '/oauth2/authorization/github' },
//         { id: 'facebook', name: 'Facebook', connected: false, account: null, iconColor: 'text-blue-600', authUrl: '/oauth2/authorization/facebook' },
//         { id: 'telegram', name: 'Telegram', connected: false, account: null, iconColor: 'text-sky-500', authUrl: '/login' }
//     ]);
//
//     const [message, setMessage] = useState({ type: '', text: '' });
//
//     const loadSocialAccounts = () => {
//         axios.get('/api/v1/account/social-accounts')
//             .then(res => {
//                 const linked = res.data || [];
//                 setProviders(prev => prev.map(p => {
//                     const match = linked.find(item => item.provider.toLowerCase() === p.id.toLowerCase());
//                     if (match) {
//                         return {
//                             ...p,
//                             connected: true,
//                             account: match.email || match.username || match.displayName || 'Connected'
//                         };
//                     }
//                     return { ...p, connected: false, account: null };
//                 }));
//             })
//             .catch(() => {});
//     };
//
//     useEffect(() => {
//         loadSocialAccounts();
//     }, []);
//
//     const handleUnlink = async (providerId) => {
//         if (!confirm(`Are you sure you want to unlink your ${providerId} account?`)) return;
//
//         try {
//             await axios.delete(`/api/v1/account/social-accounts/${providerId}`);
//             setMessage({ type: 'success', text: `${providerId} account unlinked successfully.` });
//             loadSocialAccounts();
//             setTimeout(() => setMessage({ type: '', text: '' }), 4000);
//         } catch (err) {
//             setMessage({
//                 type: 'error',
//                 text: err.response?.data?.detail || err.response?.data?.message || `Failed to unlink ${providerId}.`
//             });
//         }
//     };
//
//     return (
//         <div className="max-w-4xl mx-auto space-y-8">
//             <div>
//                 <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
//                     {t('nav.linkedAccounts', 'Linked accounts')}
//                 </h1>
//                 <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
//                     Connect external accounts to sign in to ISTAD with one click and synchronize profile info.
//                 </p>
//             </div>
//
//             {message.text && (
//                 <div className={`p-3 text-xs font-semibold rounded-xl flex items-center space-x-2 border ${
//                     message.type === 'success'
//                         ? 'bg-emerald-50 border-emerald-200 text-emerald-700'
//                         : 'bg-red-50 border-red-200 text-red-700'
//                 }`}>
//                     {message.type === 'success' ? <CheckCircle2 className="w-4 h-4" /> : <AlertCircle className="w-4 h-4" />}
//                     <span>{message.text}</span>
//                 </div>
//             )}
//
//             <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm divide-y divide-slate-100 dark:divide-slate-800">
//                 {providers.map((p) => (
//                     <div key={p.id} className="py-4 first:pt-0 last:pb-0 flex items-center justify-between">
//                         <div className="flex items-center space-x-4">
//                             <div className="w-10 h-10 rounded-xl bg-slate-100 dark:bg-slate-800 flex items-center justify-center font-bold text-base">
//                                 <span className={p.iconColor}>{p.name[0]}</span>
//                             </div>
//                             <div>
//                                 <div className="flex items-center space-x-2">
//                                     <h3 className="text-sm font-bold text-slate-800 dark:text-slate-200">{p.name}</h3>
//                                     {p.connected ? (
//                                         <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200">
//                                             <CheckCircle2 className="w-3 h-3 mr-1 text-emerald-500" /> Connected
//                                         </span>
//                                     ) : (
//                                         <span className="px-2 py-0.5 rounded-full text-[10px] font-medium bg-slate-100 text-slate-500">
//                                             Not linked
//                                         </span>
//                                     )}
//                                 </div>
//                                 <p className="text-xs text-slate-400 mt-0.5">
//                                     {p.connected ? p.account : `Link your ${p.name} account to enable SSO sign-in.`}
//                                 </p>
//                             </div>
//                         </div>
//
//                         <div>
//                             {p.connected ? (
//                                 <button
//                                     onClick={() => handleUnlink(p.id)}
//                                     className="px-3.5 py-1.5 border border-red-200 text-red-600 hover:bg-red-50 text-xs font-semibold rounded-lg transition"
//                                 >
//                                     Unlink
//                                 </button>
//                             ) : (
//                                 <a
//                                     href={p.authUrl}
//                                     className="px-3.5 py-1.5 bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 text-xs font-semibold rounded-lg transition inline-flex items-center space-x-1"
//                                 >
//                                     <span>Link</span>
//                                     <ExternalLink className="w-3 h-3" />
//                                 </a>
//                             )}
//                         </div>
//                     </div>
//                 ))}
//             </div>
//         </div>
//     );
// }