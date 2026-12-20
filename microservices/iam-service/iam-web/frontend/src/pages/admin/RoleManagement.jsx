import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Shield, Plus, Trash2, CheckCircle2 } from 'lucide-react';
import axios from 'axios';

export default function RoleManagement() {
    const { t } = useTranslation();
    const [roles, setRoles] = useState([]);
    const [name, setName] = useState('');
    const [description, setDescription] = useState('');
    const [showModal, setShowModal] = useState(false);

    const loadRoles = () => {
        axios.get('/api/v1/roles')
            .then(res => setRoles(res.data || []))
            .catch(() => {});
    };

    useEffect(() => {
        loadRoles();
    }, []);

    const handleCreate = async (e) => {
        e.preventDefault();
        try {
            await axios.post('/api/v1/roles', { name, description });
            setName('');
            setDescription('');
            setShowModal(false);
            loadRoles();
        } catch (err) {
            alert('Failed to create role: ' + (err.response?.data?.detail || err.message));
        }
    };

    const handleDelete = async (uuid, roleName) => {
        if (!confirm(`Delete role "${roleName}"?`)) return;
        try {
            await axios.delete(`/api/v1/roles/${uuid}`);
            loadRoles();
        } catch (err) {
            alert('Cannot delete: ' + (err.response?.data?.detail || err.message));
        }
    };

    return (
        <div className="max-w-5xl mx-auto space-y-6">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                        {t('nav.roles', 'Role management')}
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        Define role profiles and view permissions bundled with each role.
                    </p>
                </div>
                <button
                    onClick={() => setShowModal(true)}
                    className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl shadow transition flex items-center space-x-1.5 self-start"
                >
                    <Plus className="w-3.5 h-3.5" />
                    <span>Create role</span>
                </button>
            </div>

            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm overflow-hidden">
                <table className="w-full text-left border-collapse text-xs">
                    <thead>
                    <tr className="border-b border-slate-100 dark:border-slate-800 text-slate-400 font-semibold uppercase tracking-wider bg-slate-50/50 dark:bg-slate-900/50">
                        <th className="py-3 px-5">Role Name</th>
                        <th className="py-3 px-4">Description</th>
                        <th className="py-3 px-4">Type</th>
                        <th className="py-3 px-4">Assigned Permissions</th>
                        <th className="py-3 px-4 text-right">Actions</th>
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                    {roles.map((r) => (
                        <tr key={r.uuid} className="hover:bg-slate-50/80 dark:hover:bg-slate-900/50 transition">
                            <td className="py-4 px-5 font-bold text-slate-800 dark:text-slate-200 flex items-center space-x-2">
                                <Shield className="w-4 h-4 text-indigo-600" />
                                <span>{r.name}</span>
                            </td>
                            <td className="py-4 px-4 text-slate-500">{r.description || '—'}</td>
                            <td className="py-4 px-4">
                                <span className={`px-2 py-0.5 rounded-full text-[10px] font-semibold ${
                                    r.isSystem
                                        ? 'bg-amber-50 text-amber-700 border border-amber-200'
                                        : 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                                }`}>
                                    {r.isSystem ? 'System Standard' : 'Custom'}
                                </span>
                            </td>
                            <td className="py-4 px-4">
                                <div className="flex flex-wrap gap-1 max-w-xs">
                                    {r.permissions && r.permissions.length > 0 ? (
                                        r.permissions.map(p => (
                                            <span key={p} className="px-1.5 py-0.5 bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300 rounded text-[10px]">
                                                {p}
                                            </span>
                                        ))
                                    ) : (
                                        <span className="text-slate-400">No permissions</span>
                                    )}
                                </div>
                            </td>
                            <td className="py-4 px-4 text-right">
                                {!r.isSystem && (
                                    <button
                                        onClick={() => handleDelete(r.uuid, r.name)}
                                        className="text-red-500 hover:text-red-700 p-1.5 hover:bg-red-50 rounded-lg transition"
                                    >
                                        <Trash2 className="w-4 h-4" />
                                    </button>
                                )}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>

            {/* Modal */}
            {showModal && (
                <div className="fixed inset-0 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4 z-50">
                    <form onSubmit={handleCreate} className="bg-white dark:bg-slate-950 rounded-2xl p-6 max-w-md w-full border border-slate-200 dark:border-slate-800 space-y-4 shadow-xl">
                        <h2 className="text-base font-bold text-slate-800 dark:text-slate-100">Create new role</h2>
                        <div>
                            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">Role Name</label>
                            <input
                                type="text"
                                required
                                placeholder="e.g. INSTRUCTOR"
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                            />
                        </div>
                        <div>
                            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">Description</label>
                            <textarea
                                placeholder="Describe access privileges..."
                                value={description}
                                onChange={(e) => setDescription(e.target.value)}
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                            />
                        </div>
                        <div className="flex justify-end space-x-3 pt-2">
                            <button
                                type="button"
                                onClick={() => setShowModal(false)}
                                className="px-4 py-2 text-xs font-semibold border rounded-lg hover:bg-slate-50 dark:hover:bg-slate-900"
                            >
                                Cancel
                            </button>
                            <button
                                type="submit"
                                className="px-5 py-2 text-xs font-semibold bg-indigo-600 text-white rounded-lg hover:bg-indigo-700"
                            >
                                Create
                            </button>
                        </div>
                    </form>
                </div>
            )}
        </div>
    );
}