import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Search, Plus, Shield, Lock, Unlock, Key } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';

export default function UserList() {
    const { t } = useTranslation();
    const navigate = useNavigate();
    const [search, setSearch] = useState('');
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);

    const loadUsers = () => {
        axios.get('/api/v1/users')
            .then(res => setUsers(res.data || []))
            .catch(() => {})
            .finally(() => setLoading(false));
    };

    useEffect(() => {
        loadUsers();
    }, []);

    const toggleLock = async (u, e) => {
        e.stopPropagation();
        try {
            if (u.enabled) {
                await axios.post(`/api/v1/users/${u.uuid}/disable`);
            } else {
                await axios.post(`/api/v1/users/${u.uuid}/enable`);
            }
            loadUsers();
        } catch (err) {
            alert('Failed to update status');
        }
    };

    return (
        <div className="max-w-5xl mx-auto space-y-6">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                        {t('nav.users', 'Users')}
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        Manage user accounts, roles, direct permissions, and account status.
                    </p>
                </div>
            </div>

            {/* Search Input */}
            <div className="relative">
                <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
                <input
                    type="text"
                    placeholder="Search users by name, username, or email..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    className="w-full pl-9 pr-4 py-2 text-xs bg-white dark:bg-slate-950 border border-slate-200 dark:border-slate-800 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                />
            </div>

            {/* Users Table */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm overflow-hidden">
                <table className="w-full text-left border-collapse text-xs">
                    <thead>
                    <tr className="border-b border-slate-100 dark:border-slate-800 text-slate-400 font-semibold uppercase tracking-wider bg-slate-50/50 dark:bg-slate-900/50">
                        <th className="py-3 px-5">User</th>
                        <th className="py-3 px-4">Username</th>
                        <th className="py-3 px-4">Roles</th>
                        <th className="py-3 px-4">Status</th>
                        <th className="py-3 px-4 text-right">Actions</th>
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                    {users
                        .filter(u =>
                            (u.name && u.name.toLowerCase().includes(search.toLowerCase())) ||
                            (u.email && u.email.toLowerCase().includes(search.toLowerCase())) ||
                            (u.username && u.username.toLowerCase().includes(search.toLowerCase()))
                        )
                        .map((u) => (
                            <tr
                                key={u.uuid}
                                onClick={() => navigate(`/admin/users/${u.uuid}`)}
                                className="hover:bg-slate-50/80 dark:hover:bg-slate-900/50 cursor-pointer transition"
                            >
                                <td className="py-3 px-5 flex items-center space-x-3">
                                    {u.pictureUrl ? (
                                        <img
                                            src={u.pictureUrl}
                                            alt={u.name || u.username}
                                            referrerPolicy="no-referrer"
                                            className="w-8 h-8 rounded-full object-cover border border-slate-200 dark:border-slate-700 shrink-0"
                                            onError={(e) => {
                                                // Graceful fallback to initials if the external URL ever expires
                                                e.currentTarget.style.display = 'none';
                                                e.currentTarget.nextElementSibling?.classList.remove('hidden');
                                            }}
                                        />
                                    ) : null}
                                    <div className={`w-8 h-8 rounded-full bg-indigo-100 dark:bg-indigo-950 text-indigo-700 dark:text-indigo-400 font-bold flex items-center justify-center text-xs shrink-0 ${u.pictureUrl ? 'hidden' : ''}`}>
                                        {(u.name || u.username || 'U').slice(0, 2).toUpperCase()}
                                    </div>

                                    <div>
                                        <p className="font-semibold text-slate-800 dark:text-slate-200">{u.name || u.username}</p>
                                        <p className="text-slate-400 text-[11px]">{u.email}</p>
                                    </div>
                                </td>
                                {/*<td className="py-3 px-5 flex items-center space-x-3">*/}
                                {/*    <div className="w-8 h-8 rounded-full bg-indigo-100 text-indigo-700 font-bold flex items-center justify-center text-xs">*/}
                                {/*        {(u.name || u.username || 'U').slice(0, 2).toUpperCase()}*/}
                                {/*    </div>*/}
                                {/*    <div>*/}
                                {/*        <p className="font-semibold text-slate-800 dark:text-slate-200">{u.name || u.username}</p>*/}
                                {/*        <p className="text-slate-400 text-[11px]">{u.email}</p>*/}
                                {/*    </div>*/}
                                {/*</td>*/}
                                <td className="py-3 px-4 font-mono text-slate-600 dark:text-slate-300">@{u.username}</td>
                                <td className="py-3 px-4">
                                    <div className="flex flex-wrap gap-1">
                                        {u.roles && u.roles.length > 0 ? (
                                            u.roles.map(r => (
                                                <span key={r.name} className="px-1.5 py-0.5 rounded text-[10px] font-semibold bg-indigo-50 text-indigo-700">
                                                    {r.name}
                                                </span>
                                            ))
                                        ) : (
                                            <span className="text-slate-400">None</span>
                                        )}
                                    </div>
                                </td>
                                <td className="py-3 px-4">
                                    <span className={`px-2 py-0.5 rounded-full text-[10px] font-semibold ${
                                        u.enabled
                                            ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                                            : 'bg-red-50 text-red-700 border border-red-200'
                                    }`}>
                                        {u.enabled ? 'ACTIVE' : 'DISABLED'}
                                    </span>
                                </td>
                                <td className="py-3 px-4 text-right">
                                    {/* Enable / Disable Account Button */}
                                    <button
                                        onClick={(e) => toggleLock(u, e)}
                                        className="text-slate-400 hover:text-slate-600 p-1.5 rounded-lg transition"
                                        title={u.enabled ? 'Disable user' : 'Enable user'}
                                    >
                                        {u.enabled ? <Unlock className="w-4 h-4 text-emerald-600" /> : <Lock className="w-4 h-4 text-red-600" />}
                                    </button>

                                    {/* 1-Click Reset Password Button */}
                                    <button
                                        onClick={async (e) => {
                                            e.stopPropagation();
                                            if (!confirm(`Reset password for "${u.name || u.username}"? A temporary password will be generated and emailed.`)) return;
                                            try {
                                                const res = await axios.post(`/api/v1/users/${u.uuid}/reset-password`);
                                                alert(`Temporary password for ${res.data.email}: ${res.data.tempPassword}`);
                                            } catch (err) {
                                                alert('Failed to reset password: ' + (err.response?.data?.message || err.message));
                                            }
                                        }}
                                        className="text-slate-400 hover:text-indigo-600 p-1.5 rounded-lg ml-1 transition"
                                        title="Reset user password"
                                    >
                                        <Key className="w-4 h-4 text-indigo-500" />
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
}