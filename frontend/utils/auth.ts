// Authentication utility functions

export const AUTH_STORAGE_KEYS = {
  USER: 'adsummary_user',
  REMEMBER_ME: 'adsummary_remember_me',
  TOKEN: 'adsummary_token'
} as const;

export const PUBLIC_ROUTES = [
  '/index',
  '/login', 
  '/signup',
  '/signin',
  '/'
] as const;

export const PROTECTED_ROUTES = [
  '/dashboard',
  '/profile',
  '/subscription',
  '/reports'
] as const;

export const ADMIN_ROUTES = [
  '/admin',
  '/admin/users',
  '/admin/settings'
] as const;

/**
 * Check if a route is public (doesn't require authentication)
 */
export const isPublicRoute = (pathname: string): boolean => {
  return PUBLIC_ROUTES.some(route => pathname === route || pathname.startsWith(route + '/'));
};

/**
 * Check if a route is protected (requires authentication)
 */
export const isProtectedRoute = (pathname: string): boolean => {
  return PROTECTED_ROUTES.some(route => pathname === route || pathname.startsWith(route + '/'));
};

/**
 * Check if a route requires admin privileges
 */
export const isAdminRoute = (pathname: string): boolean => {
  return ADMIN_ROUTES.some(route => pathname === route || pathname.startsWith(route + '/'));
};

/**
 * Get the appropriate redirect URL based on user role and current route
 */
export const getRedirectUrl = (userRole: string, currentPath: string): string => {
  // If user is on a public route and authenticated, redirect to dashboard
  if (isPublicRoute(currentPath)) {
    return '/dashboard';
  }
  
  // If user is on an admin route but not admin, redirect to dashboard
  if (isAdminRoute(currentPath) && userRole !== 'admin') {
    return '/dashboard';
  }
  
  // Default redirect for unauthenticated users
  return '/login';
};

/**
 * Format user display name
 */
export const formatUserDisplayName = (firstname: string, lastname: string): string => {
  return `${firstname} ${lastname}`.trim();
};

/**
 * Get user initials for avatar
 */
export const getUserInitials = (firstname: string, lastname: string): string => {
  const first = firstname?.charAt(0)?.toUpperCase() || '';
  const last = lastname?.charAt(0)?.toUpperCase() || '';
  return `${first}${last}`;
};

/**
 * Check if user has required role
 */
export const hasRole = (userRole: string, requiredRole: string): boolean => {
  const roleHierarchy = {
    'admin': 3,
    'manager': 2,
    'user': 1
  };
  
  const userLevel = roleHierarchy[userRole as keyof typeof roleHierarchy] || 0;
  const requiredLevel = roleHierarchy[requiredRole as keyof typeof roleHierarchy] || 0;
  
  return userLevel >= requiredLevel;
};

/**
 * Clear all authentication data from storage
 */
export const clearAuthData = (): void => {
  localStorage.removeItem(AUTH_STORAGE_KEYS.USER);
  localStorage.removeItem(AUTH_STORAGE_KEYS.REMEMBER_ME);
  localStorage.removeItem(AUTH_STORAGE_KEYS.TOKEN);
  sessionStorage.removeItem(AUTH_STORAGE_KEYS.USER);
  sessionStorage.removeItem(AUTH_STORAGE_KEYS.TOKEN);
};
