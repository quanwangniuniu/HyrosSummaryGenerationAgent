// context/UserContext.tsx
import { createContext, useContext, ReactNode, useState, useEffect, useCallback } from "react";
import { useRouter } from "next/router";
import { authApi } from "../utils/api";

interface User {
  userId: number;
  orgId: number;
  firstname: string;
  lastname: string;
  email: string;
  role: string;
  bio: string;
  company: string;
  phone: string;
  industry: string;
}

interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  isInitialized: boolean;
}

interface AuthContextType extends AuthState {
  login: (userData: User) => void;
  logout: () => Promise<void>;
  refreshUser: () => Promise<void>;
  setUser: (user: User | null) => void;
}

const UserContext = createContext<AuthContextType | undefined>(undefined);

// Storage keys
const USER_STORAGE_KEY = 'adsummary_user';
const REMEMBER_ME_KEY = 'adsummary_remember_me';

export const UserProvider = ({ children }: { children: ReactNode }) => {
  const router = useRouter();
  const [authState, setAuthState] = useState<AuthState>({
    user: null,
    isAuthenticated: false,
    isLoading: true,
    isInitialized: false
  });

  // Load user from storage on mount
  useEffect(() => {
    const initializeAuth = async () => {
      try {
        const rememberMe = localStorage.getItem(REMEMBER_ME_KEY) === 'true';
        const storage = rememberMe ? localStorage : sessionStorage;
        const storedUser = storage.getItem(USER_STORAGE_KEY);
        
        if (storedUser) {
          const userData = JSON.parse(storedUser);
          setAuthState(prev => ({
            ...prev,
            user: userData,
            isAuthenticated: true,
            isLoading: false,
            isInitialized: true
          }));
        } else {
          // No stored user, check with backend
          if(!router.pathname.startsWith('/share')){
            await refreshUser();

          }

        }
      } catch (error) {
        console.error('Error initializing auth:', error);
        setAuthState(prev => ({
          ...prev,
          isLoading: false,
          isInitialized: true
        }));
      }
    };

    initializeAuth();
  }, []);

  // Save user to storage when user changes
  useEffect(() => {
    if (authState.user) {

      const rememberMe = localStorage.getItem(REMEMBER_ME_KEY) === 'true';
      const storage = rememberMe ? localStorage : sessionStorage;
      storage.setItem(USER_STORAGE_KEY, JSON.stringify(authState.user));

    } 
    else {

      // Clear storage when user is null
      localStorage.removeItem(USER_STORAGE_KEY);
      sessionStorage.removeItem(USER_STORAGE_KEY);

    }
  }, [authState.user]);

  const login = useCallback((userData: User) => {
    setAuthState({
      user: userData,
      isAuthenticated: true,
      isLoading: false,
      isInitialized: true
    });
  }, []);

  const logout = useCallback(async () => {
    try {
      // Call backend logout endpoint
      await authApi.logout();
    } catch (error) {
      console.error('Error during logout:', error);
    } finally {
      // Clear all auth state and storage
      setAuthState({
        user: null,
        isAuthenticated: false,
        isLoading: false,
        isInitialized: true
      });
      
      localStorage.removeItem(USER_STORAGE_KEY);
      sessionStorage.removeItem(USER_STORAGE_KEY);
      localStorage.removeItem(REMEMBER_ME_KEY);
      
      // Redirect to login page
      router.push('/login');
    }
  }, [router]);

  const refreshUser = useCallback(async () => {
    setAuthState(prev => ({ ...prev, isLoading: true }));
    
    try {
      const response = await authApi.getCurrentUser();

      if (response.ok) {
        const userData = await response.json();
        const user: User = {
          userId: userData.userId,
          orgId: userData.orgId,
          email: userData.email,
          firstname: userData.firstname,
          lastname: userData.lastname,
          role: userData.role,
          bio: userData.bio || "THIS IS A TEST BIO FOR USER PROFILE",
          company: userData.company,
          phone: userData.phone || "THIS IS A TEST PHONE NUMBER",
          industry: userData.industry
        };

        setAuthState({
          user,
          isAuthenticated: true,
          isLoading: false,
          isInitialized: true
        });
      } else {
        // User not authenticated
        console.log('User not authenticated, status:', response.status);
        setAuthState({
          user: null,
          isAuthenticated: false,
          isLoading: false,
          isInitialized: true
        });
      }
    } catch (error) {
      console.error('Error refreshing user:', error);
      // Don't fail completely on network errors - just mark as not authenticated
      setAuthState({
        user: null,
        isAuthenticated: false,
        isLoading: false,
        isInitialized: true
      });
    }
  }, []);

  const setUser = useCallback((user: User | null) => {
    setAuthState(prev => ({
      ...prev,
      user,
      isAuthenticated: !!user
    }));
  }, []);

  const contextValue: AuthContextType = {
    ...authState,
    login,
    logout,
    refreshUser,
    setUser
  };

  return (
    <UserContext.Provider value={contextValue}>
      {children}
    </UserContext.Provider>
  );
};

export const useUser = () => {
  const context = useContext(UserContext);
  if (!context) throw new Error("useUser must be used within UserProvider");
  return context;
};

// Export storage utilities for external use
export const setRememberMe = (remember: boolean) => {
  if (remember) {
    localStorage.setItem(REMEMBER_ME_KEY, 'true');
  } else {
    localStorage.removeItem(REMEMBER_ME_KEY);
  }
};
