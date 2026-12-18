import React, { useState, useEffect, useRef } from 'react';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../../context/AuthContext';
import { Camera, CheckCircle2, AlertCircle, Loader2 } from 'lucide-react';
import axios from 'axios';

export default function Profile() {
    const { t } = useTranslation();
    const { user } = useAuth();
    const fileInputRef = useRef(null);

    const [profile, setProfile] = useState(null);
    const [givenName, setGivenName] = useState('');
    const [familyName, setFamilyName] = useState('');
    const [nickname, setNickname] = useState('');
    const [phoneNumber, setPhoneNumber] = useState('');
    const [locale, setLocale] = useState('en');
    const [pictureUrl, setPictureUrl] = useState('');

    const [uploading, setUploading] = useState(false);
    const [saving, setSaving] = useState(false);
    const [feedback, setFeedback] = useState({ type: '', text: '' });

    useEffect(() => {
        axios.get('/api/v1/account/profile')
            .then(res => {
                const data = res.data;
                setProfile(data);
                setGivenName(data.givenName || '');
                setFamilyName(data.familyName || '');
                setNickname(data.nickname || '');
                setPhoneNumber(data.phoneNumber || '');
                setLocale(data.locale || 'en');
                setPictureUrl(data.pictureUrl || '');
            })
            .catch(() => {
                if (user?.name) {
                    const parts = user.name.split(' ');
                    setGivenName(parts[0] || '');
                    setFamilyName(parts.slice(1).join(' ') || '');
                }
            });
    }, [user]);

    // Handle avatar photo selection and upload
    const handleAvatarChange = async (e) => {
        const file = e.target.files?.[0];
        if (!file) return;

        setUploading(true);
        setFeedback({ type: '', text: '' });
        const formData = new FormData();
        formData.append('file', file);
        formData.append('folder', 'avatars');

        try {
            const res = await axios.post('/api/v1/media/upload', formData, {
                headers: { 'Content-Type': 'multipart/form-data' }
            });
            const newUrl = res.data.url;
            setPictureUrl(newUrl);

            // Auto-save picture URL to profile
            await axios.put('/api/v1/account/profile', {
                givenName,
                familyName,
                nickname,
                phoneNumber,
                locale,
                pictureUrl: newUrl
            });
            setFeedback({ type: 'success', text: 'Profile picture updated successfully.' });
        } catch (err) {
            setFeedback({ type: 'error', text: 'Failed to upload photo. Please try again.' });
        } finally {
            setUploading(false);
        }
    };

    const handleSave = async (e) => {
        e.preventDefault();
        setSaving(true);
        setFeedback({ type: '', text: '' });
        try {
            const res = await axios.put('/api/v1/account/profile', {
                givenName,
                familyName,
                nickname,
                phoneNumber,
                locale,
                pictureUrl
            });
            setProfile(res.data);
            setFeedback({ type: 'success', text: 'Personal information updated successfully.' });
            setTimeout(() => setFeedback({ type: '', text: '' }), 4000);
        } catch (err) {
            const msg = err.response?.data?.detail || err.response?.data?.message || 'Failed to update personal information.';
            setFeedback({ type: 'error', text: msg });
        } finally {
            setSaving(false);
        }
    };

    const initials = (givenName || user?.username || 'U').slice(0, 2).toUpperCase();

    return (
        <div className="max-w-4xl mx-auto space-y-8">
            <div>
                <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
                    {t('nav.profile', 'Personal info')}
                </h1>
                <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
                    Manage your profile details and preferences across ISTAD services.
                </p>
            </div>

            {feedback.text && (
                <div className={`p-3 text-xs font-semibold rounded-xl flex items-center space-x-2 border ${
                    feedback.type === 'success'
                        ? 'bg-emerald-50 border-emerald-200 text-emerald-700'
                        : 'bg-red-50 border-red-200 text-red-700'
                }`}>
                    {feedback.type === 'success' ? <CheckCircle2 className="w-4 h-4" /> : <AlertCircle className="w-4 h-4" />}
                    <span>{feedback.text}</span>
                </div>
            )}

            {/* Basic Info Card */}
            <div className="bg-white dark:bg-slate-950 rounded-2xl border border-slate-200 dark:border-slate-800 p-8 shadow-sm space-y-6">
                <h2 className="text-base font-bold text-slate-800 dark:text-slate-100">Basic info</h2>

                {/* Profile Photo Row with Click-to-Upload */}
                <div className="flex items-center justify-between pb-6 border-b border-slate-100 dark:border-slate-800">
                    <div>
                        <p className="text-xs font-semibold text-slate-700 dark:text-slate-300">Profile picture</p>
                        <p className="text-xs text-slate-400">Click the photo to upload a new avatar via media-service.</p>
                    </div>

                    <div className="relative group">
                        <input
                            type="file"
                            ref={fileInputRef}
                            onChange={handleAvatarChange}
                            accept="image/*"
                            className="hidden"
                        />
                        <button
                            type="button"
                            onClick={() => fileInputRef.current?.click()}
                            disabled={uploading}
                            className="relative w-16 h-16 rounded-full overflow-hidden border-2 border-indigo-200 dark:border-indigo-800 hover:opacity-90 transition focus:outline-none focus:ring-2 focus:ring-indigo-500"
                            title="Click to change profile picture"
                        >
                            {pictureUrl ? (
                                <img src={pictureUrl} alt="Avatar" className="w-full h-full object-cover" />
                            ) : (
                                <div className="w-full h-full bg-indigo-100 text-indigo-700 font-bold flex items-center justify-center text-xl">
                                    {initials}
                                </div>
                            )}

                            {/* Camera Overlay */}
                            <div className="absolute inset-0 bg-black/40 flex items-center justify-center opacity-0 group-hover:opacity-100 transition text-white">
                                {uploading ? <Loader2 className="w-5 h-5 animate-spin" /> : <Camera className="w-5 h-5" />}
                            </div>
                        </button>
                    </div>
                </div>

                <form onSubmit={handleSave} className="space-y-6">
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div>
                            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">First Name</label>
                            <input
                                type="text"
                                required
                                value={givenName}
                                onChange={(e) => setGivenName(e.target.value)}
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                            />
                        </div>
                        <div>
                            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">Last Name</label>
                            <input
                                type="text"
                                value={familyName}
                                onChange={(e) => setFamilyName(e.target.value)}
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                            />
                        </div>
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                        <div>
                            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">Nickname</label>
                            <input
                                type="text"
                                value={nickname}
                                onChange={(e) => setNickname(e.target.value)}
                                placeholder="Preferred call sign"
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                            />
                        </div>
                        <div>
                            <label className="block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1">Phone Number</label>
                            <input
                                type="text"
                                value={phoneNumber}
                                onChange={(e) => setPhoneNumber(e.target.value)}
                                placeholder="+855 12 345 678"
                                className="w-full px-3.5 py-2 text-sm bg-white dark:bg-slate-900 border border-slate-300 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                            />
                        </div>
                    </div>

                    <div className="flex justify-end pt-4">
                        <button
                            type="submit"
                            disabled={saving}
                            className="px-6 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl text-xs shadow-md transition disabled:opacity-50"
                        >
                            {saving ? 'Saving...' : 'Save changes'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}