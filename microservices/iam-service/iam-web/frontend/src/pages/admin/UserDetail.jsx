import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import {
    Shield, Key, Plus, X, Search, MoreVertical,
    CheckCircle2, AlertTriangle, Lock, Unlock, User,
    Mail, Globe, Calendar, Trash2, Smartphone, Monitor, ExternalLink,
    ChevronRight, ArrowLeft, RefreshCw
} from 'lucide-react';
import axios from 'axios';

export default function UserDetail() {
    const { id } = useParams();
    const navigate = useNavigate();

    const [user, setUser] = useState(null);
    const [authorities, setAuthorities] = useState({ roles: [], directPermissions: [], effectivePermissions: [] });
    const [socialAccounts, setSocialAccounts] = useState([]);
    const [allRoles, setAllRoles] = useState([]);
    const [allPermissions, setAllPermissions] = useState([]);
    const [loading, setLoading] = useState(true);

    const [activeTab, setActiveTab] = useState('roles');
    const [filterPermission, setFilterPermission] = useState('');
    const [menuOpen, setMenuOpen] = useState(false);

    // Modal states
    const [assignRoleModal, setAssignRoleModal] = useState(false);
    const [grantPermModal, setGrantPermModal] = useState(false);
    const [selectedRoleUuid, setSelectedRoleUuid] = useState('');
    const [selectedPermUuid, setSelectedPermUuid] = useState('');

    // Password Reset States
    const [resetting, setResetting] = useState(false);
    const [tempPasswordModal, setTempPasswordModal] = useState({ open: false, email: '', tempPassword: '' });
    const [copiedTemp, setCopiedTemp] = useState(false);

    const [userSessions, setUserSessions] = useState([]);

    useEffect(() => {
        if (activeTab !== 'sessions') return;
        const controller = new AbortController();

        axios
            .get(`/api/v1/users/${id}/sessions`, { signal: controller.signal })
            .then((res) => setUserSessions(res.data || []))
            .catch((err) => {
                if (err.code !== 'ERR_CANCELED') {
                    console.error('Failed to load user sessions', err);
                }
            });

        return () => controller.abort();
    }, [activeTab, id]);

    const handleTerminateUserSession = async (sessId) => {
        if (!confirm('Are you sure you want to terminate this session?')) return;
        try {
            await axios.delete(`/api/v1/users/${id}/sessions/${sessId}`);
            setUserSessions(prev => prev.filter(s => s.id !== sessId));
        } catch (err) {
            alert('Failed to terminate session');
        }
    };

    const handleResetPassword = async () => {
        setMenuOpen(false);
        if (!confirm(`Are you sure you want to reset password for "${user.name || user.username}"? A temporary password will be generated and emailed to ${user.email}.`)) return;

        setResetting(true);
        try {
            const res = await axios.post(`/api/v1/users/${id}/reset-password`);
            setTempPasswordModal({
                open: true,
                email: res.data.email,
                tempPassword: res.data.tempPassword
            });
        } catch (err) {
            alert(err.response?.data?.detail || err.response?.data?.message || 'Failed to reset password');
        } finally {
            setResetting(false);
        }
    };

    const loadUserData = async () => {
        try {
            const [userRes, authRes, rolesRes, permsRes, socialRes] = await Promise.all([
                axios.get(`/api/v1/users/${id}`),
                axios.get(`/api/v1/users/${id}/authorities`),
                axios.get('/api/v1/roles').catch(() => ({ data: [] })),
                axios.get('/api/v1/permissions').catch(() => ({ data: [] })),
                axios.get(`/api/v1/users/${id}/social-accounts`).catch(() => ({ data: [] }))
            ]);

            setUser(userRes.data);
            setAuthorities({
                roles: authRes.data?.roles || [],
                directPermissions: authRes.data?.directPermissions || [],
                effectivePermissions: Array.from(authRes.data?.effectivePermissions || [])
            });
            setAllRoles(rolesRes.data || []);
            setAllPermissions(permsRes.data || []);
            setSocialAccounts(socialRes.data || []);
        } catch (err) {
            console.error('Failed to load user data:', err);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        const controller = new AbortController();

        Promise.all([
            axios.get(`/api/v1/users/${id}`, { signal: controller.signal }),
            axios.get(`/api/v1/users/${id}/authorities`, { signal: controller.signal }),
            axios.get('/api/v1/roles', { signal: controller.signal }).catch(() => ({ data: [] })),
            axios.get('/api/v1/permissions', { signal: controller.signal }).catch(() => ({ data: [] })),
            axios.get(`/api/v1/users/${id}/social-accounts`, { signal: controller.signal }).catch(() => ({ data: [] })),
        ])
            .then(([userRes, authRes, rolesRes, permsRes, socialRes]) => {
                setUser(userRes.data);
                setAuthorities({
                    roles: authRes.data?.roles || [],
                    directPermissions: authRes.data?.directPermissions || [],
                    effectivePermissions: Array.from(authRes.data?.effectivePermissions || []),
                });
                setAllRoles(rolesRes.data || []);
                setAllPermissions(permsRes.data || []);
                setSocialAccounts(socialRes.data || []);
            })
            .catch((err) => {
                if (err.code !== 'ERR_CANCELED') {
                    console.error('Failed to load user data:', err);
                }
            })
            .finally(() => {
                if (!controller.signal.aborted) setLoading(false);
            });

        return () => controller.abort();
    }, [id]);

    // Manage User Actions
    const handleToggleEnable = async () => {
        setMenuOpen(false);
        try {
            if (user.enabled) {
                await axios.post(`/api/v1/users/${id}/disable`);
            } else {
                await axios.post(`/api/v1/users/${id}/enable`);
            }
            loadUserData();
        } catch (err) {
            alert('Failed to update account status');
        }
    };

    const handleDeleteUser = async () => {
        setMenuOpen(false);
        if (!confirm(`Are you sure you want to permanently delete user "${user.name || user.username}"?`)) return;
        try {
            await axios.delete(`/api/v1/users/${id}`);
            navigate('/admin/users');
        } catch (err) {
            alert('Failed to delete user');
        }
    };

    // Role assignment
    const handleAssignRole = async (e) => {
        e.preventDefault();
        if (!selectedRoleUuid) return;
        try {
            const currentRoleUuids = authorities.roles.map(r => r.uuid);
            if (!currentRoleUuids.includes(selectedRoleUuid)) {
                currentRoleUuids.push(selectedRoleUuid);
            }
            await axios.post(`/api/v1/users/${id}/roles`, {
                roleUuids: currentRoleUuids,
                reason: 'Admin assigned'
            });
            setAssignRoleModal(false);
            setSelectedRoleUuid('');
            loadUserData();
        } catch (err) {
            alert('Failed to assign role');
        }
    };

    const handleRemoveRole = async (roleUuid) => {
        if (!confirm('Unassign this role from user?')) return;
        try {
            const updatedUuids = authorities.roles.map(r => r.uuid).filter(u => u !== roleUuid);
            await axios.post(`/api/v1/users/${id}/roles`, {
                roleUuids: updatedUuids,
                reason: 'Admin unassigned'
            });
            loadUserData();
        } catch (err) {
            alert('Failed to remove role');
        }
    };

    // Permission grant
    const handleGrantPermission = async (e) => {
        e.preventDefault();
        if (!selectedPermUuid) return;
        try {
            await axios.post(`/api/v1/users/${id}/permissions`, {
                permissionUuids: [selectedPermUuid],
                effect: 'GRANT',
                reason: 'Admin granted'
            });
            setGrantPermModal(false);
            setSelectedPermUuid('');
            loadUserData();
        } catch (err) {
            alert('Failed to grant permission');
        }
    };

    // Unlink Social Provider
    const handleUnlinkSocial = async (provider) => {
        if (!confirm(`Are you sure you want to unlink ${provider} from this account?`)) return;
        try {
            await axios.delete(`/api/v1/users/${id}/social-accounts/${provider}`);
            loadUserData();
        } catch (err) {
            alert(err.response?.data?.detail || 'Failed to unlink account');
        }
    };

    if (loading) {
        return (
            <div className="h-64 flex items-center justify-center">
                <div className="w-8 h-8 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin"></div>
            </div>
        );
    }

    if (!user) {
        return (
            <div className="max-w-4xl mx-auto text-center py-12 space-y-3">
                <p className="text-slate-500">User not found or failed to load.</p>
                <Link to="/admin/users" className="text-indigo-600 text-xs font-semibold hover:underline">
                    Back to users list
                </Link>
            </div>
        );
    }

    const filteredEffective = authorities.effectivePermissions.filter(p =>
        p.toLowerCase().includes(filterPermission.toLowerCase())
    );

    return (
        <div className="max-w-5xl mx-auto space-y-6">
            {/* Breadcrumb */}
            <div className="flex items-center space-x-2 text-xs text-slate-400">
                <Link to="/admin/users" className="hover:text-indigo-600 transition flex items-center gap-1">
                    <ArrowLeft className="w-3.5 h-3.5" />
                    <span>Users</span>
                </Link>
                <ChevronRight className="w-3.5 h-3.5" />
                <span className="font-semibold text-slate-700 dark:text-slate-300">
                    {user.name || user.username}
                </span>
            </div>

            {/* Profile Header Card */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
                <div className="flex items-center justify-between pb-6 border-b border-slate-100 dark:border-slate-800">
                    <div className="flex items-center space-x-4">
                        {user.pictureUrl ? (
                            <img
                                src={user.pictureUrl}
                                alt={user.name || user.username}
                                referrerPolicy="no-referrer"
                                className="w-14 h-14 rounded-2xl object-cover border border-slate-200 dark:border-slate-700 shadow-2xs shrink-0"
                            />
                        ) : (
                            <div className="w-14 h-14 rounded-2xl bg-indigo-50 dark:bg-indigo-950 text-indigo-600 dark:text-indigo-400 font-bold flex items-center justify-center text-lg shrink-0 border border-indigo-100 dark:border-indigo-900">
                                {(user.name || user.username || 'U').slice(0, 2).toUpperCase()}
                            </div>
                        )}
                        <div>
                            <div className="flex items-center space-x-2">
                                <h1 className="text-xl font-bold text-slate-800 dark:text-slate-100">
                                    {user.name || user.username}
                                </h1>
                                <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-semibold ${
                                    user.enabled
                                        ? 'bg-emerald-50 text-emerald-700 border border-emerald-200 dark:bg-emerald-950/60 dark:text-emerald-300 dark:border-emerald-800'
                                        : 'bg-red-50 text-red-700 border border-red-200 dark:bg-red-950/60 dark:text-red-300 dark:border-red-800'
                                }`}>
                                    <span className={`w-1.5 h-1.5 rounded-full mr-1.5 ${user.enabled ? 'bg-emerald-500' : 'bg-red-500'}`}></span>
                                    {user.enabled ? 'Active' : 'Disabled'}
                                </span>
                                {user.emailVerified && (
                                    <span className="px-2 py-0.5 rounded-full text-[11px] font-medium bg-blue-50 text-blue-700 border border-blue-200 dark:bg-blue-950/60 dark:text-blue-300 dark:border-blue-800">
                                        Verified
                                    </span>
                                )}
                            </div>
                            <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                                @{user.username} · {user.email}
                            </p>
                        </div>
                    </div>

                    {/* Manage Dropdown Menu */}
                    <div className="relative">
                        <button
                            type="button"
                            onClick={() => setMenuOpen(!menuOpen)}
                            className="flex items-center space-x-1.5 px-3.5 py-2 border border-slate-200 dark:border-slate-700 rounded-xl text-xs font-semibold text-slate-700 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-slate-800 shadow-2xs transition"
                        >
                            <span>Manage</span>
                            <MoreVertical className="w-3.5 h-3.5" />
                        </button>

                        {menuOpen && (
                            <div className="absolute right-0 mt-2 w-48 bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-xl shadow-lg p-1 z-30 text-xs">
                                <button
                                    onClick={handleToggleEnable}
                                    className="w-full text-left px-3 py-2 rounded-lg hover:bg-slate-50 dark:hover:bg-slate-800 flex items-center space-x-2 text-slate-700 dark:text-slate-300"
                                >
                                    {user.enabled ? <Lock className="w-3.5 h-3.5 text-amber-500" /> : <Unlock className="w-3.5 h-3.5 text-emerald-500" />}
                                    <span>{user.enabled ? 'Disable Account' : 'Enable Account'}</span>
                                </button>

                                <button
                                    disabled={resetting}
                                    onClick={handleResetPassword}
                                    className="w-full text-left px-3 py-2 rounded-lg hover:bg-slate-50 dark:hover:bg-slate-800 flex items-center space-x-2 text-slate-700 dark:text-slate-300"
                                >
                                    <Key className="w-3.5 h-3.5 text-indigo-500" />
                                    <span>{resetting ? 'Resetting...' : 'Reset Password'}</span>
                                </button>

                                <div className="border-t border-slate-100 dark:border-slate-800 my-1"></div>
                                <button
                                    onClick={handleDeleteUser}
                                    className="w-full text-left px-3 py-2 rounded-lg hover:bg-red-50 dark:hover:bg-red-950/40 text-red-600 flex items-center space-x-2"
                                >
                                    <Trash2 className="w-3.5 h-3.5" />
                                    <span>Delete User</span>
                                </button>
                            </div>
                        )}
                    </div>
                </div>

                {/* Stats Grid */}
                <div className="grid grid-cols-3 divide-x divide-slate-100 dark:divide-slate-800 pt-5 text-center sm:text-left text-xs">
                    <div className="px-4">
                        <p className="text-slate-400 font-medium">Last sign-in</p>
                        <p className="font-semibold text-slate-700 dark:text-slate-200 mt-1">
                            {user.lastLoginAt ? new Date(user.lastLoginAt).toLocaleDateString() : '—'}
                        </p>
                    </div>
                    <div className="px-4">
                        <p className="text-slate-400 font-medium">Created</p>
                        <p className="font-semibold text-slate-700 dark:text-slate-200 mt-1">
                            {user.createdAt ? new Date(user.createdAt).toLocaleDateString() : '—'}
                        </p>
                    </div>
                    <div className="px-4">
                        <p className="text-slate-400 font-medium">Roles</p>
                        <p className="font-semibold text-slate-700 dark:text-slate-200 mt-1">
                            {authorities.roles.length}{' '}
                            <span className="text-slate-400 font-normal">
                                ({authorities.roles.map(r => r.name).join(', ') || 'None'})
                            </span>
                        </p>
                    </div>
                </div>
            </div>

            {/* Navigation Tabs */}
            <div className="border-b border-slate-200 dark:border-slate-800 flex space-x-6 text-xs font-semibold">
                {[
                    { id: 'profile', label: 'Profile' },
                    { id: 'roles', label: 'Roles & permissions' },
                    { id: 'security', label: 'Security' },
                    { id: 'linked', label: 'Linked' },
                    { id: 'sessions', label: 'Active Sessions' }
                ].map((t) => (
                    <button
                        key={t.id}
                        onClick={() => setActiveTab(t.id)}
                        className={`pb-3 capitalize transition ${
                            activeTab === t.id
                                ? 'text-indigo-600 border-b-2 border-indigo-600'
                                : 'text-slate-500 hover:text-slate-800 dark:text-slate-400'
                        }`}
                    >
                        {t.label}
                    </button>
                ))}
            </div>

            {/* TAB 1: Profile */}
            {activeTab === 'profile' && (
                <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm space-y-4 text-xs">
                    <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">User Information</h3>
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-2">
                        <div className="p-3 bg-slate-50/60 dark:bg-slate-900/40 rounded-xl border border-slate-200/80 dark:border-slate-800">
                            <span className="text-slate-400 block mb-0.5">Full Name</span>
                            <span className="font-semibold text-slate-800 dark:text-slate-200">{user.name || '—'}</span>
                        </div>
                        <div className="p-3 bg-slate-50/60 dark:bg-slate-900/40 rounded-xl border border-slate-200/80 dark:border-slate-800">
                            <span className="text-slate-400 block mb-0.5">Username</span>
                            <span className="font-mono font-semibold text-slate-800 dark:text-slate-200">@{user.username}</span>
                        </div>
                        <div className="p-3 bg-slate-50/60 dark:bg-slate-900/40 rounded-xl border border-slate-200/80 dark:border-slate-800">
                            <span className="text-slate-400 block mb-0.5">Email</span>
                            <span className="font-semibold text-slate-800 dark:text-slate-200">{user.email}</span>
                        </div>
                        <div className="p-3 bg-slate-50/60 dark:bg-slate-900/40 rounded-xl border border-slate-200/80 dark:border-slate-800">
                            <span className="text-slate-400 block mb-0.5">Preferred Locale</span>
                            <span className="font-semibold text-slate-800 dark:text-slate-200 uppercase">{user.locale || 'en'}</span>
                        </div>
                    </div>
                </div>
            )}

            {/* TAB 2: Roles & Permissions */}
            {activeTab === 'roles' && (
                <div className="space-y-6">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        {/* Roles Card */}
                        <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm space-y-4">
                            <div className="flex items-center justify-between">
                                <div>
                                    <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Roles</h3>
                                    <p className="text-xs text-slate-500">Assigned platform roles.</p>
                                </div>
                                <button
                                    onClick={() => setAssignRoleModal(true)}
                                    className="flex items-center space-x-1 px-3 py-1.5 border border-slate-200 dark:border-slate-700 rounded-lg text-xs font-semibold text-indigo-600 hover:bg-indigo-50 dark:hover:bg-slate-800 transition"
                                >
                                    <Plus className="w-3.5 h-3.5" />
                                    <span>Assign</span>
                                </button>
                            </div>

                            <div className="space-y-2">
                                {authorities.roles.length === 0 ? (
                                    <p className="text-xs text-slate-400 py-4 text-center">No roles assigned.</p>
                                ) : (
                                    authorities.roles.map((r) => (
                                        <div
                                            key={r.uuid || r.name}
                                            className="flex items-center justify-between p-3 rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-50/50 dark:bg-slate-900/50"
                                        >
                                            <div className="flex items-center space-x-3">
                                                <Shield className="w-4 h-4 text-indigo-600" />
                                                <div>
                                                    <p className="text-xs font-bold text-slate-800 dark:text-slate-200">{r.name}</p>
                                                    <p className="text-[11px] text-slate-400">{r.expiresAt ? `Expires: ${new Date(r.expiresAt).toLocaleDateString()}` : 'No expiry'}</p>
                                                </div>
                                            </div>
                                            <button
                                                onClick={() => handleRemoveRole(r.uuid)}
                                                className="text-slate-400 hover:text-red-500 p-1"
                                                title="Unassign role"
                                            >
                                                <X className="w-4 h-4" />
                                            </button>
                                        </div>
                                    ))
                                )}
                            </div>
                        </div>

                        {/* Direct Permissions Card */}
                        <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm space-y-4">
                            <div className="flex items-center justify-between">
                                <div>
                                    <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Direct permissions</h3>
                                    <p className="text-xs text-slate-500">Granted specifically to this user.</p>
                                </div>
                                <button
                                    onClick={() => setGrantPermModal(true)}
                                    className="flex items-center space-x-1 px-3 py-1.5 border border-slate-200 dark:border-slate-700 rounded-lg text-xs font-semibold text-indigo-600 hover:bg-indigo-50 dark:hover:bg-slate-800 transition"
                                >
                                    <Plus className="w-3.5 h-3.5" />
                                    <span>Grant</span>
                                </button>
                            </div>

                            <div className="space-y-2">
                                {authorities.directPermissions.length === 0 ? (
                                    <div className="h-28 flex flex-col items-center justify-center text-slate-400 space-y-1">
                                        <Lock className="w-5 h-5 stroke-1" />
                                        <p className="text-xs">No direct permissions</p>
                                    </div>
                                ) : (
                                    authorities.directPermissions.map((dp, idx) => (
                                        <div
                                            key={idx}
                                            className="flex items-center justify-between p-2.5 rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-50/50 dark:bg-slate-900/50 text-xs"
                                        >
                                            <div className="flex items-center space-x-2">
                                                <Key className="w-3.5 h-3.5 text-emerald-600" />
                                                <span className="font-mono text-slate-800 dark:text-slate-200">{dp.name}</span>
                                            </div>
                                            <span className="px-1.5 py-0.5 rounded text-[10px] font-semibold bg-emerald-50 text-emerald-700">
                                                {dp.effect}
                                            </span>
                                        </div>
                                    ))
                                )}
                            </div>
                        </div>
                    </div>

                    {/* Effective Permissions Filter Box */}
                    <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
                        <div className="flex items-center justify-between mb-4">
                            <div>
                                <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">
                                    Effective permissions ({authorities.effectivePermissions.length})
                                </h3>
                                <p className="text-xs text-slate-500">Cumulative permissions evaluated across roles and direct grants.</p>
                            </div>
                            <div className="relative">
                                <Search className="w-3.5 h-3.5 text-slate-400 absolute left-3 top-2.5" />
                                <input
                                    type="text"
                                    placeholder="Filter permissions..."
                                    value={filterPermission}
                                    onChange={(e) => setFilterPermission(e.target.value)}
                                    className="pl-8 pr-3 py-1.5 text-xs border border-slate-200 dark:border-slate-700 rounded-lg bg-slate-50 dark:bg-slate-900 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                                />
                            </div>
                        </div>

                        <div className="flex flex-wrap gap-1.5 pt-2">
                            {filteredEffective.length === 0 ? (
                                <p className="text-slate-400 text-xs py-4 text-center w-full">No matching permissions.</p>
                            ) : (
                                filteredEffective.map((perm) => (
                                    <span
                                        key={perm}
                                        className="px-2 py-1 rounded-md text-[11px] font-mono bg-indigo-50 dark:bg-indigo-950/40 text-indigo-700 dark:text-indigo-300 border border-indigo-200/60 dark:border-indigo-800"
                                    >
                                        {perm}
                                    </span>
                                ))
                            )}
                        </div>
                    </div>
                </div>
            )}

            {/* TAB 3: Security */}
            {activeTab === 'security' && (
                <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm space-y-4 text-xs">
                    <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Security Credentials</h3>
                    <div className="space-y-3 pt-2">
                        <div className="flex items-center justify-between p-3.5 bg-slate-50/60 dark:bg-slate-900/40 rounded-xl border border-slate-200/80 dark:border-slate-800">
                            <div>
                                <p className="font-semibold text-slate-800 dark:text-slate-200">Account Access</p>
                                <p className="text-[11px] text-slate-500">Allow or block login attempts for this user.</p>
                            </div>
                            <button
                                onClick={handleToggleEnable}
                                className={`px-3 py-1.5 rounded-lg font-semibold text-xs transition ${
                                    user.enabled
                                        ? 'bg-red-50 text-red-700 hover:bg-red-100 border border-red-200'
                                        : 'bg-emerald-50 text-emerald-700 hover:bg-emerald-100 border border-emerald-200'
                                }`}
                            >
                                {user.enabled ? 'Disable Account' : 'Enable Account'}
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {/* TAB 4: Linked Accounts (Social Accounts) */}
            {activeTab === 'linked' && (
                <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm space-y-4 text-xs">
                    <div>
                        <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Federated Identity Providers</h3>
                        <p className="text-slate-500">Social and enterprise identities linked to this account for SSO sign-in.</p>
                    </div>

                    {socialAccounts.length === 0 ? (
                        <div className="h-28 flex flex-col items-center justify-center text-slate-400 space-y-1 py-6">
                            <Globe className="w-6 h-6 stroke-1 text-slate-300 dark:text-slate-600" />
                            <p className="text-xs">No external identities linked to this user.</p>
                        </div>
                    ) : (
                        <div className="divide-y divide-slate-100 dark:divide-slate-800 pt-1">
                            {socialAccounts.map((account) => (
                                <div key={account.uuid || account.provider} className="py-3.5 first:pt-1 last:pb-1 flex items-center justify-between">
                                    <div className="flex items-center space-x-3.5">
                                        <div className="w-11 h-11 rounded-xl bg-slate-50 dark:bg-slate-900 border border-slate-200 dark:border-slate-800 flex items-center justify-center shrink-0 shadow-2xs">
                                            {account.provider?.toLowerCase() === 'google' && (
                                                <svg className="w-5 h-5" viewBox="0 0 24 24">
                                                    <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
                                                    <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
                                                    <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.06H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.94l2.85-2.22.81-.63z"/>
                                                    <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.06l3.66 2.84c.87-2.6 3.3-4.52 6.16-4.52z"/>
                                                </svg>
                                            )}
                                            {account.provider?.toLowerCase() === 'github' && (
                                                <svg className="w-5 h-5 fill-current text-slate-800 dark:text-slate-100" viewBox="0 0 24 24">
                                                    <path fillRule="evenodd" clipRule="evenodd" d="M12 2C6.477 2 2 6.484 2 12.017c0 4.425 2.865 8.18 6.839 9.504.5.092.682-.217.682-.483 0-.237-.008-.868-.013-1.703-2.782.605-3.369-1.343-3.369-1.343-.454-1.158-1.11-1.466-1.11-1.466-.908-.62.069-.608.069-.608 1.003.07 1.53 1.032 1.53 1.032.892 1.53 2.341 1.088 2.91.832.092-.647.35-1.088.636-1.338-2.22-.253-4.555-1.113-4.555-4.951 0-1.093.39-1.988 1.029-2.688-.103-.253-.446-1.272.098-2.65 0 0 .84-.27 2.75 1.026A9.564 9.564 0 0112 6.844c.85.004 1.705.115 2.504.337 1.909-1.296 2.747-1.027 2.747-1.027.546 1.379.202 2.398.1 2.651.64.7 1.028 1.595 1.028 2.688 0 3.848-2.339 4.695-4.566 4.943.359.309.678.92.678 1.855 0 1.338-.012 2.419-.012 2.747 0 .268.18.58.688.482A10.019 10.019 0 0022 12.017C22 6.484 17.522 2 12 2z"/>
                                                </svg>
                                            )}
                                            {account.provider?.toLowerCase() === 'facebook' && (
                                                <svg className="w-5 h-5" viewBox="0 0 24 24">
                                                    <path fill="#1877F2" d="M24 12.073c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.47h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.47h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z"/>
                                                </svg>
                                            )}
                                            {account.provider?.toLowerCase() === 'telegram' && (
                                                <svg className="w-5 h-5" viewBox="0 0 24 24">
                                                    <path fill="#2AABEE" d="M12 0C5.373 0 0 5.373 0 12s5.373 12 12 12 12-5.373 12-12S18.627 0 12 0zm5.894 8.221l-1.97 9.28c-.145.658-.537.818-1.084.508l-3-2.21-1.446 1.394c-.16.16-.295.295-.605.295l.213-3.053 5.56-5.023c.242-.213-.054-.333-.373-.121l-6.871 4.326-2.962-.924c-.643-.204-.657-.643.136-.953l11.57-4.458c.538-.196 1.006.128.832.943z"/>
                                                </svg>
                                            )}
                                            {!['google', 'github', 'facebook', 'telegram'].includes(account.provider?.toLowerCase()) && (
                                                <Globe className="w-5 h-5 text-indigo-600" />
                                            )}
                                        </div>
                                        <div>
                                            <div className="flex items-center space-x-2">
                                                <h4 className="font-semibold text-slate-800 dark:text-slate-200 capitalize">
                                                    {account.provider}
                                                </h4>
                                                <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200 dark:bg-emerald-950/60 dark:text-emerald-300 dark:border-emerald-800">
                                                    <CheckCircle2 className="w-3 h-3 mr-1 text-emerald-500" /> Linked
                                                </span>
                                            </div>
                                            <p className="text-xs text-slate-400 mt-0.5">
                                                {account.email || account.username || account.displayName || 'Connected'}
                                                {account.linkedAt && ` · Linked on ${new Date(account.linkedAt).toLocaleDateString()}`}
                                            </p>
                                        </div>
                                    </div>

                                    <button
                                        type="button"
                                        onClick={() => handleUnlinkSocial(account.provider)}
                                        className="px-3 py-1.5 border border-slate-200 dark:border-slate-700 text-red-600 hover:bg-red-50 dark:hover:bg-red-950/40 rounded-xl text-xs font-semibold transition"
                                    >
                                        Unlink
                                    </button>
                                </div>
                            ))}
                        </div>
                    )}
                </div>
            )}

            {/* TAB 5: Active Sessions */}
            {activeTab === 'sessions' && (
                <div className="space-y-4">
                    <div className="flex items-center justify-between">
                        <div>
                            <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Active User Sessions</h3>
                            <p className="text-xs text-slate-400">Current live sessions for this user across devices and browsers.</p>
                        </div>
                        {userSessions.length > 0 && (
                            <button
                                onClick={async () => {
                                    if (!confirm('Terminate all active sessions for this user? The user will be signed out from all devices.')) return;
                                    try {
                                        await axios.delete(`/api/v1/users/${id}/sessions`);
                                        setUserSessions([]);
                                    } catch (err) {
                                        alert('Failed to terminate all sessions');
                                    }
                                }}
                                className="px-3 py-1.5 text-xs font-semibold rounded-xl bg-red-50 text-red-600 hover:bg-red-100 dark:bg-red-950/60 dark:text-red-300 transition"
                            >
                                Terminate All Sessions
                            </button>
                        )}
                    </div>

                    {userSessions.length === 0 ? (
                        <div className="p-8 text-center text-xs text-slate-400 bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800">
                            No active sessions found for this user.
                        </div>
                    ) : (
                        <div className="space-y-3">
                            {userSessions.map((s) => (
                                <div key={s.id} className="p-4 bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 flex items-center justify-between shadow-xs">
                                    <div className="flex items-center space-x-3">
                                        <div className="w-10 h-10 rounded-xl bg-indigo-50 text-indigo-600 dark:bg-indigo-950 dark:text-indigo-400 flex items-center justify-center shrink-0">
                                            {s.deviceType === 'mobile' ? <Smartphone className="w-5 h-5" /> : <Monitor className="w-5 h-5" />}
                                        </div>
                                        <div>
                                            <p className="text-xs font-semibold text-slate-800 dark:text-slate-200">{s.browser} · {s.os}</p>
                                            <p className="text-[11px] text-slate-400">{s.ip} · {s.location} · {s.lastActivity}</p>
                                        </div>
                                    </div>
                                    <button
                                        onClick={() => handleTerminateUserSession(s.id)}
                                        className="px-2.5 py-1 text-xs font-semibold rounded-lg bg-red-50 text-red-600 hover:bg-red-100 dark:bg-red-950/60 dark:text-red-300 transition"
                                    >
                                        Revoke
                                    </button>
                                </div>
                            ))}
                        </div>
                    )}
                </div>
            )}

            {/* MODAL: Assign Role */}
            {assignRoleModal && (
                <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
                    <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 max-w-sm w-full p-6 shadow-2xl space-y-4">
                        <div className="flex items-center justify-between border-b pb-3 border-slate-100 dark:border-slate-800">
                            <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Assign Role</h3>
                            <button onClick={() => setAssignRoleModal(false)}><X className="w-4 h-4 text-slate-400" /></button>
                        </div>
                        <form onSubmit={handleAssignRole} className="space-y-4 text-xs">
                            <div>
                                <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">Select Role</label>
                                <select
                                    value={selectedRoleUuid}
                                    onChange={(e) => setSelectedRoleUuid(e.target.value)}
                                    className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-900"
                                    required
                                >
                                    <option value="">-- Choose a Role --</option>
                                    {allRoles.map(r => (
                                        <option key={r.uuid} value={r.uuid}>{r.name}</option>
                                    ))}
                                </select>
                            </div>
                            <div className="flex justify-end gap-2 pt-2">
                                <button type="button" onClick={() => setAssignRoleModal(false)} className="px-3 py-1.5 border rounded-lg">Cancel</button>
                                <button type="submit" className="px-4 py-1.5 bg-indigo-600 text-white rounded-lg font-semibold">Assign</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {/* MODAL: Grant Permission */}
            {grantPermModal && (
                <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
                    <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 max-w-sm w-full p-6 shadow-2xl space-y-4">
                        <div className="flex items-center justify-between border-b pb-3 border-slate-100 dark:border-slate-800">
                            <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Grant Direct Permission</h3>
                            <button onClick={() => setGrantPermModal(false)}><X className="w-4 h-4 text-slate-400" /></button>
                        </div>
                        <form onSubmit={handleGrantPermission} className="space-y-4 text-xs">
                            <div>
                                <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">Select Permission</label>
                                <select
                                    value={selectedPermUuid}
                                    onChange={(e) => setSelectedPermUuid(e.target.value)}
                                    className="w-full px-3 py-2 rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-900"
                                    required
                                >
                                    <option value="">-- Choose a Permission --</option>
                                    {allPermissions.map(p => (
                                        <option key={p.uuid} value={p.uuid}>{p.name} ({p.resource}:{p.action})</option>
                                    ))}
                                </select>
                            </div>
                            <div className="flex justify-end gap-2 pt-2">
                                <button type="button" onClick={() => setGrantPermModal(false)} className="px-3 py-1.5 border rounded-lg">Cancel</button>
                                <button type="submit" className="px-4 py-1.5 bg-indigo-600 text-white rounded-lg font-semibold">Grant</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {/* MODAL: Temporary Password Display */}
            {tempPasswordModal.open && (
                <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
                    <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4">
                        <div className="flex items-center space-x-3">
                            <div className="w-10 h-10 rounded-xl bg-emerald-50 dark:bg-emerald-950/50 border border-emerald-200 dark:border-emerald-800 flex items-center justify-center text-emerald-600 dark:text-emerald-400 shrink-0">
                                <CheckCircle2 className="w-5 h-5" />
                            </div>
                            <div>
                                <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Password Reset Successful</h3>
                                <p className="text-xs text-slate-500">Notice sent to {tempPasswordModal.email}</p>
                            </div>
                        </div>

                        <p className="text-xs text-slate-600 dark:text-slate-400">
                            A temporary password has been emailed to the user. You can also copy it below to provide it directly:
                        </p>

                        <div className="p-3 bg-slate-50 dark:bg-slate-950 border border-slate-200 dark:border-slate-800 rounded-xl flex items-center justify-between">
                            <span className="font-mono text-sm font-semibold text-slate-800 dark:text-slate-200">
                                {tempPasswordModal.tempPassword}
                            </span>
                            <button
                                onClick={() => {
                                    navigator.clipboard.writeText(tempPasswordModal.tempPassword);
                                    setCopiedTemp(true);
                                    setTimeout(() => setCopiedTemp(false), 2000);
                                }}
                                className="px-2.5 py-1 text-xs font-semibold rounded-lg bg-indigo-50 text-indigo-600 hover:bg-indigo-100 dark:bg-indigo-950/60 dark:text-indigo-300 transition"
                            >
                                {copiedTemp ? 'Copied!' : 'Copy'}
                            </button>
                        </div>

                        <button
                            onClick={() => setTempPasswordModal({ open: false, email: '', tempPassword: '' })}
                            className="w-full py-2 bg-slate-100 hover:bg-slate-200 dark:bg-slate-800 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 text-xs font-semibold rounded-xl transition"
                        >
                            Done
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
}