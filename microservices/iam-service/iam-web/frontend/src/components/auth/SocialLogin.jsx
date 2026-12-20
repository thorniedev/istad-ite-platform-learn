import { useTranslation } from 'react-i18next';
import { Send } from 'lucide-react';
import SocialIcon from '../shared/SocialIcon';

const TELEGRAM_URL = import.meta.env.VITE_TELEGRAM_AUTH_URL || '';
const FACEBOOK_ENABLED = import.meta.env.VITE_ENABLE_FACEBOOK_LOGIN === 'true';

const socialBtn =
    'h-11 inline-flex items-center justify-center gap-2 rounded-xl border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-900 text-sm font-medium text-slate-700 dark:text-slate-200 hover:bg-slate-50 dark:hover:bg-slate-800 hover:border-slate-300 dark:hover:border-slate-600 focus:outline-none focus-visible:ring-4 focus-visible:ring-indigo-500/20 transition';

export default function SocialLogin({ dividerLabel }) {
    const { t } = useTranslation();
    const cols = FACEBOOK_ENABLED ? 'grid-cols-3' : 'grid-cols-2';

    return (
        <div className="space-y-4">
            <div className="flex items-center gap-3">
                <span className="h-px flex-1 bg-slate-200 dark:bg-slate-800" />
                <span className="text-xs text-slate-400">{dividerLabel || t('auth.orContinueWith', 'or continue with')}</span>
                <span className="h-px flex-1 bg-slate-200 dark:bg-slate-800" />
            </div>

            <div className={`grid ${cols} gap-2.5`}>
                <a href="/oauth2/authorization/google" className={socialBtn} aria-label="Google">
                    <SocialIcon provider="google" className="w-[18px] h-[18px]" />
                    <span className="hidden sm:inline">Google</span>
                </a>

                <a href="/oauth2/authorization/github" className={socialBtn} aria-label="GitHub">
                    <SocialIcon provider="github" className="w-[18px] h-[18px]" />
                    <span className="hidden sm:inline">GitHub</span>
                </a>

                {FACEBOOK_ENABLED && (
                    <a href="/oauth2/authorization/facebook" className={socialBtn} aria-label="Facebook">
                        <SocialIcon provider="facebook" className="w-[18px] h-[18px]" />
                        <span className="hidden sm:inline">Facebook</span>
                    </a>
                )}
            </div>

            {TELEGRAM_URL && (
                <a
                    href={TELEGRAM_URL}
                    className="h-11 w-full inline-flex items-center justify-center gap-2 rounded-xl bg-[#2AABEE] hover:bg-[#229ED9] text-white text-sm font-semibold shadow-sm focus:outline-none focus-visible:ring-4 focus-visible:ring-sky-400/40 transition"
                >
                    <Send className="w-4 h-4 fill-current" />
                    {t('auth.telegramBtn', 'Continue with Telegram')}
                </a>
            )}
        </div>
    );
}