import React, { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Check, ChevronDown } from 'lucide-react';

/* Inline SVG flags: no extra packages, and they render on every OS
   (flag emojis do NOT render on Windows). */
export function FlagEN({ className = 'w-5 h-[14px]' }) {
    return (
        <svg className={className} viewBox="0 0 60 40" aria-hidden="true">
            <rect width="60" height="40" fill="#012169" />
            <path d="M0,0 L60,40 M60,0 L0,40" stroke="#fff" strokeWidth="7" />
            <path d="M0,0 L60,40 M60,0 L0,40" stroke="#C8102E" strokeWidth="3" />
            <path d="M30,0 V40 M0,20 H60" stroke="#fff" strokeWidth="12" />
            <path d="M30,0 V40 M0,20 H60" stroke="#C8102E" strokeWidth="7" />
        </svg>
    );
}

export function FlagKM({ className = 'w-5 h-[14px]' }) {
    return (
        <svg className={className} viewBox="0 0 60 40" aria-hidden="true">
            <rect width="60" height="40" fill="#032EA1" />
            <rect y="10" width="60" height="20" fill="#E00025" />
            <g fill="#fff">
                <rect x="17" y="25" width="26" height="3" />
                <rect x="20" y="22" width="20" height="3" />
                <rect x="24" y="19" width="12" height="3" />
                <path d="M30 10 L33.5 19 H26.5 Z" />
                <path d="M22.5 14.5 L26 19 H19 Z" />
                <path d="M37.5 14.5 L41 19 H34 Z" />
            </g>
        </svg>
    );
}

const LANGUAGES = [
    { code: 'en', short: 'EN', label: 'English', Flag: FlagEN },
    { code: 'km', short: 'ខ្មែរ', label: 'ភាសាខ្មែរ', Flag: FlagKM }
];

export default function LanguageSwitcher() {
    const { i18n } = useTranslation();
    const [open, setOpen] = useState(false);
    const rootRef = useRef(null);

    const current = i18n.language?.startsWith('km') ? 'km' : 'en';
    const active = LANGUAGES.find((l) => l.code === current);

    useEffect(() => {
        const onClick = (e) => {
            if (rootRef.current && !rootRef.current.contains(e.target)) setOpen(false);
        };
        const onKey = (e) => e.key === 'Escape' && setOpen(false);
        document.addEventListener('mousedown', onClick);
        document.addEventListener('keydown', onKey);
        return () => {
            document.removeEventListener('mousedown', onClick);
            document.removeEventListener('keydown', onKey);
        };
    }, []);

    const select = (code) => {
        i18n.changeLanguage(code);
        document.documentElement.lang = code;
        setOpen(false);
    };

    return (
        <div ref={rootRef} className="relative">
            <button
                type="button"
                onClick={() => setOpen((o) => !o)}
                aria-haspopup="listbox"
                aria-expanded={open}
                className="inline-flex items-center gap-2 h-9 pl-2.5 pr-2 rounded-full border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 text-xs font-semibold text-slate-700 dark:text-slate-200 hover:border-slate-300 dark:hover:border-slate-600 focus:outline-none focus-visible:ring-4 focus-visible:ring-indigo-500/20 transition"
            >
                <span className="rounded-[3px] overflow-hidden ring-1 ring-black/10 leading-none">
                    <active.Flag />
                </span>
                <span>{active.short}</span>
                <ChevronDown className={`w-3.5 h-3.5 text-slate-400 transition-transform ${open ? 'rotate-180' : ''}`} />
            </button>

            {open && (
                <ul
                    role="listbox"
                    className="absolute right-0 mt-2 w-44 z-20 p-1 rounded-xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 shadow-lg"
                >
                    {LANGUAGES.map(({ code, label, Flag }) => (
                        <li key={code} role="option" aria-selected={code === current}>
                            <button
                                type="button"
                                onClick={() => select(code)}
                                className="w-full flex items-center gap-3 px-2.5 py-2 rounded-lg text-sm text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800 transition"
                            >
                                <span className="rounded-[3px] overflow-hidden ring-1 ring-black/10 leading-none">
                                    <Flag className="w-6 h-4" />
                                </span>
                                <span className="flex-1 text-left">{label}</span>
                                {code === current && <Check className="w-4 h-4 text-indigo-600 dark:text-indigo-400" />}
                            </button>
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}