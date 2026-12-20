import { useState } from 'react';

export default function Avatar({ src, name = 'User', size = 'w-9 h-9', rounded = 'rounded-full', textSize = 'text-xs', className = '' }) {
    const [brokenSrc, setBrokenSrc] = useState(null);
    const broken = brokenSrc === src;

    const initials = (name || 'U')
        .trim()
        .split(/\s+/)
        .map((p) => p[0])
        .join('')
        .slice(0, 2)
        .toUpperCase();

    if (src && !broken) {
        return (
            <img
                src={src}
                alt={name}
                referrerPolicy="no-referrer"
                onError={() => setBrokenSrc(src)}
                className={`${size} ${rounded} object-cover border border-slate-200 dark:border-slate-700 shrink-0 ${className}`}
            />
        );
    }

    return (
        <div
            className={`${size} ${rounded} bg-indigo-100 dark:bg-indigo-950 text-indigo-700 dark:text-indigo-300 font-bold flex items-center justify-center shrink-0 ${textSize} ${className}`}
            aria-label={name}
        >
            {initials}
        </div>
    );
}