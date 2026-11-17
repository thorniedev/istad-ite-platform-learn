import React, { useState } from 'react';
import {
    Shield, Key, Plus, X, Search, MoreVertical,
    CheckCircle2, AlertTriangle, Lock, User
} from 'lucide-react';

export default function UserDetail() {
    const [activeTab, setActiveTab] = useState('roles');
    const [filterPermission, setFilterPermission] = useState('');

    const [user] = useState({
        uuid: '7d6231b6-124d-48ef-9d28-f2d2fd8ea558',
        name: 'Gamma Tester',
        username: 'e2e.gamma.095621',
        email: 'e2e.gamma095621@istad.local',
        initials: 'GT',
        status: 'Active',
        warningBadge: 'Must change password',
        lastSignIn: '—',
        createdAt: '13 Nov 2026',
        roles: [{ id: 1, name: 'STUDENT', expiry: 'No expiry' }],
        directPermissions: []
    });

    return (
        <div className="max-w-5xl mx-auto space-y-6">
            {/* User Profile Summary Card */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
                <div className="flex items-center justify-between pb-6 border-b border-slate-100 dark:border-slate-800">
                    <div className="flex items-center space-x-4">
                        <div className="w-14 h-14 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-200 font-bold flex items-center justify-center text-lg">
                            {user.initials}
                        </div>
                        <div>
                            <div className="flex items-center space-x-2">
                                <h1 className="text-xl font-bold text-slate-800 dark:text-slate-100">{user.name}</h1>
                                <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[11px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200">
                  <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 mr-1.5"></span>
                                    {user.status}
                </span>
                                {user.warningBadge && (
                                    <span className="px-2 py-0.5 rounded-full text-[11px] font-medium bg-amber-50 text-amber-700 border border-amber-200">
                    {user.warningBadge}
                  </span>
                                )}
                            </div>
                            <p className="text-xs text-slate-500 mt-1">
                                @{user.username} · {user.email}
                            </p>
                        </div>
                    </div>

                    <button className="flex items-center space-x-1 px-3 py-1.5 border border-slate-200 dark:border-slate-700 rounded-lg text-xs font-semibold text-slate-700 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-slate-800">
                        <span>Manage</span>
                        <MoreVertical className="w-3.5 h-3.5" />
                    </button>
                </div>

                {/* Stat Grid */}
                <div className="grid grid-cols-3 divide-x divide-slate-100 dark:divide-slate-800 pt-5 text-center sm:text-left">
                    <div className="px-4">
                        <p className="text-xs text-slate-400 font-medium">Last sign-in</p>
                        <p className="text-sm font-semibold text-slate-700 dark:text-slate-200 mt-1">{user.lastSignIn}</p>
                    </div>
                    <div className="px-4">
                        <p className="text-xs text-slate-400 font-medium">Created</p>
                        <p className="text-sm font-semibold text-slate-700 dark:text-slate-200 mt-1">{user.createdAt}</p>
                    </div>
                    <div className="px-4">
                        <p className="text-xs text-slate-400 font-medium">Roles</p>
                        <p className="text-sm font-semibold text-slate-700 dark:text-slate-200 mt-1">
                            {user.roles.length} <span className="text-xs font-normal text-slate-400">({user.roles.map(r => r.name).join(', ')})</span>
                        </p>
                    </div>
                </div>
            </div>

            {/* Navigation Tabs */}
            <div className="border-b border-slate-200 dark:border-slate-800 flex space-x-6 text-sm">
                {['profile', 'roles', 'security', 'linked'].map((tab) => (
                    <button
                        key={tab}
                        onClick={() => setActiveTab(tab)}
                        className={`pb-3 capitalize font-semibold transition ${
                            activeTab === tab
                                ? 'text-indigo-600 border-b-2 border-indigo-600'
                                : 'text-slate-500 hover:text-slate-800 dark:text-slate-400'
                        }`}
                    >
                        {tab === 'roles' ? 'Roles & permissions' : tab.replace('-', ' ')}
                    </button>
                ))}
            </div>

            {/* Roles & Permissions Tab Content */}
            {activeTab === 'roles' && (
                <div className="space-y-6">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        {/* Roles Card */}
                        <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm flex flex-col justify-between">
                            <div>
                                <div className="flex items-center justify-between mb-4">
                                    <div>
                                        <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Roles</h3>
                                        <p className="text-xs text-slate-500">Each role gives a set of permissions.</p>
                                    </div>
                                    <button className="flex items-center space-x-1 px-3 py-1.5 border border-slate-200 dark:border-slate-700 rounded-lg text-xs font-semibold text-indigo-600 hover:bg-indigo-50 dark:hover:bg-slate-800">
                                        <Plus className="w-3.5 h-3.5" />
                                        <span>Assign</span>
                                    </button>
                                </div>

                                <div className="space-y-2 mt-4">
                                    {user.roles.map((role) => (
                                        <div
                                            key={role.id}
                                            className="flex items-center justify-between p-3 rounded-xl border border-slate-200 dark:border-slate-800 bg-slate-50/50 dark:bg-slate-900/50"
                                        >
                                            <div className="flex items-center space-x-3">
                                                <Shield className="w-4 h-4 text-indigo-600" />
                                                <div>
                                                    <p className="text-xs font-bold text-slate-800 dark:text-slate-200">{role.name}</p>
                                                    <p className="text-[11px] text-slate-400">{role.expiry}</p>
                                                </div>
                                            </div>
                                            <button className="text-slate-400 hover:text-red-500 p-1">
                                                <X className="w-4 h-4" />
                                            </button>
                                        </div>
                                    ))}
                                </div>
                            </div>
                        </div>

                        {/* Direct Permissions Card */}
                        <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm flex flex-col justify-between">
                            <div>
                                <div className="flex items-center justify-between mb-4">
                                    <div>
                                        <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Direct permissions</h3>
                                        <p className="text-xs text-slate-500">Given to this user only, outside their roles.</p>
                                    </div>
                                    <button className="flex items-center space-x-1 px-3 py-1.5 border border-slate-200 dark:border-slate-700 rounded-lg text-xs font-semibold text-indigo-600 hover:bg-indigo-50 dark:hover:bg-slate-800">
                                        <Plus className="w-3.5 h-3.5" />
                                        <span>Grant</span>
                                    </button>
                                </div>

                                {user.directPermissions.length === 0 ? (
                                    <div className="h-32 flex flex-col items-center justify-center text-slate-400 space-y-2">
                                        <Lock className="w-6 h-6 stroke-1" />
                                        <p className="text-xs">No direct permissions</p>
                                    </div>
                                ) : (
                                    <div className="space-y-2">
                                        {/* Direct permissions items */}
                                    </div>
                                )}
                            </div>
                        </div>
                    </div>

                    {/* Effective Permissions Filter Box */}
                    <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
                        <div className="flex items-center justify-between mb-4">
                            <div>
                                <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">Effective permissions (0)</h3>
                                <p className="text-xs text-slate-500">What the user can do now: roles, plus grants, minus denies.</p>
                            </div>
                            <div className="relative">
                                <Search className="w-3.5 h-3.5 text-slate-400 absolute left-3 top-2.5" />
                                <input
                                    type="text"
                                    placeholder="Filter..."
                                    value={filterPermission}
                                    onChange={(e) => setFilterPermission(e.target.value)}
                                    className="pl-8 pr-3 py-1 text-xs border border-slate-200 dark:border-slate-700 rounded-lg bg-slate-50 dark:bg-slate-900 focus:outline-none focus:ring-1 focus:ring-indigo-500"
                                />
                            </div>
                        </div>
                        <div className="text-slate-400 text-xs py-4 text-center">
                            —
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}