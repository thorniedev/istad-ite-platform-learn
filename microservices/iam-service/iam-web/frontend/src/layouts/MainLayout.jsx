import { useEffect, useState } from 'react';
import { Link, Outlet, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import {
    AppWindow, ChevronRight, Clock, FileText, Key, LayoutDashboard,
    LayoutGrid, Link as LinkIcon, Lock, LogOut, Menu, Moon, Shield,
    Smartphone, Sun, User, Users, X,
} from 'lucide-react';
import logoImg from '../assets/logo.png';
import Avatar from '../components/shared/Avatar';
import LanguageSwitcher from '../components/auth/LanguageSwitcher';
import { isAdminUser } from '../lib/api';

const THEME_KEY = 'istad-iam-theme';

function getInitialDarkMode() {
    const stored = localStorage.getItem(THEME_KEY);
    if (stored === 'dark') return true;
    if (stored === 'light') return false;
    return window.matchMedia?.('(prefers-color-scheme: dark)').matches ?? false;
}

export default function MainLayout({ user }) {
    const { t } = useTranslation();
    const [openPath, setOpenPath] = useState(null);
    const location = useLocation();
    const [darkMode, setDarkMode] = useState(getInitialDarkMode);
    const mobileOpen = openPath === location.pathname;
    const setMobileOpen = (open) => setOpenPath(open ? location.pathname : null);


    const isAdmin = isAdminUser(user);


    useEffect(() => {
        document.documentElement.classList.toggle('dark', darkMode);
        localStorage.setItem(THEME_KEY, darkMode ? 'dark' : 'light');
    }, [darkMode]);

    const accountNav = [
        { name: t('nav.overview', 'Overview'), path: '/account/overview', icon: LayoutGrid },
        { name: t('nav.profile', 'Profile'), path: '/account/profile', icon: User },
        { name: t('nav.security', 'Password & security'), path: '/account/security', icon: Lock },
        { name: t('nav.linkedAccounts', 'Linked accounts'), path: '/account/linked-accounts', icon: LinkIcon },
        { name: t('nav.sessions', 'Active sessions'), path: '/account/sessions', icon: Smartphone },
        { name: t('nav.activity', 'Account activity'), path: '/account/activity', icon: Clock },
    ];

    const adminNav = [
        { name: t('nav.adminOverview', 'Admin overview'), path: '/admin/overview', icon: LayoutDashboard },
        { name: t('nav.users', 'Users'), path: '/admin/users', icon: Users },
        { name: t('nav.roles', 'Roles'), path: '/admin/roles', icon: Shield },
        { name: t('nav.permissions', 'Permissions'), path: '/admin/permissions', icon: Key },
        { name: t('nav.applications', 'Applications'), path: '/admin/clients', icon: AppWindow },
        { name: t('nav.sessions', 'Active sessions'), path: '/admin/sessions', icon: Smartphone },
        { name: t('nav.securityPolicy', 'Security policy'), path: '/admin/security', icon: Lock },
        { name: t('nav.auditLog', 'Audit log'), path: '/admin/audit', icon: FileText },
    ];

    const allNav = [...accountNav, ...adminNav];
    const isActive = (path) => location.pathname === path || location.pathname.startsWith(`${path}/`);
    const activeItem = allNav.find((item) => isActive(item.path));
    const currentLabel = activeItem?.name || (location.pathname.startsWith('/admin/users/') ? t('nav.users', 'Users') : '');

    const sidebarContent = (
        <div className="flex flex-col justify-between h-full">
            <div className="overflow-y-auto">
                <div className="h-16 flex items-center justify-between px-6 border-b border-slate-100 dark:border-slate-800">
                    <div className="flex items-center space-x-3">
                        <img src={logoImg} alt="ISTAD" className="h-9 w-auto object-contain" />
                        <span className="font-bold text-slate-800 dark:text-slate-100 text-sm tracking-tight">
              ISTAD <span className="font-normal text-slate-500">| IAM</span>
            </span>
                    </div>
                    <button
                        type="button"
                        onClick={() => setMobileOpen(false)}
                        aria-label="Close navigation menu"
                        className="lg:hidden p-1.5 rounded-lg text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800"
                    >
                        <X className="w-4 h-4" />
                    </button>
                </div>

                <div className="p-4 space-y-6">
                    <div>
                        <p className="px-3 text-xs font-semibold uppercase tracking-wider text-slate-400 mb-2">
                            {t('nav.myAccount', 'My account')}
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
                                        <Icon className="w-4 h-4 mr-3 shrink-0" />
                                        {item.name}
                                    </Link>
                                );
                            })}
                        </nav>
                    </div>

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
                                            <Icon className="w-4 h-4 mr-3 shrink-0" />
                                            {item.name}
                                        </Link>
                                    );
                                })}
                            </nav>
                        </div>
                    )}
                </div>
            </div>

            <div className="p-4 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between gap-2">
                <div className="flex items-center space-x-3 overflow-hidden">
                    <Avatar src={user?.pictureUrl} name={user?.name || user?.username || 'User'} />
                    <div className="truncate">
                        <p className="text-xs font-semibold text-slate-800 dark:text-slate-200 truncate">
                            {user?.name || user?.username || ''}
                        </p>
                        <p className="text-[11px] text-slate-500 dark:text-slate-400 truncate">
                            {user?.email || ''}
                        </p>
                    </div>
                </div>
                <a
                    href="/logout"
                    aria-label={t('app.signOut', 'Sign out')}
                    title={t('app.signOut', 'Sign out')}
                    className="p-1.5 text-slate-400 hover:text-red-600 rounded-lg hover:bg-slate-100 dark:hover:bg-slate-800 transition shrink-0"
                >
                    <LogOut className="w-4 h-4" />
                </a>
            </div>
        </div>
    );

    return (
        <div className="flex h-screen bg-slate-50 dark:bg-slate-900 overflow-hidden">
            <aside className="hidden lg:flex w-64 border-r border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-950 flex-col shrink-0">
                {sidebarContent}
            </aside>

            {mobileOpen && (
                <div className="fixed inset-0 z-50 lg:hidden flex">
                    <div className="fixed inset-0 bg-black/50 backdrop-blur-sm" onClick={() => setMobileOpen(false)} />
                    <aside className="relative w-64 max-w-[80vw] bg-white dark:bg-slate-950 border-r border-slate-200 dark:border-slate-800 h-full shadow-xl">
                        {sidebarContent}
                    </aside>
                </div>
            )}

            <div className="flex-1 flex flex-col overflow-hidden">
                <header className="h-16 bg-white dark:bg-slate-950 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between px-4 sm:px-8 shrink-0">
                    <div className="flex items-center text-sm text-slate-500 dark:text-slate-400 space-x-2 min-w-0">
                        <button
                            type="button"
                            onClick={() => setMobileOpen(true)}
                            aria-label="Open navigation menu"
                            className="lg:hidden p-2 -ml-2 rounded-lg text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
                        >
                            <Menu className="w-5 h-5" />
                        </button>
                        <span className="truncate">
              {location.pathname.startsWith('/admin') ? t('nav.administration', 'Administration') : t('nav.myAccount', 'My account')}
            </span>
                        {currentLabel && (
                            <>
                                <ChevronRight className="w-4 h-4 shrink-0" />
                                <span className="font-semibold text-slate-800 dark:text-slate-100 truncate">{currentLabel}</span>
                            </>
                        )}
                    </div>

                    <div className="flex items-center space-x-3 shrink-0">
                        <LanguageSwitcher />
                        <button
                            type="button"
                            onClick={() => setDarkMode((d) => !d)}
                            aria-label={darkMode ? 'Switch to light mode' : 'Switch to dark mode'}
                            title={darkMode ? 'Switch to light mode' : 'Switch to dark mode'}
                            className="p-2 border border-slate-200 dark:border-slate-700 rounded-lg text-slate-500 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
                        >
                            {darkMode ? <Sun className="w-4 h-4 text-amber-500" /> : <Moon className="w-4 h-4" />}
                        </button>
                    </div>
                </header>

                <main className="flex-1 overflow-y-auto p-4 sm:p-8 bg-slate-50 dark:bg-slate-900">
                    <Outlet />
                </main>
            </div>
        </div>
    );
}