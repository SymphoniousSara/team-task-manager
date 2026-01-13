import { createContext, useContext, useState, useEffect } from 'react';
import type { User } from '../types';

interface AuthContextType {
    user: User | null;
    loading: boolean;
    isAuthenticated: boolean;
    logout: () => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
    const [user, setUser] = useState<User | null>(null);
    const [loading, setLoading] = useState<boolean>(true);

    useEffect(() => {
        checkAuth();
    }, []);

    // Watch for user becoming null (logged out)
    useEffect(() => {
        if (!loading && !user && window.location.pathname !== '/' && window.location.pathname !== '/oauth-success') {
            console.log('User logged out, redirecting to login');
            window.location.href = '/';
        }
    }, [user, loading]);

    const checkAuth = async () => {
        try {
            const response = await fetch('http://localhost:8081/api/users/me', {
                credentials: 'include',
            });
            
            if (response.ok) {
                const userData = await response.json();
                console.log('User authenticated:', userData);
                setUser(userData);
            } else {
                console.log('Not authenticated');
                setUser(null);
            }
        } catch (error) {
            console.error('Auth check failed:', error);
            setUser(null);
        } finally {
            setLoading(false);
        }
    };

    const logout = async () => {
        console.log('🚪 Logging out...');
        
        // Clear state first
        setUser(null);
        
        try {
            // Call backend to clear JWT cookie
            await fetch('http://localhost:8081/api/auth/logout', {
                method: 'POST',
                credentials: 'include',
            });
            console.log('✅ Backend logout successful');
        } catch (error) {
            console.error('❌ Backend logout error:', error);
        }
        
        // Clear all cookies on client side
        document.cookie.split(";").forEach((c) => {
            const cookieName = c.split("=")[0].trim();
            document.cookie = `${cookieName}=;expires=Thu, 01 Jan 1970 00:00:00 UTC;path=/;domain=localhost`;
            document.cookie = `${cookieName}=;expires=Thu, 01 Jan 1970 00:00:00 UTC;path=/`;
        });
        
        console.log(' Cookies cleared');
        console.log(' Redirecting to login...');
        
        // Force reload to login page
        setTimeout(() => {
            window.location.href = '/';
        }, 100);
    };

    return (
        <AuthContext.Provider 
            value={{ 
                user, 
                loading, 
                isAuthenticated: !!user,
                logout,
            }}
        >
            {children}
        </AuthContext.Provider>
    );
}

export function useAuth() {
    const context = useContext(AuthContext);
    if (context === undefined) {
        throw new Error('useAuth must be used within an AuthProvider');
    }
    return context;
}