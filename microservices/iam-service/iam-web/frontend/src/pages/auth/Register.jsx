import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useForm, useWatch } from 'react-hook-form';
import { ArrowRight, AtSign, Mail, User } from 'lucide-react';
import axios from 'axios';

import AuthLayout, { Alert, Field, PasswordField, SubmitButton } from '../../components/auth/AuthLayout';
import SocialLogin from '../../components/auth/SocialLogin';

/* Simple 0-4 strength score */
function scorePassword(pw = '') {
    let s = 0;
    if (pw.length >= 8) s++;
    if (/[A-Za-z]/.test(pw) && /\d/.test(pw)) s++;
    if (/[A-Z]/.test(pw) && /[a-z]/.test(pw)) s++;
    if (pw.length >= 12 || /[^A-Za-z0-9]/.test(pw)) s++;
    return s;
}

function StrengthMeter({ password }) {
    const { t } = useTranslation();
    if (!password) return null;
    const score = scorePassword(password);
    const labels = [
        t('auth.strengthWeak', 'Weak'),
        t('auth.strengthWeak', 'Weak'),
        t('auth.strengthFair', 'Fair'),
        t('auth.strengthGood', 'Good'),
        t('auth.strengthStrong', 'Strong')
    ];
    const colors = ['bg-red-500', 'bg-red-500', 'bg-amber-500', 'bg-lime-500', 'bg-emerald-500'];
    return (
        <div className="mt-2 flex items-center gap-3" aria-live="polite">
            <div className="flex flex-1 gap-1">
                {[1, 2, 3, 4].map((i) => (
                    <span
                        key={i}
                        className={`h-1 flex-1 rounded-full transition-colors ${i <= score ? colors[score] : 'bg-slate-200 dark:bg-slate-700'}`}
                    />
                ))}
            </div>
            <span className="text-xs text-slate-500 dark:text-slate-400 w-12 text-right">{labels[score]}</span>
        </div>
    );
}

