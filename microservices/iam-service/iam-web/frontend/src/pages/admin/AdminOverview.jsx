import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Users, Shield, Key, AppWindow, Activity, RefreshCw } from 'lucide-react';
import axios from 'axios';

export default function AdminOverview() {
    const { t } = useTranslation();

    const [overview, setOverview] = useState({
        totalUsers: 0,
        activeUsers: 0,
        totalRoles: 0,
        totalPermissions: 0,
        totalClients: 0
    });

    const [auditLogs, setAuditLogs] = useState([]);
    const [loading, setLoading] = useState(true);

    const fetchData = async () => {
        setLoading(true);
        try {
            const [overviewRes, auditRes] = await Promise.all([
                axios.get('/api/v1/admin/overview'),
                axios.get('/api/v1/admin/audit')
            ]);
            setOverview(overviewRes.data);
            setAuditLogs(auditRes.data || []);
        } catch (err) {
            console.error('Failed to load overview data', err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        const controller = new AbortController();

        Promise.all([
            axios.get('/api/v1/admin/overview', { signal: controller.signal }),
            axios.get('/api/v1/admin/audit', { signal: controller.signal }),
        ])
            .then(([overviewRes, auditRes]) => {
                setOverview(overviewRes.data);
                setAuditLogs(auditRes.data || []);
            })
            .catch((err) => {
                if (err.code !== 'ERR_CANCELED') {
                    console.error('Failed to load overview data', err);
                }
            })
            .finally(() => {
                if (!controller.signal.aborted) setLoading(false);
            });

        return () => controller.abort();
    }, []);

    const metrics = [
        { label: 'Total Users', value: overview.totalUsers, delta: `${overview.activeUsers} active accounts`, icon: Users, color: 'text-indigo-600 bg-indigo-50 dark:bg-indigo-950/50' },
        { label: 'Roles', value: overview.totalRoles, delta: 'Configured role profiles', icon: Shield, color: 'text-blue-600 bg-blue-50 dark:bg-blue-950/50' },
        { label: 'Permissions', value: overview.totalPermissions, delta: 'Standard system permissions', icon: Key, color: 'text-emerald-600 bg-emerald-50 dark:bg-emerald-950/50' },
        { label: 'Registered Apps', value: overview.totalClients, delta: 'OAuth 2.1 / OIDC Clients', icon: AppWindow, color: 'text-amber-600 bg-amber-50 dark:bg-amber-950/50' }
    ];

    const formatDate = (isoStr) => {
        if (!isoStr) return 'Recently';
        const d = new Date(isoStr);
        return d.toLocaleDateString() + ' ' + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    };

    return (
        <div className="max-w-5xl mx-auto space-y-8">
            <div className="flex items-center justify-between">
                <div>
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                        {t('nav.adminOverview', 'Admin overview')}
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        System health, user accounts, and registered OAuth 2.1 client authorizations.
                    </p>
                </div>
                {/*<button*/}
                {/*    onClick={fetchData}*/}
                {/*    disabled={loading}*/}
                {/*    className="p-2.5 rounded-xl border border-slate-200 dark:border-slate-800 text-slate-600 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-slate-900 transition"*/}
                {/*    title="Refresh overview"*/}
                {/*>*/}
                {/*    <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />*/}
                {/*</button>*/}
            </div>

            {/* Metrics Grid */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                {metrics.map((m, i) => {
                    const Icon = m.icon;
                    return (
                        <div key={i} className="bg-white dark:bg-slate-950 p-5 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm space-y-3">
                            <div className="flex items-center justify-between">
                                <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">{m.label}</span>
                                <div className={`p-2 rounded-xl ${m.color}`}>
                                    <Icon className="w-4 h-4" />
                                </div>
                            </div>
                            <div>
                                <p className="text-2xl font-bold text-slate-800 dark:text-slate-100">{m.value}</p>
                                <p className="text-xs text-slate-400 mt-0.5">{m.delta}</p>
                            </div>
                        </div>
                    );
                })}
            </div>

            {/* Live System Audit Trail */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm overflow-hidden">
                <div className="p-5 border-b border-slate-100 dark:border-slate-800 flex items-center justify-between">
                    <div>
                        <h2 className="text-sm font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                            <Activity className="w-4 h-4 text-indigo-600" />
                            System Audit Logs
                        </h2>
                        <p className="text-xs text-slate-400 mt-0.5">Real-time log of administrative changes, security modifications, and authentication actions.</p>
                    </div>
                    <span className="text-xs font-semibold px-2.5 py-1 bg-slate-100 dark:bg-slate-900 text-slate-600 dark:text-slate-400 rounded-lg">
                        {auditLogs.length} events
                    </span>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse text-xs">
                        <thead>
                        <tr className="bg-slate-50 dark:bg-slate-900/60 border-b border-slate-200 dark:border-slate-800 text-slate-500 uppercase tracking-wider font-semibold">
                            <th className="p-3.5">Action</th>
                            <th className="p-3.5">Target</th>
                            <th className="p-3.5">Performed By</th>
                            <th className="p-3.5">IP Address</th>
                            <th className="p-3.5">Timestamp</th>
                        </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100 dark:divide-slate-800/60">
                        {auditLogs.length === 0 ? (
                            <tr>
                                <td colSpan="5" className="p-8 text-center text-slate-400">
                                    No audit entries recorded yet.
                                </td>
                            </tr>
                        ) : (
                            auditLogs.map((log) => (
                                <tr key={log.uuid || log.id} className="hover:bg-slate-50/50 dark:hover:bg-slate-900/40">
                                    <td className="p-3.5 font-medium text-slate-800 dark:text-slate-200">
            <span className={`inline-block px-2 py-0.5 rounded font-mono text-[10px] ${
                log.action?.includes('FAIL') || log.action?.includes('TERMINATE') || log.action?.includes('DISABLE')
                    ? 'bg-red-50 text-red-700 dark:bg-red-950/60 dark:text-red-300'
                    : log.action?.includes('RESET')
                        ? 'bg-amber-50 text-amber-700 dark:bg-amber-950/60 dark:text-amber-300'
                        : 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300'
            }`}>
                {log.action}
            </span>
                                        {log.details && (
                                            <div className="text-[11px] text-slate-400 mt-0.5 truncate max-w-xs">{log.details}</div>
                                        )}
                                    </td>
                                    <td className="p-3.5 text-slate-600 dark:text-slate-400">
                                        <span className="font-semibold">{log.category || 'SECURITY'}</span>
                                        {log.targetUser && (
                                            <span className="block font-mono text-[10px] text-slate-400 truncate max-w-[140px]">@{log.targetUser}</span>
                                        )}
                                    </td>
                                    <td className="p-3.5 font-medium text-slate-700 dark:text-slate-300">
                                        {log.actor || 'System'}
                                    </td>
                                    <td className="p-3.5 font-mono text-slate-500">
                                        {log.ipAddress || '127.0.0.1'}
                                    </td>
                                    <td className="p-3.5 text-slate-400">
                                        {formatDate(log.timestamp)}
                                    </td>
                                </tr>
                            ))
                        //     auditLogs.map((log) => (
                        //         <tr key={log.id} className="hover:bg-slate-50/50 dark:hover:bg-slate-900/40">
                        //             <td className="p-3.5 font-medium text-slate-800 dark:text-slate-200">
                        //                     <span className="inline-block px-2 py-0.5 rounded font-mono text-[10px] bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300">
                        //                         {log.action}
                        //                     </span>
                        //                 {log.details && (
                        //                     <div className="text-[11px] text-slate-400 mt-0.5 truncate max-w-xs">{log.details}</div>
                        //                 )}
                        //             </td>
                        //             <td className="p-3.5 text-slate-600 dark:text-slate-400">
                        //                 <span className="font-semibold">{log.targetType || 'SYSTEM'}</span>
                        //                 {log.targetId && (
                        //                     <span className="block font-mono text-[10px] text-slate-400 truncate max-w-[140px]">{log.targetId}</span>
                        //                 )}
                        //             </td>
                        //             <td className="p-3.5 font-medium text-slate-700 dark:text-slate-300">
                        //                 {log.performedBy || 'System'}
                        //             </td>
                        //             <td className="p-3.5 font-mono text-slate-500">
                        //                 {log.ipAddress || '127.0.0.1'}
                        //             </td>
                        //             <td className="p-3.5 text-slate-400">
                        //                 {formatDate(log.timestamp)}
                        //             </td>
                        //         </tr>
                        //     ))

                        )}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
}