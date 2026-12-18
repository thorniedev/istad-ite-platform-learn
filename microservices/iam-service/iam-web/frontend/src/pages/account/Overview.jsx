import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
    Search, Camera, Key, Smartphone, Clock, Mail,
    ShieldCheck, ChevronRight, User, ExternalLink
} from 'lucide-react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

export default function Overview() {
    const { t } = useTranslation();
    const { user } = useAuth();
    const [searchQuery, setSearchQuery] = useState('');

    const displayName = user?.name || user?.username || 'User';
    const displayEmail = user?.email || '';
    const pictureUrl = user?.pictureUrl;
    const initials = (displayName || 'U').slice(0, 2).toUpperCase();

    const quickPills = [
        { label: 'My password', path: '/account/security' },
        { label: 'Devices', path: '/account/sessions' },
        { label: 'Password Manager', path: '/account/security' },
        { label: 'My Activity', path: '/account/activity' },
        { label: 'Email', path: '/account/profile' },
    ];

    return (
        <div className="max-w-4xl mx-auto space-y-10 py-4">
            {/* Hero Center */}
            <div className="flex flex-col items-center text-center space-y-4">
                {/* Avatar with Camera Badge */}
                <div className="relative group">
                    <div className="w-28 h-28 rounded-full border-4 border-indigo-400/40 p-1 bg-white dark:bg-slate-900 shadow-md">
                        {pictureUrl ? (
                            <img src={pictureUrl} alt={displayName} className="w-full h-full rounded-full object-cover" />
                        ) : (
                            <div className="w-full h-full rounded-full bg-indigo-100 dark:bg-indigo-950 text-indigo-700 dark:text-indigo-400 font-bold flex items-center justify-center text-3xl">
                                {initials}
                            </div>
                        )}
                    </div>
                    {/* Camera Edit Badge */}
                    <Link
                        to="/account/profile"
                        title="Change profile picture"
                        className="absolute bottom-1 right-1 p-2 bg-white dark:bg-slate-800 rounded-full border border-slate-200 dark:border-slate-700 shadow-sm text-slate-600 dark:text-slate-300 hover:bg-slate-50 transition"
                    >
                        <Camera className="w-4 h-4" />
                    </Link>
                </div>

                {/* Name & Email */}
                <div>
                    <h1 className="text-2xl sm:text-3xl font-bold text-slate-800 dark:text-slate-100 capitalize">
                        {displayName}
                    </h1>
                    <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                        {displayEmail}
                    </p>
                </div>

                {/* Search Bar */}
                <div className="w-full max-w-lg relative mt-2">
                    <Search className="w-4 h-4 text-slate-400 absolute left-4 top-3.5" />
                    <input
                        type="text"
                        placeholder="Search ISTAD Account"
                        value={searchQuery}
                        onChange={(e) => setSearchQuery(e.target.value)}
                        className="w-full pl-11 pr-4 py-3 bg-white dark:bg-slate-950 border border-slate-200 dark:border-slate-800 rounded-full text-sm shadow-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
                    />
                </div>

                {/* Quick Action Chips */}
                <div className="flex flex-wrap items-center justify-center gap-2 pt-2">
                    {quickPills.map((pill, i) => (
                        <Link
                            key={i}
                            to={pill.path}
                            className="px-4 py-1.5 bg-white dark:bg-slate-950 border border-slate-200 dark:border-slate-800 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-full text-xs font-medium text-slate-700 dark:text-slate-300 shadow-xs transition"
                        >
                            {pill.label}
                        </Link>
                    ))}
                </div>
            </div>

            {/* Feature Hub Cards */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6 pt-6">
                {/* Card 1: Privacy & Personalization */}
                <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm flex flex-col justify-between">
                    <div>
                        <div className="flex items-center space-x-3 mb-3">
                            <User className="w-5 h-5 text-indigo-600" />
                            <h2 className="text-base font-bold text-slate-800 dark:text-slate-100">Personal info</h2>
                        </div>
                        <p className="text-xs text-slate-500 dark:text-slate-400 leading-relaxed">
                            Manage your personal details, profile picture, display name, contact email, and phone number across the ISTAD platform.
                        </p>
                    </div>
                    <Link
                        to="/account/profile"
                        className="mt-6 flex items-center justify-between text-xs font-semibold text-indigo-600 hover:text-indigo-700 pt-4 border-t border-slate-100 dark:border-slate-800"
                    >
                        <span>Manage personal info</span>
                        <ChevronRight className="w-4 h-4" />
                    </Link>
                </div>

                {/* Card 2: Security & Sessions */}
                <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm flex flex-col justify-between">
                    <div>
                        <div className="flex items-center space-x-3 mb-3">
                            <ShieldCheck className="w-5 h-5 text-emerald-500" />
                            <h2 className="text-base font-bold text-slate-800 dark:text-slate-100">Security & Sessions</h2>
                        </div>
                        <p className="text-xs text-slate-500 dark:text-slate-400 leading-relaxed">
                            Keep your account secure with 2-step verification, monitor active browser sessions in Redis, and review recent login attempts.
                        </p>
                    </div>
                    <Link
                        to="/account/security"
                        className="mt-6 flex items-center justify-between text-xs font-semibold text-indigo-600 hover:text-indigo-700 pt-4 border-t border-slate-100 dark:border-slate-800"
                    >
                        <span>Manage security settings</span>
                        <ChevronRight className="w-4 h-4" />
                    </Link>
                </div>
            </div>
        </div>
    );
}