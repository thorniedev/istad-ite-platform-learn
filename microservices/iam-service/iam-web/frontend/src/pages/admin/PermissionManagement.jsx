import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Key, Plus, Trash2, Lock } from 'lucide-react';
import axios from 'axios';

export default function PermissionManagement() {
    const { t } = useTranslation();
    const [permissions, setPermissions] = useState([]);
    const [resource, setResource] = useState('');
    const [action, setAction] = useState('');
    const [description, setDescription] = useState('');
    const [showModal, setShowModal] = useState(false);

    const loadPermissions = () => {
        axios.get('/api/v1/permissions')
            .then(res => setPermissions(res.data || []))
            .catch(() => {});
    };

    useEffect(() => {
        loadPermissions();
    }, []);

    const handleCreate = async (e) => {
        e.preventDefault();
        try {
            await axios.post('/api/v1/permissions', { resource, action, description });
            setResource('');
            setAction('');
            setDescription('');
            setShowModal(false);
            loadPermissions();
        } catch (err) {
            alert('Failed to create permission: ' + (err.response?.data?.detail || err.message));
        }
    };

    const handleDelete = async (uuid, name) => {
        if (!confirm(`Delete permission "${name}"?`)) return;
        try {
            await axios.delete(`/api/v1/permissions/${uuid}`);
            loadPermissions();
        } catch (err) {
            alert('Cannot delete: ' + (err.response?.data?.detail || err.message));
        }
    };

    return (
        <div className="max-w-5xl mx-auto space-y-6">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                        {t('nav.permissions', 'Permission management')}
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        Resource-based access definitions. Standard system permissions are protected and cannot be deleted.
                    </p>
                </div>
                <button
                    onClick={() => setShowModal(true)}
                    className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl shadow transition flex items-center space-x-1.5 self-start"
                >
                    <Plus className="w-3.5 h-3.5" />
                    <span>Create permission</span>
                </button>
            </div>

            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm overflow-hidden">
                <table className="w-full text-left border-collapse text-xs">
                    <thead>
                    <tr className="border-b border-slate-100 dark:border-slate-800 text-slate-400 font-semibold uppercase tracking-wider bg-slate-50/50 dark:bg-slate-900/50">
                        <th className="py-3 px-5">Permission</th>
                        <th className="py-3 px-4">Resource</th>
                        <th className="py-3 px-4">Action</th>
                        <th className="py-3 px-4">Description</th>
                        <th className="py-3 px-4">Standard</th>
                        <th className="py-3 px-4 text-right">Actions</th>
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                    {permissions.map((p) => (
                        <tr key={p.uuid} className="hover:bg-slate-50/80 dark:hover:bg-slate-900/50 transition">
                            <td className="py-3.5 px-5 font-mono font-bold text-slate-800 dark:text-slate-200 flex items-center space-x-2">
                                <Key className="w-3.5 h-3.5 text-indigo-600" />
                                <span>{p.name}</span>
                            </td>
                            <td className="py-3.5 px-4 font-mono text-slate-600 dark:text-slate-300">{p.resource}</td>
                            <td className="py-3.5 px-4 font-mono text-slate-600 dark:text-slate-300">{p.action}</td>
                            <td className="py-3.5 px-4 text-slate-500 max-w-xs truncate">{p.description || '—'}</td>
                            <td className="py-3.5 px-4">
                                {p.isSystem ? (
                                    <span className="inline-flex items-center px-2 py-0.5 rounded-full text-[10px] font-semibold bg-amber-50 text-amber-700 border border-amber-200">
                                        <Lock className="w-3 h-3 mr-1" /> System Standard
                                    </span>
                                ) : (
                                    <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-slate-100 text-slate-600">
                                        Custom
                                    </span>
                                )}
                            </td>
                            <td className="py-3.5 px-4 text-right">
                                {!p.isSystem && (
                                    <button
                                        onClick={() => handleDelete(p.uuid, p.name)}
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
                        <h2 className="text-base font-bold text-slate-800 dark:text-slate-100">Create new permission</h2>
                        <div className="grid grid-cols-2 gap-3">
                            <div>
                                <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">Resource</label>
                                <input
                                    type="text"
                                    required
                                    placeholder="e.g. course"
                                    value={resource}
                                    onChange={(e) => setResource(e.target.value)}
                                    className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                                />
                            </div>
                            <div>
                                <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">Action</label>
                                <input
                                    type="text"
                                    required
                                    placeholder="e.g. publish"
                                    value={action}
                                    onChange={(e) => setAction(e.target.value)}
                                    className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                                />
                            </div>
                        </div>
                        <div>
                            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">Description</label>
                            <textarea
                                placeholder="Describe what this permission permits..."
                                value={description}
                                onChange={(e) => setDescription(e.target.value)}
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                            />
                        </div>
                        <div className="flex justify-end space-x-3 pt-2">
                            <button
                                type="button"
                                onClick={() => setShowModal(false)}
                                className="px-4 py-2 text-xs font-semibold border rounded-lg hover:bg-slate-50"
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