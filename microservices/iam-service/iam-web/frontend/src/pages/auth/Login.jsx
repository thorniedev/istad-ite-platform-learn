import React, { useRef, useState } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useForm } from 'react-hook-form';
import { User } from 'lucide-react';
import AuthLayout, { Alert, Field, PasswordField, SubmitButton } from '../../components/auth/AuthLayout';
import SocialLogin from '../../components/auth/SocialLogin.jsx';

export default function Login() {
    const { t } = useTranslation();
    const [searchParams] = useSearchParams();
    const error = searchParams.get('error');
    const logout = searchParams.get('logout');
    const registered = searchParams.get('registered');
    const verified = searchParams.get('verified');
    const unverifiedUser = searchParams.get('username');
    const reset = searchParams.get('reset');

    const formRef = useRef(null);
    const [submitting, setSubmitting] = useState(false);

    const {
        register,
        handleSubmit,
        formState: { errors }
    } = useForm({ mode: 'onBlur' });

    // Validation passed -> do a real (native) POST so Spring Security handles it
    const onValid = () => {
        setSubmitting(true);
        formRef.current?.submit();
    };

    return (
        <AuthLayout
            title={t('auth.signInTitle', 'Sign in')}
            subtitle={t('auth.signInSubtitle', 'Sign in with your ISTAD Identity to continue')}
            footer={
                <>
                    {t('auth.noAccount', "Don't have an account?")}{' '}
                    <Link to="/register" className="font-semibold text-indigo-600 dark:text-indigo-400 hover:underline">
                        {t('auth.createAccountLink', 'Create an account')}
                    </Link>
                </>
            }
        >
            {registered && (
                <Alert type="success">{t('auth.registrationSuccess', 'Account created successfully! Please sign in.')}</Alert>
            )}
            {verified && (
                <Alert type="success">{t('auth.emailVerifiedSuccess', 'Email verified successfully! You can now sign in.')}</Alert>
            )}
            {reset && (
                <Alert type="success">{t('auth.passwordResetSuccess', 'Password reset successfully! Please sign in.')}</Alert>
            )}
            {error === 'unverified' && (
                <Alert type="error">
                    <span>{t('auth.unverifiedAlert', 'Your email is not verified yet.')} </span>
                    <Link
                        to={`/verify-email${unverifiedUser ? `?email=${encodeURIComponent(unverifiedUser)}` : ''}`}
                        className="font-bold underline ml-1 hover:text-red-900 dark:hover:text-white"
                    >
                        {t('auth.verifyNow', 'Verify now')}
                    </Link>
                </Alert>
            )}

            {error === 'locked' && (
                <Alert type="error">
                    {t('auth.accountLocked', 'Your account is temporarily locked due to too many failed login attempts. Please try again later.')}
                </Alert>
            )}

            {error && error !== 'unverified' && error !== 'locked' && (
                <Alert type="error">
                    {error === 'true' ? t('auth.invalidCredentials', 'Incorrect username or password.') : error.replace(/\+/g, ' ')}
                </Alert>
            )}

            {logout !== null && <Alert type="info">{t('auth.signedOut', 'You have been signed out.')}</Alert>}

            <form ref={formRef} method="POST" action="/login" onSubmit={handleSubmit(onValid)} noValidate className="space-y-4">
                {/* If Spring CSRF is enabled, add a hidden _csrf input here */}
                <Field
                    label={t('auth.usernameOrEmail', 'Username or email')}
                    icon={User}
                    type="text"
                    autoComplete="username"
                    autoFocus
                    placeholder={t('auth.usernameOrEmailPlaceholder', 'Enter your username or email')}
                    error={errors.username?.message}
                    {...register('username', {
                        required: t('auth.usernameRequired', 'Enter your username or email'),
                        minLength: { value: 3, message: t('auth.usernameMin', 'Must be at least 3 characters') }
                    })}
                />
                <PasswordField
                    label={t('auth.password', 'Password')}
                    labelRight={
                        <Link to="/forgot-password" className="text-xs font-medium text-indigo-600 dark:text-indigo-400 hover:underline">
                            {t('auth.forgotPassword', 'Forgot password?')}
                        </Link>
                    }
                    autoComplete="current-password"
                    placeholder="••••••••"
                    error={errors.password?.message}
                    {...register('password', {
                        required: t('auth.passwordRequired', 'Enter your password'),
                        minLength: { value: 1, message: t('auth.passwordRequired', 'Enter your password') }
                    })}
                />

                <SubmitButton loading={submitting}>
                    {submitting ? t('auth.signingIn', 'Signing in...') : t('auth.signInBtn', 'Sign in')}
                </SubmitButton>
            </form>

            <SocialLogin />
        </AuthLayout>
    );
}



