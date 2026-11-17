import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import { Plus, X, Upload } from 'lucide-react';
import axios from 'axios';

export default function RegisterClient() {
    const { t } = useTranslation();
    const navigate = useNavigate();

    const [clientName, setClientName] = useState('');
    const [clientId, setClientId] = useState('');
    const [clientSecret, setClientSecret] = useState('');
    const [clientType, setClientType] = useState('confidential');
    const [logoUrl, setLogoUrl] = useState('');

    const [grantTypes, setGrantTypes] = useState({
        authorization_code: true,
        refresh_token: true,
        client_credentials: false
    });

    const [redirectUris, setRedirectUris] = useState(['http://localhost:3000/callback']);
    const [currentRedirect, setCurrentRedirect] = useState('');
    const [postLogoutUris, setPostLogoutUris] = useState(['http://localhost:3000/']);
    const [currentPostLogout, setCurrentPostLogout] = useState('');

    const [scopes, setScopes] = useState(['openid', 'profile', 'email']);
    const [scopeInput, setScopeInput] = useState('');
    const [requireConsent, setRequireConsent] = useState(false);
    const [submitting, setSubmitting] = useState(false);

    const toggleGrantType = (key) => {
        setGrantTypes(prev => ({ ...prev, [key]: !prev[key] }));
    };

    const addRedirectUri = () => {
        if (currentRedirect.trim() && !redirectUris.includes(currentRedirect.trim())) {
            setRedirectUris([...redirectUris, currentRedirect.trim()]);
            setCurrentRedirect('');
        }
    };

    const removeRedirectUri = (index) => {
        setRedirectUris(redirectUris.filter((_, i) => i !== index));
    };

    const addPostLogoutUri = () => {
        if (currentPostLogout.trim() && !postLogoutUris.includes(currentPostLogout.trim())) {
            setPostLogoutUris([...postLogoutUris, currentPostLogout.trim()]);
            setCurrentPostLogout('');
        }
    };

    const removePostLogoutUri = (index) => {
        setPostLogoutUris(postLogoutUris.filter((_, i) => i !== index));
    };

    const addScopeTag = (scope) => {
        const clean = scope.trim().toLowerCase();
        if (clean && !scopes.includes(clean)) {
            setScopes([...scopes, clean]);
        }
    };

    const handleScopeKeyDown = (e) => {
        if (['Enter', ' ', ','].includes(e.key)) {
            e.preventDefault();
            if (scopeInput.trim()) {
                addScopeTag(scopeInput);
                setScopeInput('');
            }
        }
    };

    const removeScope = (scopeToRemove) => {
        setScopes(scopes.filter(s => s !== scopeToRemove));
    };

    const handleLogoUpload = async (e) => {
        const file = e.target.files?.[0];
        if (!file) return;
        const fd = new FormData();
        fd.append('file', file);
        try {
            const res = await axios.post('/api/v1/media/upload', fd);
            if (res.data?.url) {
                setLogoUrl(res.data.url);
            }
        } catch {
            alert('Failed to upload client logo');
        }
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setSubmitting(true);
        const payload = {
            clientId,
            clientName,
            clientSecret: clientType === 'confidential' ? clientSecret : null,
            clientType,
            logoUrl,
            grantTypes: Object.keys(grantTypes).filter(k => grantTypes[k]),
            redirectUris,
            postLogoutRedirectUris: postLogoutUris,
            scopes,
            requireConsent
        };

        try {
            await axios.post('/api/v1/clients', payload);
            alert('Application registered successfully!');
            navigate('/admin/clients');
        } catch (err) {
            alert('Error creating client: ' + (err.response?.data?.detail || err.response?.data?.message || err.message));
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <form onSubmit={handleSubmit} className="max-w-4xl mx-auto space-y-8 pb-12">
            <div>
                <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                    Register application
                </h1>
                <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                    Set up an OAuth 2.1 / OpenID Connect client that signs people in with ISTAD.
                </p>
            </div>

            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-8 shadow-sm space-y-6">
                <h2 className="text-base font-bold text-slate-800 dark:text-slate-100">Client details</h2>

                {/* Application Name & Client ID */}
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                            Application Name *
                        </label>
                        <input
                            type="text"
                            required
                            placeholder="e.g. Student Portal"
                            value={clientName}
                            onChange={(e) => setClientName(e.target.value)}
                            className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                    </div>
                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                            Client ID *
                        </label>
                        <input
                            type="text"
                            required
                            placeholder="e.g. student-portal-app"
                            value={clientId}
                            onChange={(e) => setClientId(e.target.value)}
                            className="w-full px-3.5 py-2 text-sm font-mono bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                    </div>
                </div>

                {/* Client Type & Client Secret */}
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                            Client Type
                        </label>
                        <select
                            value={clientType}
                            onChange={(e) => setClientType(e.target.value)}
                            className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        >
                            <option value="confidential">Confidential (Backend Web Apps, API Servers)</option>
                            <option value="public">Public (SPA, React, Mobile Apps using PKCE)</option>
                        </select>
                    </div>
                    {clientType === 'confidential' && (
                        <div>
                            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                                Client Secret (leave blank to auto-generate)
                            </label>
                            <input
                                type="text"
                                placeholder="Auto-generated if empty"
                                value={clientSecret}
                                onChange={(e) => setClientSecret(e.target.value)}
                                className="w-full px-3.5 py-2 text-sm font-mono bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                            />
                        </div>
                    )}
                </div>

                {/* Application Logo & Upload */}
                <div>
                    <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                        Application Logo
                    </label>
                    <div className="flex items-center gap-3">
                        {logoUrl ? (
                            <img src={logoUrl} alt="Preview" className="w-10 h-10 rounded-lg object-contain border bg-slate-50 dark:bg-slate-900 border-slate-200 dark:border-slate-800 shrink-0" />
                        ) : null}
                        <input
                            type="text"
                            placeholder="Logo URL or upload an image file..."
                            value={logoUrl}
                            onChange={(e) => setLogoUrl(e.target.value)}
                            className="flex-1 px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                        <label className="cursor-pointer px-4 py-2 bg-indigo-50 hover:bg-indigo-100 text-indigo-700 dark:bg-indigo-950 dark:text-indigo-300 rounded-xl text-xs font-semibold shrink-0 border border-indigo-200 dark:border-indigo-800 transition flex items-center gap-1.5">
                            <Upload className="w-3.5 h-3.5" />
                            <span>Upload Image</span>
                            <input
                                type="file"
                                accept="image/*"
                                className="hidden"
                                onChange={handleLogoUpload}
                            />
                        </label>
                    </div>
                </div>

                {/* Allowed Grant Types */}
                <div>
                    <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-2">
                        Allowed Grant Types
                    </label>
                    <div className="flex flex-wrap gap-4">
                        <label className="inline-flex items-center space-x-2 text-xs text-slate-700 dark:text-slate-300 cursor-pointer">
                            <input
                                type="checkbox"
                                checked={grantTypes.authorization_code}
                                onChange={() => toggleGrantType('authorization_code')}
                                className="rounded text-indigo-600 focus:ring-indigo-500"
                            />
                            <span>Authorization Code (PKCE)</span>
                        </label>
                        <label className="inline-flex items-center space-x-2 text-xs text-slate-700 dark:text-slate-300 cursor-pointer">
                            <input
                                type="checkbox"
                                checked={grantTypes.refresh_token}
                                onChange={() => toggleGrantType('refresh_token')}
                                className="rounded text-indigo-600 focus:ring-indigo-500"
                            />
                            <span>Refresh Token</span>
                        </label>
                        <label className="inline-flex items-center space-x-2 text-xs text-slate-700 dark:text-slate-300 cursor-pointer">
                            <input
                                type="checkbox"
                                checked={grantTypes.client_credentials}
                                onChange={() => toggleGrantType('client_credentials')}
                                className="rounded text-indigo-600 focus:ring-indigo-500"
                            />
                            <span>Client Credentials</span>
                        </label>
                    </div>
                </div>

                {/* Redirect URIs */}
                <div>
                    <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                        Redirect URIs (OAuth Callback)
                    </label>
                    <div className="flex space-x-2 mb-2">
                        <input
                            type="url"
                            placeholder="https://app.example.com/callback"
                            value={currentRedirect}
                            onChange={(e) => setCurrentRedirect(e.target.value)}
                            className="flex-1 px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                        <button
                            type="button"
                            onClick={addRedirectUri}
                            className="px-4 py-2 bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 text-xs font-semibold rounded-xl"
                        >
                            Add
                        </button>
                    </div>
                    <div className="flex flex-wrap gap-2">
                        {redirectUris.map((uri, idx) => (
                            <span key={idx} className="inline-flex items-center px-2.5 py-1 bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 rounded-lg text-xs font-mono">
                                {uri}
                                <button type="button" onClick={() => removeRedirectUri(idx)} className="ml-2 text-slate-400 hover:text-red-500">
                                    <X className="w-3 h-3" />
                                </button>
                            </span>
                        ))}
                    </div>
                </div>

                {/* Post-Logout Redirect URIs */}
                <div>
                    <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                        Post-Logout Redirect URIs
                    </label>
                    <div className="flex space-x-2 mb-2">
                        <input
                            type="url"
                            placeholder="https://app.example.com"
                            value={currentPostLogout}
                            onChange={(e) => setCurrentPostLogout(e.target.value)}
                            className="flex-1 px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                        <button
                            type="button"
                            onClick={addPostLogoutUri}
                            className="px-4 py-2 bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 text-xs font-semibold rounded-xl"
                        >
                            Add
                        </button>
                    </div>
                    <div className="flex flex-wrap gap-2">
                        {postLogoutUris.map((uri, idx) => (
                            <span key={idx} className="inline-flex items-center px-2.5 py-1 bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300 rounded-lg text-xs font-mono">
                                {uri}
                                <button type="button" onClick={() => removePostLogoutUri(idx)} className="ml-2 text-slate-400 hover:text-red-500">
                                    <X className="w-3 h-3" />
                                </button>
                            </span>
                        ))}
                    </div>
                </div>

                {/* Scopes */}
                <div>
                    <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                        Scopes (Press Enter or comma to add)
                    </label>
                    <input
                        type="text"
                        placeholder="Type scope (e.g. openid, profile, email) and press Enter"
                        value={scopeInput}
                        onChange={(e) => setScopeInput(e.target.value)}
                        onKeyDown={handleScopeKeyDown}
                        className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none mb-2"
                    />
                    <div className="flex flex-wrap gap-1.5">
                        {scopes.map((s) => (
                            <span key={s} className="inline-flex items-center px-2.5 py-1 bg-indigo-50 dark:bg-indigo-950/50 text-indigo-700 dark:text-indigo-300 rounded-lg text-xs">
                                {s}
                                <button type="button" onClick={() => removeScope(s)} className="ml-1.5 text-indigo-400 hover:text-indigo-600">
                                    <X className="w-3 h-3" />
                                </button>
                            </span>
                        ))}
                    </div>
                </div>

                {/* Form Buttons */}
                <div className="pt-4 flex justify-end space-x-3">
                    <button
                        type="button"
                        onClick={() => navigate('/admin/clients')}
                        className="px-5 py-2 text-xs font-semibold border rounded-xl hover:bg-slate-50 dark:hover:bg-slate-900"
                    >
                        Cancel
                    </button>
                    <button
                        type="submit"
                        disabled={submitting}
                        className="px-6 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl shadow transition disabled:opacity-50"
                    >
                        {submitting ? 'Registering...' : 'Register application'}
                    </button>
                </div>
            </div>
        </form>
    );
}