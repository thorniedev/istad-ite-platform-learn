import React, { forwardRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { AlertCircle, CheckCircle2, Eye, EyeOff, Info, Lock, ShieldCheck, Smartphone, Fingerprint } from 'lucide-react';
import logoImg from '../../assets/logo.png';
import LanguageSwitcher from './LanguageSwitcher';

/* ------------------------------------------------------------------ */
/* Layout: brand panel (desktop) + form panel                          */
/* ------------------------------------------------------------------ */
export default function AuthLayout({ title, subtitle, children, footer }) {
    const { t } = useTranslation();

    const points = [
        { icon: Fingerprint, text: t('auth.brandPoint1', 'One account for every ISTAD service') },
        { icon: ShieldCheck, text: t('auth.brandPoint2', 'Secured with industry-standard OAuth 2.0') },
        { icon: Smartphone, text: t('auth.brandPoint3', 'Sign in with Google, GitHub, Facebook or Telegram') }
    ];

    return (
        <div className="min-h-screen grid lg:grid-cols-[minmax(0,5fr)_minmax(0,6fr)] bg-white dark:bg-slate-950">
            {/* Brand panel */}
            <aside className="relative hidden lg:flex flex-col justify-between overflow-hidden bg-[#10153f] text-white p-12">
                {/* seal-inspired concentric rings */}
                <svg className="absolute -right-40 -bottom-40 w-[640px] h-[640px] text-white/[0.06]" viewBox="0 0 200 200" fill="none" aria-hidden="true">
                    {[95, 78, 61, 44, 27].map((r) => (
                        <circle key={r} cx="100" cy="100" r={r} stroke="currentColor" strokeWidth="1.2" />
                    ))}
                </svg>

                <div className="relative flex items-center gap-3">
                    <img src={logoImg} alt="ISTAD" className="h-11 w-11 rounded-full bg-white p-0.5 object-contain" />
                    <span className="text-lg font-semibold tracking-tight">ISTAD IAM</span>
                </div>

                <div className="relative flex-1 flex flex-col justify-center max-w-md">
                    <h2 className="text-3xl xl:text-4xl font-semibold leading-tight tracking-tight">
                        {t('auth.brandHeadline', 'One identity for everything you do at ISTAD.')}
                    </h2>
                    <ul className="mt-8 space-y-4">
                        {points.map(({ icon: Icon, text }) => (
                            <li key={text} className="flex items-start gap-3 text-[15px] text-indigo-100/90">
                                <span className="mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-white/10">
                                    <Icon className="w-4 h-4" />
                                </span>
                                <span className="pt-1">{text}</span>
                            </li>
                        ))}
                    </ul>
                </div>

                <p className="relative text-xs text-indigo-200/60">
                    © {new Date().getFullYear()} ISTAD
                </p>
            </aside>

            {/* Form panel */}
            <main className="flex flex-col bg-slate-50 dark:bg-slate-900 lg:bg-white lg:dark:bg-slate-950">
                <header className="flex items-center justify-between px-5 sm:px-8 pt-5">
                    <div className="flex items-center gap-2 lg:invisible">
                        <img src={logoImg} alt="ISTAD" className="h-9 w-9 object-contain" />
                        <span className="text-sm font-semibold text-slate-800 dark:text-slate-100">ISTAD IAM</span>
                    </div>
                    <LanguageSwitcher />
                </header>

                <div className="flex-1 flex items-center justify-center px-5 sm:px-8 py-8">
                    <div className="w-full max-w-[26rem]">
                        <h1 className="text-3xl font-bold tracking-tight text-slate-900 dark:text-slate-50">{title}</h1>
                        <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">{subtitle}</p>

                        <div className="mt-7 space-y-5">{children}</div>

                        {footer && (
                            <p className="mt-8 text-center text-sm text-slate-500 dark:text-slate-400">{footer}</p>
                        )}
                    </div>
                </div>
            </main>
        </div>
    );
}

/* ------------------------------------------------------------------ */
/* Alert                                                               */
/* ------------------------------------------------------------------ */
const ALERT_STYLES = {
    error: { box: 'bg-red-50 border-red-200 text-red-700 dark:bg-red-950/50 dark:border-red-900 dark:text-red-300', icon: AlertCircle },
    success: { box: 'bg-emerald-50 border-emerald-200 text-emerald-700 dark:bg-emerald-950/50 dark:border-emerald-900 dark:text-emerald-300', icon: CheckCircle2 },
    info: { box: 'bg-sky-50 border-sky-200 text-sky-700 dark:bg-sky-950/50 dark:border-sky-900 dark:text-sky-300', icon: Info }
};

export function Alert({ type = 'info', children }) {
    const { box, icon: Icon } = ALERT_STYLES[type];
    return (
        <div role={type === 'error' ? 'alert' : 'status'} className={`flex items-start gap-2.5 rounded-xl border px-3.5 py-3 text-sm ${box}`}>
            <Icon className="w-4 h-4 mt-0.5 shrink-0" />
            <span>{children}</span>
        </div>
    );
}

/* ------------------------------------------------------------------ */
/* Field (works with react-hook-form's register())                     */
/* ------------------------------------------------------------------ */
const inputBase =
    'w-full h-11 rounded-xl border bg-white dark:bg-slate-900 text-sm text-slate-900 dark:text-slate-100 placeholder:text-slate-400 dark:placeholder:text-slate-500 transition focus:outline-none focus:ring-4';
const inputOk = 'border-slate-300 dark:border-slate-700 focus:border-indigo-500 focus:ring-indigo-500/15';
const inputBad = 'border-red-400 dark:border-red-500 focus:border-red-500 focus:ring-red-500/15';

export const Field = forwardRef(function Field(
    { label, labelRight, icon: Icon, error, rightSlot, className = '', id, ...rest },
    ref
) {
    const inputId = id || rest.name;
    return (
        <div className={className}>
            <div className="flex items-center justify-between mb-1.5">
                <label htmlFor={inputId} className="text-sm font-medium text-slate-700 dark:text-slate-300">
                    {label}
                </label>
                {labelRight}
            </div>
            <div className="relative">
                {Icon && <Icon className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />}
                <input
                    id={inputId}
                    ref={ref}
                    aria-invalid={!!error}
                    aria-describedby={error ? `${inputId}-error` : undefined}
                    className={`${inputBase} ${error ? inputBad : inputOk} ${Icon ? 'pl-10' : 'pl-3.5'} ${rightSlot ? 'pr-11' : 'pr-3.5'}`}
                    {...rest}
                />
                {rightSlot && <div className="absolute right-1.5 top-1/2 -translate-y-1/2">{rightSlot}</div>}
            </div>
            {error && (
                <p id={`${inputId}-error`} className="mt-1.5 flex items-center gap-1 text-xs text-red-600 dark:text-red-400">
                    <AlertCircle className="w-3.5 h-3.5 shrink-0" />
                    {error}
                </p>
            )}
        </div>
    );
});

/* Password input with show/hide toggle */
export const PasswordField = forwardRef(function PasswordField({ label, error, ...rest }, ref) {
    const { t } = useTranslation();
    const [show, setShow] = useState(false);
    return (
        <Field
            ref={ref}
            label={label}
            error={error}
            icon={Lock}
            type={show ? 'text' : 'password'}
            rightSlot={
                <button
                    type="button"
                    onClick={() => setShow((s) => !s)}
                    aria-label={show ? t('auth.hidePassword', 'Hide password') : t('auth.showPassword', 'Show password')}
                    className="h-8 w-8 flex items-center justify-center rounded-lg text-slate-400 hover:text-slate-600 dark:hover:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
                >
                    {show ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
            }
            {...rest}
        />
    );
});

/* Primary button with loading spinner */
export function SubmitButton({ loading, children }) {
    return (
        <button
            type="submit"
            disabled={loading}
            className="w-full h-11 inline-flex items-center justify-center gap-2 rounded-xl bg-indigo-600 hover:bg-indigo-700 active:scale-[0.99] disabled:opacity-60 disabled:cursor-not-allowed text-white text-sm font-semibold shadow-sm focus:outline-none focus-visible:ring-4 focus-visible:ring-indigo-500/30 transition"
        >
            {loading && (
                <svg className="w-4 h-4 animate-spin" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                    <circle cx="12" cy="12" r="10" stroke="currentColor" strokeOpacity="0.3" strokeWidth="4" />
                    <path d="M22 12a10 10 0 0 0-10-10" stroke="currentColor" strokeWidth="4" strokeLinecap="round" />
                </svg>
            )}
            {children}
        </button>
    );
}