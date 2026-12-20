import { useEffect, useState } from 'react';
import { Activity, AlertCircle, RefreshCw, Search } from 'lucide-react';
import { api, getApiError } from '../../lib/api';

function formatTimestamp(iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    return `${d.toLocaleDateString()} ${d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;
}

export default function AdminAuditLogs() {
    const [logs, setLogs] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [search, setSearch] = useState('');

    const loadLogs = async () => {
        setLoading(true);
        setError('');
        try {
            const res = await api.get('/api/v1/admin/audit');
            setLogs(res.data || []);
        } catch (err) {
            setError(getApiError(err, 'Failed to load audit logs.'));
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        const controller = new AbortController();

        api
            .get('/api/v1/admin/audit', { signal: controller.signal })
            .then((res) => setLogs(res.data || []))
            .catch((err) => {
                if (err.code !== 'ERR_CANCELED') {
                    setError(getApiError(err, 'Failed to load audit logs.'));
                }
            })
            .finally(() => {
                if (!controller.signal.aborted) setLoading(false);
            });

        return () => controller.abort();
    }, []);

    const q = search.trim().toLowerCase();
    const filtered = logs.filter((log) =>
        !q ||
        log.action?.toLowerCase().includes(q) ||
        log.actor?.toLowerCase().includes(q) ||
        log.category?.toLowerCase().includes(q) ||
        log.targetUser?.toLowerCase().includes(q) ||
        log.details?.toLowerCase().includes(q) ||
        log.ipAddress?.includes(q)
    );

    return (
        <div className="max-w-6xl mx-auto space-y-6">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center gap-2">
                        <Activity className="w-6 h-6 text-indigo-600" />
                        System audit logs
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        Administrative changes, security updates, and authentication events across the platform.
                    </p>
                </div>
                <button
                    type="button"
                    onClick={loadLogs}
                    disabled={loading}
                    className="inline-flex h-9 items-center gap-1.5 rounded-lg border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 px-3 text-xs font-medium text-slate-700 dark:text-slate-200 shadow-sm hover:bg-slate-50 dark:hover:bg-slate-800 hover:border-slate-300 dark:hover:border-slate-600 active:scale-[0.98] disabled:opacity-50 transition"
                >
                    <RefreshCw className={`w-3.5 h-3.5 text-slate-500 dark:text-slate-400 ${loading ? 'animate-spin' : ''}`} />
                    <span>Refresh</span>
                </button>
            </div>

            {error && (
                <div className="p-4 rounded-xl bg-red-50 border border-red-200 text-red-700 dark:bg-red-950/40 dark:border-red-900 dark:text-red-300 text-xs font-medium flex items-center gap-2">
                    <AlertCircle className="w-4 h-4 shrink-0" />
                    <span>{error}</span>
                </div>
            )}

            <div className="relative">
                <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
                <input
                    type="text"
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    placeholder="Filter by action, actor, target user, category, or IP..."
                    className="w-full pl-9 pr-4 py-2 text-xs bg-white dark:bg-slate-950 border border-slate-200 dark:border-slate-800 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                />
            </div>

            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm overflow-hidden">
                <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse text-xs min-w-[720px]">
                        <thead>
                        <tr className="bg-slate-50 dark:bg-slate-900/60 border-b border-slate-200 dark:border-slate-800 text-slate-500 uppercase tracking-wider font-semibold">
                            <th className="p-3.5">Action</th>
                            <th className="p-3.5">Category & Target</th>
                            <th className="p-3.5">Actor</th>
                            <th className="p-3.5">IP Address</th>
                            <th className="p-3.5">Timestamp</th>
                        </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                        {loading ? (
                            <tr>
                                <td colSpan={5} className="p-8 text-center text-slate-400">Loading audit logs...</td>
                            </tr>
                        ) : filtered.length === 0 ? (
                            <tr>
                                <td colSpan={5} className="p-8 text-center text-slate-400">No matching audit entries.</td>
                            </tr>
                        ) : (
                            filtered.map((log) => (
                                <tr key={log.uuid} className="hover:bg-slate-50/50 dark:hover:bg-slate-900/40">
                                    <td className="p-3.5">
                      <span
                          className={`inline-block px-2 py-0.5 rounded font-mono text-[10px] ${
                              log.action?.includes('FAIL') || log.action?.includes('TERMINATE') || log.action?.includes('DISABLE')
                                  ? 'bg-red-50 text-red-700 dark:bg-red-950/60 dark:text-red-300'
                                  : log.action?.includes('RESET')
                                      ? 'bg-amber-50 text-amber-700 dark:bg-amber-950/60 dark:text-amber-300'
                                      : 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300'
                          }`}
                      >
                        {log.action}
                      </span>
                                        {log.details && <div className="text-[11px] text-slate-400 mt-0.5 max-w-sm truncate">{log.details}</div>}
                                    </td>
                                    <td className="p-3.5 text-slate-600 dark:text-slate-400">
                                        <span className="font-semibold">{log.category || 'SECURITY'}</span>
                                        {log.targetUser && <span className="block font-mono text-[10px] text-slate-400">@{log.targetUser}</span>}
                                    </td>
                                    <td className="p-3.5 font-medium text-slate-700 dark:text-slate-300">{log.actor || 'System'}</td>
                                    <td className="p-3.5 font-mono text-slate-500">{log.ipAddress || '—'}</td>
                                    <td className="p-3.5 text-slate-400 whitespace-nowrap">{formatTimestamp(log.timestamp)}</td>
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