export default function Register() {
    const { t, i18n } = useTranslation();
    const navigate = useNavigate();
    const [loading, setLoading] = useState(false);
    const [errorMsg, setErrorMsg] = useState('');

    const {
        register,
        handleSubmit,
        control,
        formState: { errors }
    } = useForm({
        mode: 'onBlur',
        defaultValues: { username: '', email: '', givenName: '', familyName: '', password: '', confirmPassword: '' }
    });

    //const password = watch('password');
    const password = useWatch({ control, name: 'password' });

    const onSubmit = async (data) => {
        setLoading(true);
        setErrorMsg('');
        try {
            await axios.post('/api/v1/auth/register', {
                username: data.username.trim(),
                email: data.email.trim(),
                givenName: data.givenName.trim(),
                familyName: data.familyName.trim(),
                password: data.password,
                confirmPassword: data.confirmPassword,
                locale: i18n.language?.startsWith('km') ? 'km' : 'en'
            });

            // Redirect straight to OTP verification page
            navigate(`/verify-email?email=${encodeURIComponent(data.email.trim())}`);
        } catch (err) {
            setErrorMsg(
                err.response?.data?.detail ||
                err.response?.data?.message ||
                t('auth.registerFailed', 'Could not create your account. Please check your details and try again.')
            );
        } finally {
            setLoading(false);
        }
    };

    // const onSubmit = async (data) => {
    //     setLoading(true);
    //     setErrorMsg('');
    //     try {
    //         await axios.post('/api/v1/auth/register', {
    //             username: data.username.trim(),
    //             email: data.email.trim(),
    //             givenName: data.givenName.trim(),
    //             familyName: data.familyName.trim(),
    //             password: data.password,
    //             confirmPassword: data.confirmPassword,
    //             locale: i18n.language?.startsWith('km') ? 'km' : 'en'
    //         });
    //         navigate('/login?registered=true');
    //     } catch (err) {
    //         setErrorMsg(
    //             err.response?.data?.detail ||
    //             err.response?.data?.message ||
    //             t('auth.registerFailed', 'Could not create your account. Please check your details and try again.')
    //         );
    //     } finally {
    //         setLoading(false);
    //     }
    // };

    return (
        <AuthLayout
            title={t('auth.signUpTitle', 'Create your account')}
            subtitle={t('auth.signUpSubtitle', 'Get started with your ISTAD Identity account')}
            footer={
                <>
                    {t('auth.haveAccount', 'Already have an account?')}{' '}
                    <Link to="/login" className="font-semibold text-indigo-600 dark:text-indigo-400 hover:underline">
                        {t('auth.signInLink', 'Sign in')}
                    </Link>
                </>
            }
        >
            {errorMsg && <Alert type="error">{errorMsg}</Alert>}

            <form onSubmit={handleSubmit(onSubmit)} noValidate className="space-y-4">
                <div className="grid grid-cols-2 gap-3">
                    <Field
                        label={t('auth.givenName', 'First name')}
                        autoComplete="given-name"
                        placeholder="Chanthorn"
                        error={errors.givenName?.message}
                        {...register('givenName', {
                            required: t('auth.givenNameRequired', 'Enter your first name'),
                            minLength: { value: 2, message: t('auth.nameMin', 'At least 2 characters') }
                        })}
                    />
                    <Field
                        label={t('auth.familyName', 'Last name')}
                        autoComplete="family-name"
                        placeholder="Kim"
                        error={errors.familyName?.message}
                        {...register('familyName', {
                            required: t('auth.familyNameRequired', 'Enter your last name'),
                            minLength: { value: 2, message: t('auth.nameMin', 'At least 2 characters') }
                        })}
                    />
                </div>

                <Field
                    label={t('auth.username', 'Username')}
                    icon={AtSign}
                    autoComplete="username"
                    placeholder="chanthorn"
                    error={errors.username?.message}
                    {...register('username', {
                        required: t('auth.usernameRequired', 'Choose a username'),
                        minLength: { value: 3, message: t('auth.usernameMin', 'At least 3 characters') },
                        pattern: {
                            value: /^[a-zA-Z0-9_]+$/,
                            message: t('auth.usernamePattern', 'Use only letters, numbers and underscores')
                        }
                    })}
                />

                <Field
                    label={t('auth.email', 'Email address')}
                    icon={Mail}
                    type="email"
                    autoComplete="email"
                    placeholder="chanthorn@gmail.com"
                    error={errors.email?.message}
                    {...register('email', {
                        required: t('auth.emailRequired', 'Enter your email address'),
                        pattern: {
                            value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
                            message: t('auth.emailInvalid', 'Enter a valid email address')
                        }
                    })}
                />

                <div>
                    <PasswordField
                        label={t('auth.password', 'Password')}
                        autoComplete="new-password"
                        placeholder="••••••••"
                        error={errors.password?.message}
                        {...register('password', {
                            required: t('auth.passwordRequired', 'Enter a password'),
                            minLength: { value: 8, message: t('auth.passwordMin', 'At least 8 characters') },
                            pattern: {
                                value: /^(?=.*[A-Za-z])(?=.*\d).+$/,
                                message: t('auth.passwordPattern', 'Include at least one letter and one number')
                            }
                        })}
                    />
                    <StrengthMeter password={password} />
                </div>

                <PasswordField
                    label={t('auth.confirmPassword', 'Confirm password')}
                    autoComplete="new-password"
                    placeholder="••••••••"
                    error={errors.confirmPassword?.message}
                    {...register('confirmPassword', {
                        required: t('auth.confirmRequired', 'Re-enter your password'),
                        validate: (v) => v === password || t('auth.passwordsDoNotMatch', 'Passwords do not match')
                    })}
                />

                <SubmitButton loading={loading}>
                    {loading ? t('auth.creatingAccount', 'Creating account...') : t('auth.signUpBtn', 'Create account')}
                    {!loading && <ArrowRight className="w-4 h-4" />}
                </SubmitButton>
            </form>

            <SocialLogin dividerLabel={t('auth.orSignUpWith', 'or sign up with')} />
        </AuthLayout>
    );
}


