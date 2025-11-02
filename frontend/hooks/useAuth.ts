import { useEffect, useCallback } from 'react';
import { useRouter } from 'next/router';
import { useUser } from '../context/UserContext';
import { authApi } from '../utils/api';

interface LoginCredentials {
  email: string;
  password: string;
  rememberMe?: boolean;
}

interface LoginResponse {
  success: boolean;
  user?: any;
  error?: string;
}

export const useAuth = () => {
  const { 
    user, 
    isAuthenticated, 
    isLoading, 
    isInitialized, 
    login, 
    logout, 
    refreshUser 
  } = useUser();
  const router = useRouter();

  // Auto-refresh user data periodically (every 5 minutes)
  useEffect(() => {
    if (!isAuthenticated || !isInitialized) return;

    const interval = setInterval(() => {
      refreshUser();
    }, 5 * 60 * 1000); // 5 minutes

    return () => clearInterval(interval);
  }, [isAuthenticated, isInitialized, refreshUser]);

  // Handle authentication on route changes
  useEffect(() => {
    if (!isInitialized) return;

    const publicRoutes = ['/','/index', '/login', '/signup', '/signin'];
    const currentPath = router.pathname;

    // If user is not authenticated and trying to access protected route
    if (!isAuthenticated && !publicRoutes.includes(currentPath)) {
      router.push('/login');
    }

    // If user is authenticated and trying to access login/signup pages
    if (isAuthenticated && (currentPath === '/login' || currentPath === '/signup' || currentPath === '/signin')) {
      router.push('/dashboard');
    }
  }, [isAuthenticated, isInitialized, router]);

  const handleLogin = useCallback(async (credentials: LoginCredentials): Promise<LoginResponse> => {
    try {
      const response = await authApi.login({
        email: credentials.email,
        password: credentials.password
      });

      if (response.ok) {
        const userData = await response.json();
        
        // Set remember me preference
        if (credentials.rememberMe) {
          localStorage.setItem('adsummary_remember_me', 'true');
        } else {
          localStorage.removeItem('adsummary_remember_me');
        }

        // Refresh user data to get complete user information
        await refreshUser();
        
        return { success: true, user: userData };
      } else {
        const errorData = await response.json();
        return { success: false, error: errorData.message || 'Login failed' };
      }
    } catch (error) {
      console.error('Login error:', error);
      return { success: false, error: 'Network error. Please try again.' };
    }
  }, [login]);

  const handleLogout = useCallback(async () => {
    await logout();
  }, [logout]);

  const requireAuth = useCallback((redirectTo: string = '/login') => {
    if (!isAuthenticated && isInitialized) {
      router.push(redirectTo);
      return false;
    }
    return isAuthenticated;
  }, [isAuthenticated, isInitialized, router]);

  const requireGuest = useCallback((redirectTo: string = '/dashboard') => {
    if (isAuthenticated && isInitialized) {
      router.push(redirectTo);
      return false;
    }
    return !isAuthenticated;
  }, [isAuthenticated, isInitialized, router]);

  return {
    // State
    user,
    isAuthenticated,
    isLoading,
    isInitialized,
    
    // Actions
    login: handleLogin,
    logout: handleLogout,
    refreshUser,
    
    // Utilities
    requireAuth,
    requireGuest
  };
};

// Legacy hook for backward compatibility
export const useFetchCurrentUser = () => {
  const { refreshUser } = useUser();
  
  useEffect(() => {
    // This is now handled automatically by the UserContext
    // Just trigger a refresh if needed
    refreshUser();
  }, [refreshUser]);
};