// odl
// import React, { useState, useRef } from 'react';
// import { useSearchParams, Link } from 'react-router-dom';
// import { useTranslation } from 'react-i18next';
// import { Send, AlertCircle, CheckCircle2, Eye, EyeOff, Globe } from 'lucide-react';
// import logoImg from '../../assets/logo.png';
// import { useForm } from 'react-hook-form';
//
// export default function Login() {
//     const { t, i18n } = useTranslation();
//     const [searchParams] = useSearchParams();
//     const error = searchParams.get('error');
//     const logout = searchParams.get('logout');
//     const registered = searchParams.get('registered');
//
//     const [showPassword, setShowPassword] = useState(false);
//
//     const toggleLanguage = () => {
//         const next = i18n.language?.startsWith('km') ? 'en' : 'km';
//         i18n.changeLanguage(next);
//     };
//
//     // react HookFrom
//     const loginFormRef = useRef(null);
//
//     const {
//         register,
//         handleSubmit,
//         formState: { errors }
//     } = useForm({
//         mode: 'onBlur'
//     });
//
//     const onValid = () => {
//         // Preserve the original backend POST request
//         loginFormRef.current?.submit();
//     };
//
//     return (
//         <div className="min-h-screen bg-slate-50 dark:bg-slate-900 flex items-center justify-center p-4">
//             <div className="w-full max-w-md bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-8 shadow-sm space-y-6">
//
//                 {/* Top Action Bar: Logo & Language Switcher */}
//                 <div className="flex items-center justify-between">
//                     <img src={logoImg} alt="ISTAD Logo" className="h-10 w-auto object-contain" />
//                     <button
//                         type="button"
//                         onClick={toggleLanguage}
//                         className="flex items-center space-x-1.5 px-3 py-1.5 text-xs font-semibold rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-900 text-slate-700 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800 transition shadow-2xs"
//                     >
//                         <Globe className="w-3.5 h-3.5 text-indigo-500" />
//                         <span>{i18n.language?.startsWith('km') ? 'ខ្មែរ' : 'EN'}</span>
//                     </button>
//                 </div>
//
//                 {/* Header Title */}
//                 <div>
//                     <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
//                         {t('auth.signInTitle', 'Sign in')}
//                     </h1>
//                     <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
//                         {t('auth.signInSubtitle', 'Sign in with your ISTAD IAM to continue')}
//                     </p>
//                 </div>
//
//                 {/* Alerts */}
//                 {registered && (
//                     <div className="p-3 bg-emerald-50 border border-emerald-200 text-emerald-700 dark:bg-emerald-950/60 dark:border-emerald-800 dark:text-emerald-300 rounded-xl text-xs font-medium flex items-center space-x-2">
//                         <CheckCircle2 className="w-4 h-4 shrink-0 text-emerald-500" />
//                         <span>{t('auth.registrationSuccess', 'Account created successfully! Please sign in.')}</span>
//                     </div>
//                 )}
//
//                 {error && (
//                     <div className="p-3 bg-red-50 border border-red-200 text-red-600 dark:bg-red-950/60 dark:border-red-800 dark:text-red-300 rounded-xl text-xs font-medium flex items-center space-x-2">
//                         <AlertCircle className="w-4 h-4 shrink-0 text-red-500" />
//                         <span>{error === 'true' ? t('auth.invalidCredentials', 'Invalid credentials') : error.replace(/\+/g, ' ')}</span>
//                     </div>
//                 )}
//
//                 {logout !== null && (
//                     <div className="p-3 bg-blue-50 border border-blue-200 text-blue-600 dark:bg-blue-950/60 dark:border-blue-800 dark:text-blue-300 rounded-xl text-xs font-medium flex items-center space-x-2">
//                         <CheckCircle2 className="w-4 h-4 shrink-0 text-blue-500" />
//                         <span>{t('auth.signedOut', 'You have been signed out.')}</span>
//                     </div>
//                 )}
//
//                 {/* Form */}
//                 <form
//                     ref={loginFormRef}
//                     method="POST"
//                     action="/login"
//                     onSubmit={handleSubmit(onValid)}
//                     noValidate
//                     className="space-y-4"
//                 >
//                     {/* Username */}
//                     <div>
//                         <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                             {t('auth.usernameOrEmail', 'Username or Email')}
//                         </label>
//
//                         <input
//                             type="text"
//                             placeholder={t('auth.usernameOrEmail', 'Username or email')}
//                             {...register('username', {
//                                 required: 'Username or email is required',
//                                 minLength: {
//                                     value: 3,
//                                     message: 'Must be at least 3 characters'
//                                 }
//                             })}
//                             className="w-full px-3.5 py-2.5 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"
//                         />
//
//                         {errors.username && (
//                             <p className="text-red-500 text-xs mt-1">
//                                 {errors.username.message}
//                             </p>
//                         )}
//                     </div>
//
//                     {/* Password */}
//                     <div>
//                         <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                             {t('auth.password', 'Password')}
//                         </label>
//
//                         <div className="relative">
//                             <input
//                                 type={showPassword ? 'text' : 'password'}
//                                 placeholder="••••••••"
//                                 {...register('password', {
//                                     required: 'Password is required',
//                                     minLength: {
//                                         value: 8,
//                                         message: 'Password must be at least 8 characters'
//                                     }
//                                 })}
//                                 className="w-full pl-3.5 pr-10 py-2.5 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"
//                             />
//
//                             <button
//                                 type="button"
//                                 onClick={() => setShowPassword(!showPassword)}
//                                 className="absolute right-3 top-3 text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
//                             >
//                                 {showPassword ? (
//                                     <EyeOff className="w-4 h-4" />
//                                 ) : (
//                                     <Eye className="w-4 h-4" />
//                                 )}
//                             </button>
//                         </div>
//
//                         {errors.password && (
//                             <p className="text-red-500 text-xs mt-1">
//                                 {errors.password.message}
//                             </p>
//                         )}
//                     </div>
//
//                     <button
//                         type="submit"
//                         className="w-full py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl shadow transition"
//                     >
//                         {t('auth.signInBtn', 'Sign in')}
//                     </button>
//                 </form>
//                 {/*<form method="POST" action="/login" className="space-y-4">*/}
//                 {/*    <div>*/}
//                 {/*        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">*/}
//                 {/*            {t('auth.usernameOrEmail', 'Username or Email')}*/}
//                 {/*        </label>*/}
//                 {/*        <input*/}
//                 {/*            type="text"*/}
//                 {/*            name="username"*/}
//                 {/*            required*/}
//                 {/*            placeholder={t('auth.usernameOrEmail', 'Username or email')}*/}
//                 {/*            className="w-full px-3.5 py-2.5 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"*/}
//                 {/*        />*/}
//                 {/*    </div>*/}
//
//                 {/*    <div>*/}
//                 {/*        <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">*/}
//                 {/*            {t('auth.password', 'Password')}*/}
//                 {/*        </label>*/}
//                 {/*        <div className="relative">*/}
//                 {/*            <input*/}
//                 {/*                type={showPassword ? 'text' : 'password'}*/}
//                 {/*                name="password"*/}
//                 {/*                required*/}
//                 {/*                placeholder="••••••••"*/}
//                 {/*                className="w-full pl-3.5 pr-10 py-2.5 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"*/}
//                 {/*            />*/}
//                 {/*            <button*/}
//                 {/*                type="button"*/}
//                 {/*                onClick={() => setShowPassword(!showPassword)}*/}
//                 {/*                className="absolute right-3 top-3 text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"*/}
//                 {/*            >*/}
//                 {/*                {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}*/}
//                 {/*            </button>*/}
//                 {/*        </div>*/}
//                 {/*    </div>*/}
//
//                 {/*    <button*/}
//                 {/*        type="submit"*/}
//                 {/*        className="w-full py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl shadow transition"*/}
//                 {/*    >*/}
//                 {/*        {t('auth.signInBtn', 'Sign in')}*/}
//                 {/*    </button>*/}
//                 {/*</form>*/}
//
//                 {/* Divider */}
//                 <div className="relative flex py-1 items-center">
//                     <div className="grow border-t border-slate-200 dark:border-slate-800"></div>
//                     <span className="shrink mx-4 text-[10px] font-semibold tracking-wider uppercase text-slate-400">
//                         {t('auth.orContinueWith', 'OR CONTINUE WITH')}
//                     </span>
//                     <div className="grow border-t border-slate-200 dark:border-slate-800"></div>
//                 </div>
//
//                 {/* Social Login Buttons */}
//                 <div className="grid grid-cols-3 gap-2">
//                     <a
//                         href="/oauth2/authorization/google"
//                         className="py-2 px-3 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-900 rounded-xl text-xs font-semibold flex items-center justify-center space-x-1.5 text-slate-700 dark:text-slate-300 transition"
//                     >
//                         <svg className="w-4 h-4" viewBox="0 0 24 24">
//                             <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
//                             <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
//                             <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.06H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.94l2.85-2.22.81-.63z"/>
//                             <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.06l3.66 2.84c.87-2.6 3.3-4.52 6.16-4.52z"/>
//                         </svg>
//                         <span>Google</span>
//                     </a>
//                     <a
//                         href="/oauth2/authorization/github"
//                         className="py-2 px-3 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-900 rounded-xl text-xs font-semibold flex items-center justify-center space-x-1.5 text-slate-700 dark:text-slate-300 transition"
//                     >
//                         <svg className="w-4 h-4 fill-current" viewBox="0 0 24 24">
//                             <path fillRule="evenodd" clipRule="evenodd" d="M12 2C6.477 2 2 6.484 2 12.017c0 4.425 2.865 8.18 6.839 9.504.5.092.682-.217.682-.483 0-.237-.008-.868-.013-1.703-2.782.605-3.369-1.343-3.369-1.343-.454-1.158-1.11-1.466-1.11-1.466-.908-.62.069-.608.069-.608 1.003.07 1.53 1.032 1.53 1.032.892 1.53 2.341 1.088 2.91.832.092-.647.35-1.088.636-1.338-2.22-.253-4.555-1.113-4.555-4.951 0-1.093.39-1.988 1.029-2.688-.103-.253-.446-1.272.098-2.65 0 0 .84-.27 2.75 1.026A9.564 9.564 0 0112 6.844c.85.004 1.705.115 2.504.337 1.909-1.296 2.747-1.027 2.747-1.027.546 1.379.202 2.398.1 2.651.64.7 1.028 1.595 1.028 2.688 0 3.848-2.339 4.695-4.566 4.943.359.309.678.92.678 1.855 0 1.338-.012 2.419-.012 2.747 0 .268.18.58.688.482A10.019 10.019 0 0022 12.017C22 6.484 17.522 2 12 2z"/>
//                         </svg>
//                         <span>GitHub</span>
//                     </a>
//                     <a
//                         href="/oauth2/authorization/facebook"
//                         className="py-2 px-3 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-900 rounded-xl text-xs font-semibold flex items-center justify-center space-x-1.5 text-slate-700 dark:text-slate-300 transition"
//                     >
//                         <svg className="w-4 h-4" viewBox="0 0 24 24">
//                             <path fill="#1877F2" d="M24 12.073c0-6.627-5.373-12-12-12s-12 5.373-12 12c0 5.99 4.388 10.954 10.125 11.854v-8.385H7.078v-3.47h3.047V9.43c0-3.007 1.792-4.669 4.533-4.669 1.312 0 2.686.235 2.686.235v2.953H15.83c-1.491 0-1.956.925-1.956 1.874v2.25h3.328l-.532 3.47h-2.796v8.385C19.612 23.027 24 18.062 24 12.073z"/>
//                         </svg>
//                         <span>Facebook</span>
//                     </a>
//                 </div>
//
//                 {/* Telegram Pill */}
//                 <a
//                     href="https://oauth.telegram.org/auth?bot_id=9138081605&origin=https://situation-pull-coexist.ngrok-free.dev&return_to=https://situation-pull-coexist.ngrok-free.dev/auth/telegram/callback"
//                     className="w-full flex items-center justify-center space-x-2 py-2.5 bg-[#2AABEE] hover:bg-[#229ED9] text-white text-xs font-semibold rounded-xl shadow transition"
//                 >
//                     <Send className="w-3.5 h-3.5 fill-current" />
//                     <span>{t('auth.telegramBtn', 'Log in with Telegram')}</span>
//                 </a>
//
//                 {/* Footer Switch to Register */}
//                 <p className="text-center text-xs text-slate-500 dark:text-slate-400 pt-2">
//                     {t('auth.noAccount', "Don't have an account?")}{' '}
//                     <Link to="/register" className="text-indigo-600 dark:text-indigo-400 font-semibold hover:underline">
//                         {t('auth.createAccountLink', 'Create an account')}
//                     </Link>
//                 </p>
//             </div>
//         </div>
//     );
// }