// import React, { useState } from 'react';
// import { Link, useNavigate } from 'react-router-dom';
// import { useTranslation } from 'react-i18next';
// import { AlertCircle, Eye, EyeOff, Globe, ArrowRight } from 'lucide-react';
// import axios from 'axios';
// import logoImg from '../../assets/logo.png';
//
// import { useForm } from 'react-hook-form';
//
// export default function Register() {
//     const { t, i18n } = useTranslation();
//     const navigate = useNavigate();
//
//     const [form, setForm] = useState({
//         username: '',
//         email: '',
//         givenName: '',
//         familyName: '',
//         password: '',
//         confirmPassword: ''
//     });
//
//     const [showPassword, setShowPassword] = useState(false);
//     const [loading, setLoading] = useState(false);
//     const [errorMsg, setErrorMsg] = useState('');
//
//     const toggleLanguage = () => {
//         const next = i18n.language?.startsWith('km') ? 'en' : 'km';
//         i18n.changeLanguage(next);
//     };
//
//     // const handleChange = (e) => {
//     //     setForm({ ...form, [e.target.name]: e.target.value });
//     //     setErrorMsg('');
//     // };
//
//     // const handleSubmit = async (e) => {
//     //     e.preventDefault();
//     //
//     //     if (form.password.length < 8) {
//     //         setErrorMsg(t('auth.passwordTooShort', 'Password must be at least 8 characters.'));
//     //         return;
//     //     }
//     //
//     //     if (form.password !== form.confirmPassword) {
//     //         setErrorMsg(t('auth.passwordsDoNotMatch', 'Passwords do not match.'));
//     //         return;
//     //     }
//     //
//     //     setLoading(true);
//     //     setErrorMsg('');
//     //
//     //     try {
//     //         await axios.post('/api/v1/auth/register', {
//     //             username: form.username.trim(),
//     //             email: form.email.trim(),
//     //             givenName: form.givenName.trim(),
//     //             familyName: form.familyName.trim(),
//     //             password: form.password,
//     //             confirmPassword: form.confirmPassword,
//     //             locale: i18n.language?.startsWith('km') ? 'km' : 'en'
//     //         });
//     //
//     //         // Redirect to login with success flag
//     //         navigate('/login?registered=true');
//     //     } catch (err) {
//     //         const detail = err.response?.data?.detail
//     //             || err.response?.data?.message
//     //             || 'Failed to create account. Please check your inputs.';
//     //         setErrorMsg(detail);
//     //     } finally {
//     //         setLoading(false);
//     //     }
//     // };
//
//     const onSubmit = async (data) => {
//         setLoading(true);
//         setErrorMsg('');
//
//         try {
//             await axios.post('/api/v1/auth/register', {
//                 username: data.username.trim(),
//                 email: data.email.trim(),
//                 givenName: data.givenName.trim(),
//                 familyName: data.familyName.trim(),
//                 password: data.password,
//                 confirmPassword: data.confirmPassword,
//                 locale: i18n.language?.startsWith('km') ? 'km' : 'en'
//             });
//
//             navigate('/login?registered=true');
//
//         } catch (err) {
//             const detail =
//                 err.response?.data?.detail ||
//                 err.response?.data?.message ||
//                 'Failed to create account. Please check your inputs.';
//
//             setErrorMsg(detail);
//
//         } finally {
//             setLoading(false);
//         }
//     };
//
//     // react hook form
//     const {
//         register,
//         handleSubmit,
//         watch,
//         formState: { errors }
//     } = useForm({
//         mode: 'onBlur',
//         defaultValues: {
//             username: '',
//             email: '',
//             givenName: '',
//             familyName: '',
//             password: '',
//             confirmPassword: ''
//         }
//     });
//
//     const password = watch('password');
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
//                         {t('auth.signUpTitle', 'Create account')}
//                     </h1>
//                     <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
//                         {t('auth.signUpSubtitle', 'Get started with your ISTAD Identity account')}
//                     </p>
//                 </div>
//
//                 {/* Error Banner */}
//                 {errorMsg && (
//                     <div className="p-3 bg-red-50 border border-red-200 text-red-600 dark:bg-red-950/60 dark:border-red-800 dark:text-red-300 rounded-xl text-xs font-medium flex items-center space-x-2">
//                         <AlertCircle className="w-4 h-4 shrink-0 text-red-500" />
//                         <span>{errorMsg}</span>
//                     </div>
//                 )}
//
//                 {/* Registration Form */}
//                 <form onSubmit={handleSubmit(onSubmit)} className="space-y-3.5 text-xs">
//                     {/* Names Grid */}
//                     <div className="grid grid-cols-2 gap-3">
//                         <div>
//                             <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                                 {t('auth.givenName', 'First name')}
//                             </label>
//                             <input
//                                 type="text"
//                                 placeholder="Chanthorn"
//                                 {...register('givenName', {
//                                     required: 'First name is required',
//                                     minLength: {
//                                         value: 2,
//                                         message: 'First name must be at least 2 characters'
//                                     }
//                                 })
//                                 }
//                                 className="w-full px-3 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"
//                             />
//                             {errors.givenName && (
//                                 <p className="text-red-500 mt-1">
//                                     {errors.givenName.message}
//                                 </p>
//                             )}
//                         </div>
//                         <div>
//                             <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                                 {t('auth.familyName', 'Last name')}
//                             </label>
//                             <input
//                                 type="text"
//                                 placeholder="Kim"
//                                 {...register('familyName', {
//                                     required: 'Last name is required',
//                                     minLength: {
//                                         value: 2,
//                                         message: 'Last name must be at least 2 characters'
//                                     }
//                                 })}
//                                 className="w-full px-3 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"
//                             />
//
//                             {errors.familyName && (
//                                 <p className="text-red-500 mt-1">
//                                     {errors.familyName.message}
//                                 </p>
//                             )}
//                         </div>
//                     </div>
//
//                     {/* Username */}
//                     <div>
//                         <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                             {t('auth.username', 'Username')}
//                         </label>
//                         <input
//                             type="text"
//                             placeholder="chanthorn"
//                             {...register('username', {
//                                 required: 'Username is required',
//                                 minLength: {
//                                     value: 3,
//                                     message: 'Username must be at least 3 characters'
//                                 },
//                                 pattern: {
//                                     value: /^[a-zA-Z0-9_]+$/,
//                                     message: 'Only letters, numbers and underscores are allowed'
//                                 }
//                             })}
//                             className="w-full px-3 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"
//                         />
//
//                         {errors.username && (
//                             <p className="text-red-500 mt-1">
//                                 {errors.username.message}
//                             </p>
//                         )}
//                     </div>
//
//                     {/* Email */}
//                     <div>
//                         <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                             {t('auth.email', 'Email address')}
//                         </label>
//                         <input
//                             type="email"
//                             placeholder="chanthorn@gmail.com"
//                             {...register('email', {
//                                 required: 'Email is required',
//                                 pattern: {
//                                     value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
//                                     message: 'Please enter a valid email address'
//                                 }
//                             })}
//                             className="w-full px-3 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"
//                         />
//
//                         {errors.email && (
//                             <p className="text-red-500 mt-1">
//                                 {errors.email.message}
//                             </p>
//                         )}
//                     </div>
//
//                     {/* Password */}
//                     <div>
//                         <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                             {t('auth.password', 'Password')}
//                         </label>
//                         <div className="relative">
//                             <input
//                                 type={showPassword ? 'text' : 'password'}
//                                 placeholder="••••••••"
//                                 {...register('password', {
//                                     required: 'Password is required',
//                                     minLength: {
//                                         value: 8,
//                                         message: 'Password must be at least 8 characters'
//                                     },
//                                     pattern: {
//                                         value: /^(?=.*[A-Za-z])(?=.*\d).+$/,
//                                         message: 'Password must contain at least one letter and one number'
//                                     }
//                                 })}
//                                 className="w-full pl-3 pr-10 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"
//                             />
//
//                             {errors.password && (
//                                 <p className="text-red-500 mt-1">
//                                     {errors.password.message}
//                                 </p>
//                             )}
//                             <button
//                                 type="button"
//                                 onClick={() => setShowPassword(!showPassword)}
//                                 className="absolute right-3 top-2.5 text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
//                             >
//                                 {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
//                             </button>
//                         </div>
//                     </div>
//
//                     {/* Confirm Password */}
//                     <div>
//                         <label className="block font-semibold text-slate-700 dark:text-slate-300 mb-1">
//                             {t('auth.confirmPassword', 'Confirm password')}
//                         </label>
//                         <input
//                             type={showPassword ? 'text' : 'password'}
//                             placeholder="••••••••"
//                             {...register('confirmPassword', {
//                                 required: 'Please confirm your password',
//                                 validate: value =>
//                                     value === password || 'Passwords do not match'
//                             })}
//                             className="w-full px-3 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none transition"
//                         />
//
//                         {errors.confirmPassword && (
//                             <p className="text-red-500 mt-1">
//                                 {errors.confirmPassword.message}
//                             </p>
//                         )}
//                     </div>
//
//                     <button
//                         type="submit"
//                         disabled={loading}
//                         className="w-full py-2.5 mt-2 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white font-semibold rounded-xl shadow transition flex items-center justify-center space-x-1.5"
//                     >
//                         <span>{loading ? t('auth.creatingAccount', 'Creating account...') : t('auth.signUpBtn', 'Create Account')}</span>
//                         {!loading && <ArrowRight className="w-4 h-4" />}
//                     </button>
//                 </form>
//
//                 {/* Footer Switch to Login */}
//                 <p className="text-center text-xs text-slate-500 dark:text-slate-400 pt-2 border-t border-slate-100 dark:border-slate-800">
//                     {t('auth.haveAccount', 'Already have an account?')}{' '}
//                     <Link to="/login" className="text-indigo-600 dark:text-indigo-400 font-semibold hover:underline">
//                         {t('auth.signInLink', 'Sign in')}
//                     </Link>
//                 </p>
//             </div>
//         </div>
//     );
// }