import React, { useState } from 'react';
import { Outlet, Link, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import {
    LayoutGrid, User, Lock, Link as LinkIcon, Smartphone, Clock,
    LayoutDashboard, Users, Shield, Key, AppWindow, FileText,
    Search, Sun, Moon, LogOut, ChevronRight
} from 'lucide-react';
import logoImg from '../assets/logo.png';

export default function MainLayout({ user = { name: "System Administrator", email: "admin@istad.edu.kh", role: "ADMIN" } }) {
    const { t, i18n } = useTranslation();
    const location = useLocation();
    const [darkMode, setDarkMode] = useState(false);

    // Determine if the current user has ADMIN authority
    const userRoles = Array.isArray(user?.roles) ? user.roles : (user?.roles ? Array.from(user.roles) : []);
    const isAdmin = userRoles.some(r => r === 'ADMIN' || r === 'ROLE_ADMIN' || r?.name === 'ADMIN' || r?.name === 'ROLE_ADMIN');

    const toggleLanguage = () => {
        const nextLang = i18n.language === 'km' ? 'en' : 'km';
        i18n.changeLanguage(nextLang);
    };

    const toggleDarkMode = () => {
        setDarkMode(!darkMode);
        document.documentElement.classList.toggle('dark');
    };

    const accountNav = [
        { name: t('nav.overview', 'Overview'), path: '/account/overview', icon: LayoutGrid },
        { name: t('nav.profile', 'Profile'), path: '/account/profile', icon: User },
        { name: t('nav.security', 'Security & Password'), path: '/account/security', icon: Lock },
        { name: t('nav.linkedAccounts', 'Linked Accounts'), path: '/account/linked-accounts', icon: LinkIcon },
        { name: t('nav.sessions', 'Active Sessions'), path: '/account/sessions', icon: Smartphone },
        { name: t('nav.activity', 'Account Activity'), path: '/account/activity', icon: Clock },
    ];

    const adminNav = [
        { name: t('nav.adminOverview', 'Overview'), path: '/admin/overview', icon: LayoutDashboard },
        { name: t('nav.users', 'Users'), path: '/admin/users', icon: Users },
        { name: t('nav.roles', 'Roles'), path: '/admin/roles', icon: Shield },
        { name: t('nav.permissions', 'Permissions'), path: '/admin/permissions', icon: Key },
        { name: t('nav.applications', 'Applications'), path: '/admin/clients', icon: AppWindow },
        { name: t('nav.sessions', 'Active Sessions'), path: '/admin/sessions', icon: Smartphone },
        { name: t('nav.securityPolicy', 'Security Policy'), path: '/admin/security', icon: Lock },
        { name: t('nav.auditLog', 'Security Audits'), path: '/admin/audit', icon: FileText },
    ];

    const isActive = (path) => location.pathname === path || (path !== '/admin/clients' && location.pathname.startsWith(path + '/'));

    return (
        <div className="flex h-screen bg-slate-50 dark:bg-slate-900 overflow-hidden">
            {/* Sidebar */}
            <aside className="w-64 border-r border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-950 flex flex-col justify-between shrink-0">
                <div className="overflow-y-auto">
                    {/* Header with ISTAD logo */}
                    <div className="h-16 flex items-center px-6 border-b border-slate-100 dark:border-slate-800 space-x-3">
                        <img src={logoImg} alt="ISTAD Logo" className="h-9 w-auto object-contain" />
                        <span className="font-bold text-slate-800 dark:text-slate-100 text-sm tracking-tight">
                            ISTAD <span className="font-normal text-slate-500">| IAM</span>
                        </span>
                    </div>

                    {/* Navigation Groups */}
                    <div className="p-4 space-y-6">
                        {/* 1. My Account (Available to ALL authenticated users) */}
                        <div>
                            <p className="px-3 text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">
                                {t('nav.myAccount', 'My Account')}
                            </p>
                            <nav className="space-y-1">
                                {accountNav.map((item) => {
                                    const Icon = item.icon;
                                    const active = isActive(item.path);
                                    return (
                                        <Link
                                            key={item.path}
                                            to={item.path}
                                            className={`flex items-center px-3 py-2 text-sm font-medium rounded-lg transition ${
                                                active
                                                    ? 'bg-indigo-50 text-indigo-700 dark:bg-indigo-950/50 dark:text-indigo-400 border-l-4 border-indigo-600'
                                                    : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
                                            }`}
                                        >
                                            <Icon className="w-4 h-4 mr-3" />
                                            {item.name}
                                        </Link>
                                    );
                                })}
                            </nav>
                        </div>

                        {/* 2. Administration (Strictly rendered ONLY for Admin users) */}
                        {isAdmin && (
                            <div>
                                <p className="px-3 text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">
                                    {t('nav.administration', 'Administration')}
                                </p>
                                <nav className="space-y-1">
                                    {adminNav.map((item) => {
                                        const Icon = item.icon;
                                        const active = isActive(item.path);
                                        return (
                                            <Link
                                                key={item.path}
                                                to={item.path}
                                                className={`flex items-center px-3 py-2 text-sm font-medium rounded-lg transition ${
                                                    active
                                                        ? 'bg-indigo-50 text-indigo-700 dark:bg-indigo-950/50 dark:text-indigo-400 border-l-4 border-indigo-600'
                                                        : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
                                                }`}
                                            >
                                                <Icon className="w-4 h-4 mr-3" />
                                                {item.name}
                                            </Link>
                                        );
                                    })}
                                </nav>
                            </div>
                        )}
                    </div>
                </div>

                {/* Bottom Profile Card */}
                <div className="p-4 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between">
                    <div className="flex items-center space-x-3 overflow-hidden">
                        {user?.pictureUrl ? (
                            <img src={user.pictureUrl} alt="Profile" referrerPolicy="no-referrer" className="w-9 h-9 rounded-full object-cover border border-slate-200 shrink-0" />
                            // <img src={user.pictureUrl} alt="Profile" className="w-9 h-9 rounded-full object-cover border border-slate-200 shrink-0" />
                        ) : (
                            <div className="w-9 h-9 rounded-full bg-indigo-100 text-indigo-700 font-bold flex items-center justify-center text-xs shrink-0">
                                {user?.name ? user.name.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase() : 'SA'}
                            </div>
                        )}
                        <div className="truncate">
                            <p className="text-xs font-semibold text-slate-800 dark:text-slate-200 truncate">{user?.name || "System Administrator"}</p>
                            <p className="text-[11px] text-slate-500 truncate">{user?.email || "admin@istad.edu.kh"}</p>
                        </div>
                    </div>
                    <a
                        href="/logout"
                        className="p-1.5 text-slate-400 hover:text-red-600 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 transition shrink-0"
                        title={t('app.signOut', 'Sign out')}
                    >
                        <LogOut className="w-4 h-4" />
                    </a>
                </div>
            </aside>

            {/* Main Content Area */}
            <div className="flex-1 flex flex-col overflow-hidden">
                {/* Top Navbar */}
                <header className="h-16 bg-white dark:bg-slate-950 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between px-8 shrink-0">
                    <div className="flex items-center text-sm text-slate-500 dark:text-slate-400 space-x-2">
                        <span>{location.pathname.startsWith('/admin') ? t('nav.administration', 'Administration') : t('nav.myAccount', 'My Account')}</span>
                        <ChevronRight className="w-4 h-4" />
                        <span className="font-semibold text-slate-800 dark:text-slate-100 capitalize">
                            {location.pathname.split('/').filter(Boolean).pop()?.replace('-', ' ')}
                        </span>
                    </div>

                    <div className="flex items-center space-x-3">
                        <div className="relative">
                            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
                            <input
                                type="text"
                                placeholder={t('app.search', 'Search or jump to...')}
                                className="pl-9 pr-8 py-1.5 bg-slate-50 dark:bg-slate-900 border border-slate-200 dark:border-slate-700 rounded-lg text-xs w-60 focus:outline-none focus:ring-2 focus:ring-indigo-500"
                            />
                            <span className="absolute right-2.5 top-2 text-[10px] text-slate-400 border border-slate-200 px-1 rounded">⌘K</span>
                        </div>

                        {/* Language Switcher */}
                        <button
                            onClick={toggleLanguage}
                            className="px-2.5 py-1.5 border border-slate-200 dark:border-slate-700 rounded-lg text-xs font-semibold text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
                        >
                            {i18n.language === 'km' ? 'ខ្មែរ' : 'EN'}
                        </button>

                        {/* Dark Mode Toggle */}
                        <button
                            onClick={toggleDarkMode}
                            className="p-2 border border-slate-200 dark:border-slate-700 rounded-lg text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
                        >
                            {darkMode ? <Sun className="w-4 h-4 text-amber-500" /> : <Moon className="w-4 h-4" />}
                        </button>
                    </div>
                </header>

                {/* Page Content Viewport */}
                <main className="flex-1 overflow-y-auto p-8 bg-slate-50 dark:bg-slate-900">
                    <Outlet />
                </main>
            </div>
        </div>
    );
}