// import React from 'react';
// import { useSearchParams, Link } from 'react-router-dom';
// import { Send, AlertCircle, CheckCircle2 } from 'lucide-react';
// import logoImg from '../../assets/logo.png';
//
// export default function Login() {
//     const [searchParams] = useSearchParams();
//     const error = searchParams.get('error');
//     const logout = searchParams.get('logout');
//
//     return (
//         <div className="min-h-screen bg-slate-50 dark:bg-slate-900 flex items-center justify-center p-4">
//             <div className="w-full max-w-md bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-8 shadow-sm space-y-6">
//                 {/* Header with ISTAD Logo */}
//                 <div className="text-center space-y-2">
//                     <img src={logoImg} alt="ISTAD Logo" className="h-12 w-auto mx-auto object-contain mb-1" />
//                     <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
//                         Sign in
//                     </h1>
//                     <p className="text-xs text-slate-500 dark:text-slate-400">
//                         Sign in with your ISTAD Identity to continue
//                     </p>
//                 </div>
//
//                 {/* Error Box */}
//                 {error && (
//                     <div className="p-3 bg-red-50 border border-red-200 text-red-600 rounded-lg text-xs font-medium flex items-center space-x-2">
//                         <AlertCircle className="w-4 h-4 flex-shrink-0" />
//                         <span>{error === 'true' ? 'Invalid credentials' : error.replace(/\+/g, ' ')}</span>
//                     </div>
//                 )}
//
//                 {/* Logout Box */}
//                 {logout !== null && (
//                     <div className="p-3 bg-blue-50 border border-blue-200 text-blue-600 rounded-lg text-xs font-medium flex items-center space-x-2">
//                         <CheckCircle2 className="w-4 h-4 flex-shrink-0" />
//                         <span>You have been signed out.</span>
//                     </div>
//                 )}
//
//                 {/* Standard Spring Security Form Login */}
//                 <form method="POST" action="/login" className="space-y-4">
//                     <div>
//                         <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                             Username or Email
//                         </label>
//                         <input
//                             type="text"
//                             name="username"
//                             required
//                             placeholder="Username or email"
//                             className="w-full px-3.5 py-2.5 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
//                         />
//                     </div>
//
//                     <div>
//                         <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                             Password
//                         </label>
//                         <input
//                             type="password"
//                             name="password"
//                             required
//                             placeholder="Password"
//                             className="w-full px-3.5 py-2.5 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
//                         />
//                     </div>
//
//                     <button
//                         type="submit"
//                         className="w-full py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl shadow transition"
//                     >
//                         Sign in
//                     </button>
//                 </form>
//
//                 {/* Divider */}
//                 <div className="relative flex py-1 items-center">
//                     <div className="flex-grow border-t border-slate-200 dark:border-slate-800"></div>
//                     <span className="flex-shrink mx-4 text-[10px] font-semibold tracking-wider uppercase text-slate-400">
//                         OR CONTINUE WITH
//                     </span>
//                     <div className="flex-grow border-t border-slate-200 dark:border-slate-800"></div>
//                 </div>
//
//                 {/* Social Login Buttons */}
//                 <div className="grid grid-cols-3 gap-2">
//                     <a
//                         href="/oauth2/authorization/google"
//                         className="py-2 px-3 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-900 rounded-xl text-xs font-semibold text-center text-slate-700 dark:text-slate-300 transition"
//                     >
//                         Google
//                     </a>
//                     <a
//                         href="/oauth2/authorization/github"
//                         className="py-2 px-3 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-900 rounded-xl text-xs font-semibold text-center text-slate-700 dark:text-slate-300 transition"
//                     >
//                         GitHub
//                     </a>
//                     <a
//                         href="/oauth2/authorization/facebook"
//                         className="py-2 px-3 border border-slate-200 dark:border-slate-700 hover:bg-slate-50 dark:hover:bg-slate-900 rounded-xl text-xs font-semibold text-center text-slate-700 dark:text-slate-300 transition"
//                     >
//                         Facebook
//                     </a>
//                 </div>
//
//                 {/* Telegram Login Pill */}
//                 <a
//                     href="https://oauth.telegram.org/auth?bot_id=9138081605&origin=https://situation-pull-coexist.ngrok-free.dev&return_to=https://situation-pull-coexist.ngrok-free.dev/auth/telegram/callback"
//                     className="w-full flex items-center justify-center space-x-2 py-2.5 bg-[#2AABEE] hover:bg-[#229ED9] text-white text-xs font-semibold rounded-full shadow transition"
//                 >
//                     <Send className="w-3.5 h-3.5 fill-current" />
//                     <span>Log in with Telegram</span>
//                 </a>
//
//                 {/* Footer */}
//                 <p className="text-center text-xs text-slate-500 dark:text-slate-400 pt-2">
//                     Don't have an account?{' '}
//                     <Link to="/register" className="text-indigo-600 font-semibold hover:underline">
//                         Create an account
//                     </Link>
//                 </p>
//             </div>
//         </div>
//     );
// }