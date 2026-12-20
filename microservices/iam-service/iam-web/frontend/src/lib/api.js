import axios from 'axios';

export const api = axios.create({
    withCredentials: true,
});

export function getApiError(err, fallback = 'Request failed. Please try again.') {
    return err?.response?.data?.detail || err?.response?.data?.error || err?.response?.data?.message || fallback;
}

export function isAdminUser(user) {
    const roles = Array.isArray(user?.roles) ? user.roles : user?.roles ? Array.from(user.roles) : [];
    return roles.some((r) => r === 'ADMIN' || r === 'ROLE_ADMIN' || r?.name === 'ADMIN' || r?.name === 'ROLE_ADMIN');
}

export function isSafeRelativeUrl(url) {
    return typeof url === 'string' && url.startsWith('/') && !url.startsWith('//');
}