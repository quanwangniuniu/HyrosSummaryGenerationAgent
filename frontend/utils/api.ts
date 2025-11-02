// API configuration with dynamic ngrok tunnel URL detection

interface NgrokTunnel {
  name: string;
  uri: string;
  public_url: string;
  proto: string;
  config: {
    addr: string;
    inspect: boolean;
  };
}

interface NgrokApiResponse {
  tunnels: NgrokTunnel[];
  uri: string;
}

let cachedNgrokUrl: string | null = null;

/**
 * Fetch the public tunnel URL from the ngrok API (asynchronously in the background)
 */
const fetchNgrokUrl = async (): Promise<string | null> => {
  try {
    const response = await fetch('http://localhost:4040/api/tunnels');
    if (!response.ok) {
      return null;
    }
    
    const data: NgrokApiResponse = await response.json();
    
    // Find the HTTPS tunnel (preferred) or HTTP tunnel
    const httpsTunnel = data.tunnels.find(t => t.proto === 'https');
    const httpTunnel = data.tunnels.find(t => t.proto === 'http');
    
    const tunnel = httpsTunnel || httpTunnel;
    
    if (tunnel) {
      console.log('✅ Detected ngrok tunnel:', tunnel.public_url);
      return tunnel.public_url;
    }
    
    return null;
  } catch (error) {
    // Fail silently without affecting normal use
    return null;
  }
};

/**
 * Initialize API URL (called at app startup)
 * This function attempts to fetch the dynamic ngrok URL and cache it
 */
export const initializeApiUrl = async (): Promise<void> => {
  if (process.env.NEXT_PUBLIC_API_URL) {
    // If an environment variable is set, skip ngrok detection
    return;
  }

  const ngrokUrl = await fetchNgrokUrl();
  if (ngrokUrl) {
    cachedNgrokUrl = ngrokUrl;
  }
};

/**
 * Get the base API URL (synchronous, compatible with existing code)
 */
export const getApiUrl = (): string => {
  // 1. Use environment variable first
  if (process.env.NEXT_PUBLIC_API_URL) {
    return process.env.NEXT_PUBLIC_API_URL;
  }

  // 2. Use cached ngrok URL
  if (cachedNgrokUrl) {
    return `${cachedNgrokUrl}/api`;
  }

  // 3. Fallback to local address
  return 'http://localhost/api';
};

/**
 * Get ngrok API URL (used only for wallet and payment APIs)
 */
const getNgrokApiUrl = (): string => {
  // If an ngrok tunnel is detected, force using its URL
  if (cachedNgrokUrl) {
    return `${cachedNgrokUrl}/api`;
  }
  // Otherwise, fall back to the default URL
  return getApiUrl();
};

/**
 * Generic API request wrapper (keeps original functionality unchanged)
 */
export const apiRequest = async (
  endpoint: string, 
  options: RequestInit = {}
): Promise<Response> => {
  const apiUrl = getApiUrl();
  const url = `${apiUrl}${endpoint.startsWith('/') ? endpoint : `/${endpoint}`}`;
  
  const defaultOptions: RequestInit = {
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
  };

  return fetch(url, { ...defaultOptions, ...options });
};

/**
 * ngrok-specific API request wrapper (used for wallet and payment)
 */
const ngrokApiRequest = async (
  endpoint: string, 
  options: RequestInit = {}
): Promise<Response> => {
  const apiUrl = getNgrokApiUrl();
  const url = `${apiUrl}${endpoint.startsWith('/') ? endpoint : `/${endpoint}`}`;
  
  const defaultOptions: RequestInit = {
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
  };

  return fetch(url, { ...defaultOptions, ...options });
};

// Auth API
export const authApi = {
  login: (credentials: { email: string; password: string }) =>
    apiRequest('/auth/login', {
      method: 'POST',
      body: JSON.stringify(credentials),
    }),
  
  logout: () =>
    apiRequest('/auth/logout', {
      method: 'POST',
    }),
  
  getCurrentUser: () =>
    apiRequest('/auth/currentUser'),
};

// Wallet API (uses ngrok URL)
export const walletApi = {
  getWallet: (userId: number, organizationId: number) =>
    ngrokApiRequest(`/wallet/user/${userId}/org/${organizationId}`),

  getTransactions: (walletId: number, page = 0, size = 10) =>
    ngrokApiRequest(`/wallet/transactions/${walletId}?page=${page}&size=${size}`),
  
  consumeTokens: (walletId: number, amount: number, reason: string, referenceId: string) =>
    ngrokApiRequest('/wallet/consume', {
      method: 'POST',
      body: JSON.stringify({ walletId, amount, reason, referenceId }),
    }),
};

// Payment API (uses ngrok URL)
export const paymentApi = {
  createCheckoutSession: (
    userId: string | number, 
    organizationId: string | number, 
    packageName: string,
    successUrl?: string,
    cancelUrl?: string
  ) => {
    const body: any = {
      userId,
      organizationId,
      packageName
    };
    
    if (successUrl) body.successUrl = successUrl;
    if (cancelUrl) body.cancelUrl = cancelUrl;
    
    return ngrokApiRequest('/payment/create-checkout-session', {
      method: 'POST',
      body: JSON.stringify(body)
    });
  },
  
  getPurchaseHistory: (organizationId: number, page = 0, size = 10) =>
    ngrokApiRequest(`/payment/history/org/${organizationId}?page=${page}&size=${size}`),
  
  getOrganizationStats: (organizationId: number) =>
    ngrokApiRequest(`/payment/stats/org/${organizationId}`),
  
  getAvailablePackages: () =>
    ngrokApiRequest('/payment/packages'),
};

// User API
export const userApi = {
  updateProfile: (profileData: any) =>
    apiRequest('/user/profile', {
      method: 'PUT',
      body: JSON.stringify(profileData),
    }),
};
