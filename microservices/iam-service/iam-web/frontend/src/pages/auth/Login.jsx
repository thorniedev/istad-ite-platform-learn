import React from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { Send, AlertCircle, CheckCircle2 } from 'lucide-react';
import logoImg from '../../assets/logo.png';

export default function Login() {
    const [searchParams] = useSearchParams();
    const error = searchParams.get('error');
    const logout = searchParams.get('logout');

    return (
        <div className="min-h-screen bg-slate-50 dark:bg-slate-900 flex items-center justify-center p-4">
            <div className="w-full max-w-md bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-8 shadow-sm space-y-6">
                {/* Header with ISTAD Logo */}
                <div className="text-center space-y-2">
                    <img src={logoImg} alt="ISTAD Logo" className="h-12 w-auto mx-auto object-contain mb-1" />
                    <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                        Sign in
                    </h1>
                    <p className="text-xs text-slate-500 dark:text-slate-400">
                        Sign in with your ISTAD Identity to continue
                    </p>
                </div>

                {/* Error Box */}
                {error && (
                    <div className="p-3 bg-red-50 border border-red-200 text-red-600 rounded-lg text-xs font-medium flex items-center space-x-2">
                        <AlertCircle className="w-4 h-4 flex-shrink-0" />
                        <span>{error === 'true' ? 'Invalid credentials' : error.replace(/\+/g, ' ')}</span>
                    </div>
                )}

                {/* Logout Box */}
                {logout !== null && (
                    <div className="p-3 bg-blue-50 border border-blue-200 text-blue-600 rounded-lg text-xs font-medium flex items-center space-x-2">
                        <CheckCircle2 className="w-4 h-4 flex-shrink-0" />
                        <span>You have been signed out.</span>
                    </div>
                )}

                {/* Standard Spring Security Form Login */}
                <form method="POST" action="/login" className="space-y-4">
                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                            Username or Email
                        </label>
                        <input
                            type="text"
                            name="username"
                            required
                            placeholder="Username or email"
                            className="w-full px-3.5 py-2.5 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                    </div>

                    <div>
                        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
                            Password
                        </label>
                        <input
                            type="password"
                            name="password"
                            required
                            placeholder="Password"
                            className="w-full px-3.5 py-2.5 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                        />
                    </div>

                    <button
                        type="submit"
                        className="w-full py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl shadow transition"
                    >
                        Sign in
                    </button>
                </form>

                {/* Divider */}
                <div className="relative flex py-1 items-center">
                    <div className="flex-grow border-t border-slate-200 dark:border-slate-800"></div>
                    <span className="flex-shrink mx-4 text-[10px] font-semibold tracking-wider uppercase text-slate-400">
                        OR CONTINUE WITH
                    </span>
                    <div className="flex-grow border-t border-slate-200 dark:border-slate-800"></div>
                </div>

                {/* Social Login Buttons */}
                <div className="grid grid-cols-3 gap-2">
                    <a
                        href="/oauth2/authorization/google"
                        className="py-2 px-3 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-900 rounded-xl text-xs font-semibold text-center text-slate-700 dark:text-slate-300 transition"
                    >
                        Google
                    </a>
                    <a
                        href="/oauth2/authorization/github"
                        className="py-2 px-3 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-900 rounded-xl text-xs font-semibold text-center text-slate-700 dark:text-slate-300 transition"
                    >
                        GitHub
                    </a>
                    <a
                        href="/oauth2/authorization/facebook"
                        className="py-2 px-3 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-900 rounded-xl text-xs font-semibold text-center text-slate-700 dark:text-slate-300 transition"
                    >
                        Facebook
                    </a>
                </div>

                {/* Telegram Login Pill */}
                <a
                    href="https://oauth.telegram.org/auth?bot_id=9138081605&origin=https://situation-pull-coexist.ngrok-free.dev&return_to=https://situation-pull-coexist.ngrok-free.dev/auth/telegram/callback"
                    className="w-full flex items-center justify-center space-x-2 py-2.5 bg-[#2AABEE] hover:bg-[#229ED9] text-white text-xs font-semibold rounded-full shadow transition"
                >
                    <Send className="w-3.5 h-3.5 fill-current" />
                    <span>Log in with Telegram</span>
                </a>

                {/* Footer */}
                <p className="text-center text-xs text-slate-500 dark:text-slate-400 pt-2">
                    Don't have an account?{' '}
                    <Link to="/register" className="text-indigo-600 font-semibold hover:underline">
                        Create an account
                    </Link>
                </p>
            </div>
        </div>
    );
}