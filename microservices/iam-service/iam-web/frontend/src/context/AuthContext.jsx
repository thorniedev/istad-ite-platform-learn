import { useCallback, useEffect, useState } from 'react';
import { api } from '../lib/api';
import { AuthContext } from './useAuth.jsx';

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);

    const refreshUser = useCallback(async () => {
        try {
            const res = await api.get('/api/v1/auth/me');
            setUser(res.data?.authenticated ? res.data : null);
        } catch {
            setUser(null);
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        const controller = new AbortController();
        api
            .get('/api/v1/auth/me', { signal: controller.signal })
            .then((res) => {
                setUser(res.data?.authenticated ? res.data : null);
            })
            .catch((err) => {
                if (err.code !== 'ERR_CANCELED') {
                    setUser(null);
                }
            })
            .finally(() => {
                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            });

        return () => controller.abort();
    }, []);

    return (
        <AuthContext.Provider value={{ user, loading, isAuthenticated: !!user, refreshUser }}>
            {children}
        </AuthContext.Provider>
    );
}