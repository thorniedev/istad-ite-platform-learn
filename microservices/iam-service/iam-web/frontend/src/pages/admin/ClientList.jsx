import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import {
    AppWindow, Plus, Copy, Trash2, Check, Edit2, Search,
    Key, Shield, Clock, RefreshCw, X, Upload, Lock, Globe, Layers
} from 'lucide-react';
import { Link } from 'react-router-dom';
import axios from 'axios';

export default function ClientList() {
    const { t } = useTranslation();
    const [clients, setClients] = useState([]);
    const [loading, setLoading] = useState(true);
    const [search, setSearch] = useState('');
    const [copiedId, setCopiedId] = useState(null);

    // Edit Modal State
    const [editingClient, setEditingClient] = useState(null);
    const [editForm, setEditForm] = useState({
        clientName: '',
        logoUrl: '',
        redirectUris: '',
        postLogoutRedirectUris: '',
        scopes: '',
        grantTypes: [],
        accessTokenTtlMinutes: 120,
        refreshTokenTtlDays: 30,
        reuseRefreshTokens: true,
        requirePkce: true,
        requireConsent: false
    });
    const [regeneratedSecret, setRegeneratedSecret] = useState(null);
    const [saving, setSaving] = useState(false);

    const loadClients = () => {
        axios.get('/api/v1/clients')
            .then(res => setClients(res.data || []))
            .catch(() => {})
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        loadClients();
    }, []);

    const copyText = (txt) => {
        navigator.clipboard.writeText(txt);
        setCopiedId(txt);
        setTimeout(() => setCopiedId(null), 2000);
    };

    const handleDelete = async (clientId) => {
        const isSystem = clientId === 'admin-client';
        const confirmMsg = isSystem
            ? `⚠️ WARNING: "${clientId}" is the default system client.\nDeleting it may disrupt internal microservice tasks.\n\nAre you sure you want to permanently delete it?`
            : `Are you sure you want to permanently delete application "${clientId}"?`;

        if (!confirm(confirmMsg)) return;

        try {
            await axios.delete(`/api/v1/clients/${clientId}`);
            loadClients();
        } catch (err) {
            alert('Failed to delete application: ' + (err.response?.data?.detail || err.message));
        }
    };

    const openEditModal = async (clientId) => {
        try {
            const res = await axios.get(`/api/v1/clients/${clientId}`);
            const data = res.data;
            setEditingClient(data);
            setRegeneratedSecret(null);
            setEditForm({
                clientName: data.clientName || '',
                logoUrl: data.logoUrl || '',
                redirectUris: Array.from(data.redirectUris || []).join('\n'),
                postLogoutRedirectUris: Array.from(data.postLogoutRedirectUris || []).join('\n'),
                scopes: Array.from(data.scopes || []).join(', '),
                grantTypes: Array.from(data.grantTypes || []),
                accessTokenTtlMinutes: data.accessTokenTtlMinutes || 120,
                refreshTokenTtlDays: data.refreshTokenTtlDays || 30,
                reuseRefreshTokens: data.reuseRefreshTokens ?? true,
                requirePkce: data.requirePkce ?? true,
                requireConsent: data.requireConsent ?? false
            });
        } catch {
            alert('Failed to load client details');
        }
    };

    const handleSaveEdit = async (e) => {
        e.preventDefault();
        setSaving(true);
        try {
            await axios.put(`/api/v1/clients/${editingClient.clientId}`, {
                clientName: editForm.clientName,
                logoUrl: editForm.logoUrl,
                grantTypes: editForm.grantTypes,
                redirectUris: editForm.redirectUris.split('\n').map(s => s.trim()).filter(Boolean),
                postLogoutRedirectUris: editForm.postLogoutRedirectUris.split('\n').map(s => s.trim()).filter(Boolean),
                scopes: editForm.scopes.split(',').map(s => s.trim()).filter(Boolean),
                accessTokenTtlMinutes: Number(editForm.accessTokenTtlMinutes),
                refreshTokenTtlDays: Number(editForm.refreshTokenTtlDays),
                reuseRefreshTokens: editForm.reuseRefreshTokens,
                requirePkce: editForm.requirePkce,
                requireConsent: editForm.requireConsent
            });
            setEditingClient(null);
            loadClients();
        } catch (err) {
            alert('Failed to update client: ' + (err.response?.data?.detail || err.message));
        } finally {
            setSaving(false);
        }
    };

    const handleRegenerateSecret = async () => {
        if (!confirm('Regenerating secret will invalidate the previous secret immediately. Proceed?')) return;
        try {
            const res = await axios.post(`/api/v1/clients/${editingClient.clientId}/secret`);
            setRegeneratedSecret(res.data.clientSecret);
        } catch {
            alert('Failed to regenerate secret');
        }
    };

    const filteredClients = clients.filter(c =>
        (c.clientName && c.clientName.toLowerCase().includes(search.toLowerCase())) ||
        (c.clientId && c.clientId.toLowerCase().includes(search.toLowerCase()))
    );

    return (
        <div className="max-w-6xl mx-auto space-y-6">
            {/* Header */}
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                        {t('nav.applications', 'Applications')}
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        Registered OAuth 2.1 and OpenID Connect clients authorized to use ISTAD SSO.
                    </p>
                </div>
                <Link
                    to="/admin/clients/new"
                    className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl shadow transition flex items-center space-x-1.5 self-start"
                >
                    <Plus className="w-3.5 h-3.5" />
                    <span>Register application</span>
                </Link>
            </div>

            {/* Search */}
            <div className="relative">
                <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-3" />
                <input
                    type="text"
                    placeholder="Search applications by name or Client ID..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    className="w-full pl-10 pr-4 py-2.5 text-xs bg-white dark:bg-slate-950 border border-slate-200 dark:border-slate-800 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition shadow-2xs"
                />
            </div>

            {/* Shadcn-Style Table */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200/80 dark:border-slate-800 shadow-sm overflow-hidden">
                <div className="overflow-x-auto">
                    <table className="w-full text-left border-collapse text-xs min-w-[780px]">
                        <thead>
                        <tr className="border-b border-slate-200/80 dark:border-slate-800 text-slate-400 font-semibold uppercase tracking-wider bg-slate-50/60 dark:bg-slate-900/60">
                            <th className="py-3 px-5">Application</th>
                            <th className="py-3 px-4">Client ID</th>
                            <th className="py-3 px-4">Type</th>
                            <th className="py-3 px-4">Grant Types</th>
                            <th className="py-3 px-4">Scopes</th>
                            <th className="py-3 px-4 text-right">Actions</th>
                        </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                        {filteredClients.length === 0 && !loading && (
                            <tr>
                                <td colSpan="6" className="py-8 text-center text-slate-400">
                                    No registered applications matching "{search}".
                                </td>
                            </tr>
                        )}
                        {filteredClients.map((c) => {
                            const clientType = (c.clientType || c.type || 'CONFIDENTIAL').toUpperCase();
                            const isConfidential = clientType === 'CONFIDENTIAL';

                            return (
                                <tr key={c.clientId} className="hover:bg-slate-50/80 dark:hover:bg-slate-900/50 transition-colors">
                                    <td className="py-4 px-5">
                                        <div className="flex items-center space-x-3">
                                            {c.logoUrl ? (
                                                <img src={c.logoUrl} alt={c.clientName} className="w-8 h-8 rounded-lg object-contain bg-slate-50 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 shrink-0" />
                                            ) : (
                                                <div className="w-8 h-8 rounded-lg bg-indigo-50 dark:bg-indigo-950 text-indigo-600 dark:text-indigo-400 flex items-center justify-center font-bold shrink-0">
                                                    <AppWindow className="w-4 h-4" />
                                                </div>
                                            )}
                                            <div>
                                                {/*<p className="font-semibold text-slate-800 dark:text-slate-200 whitespace-nowrap">*/}
                                                {/*    {c.clientName || c.clientId}*/}
                                                {/*</p>*/}
                                                <p className="font-semibold text-slate-800 dark:text-slate-200 whitespace-nowrap">
                                                    {c.clientName || c.clientId}
                                                </p>
                                                <p className="text-slate-400 text-[11px] font-mono truncate max-w-[320px]" title={c.redirectUri}>
                                                    {c.redirectUri || '-'}
                                                </p>
                                            </div>
                                            {/*<div className="truncate max-w-[200px]">*/}
                                            {/*    <p className="font-semibold text-slate-800 dark:text-slate-200 truncate">{c.clientName || c.clientId}</p>*/}
                                            {/*    <p className="text-slate-400 text-[11px] truncate font-mono" title={c.redirectUri}>{c.redirectUri || '-'}</p>*/}
                                            {/*</div>*/}
                                        </div>
                                    </td>
                                    <td className="py-4 px-4 font-mono text-[11px] text-slate-600 dark:text-slate-300">
                                        <div className="flex items-center space-x-1.5">
                                            <span className="truncate max-w-[140px]" title={c.clientId}>{c.clientId}</span>
                                            <button
                                                onClick={() => copyText(c.clientId)}
                                                className="text-slate-400 hover:text-indigo-600 p-1 hover:bg-slate-100 dark:hover:bg-slate-800 rounded transition"
                                                title="Copy Client ID"
                                            >
                                                {copiedId === c.clientId ? (
                                                    <Check className="w-3.5 h-3.5 text-emerald-600" />
                                                ) : (
                                                    <Copy className="w-3.5 h-3.5" />
                                                )}
                                            </button>
                                        </div>
                                    </td>
                                    <td className="py-4 px-4">
                                        <span className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[10px] font-semibold border ${
                                            isConfidential
                                                ? 'bg-blue-50 text-blue-700 border-blue-200 dark:bg-blue-950/60 dark:text-blue-300 dark:border-blue-800'
                                                : 'bg-emerald-50 text-emerald-700 border-emerald-200 dark:bg-emerald-950/60 dark:text-emerald-300 dark:border-emerald-800'
                                        }`}>
                                            {isConfidential ? <Lock className="w-2.5 h-2.5" /> : <Globe className="w-2.5 h-2.5" />}
                                            <span>{clientType}</span>
                                        </span>
                                    </td>
                                    <td className="py-4 px-4 text-slate-500 font-mono text-[11px]">
                                        <div className="flex flex-wrap gap-1 max-w-[180px]">
                                            {Array.from(c.grantTypes || []).map((g) => (
                                                <span key={g} className="px-1.5 py-0.5 bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300 rounded text-[10px] border border-slate-200/60 dark:border-slate-700">
                                                    {g}
                                                </span>
                                            ))}
                                        </div>
                                    </td>
                                    <td className="py-4 px-4">
                                        <div className="flex flex-wrap gap-1 max-w-[180px]">
                                            {Array.from(c.scopes || []).map((s) => (
                                                <span key={s} className="px-1.5 py-0.5 bg-indigo-50 dark:bg-indigo-950/50 text-indigo-700 dark:text-indigo-300 rounded text-[10px] font-mono border border-indigo-200/60 dark:border-indigo-800">
                                                    {s}
                                                </span>
                                            ))}
                                        </div>
                                    </td>
                                    <td className="py-4 px-4 text-right">
                                        <div className="flex items-center justify-end space-x-1">
                                            <button
                                                onClick={() => openEditModal(c.clientId)}
                                                className="text-slate-400 hover:text-indigo-600 p-1.5 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-lg transition"
                                                title="Edit Client Settings"
                                            >
                                                <Edit2 className="w-4 h-4" />
                                            </button>

                                            {c.clientId === 'admin-client' ? (
                                                <span
                                                    className="px-2 py-1 text-[10px] font-semibold text-slate-400 bg-slate-100 dark:bg-slate-800 rounded-md cursor-not-allowed inline-flex items-center gap-1"
                                                    title="System client is protected and cannot be deleted"
                                                >
                <Shield className="w-3 h-3 text-amber-500" />
                <span>System</span>
            </span>
                                            ) : (
                                                <button
                                                    onClick={() => handleDelete(c.clientId)}
                                                    className="text-red-500 hover:text-red-700 p-1.5 hover:bg-red-50 dark:hover:bg-red-950/30 rounded-lg transition"
                                                    title="Delete Client"
                                                >
                                                    <Trash2 className="w-4 h-4" />
                                                </button>
                                            )}
                                        </div>
                                    </td>
                                    {/*<td className="py-4 px-4 text-right">*/}
                                    {/*    <div className="flex items-center justify-end space-x-1">*/}
                                    {/*        <button*/}
                                    {/*            onClick={() => openEditModal(c.clientId)}*/}
                                    {/*            className="text-slate-400 hover:text-indigo-600 p-1.5 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-lg transition"*/}
                                    {/*            title="Edit Client Settings"*/}
                                    {/*        >*/}
                                    {/*            <Edit2 className="w-4 h-4" />*/}
                                    {/*        </button>*/}
                                    {/*        <button*/}
                                    {/*            onClick={() => handleDelete(c.clientId)}*/}
                                    {/*            className="text-red-500 hover:text-red-700 p-1.5 hover:bg-red-50 dark:hover:bg-red-950/30 rounded-lg transition"*/}
                                    {/*            title={c.clientId === 'admin-client' ? 'Delete System Client' : 'Delete Client'}*/}
                                    {/*        >*/}
                                    {/*            <Trash2 className="w-4 h-4" />*/}
                                    {/*        </button>*/}
                                    {/*    </div>*/}
                                    {/*</td>*/}
                                </tr>
                            );
                        })}
                        </tbody>
                    </table>
                </div>
            </div>

            {/* Keycloak / Shadcn Style Edit Client Modal */}
            {editingClient && (
                <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4 overflow-y-auto">
                    <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 max-w-2xl w-full p-6 shadow-2xl space-y-6 my-8 max-h-[90vh] overflow-y-auto animate-in fade-in zoom-in-95 duration-150">
                        {/* Modal Header */}
                        <div className="flex items-center justify-between border-b border-slate-100 dark:border-slate-800 pb-4">
                            <div className="flex items-center gap-3">
                                <div className="w-10 h-10 rounded-xl bg-indigo-50 dark:bg-indigo-950 border border-indigo-200 dark:border-indigo-800 flex items-center justify-center text-indigo-600 dark:text-indigo-400 shrink-0">
                                    <Shield className="w-5 h-5" />
                                </div>
                                <div>
                                    <h2 className="text-base font-bold text-slate-800 dark:text-slate-100">
                                        {editingClient.clientName || editingClient.clientId}
                                    </h2>
                                    <div className="flex items-center gap-2 mt-0.5">
                                        <span className="font-mono text-xs text-slate-500">{editingClient.clientId}</span>
                                        <button
                                            type="button"
                                            onClick={() => copyText(editingClient.clientId)}
                                            className="text-slate-400 hover:text-indigo-600 p-0.5"
                                            title="Copy Client ID"
                                        >
                                            {copiedId === editingClient.clientId ? <Check className="w-3 h-3 text-emerald-600" /> : <Copy className="w-3 h-3" />}
                                        </button>
                                    </div>
                                </div>
                            </div>
                            <button onClick={() => setEditingClient(null)} className="p-1.5 rounded-lg text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800">
                                <X className="w-5 h-5" />
                            </button>
                        </div>

                        <form onSubmit={handleSaveEdit} className="space-y-5 text-xs">
                            {/* Card 1: Logo & Name (No raw URL displayed!) */}
                            <div className="p-4 bg-slate-50/60 dark:bg-slate-900/40 rounded-2xl border border-slate-200/80 dark:border-slate-800 space-y-4">
                                <div className="flex items-center gap-4">
                                    <div className="w-16 h-16 rounded-2xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 flex items-center justify-center overflow-hidden shrink-0 shadow-2xs">
                                        {editForm.logoUrl ? (
                                            <img src={editForm.logoUrl} alt="Logo" className="w-full h-full object-contain p-1" />
                                        ) : (
                                            <AppWindow className="w-7 h-7 text-slate-400" />
                                        )}
                                    </div>
                                    <div className="flex-1 space-y-1">
                                        <p className="text-xs font-semibold text-slate-800 dark:text-slate-200">Application Icon / Logo</p>
                                        <p className="text-[11px] text-slate-500 dark:text-slate-400">
                                            Shown on user login consent screens and SSO navigation.
                                        </p>
                                        <div className="flex items-center gap-2 pt-1">
                                            <label className="cursor-pointer inline-flex items-center gap-1.5 px-3 py-1.5 bg-indigo-50 hover:bg-indigo-100 dark:bg-indigo-950/60 dark:hover:bg-indigo-900 text-indigo-700 dark:text-indigo-300 rounded-lg text-xs font-semibold border border-indigo-200 dark:border-indigo-800 transition">
                                                <Upload className="w-3.5 h-3.5" />
                                                <span>{editForm.logoUrl ? 'Change Logo' : 'Upload Logo'}</span>
                                                <input
                                                    type="file"
                                                    accept="image/*"
                                                    className="hidden"
                                                    onChange={async (e) => {
                                                        const file = e.target.files?.[0];
                                                        if (!file) return;
                                                        const fd = new FormData();
                                                        fd.append('file', file);
                                                        try {
                                                            const res = await axios.post('/api/v1/media/upload', fd);
                                                            if (res.data?.url) {
                                                                setEditForm(prev => ({ ...prev, logoUrl: res.data.url }));
                                                            }
                                                        } catch {
                                                            alert('Failed to upload logo');
                                                        }
                                                    }}
                                                />
                                            </label>
                                            {editForm.logoUrl && (
                                                <button
                                                    type="button"
                                                    onClick={() => setEditForm(prev => ({ ...prev, logoUrl: '' }))}
                                                    className="px-2.5 py-1.5 text-xs text-red-600 hover:text-red-700 hover:bg-red-50 dark:hover:bg-red-950/30 rounded-lg transition font-medium"
                                                >
                                                    Remove
                                                </button>
                                            )}
                                        </div>
                                    </div>
                                </div>

                                <div>
                                    <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Application Name</label>
                                    <input
                                        type="text"
                                        value={editForm.clientName}
                                        onChange={(e) => setEditForm({...editForm, clientName: e.target.value})}
                                        className="w-full px-3.5 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-900 focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                                        required
                                    />
                                </div>
                            </div>

                            {/* Card 2: Token Lifespans & Rotation */}
                            <div className="p-4 bg-slate-50/60 dark:bg-slate-900/40 rounded-2xl space-y-3 border border-slate-200/80 dark:border-slate-800">
                                <h3 className="font-bold text-slate-800 dark:text-slate-200 flex items-center gap-1.5">
                                    <Clock className="w-4 h-4 text-indigo-600" /> Token Lifespans & Rotation
                                </h3>
                                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                                    <div>
                                        <label className="font-medium text-slate-600 dark:text-slate-400 block mb-1">Access Token Lifespan (Minutes)</label>
                                        <input
                                            type="number"
                                            min="1"
                                            max="1440"
                                            value={editForm.accessTokenTtlMinutes}
                                            onChange={(e) => setEditForm({...editForm, accessTokenTtlMinutes: e.target.value})}
                                            className="w-full px-3 py-1.5 rounded-lg border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-950 focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                                        />
                                    </div>
                                    <div>
                                        <label className="font-medium text-slate-600 dark:text-slate-400 block mb-1">Refresh Token Lifespan (Days)</label>
                                        <input
                                            type="number"
                                            min="1"
                                            max="365"
                                            value={editForm.refreshTokenTtlDays}
                                            onChange={(e) => setEditForm({...editForm, refreshTokenTtlDays: e.target.value})}
                                            className="w-full px-3 py-1.5 rounded-lg border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-950 focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                                        />
                                    </div>
                                </div>
                                <label className="flex items-center space-x-2 pt-1 cursor-pointer">
                                    <input
                                        type="checkbox"
                                        checked={editForm.reuseRefreshTokens}
                                        onChange={(e) => setEditForm({...editForm, reuseRefreshTokens: e.target.checked})}
                                        className="rounded text-indigo-600 focus:ring-indigo-500"
                                    />
                                    <span className="text-slate-700 dark:text-slate-300 font-medium">Reuse Refresh Tokens (Unchecked enables Token Rotation)</span>
                                </label>
                            </div>

                            {/* Card 3: URIs & Scopes */}
                            <div className="space-y-4">
                                <div>
                                    <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Valid Redirect URIs (One per line)</label>
                                    <textarea
                                        rows="2"
                                        value={editForm.redirectUris}
                                        onChange={(e) => setEditForm({...editForm, redirectUris: e.target.value})}
                                        className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-900 font-mono text-[11px] focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                                        placeholder="http://localhost:3000/callback"
                                    />
                                </div>

                                <div>
                                    <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Post-Logout Redirect URIs (One per line)</label>
                                    <textarea
                                        rows="2"
                                        value={editForm.postLogoutRedirectUris}
                                        onChange={(e) => setEditForm({...editForm, postLogoutRedirectUris: e.target.value})}
                                        className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-900 font-mono text-[11px] focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                                        placeholder="http://localhost:3000"
                                    />
                                </div>

                                <div>
                                    <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Assigned Scopes (Comma-separated)</label>
                                    <input
                                        type="text"
                                        value={editForm.scopes}
                                        onChange={(e) => setEditForm({...editForm, scopes: e.target.value})}
                                        className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-900 font-mono text-[11px] focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                                    />
                                </div>
                            </div>

                            {/* Security Settings: PKCE & Consent */}
                            <div className="flex flex-wrap gap-6 pt-1">
                                <label className="flex items-center space-x-2 cursor-pointer">
                                    <input
                                        type="checkbox"
                                        checked={editForm.requirePkce}
                                        onChange={(e) => setEditForm({...editForm, requirePkce: e.target.checked})}
                                        className="rounded text-indigo-600 focus:ring-indigo-500"
                                    />
                                    <span className="font-medium text-slate-700 dark:text-slate-300">Enforce PKCE</span>
                                </label>
                                <label className="flex items-center space-x-2 cursor-pointer">
                                    <input
                                        type="checkbox"
                                        checked={editForm.requireConsent}
                                        onChange={(e) => setEditForm({...editForm, requireConsent: e.target.checked})}
                                        className="rounded text-indigo-600 focus:ring-indigo-500"
                                    />
                                    <span className="font-medium text-slate-700 dark:text-slate-300">Require User Consent Screen</span>
                                </label>
                            </div>

                            {/* Client Secret Credentials */}
                            {(editingClient.clientType === 'CONFIDENTIAL' || editingClient.type === 'CONFIDENTIAL') && (
                                <div className="p-4 bg-amber-50/70 dark:bg-amber-950/30 rounded-2xl border border-amber-200 dark:border-amber-800 space-y-2">
                                    <div className="flex items-center justify-between">
                                        <span className="font-bold text-amber-800 dark:text-amber-300 flex items-center gap-1.5">
                                            <Key className="w-4 h-4" /> Client Secret Credentials
                                        </span>
                                        <button
                                            type="button"
                                            onClick={handleRegenerateSecret}
                                            className="px-3 py-1 bg-amber-600 hover:bg-amber-700 text-white rounded-lg font-semibold flex items-center gap-1 transition"
                                        >
                                            <RefreshCw className="w-3.5 h-3.5" /> Regenerate Secret
                                        </button>
                                    </div>
                                    {regeneratedSecret && (
                                        <div className="p-2.5 bg-white dark:bg-slate-900 rounded-lg border border-amber-300 text-slate-800 dark:text-slate-200 font-mono text-[11px] flex items-center justify-between">
                                            <span>New Secret: <strong>{regeneratedSecret}</strong></span>
                                            <button type="button" onClick={() => copyText(regeneratedSecret)} className="text-indigo-600 underline text-xs">Copy</button>
                                        </div>
                                    )}
                                </div>
                            )}

                            {/* Actions */}
                            <div className="flex justify-end space-x-3 pt-3 border-t border-slate-100 dark:border-slate-800">
                                <button
                                    type="button"
                                    onClick={() => setEditingClient(null)}
                                    className="px-4 py-2 border border-slate-200 dark:border-slate-800 text-slate-600 dark:text-slate-400 rounded-xl hover:bg-slate-50 dark:hover:bg-slate-900"
                                >
                                    Cancel
                                </button>
                                <button
                                    type="submit"
                                    disabled={saving}
                                    className="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl shadow transition disabled:opacity-50"
                                >
                                    {saving ? 'Saving...' : 'Save Changes'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}