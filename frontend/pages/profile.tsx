import { useState, useEffect } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../styles/auth/profile.module.css';
import { useAuth } from '../hooks/useAuth';
import ProtectedRoute from '../components/ProtectedRoute';
import { walletApi, paymentApi, userApi } from '../utils/api';

interface UsageStats {
  reportsGenerated: number;
  apiCalls: number;
  storageUsed: string;
  teamMembers: number;
}

interface BillingInfo {
  plan: string;
  price: string;
  nextBilling: string;
  status: string;
}

export default function Profile() {
  const [isLoading, setIsLoading] = useState(false);
  const [dataLoading, setDataLoading] = useState(true);
  const [isEditing, setIsEditing] = useState(false);
  const [tokenBalance, setTokenBalance] = useState(0);
  const [walletStats, setWalletStats] = useState<any>(null);
  const [organizationStats, setOrganizationStats] = useState<any>(null);
  const [recentTransactions, setRecentTransactions] = useState<any[]>([]);

  const { user } = useAuth();

  const fetchUserStats = async () => {
    if (!user?.userId || !user?.orgId) return null;
    try {
      const walletResponse = await walletApi.getWallet(user.userId, user.orgId);
      if (!walletResponse.ok) throw new Error('Failed to fetch wallet');
      const wallet = await walletResponse.json();
      
      const statsResponse = await walletApi.getTransactions(wallet.walletId, 0, 5);
      if (!statsResponse.ok) throw new Error('Failed to fetch wallet stats');
      const stats = await statsResponse.json();
      
      return { wallet, stats };
    } catch (error) {
      console.error('Error fetching user stats:', error);
      return null;
    }
  };

  const fetchOrganizationStats = async () => {
    if (!user?.orgId) return null;
    try {
      const response = await paymentApi.getOrganizationStats(user.orgId);
      if (!response.ok) throw new Error('Failed to fetch organization stats');
      return await response.json();
    } catch (error) {
      console.error('Error fetching organization stats:', error);
      return null;
    }
  };

  useEffect(() => {
    const loadUserData = async () => {
      if (!user?.userId || !user?.orgId) {
        setDataLoading(false);
        return;
      }

      try {
        setDataLoading(true);
        
        const [userStats, orgStats] = await Promise.all([
          fetchUserStats(),
          fetchOrganizationStats()
        ]);

        if (userStats) {
          setTokenBalance(userStats.wallet.balance || 0);
          setWalletStats(userStats.stats);
          setRecentTransactions(userStats.stats.content || []);
        }

        if (orgStats) {
          setOrganizationStats(orgStats);
        }
      } catch (error) {
        console.error('Error loading user data:', error);
      } finally {
        setDataLoading(false);
      }
    };

    loadUserData();
  }, [user?.userId, user?.orgId]);

  const getUsageStats = (): UsageStats => {
    return {
      reportsGenerated: walletStats?.totalElements || 0,
      apiCalls: organizationStats?.total_consumed || 0,
      storageUsed: '2.4 GB',
      teamMembers: 12
    };
  };

  const getBillingInfo = (): BillingInfo => {
    return {
      plan: 'Professional Plan',
      price: organizationStats?.total_revenue 
        ? `$${organizationStats.total_revenue}` 
        : '$0',
      nextBilling: 'Next billing cycle',
      status: 'Active'
    };
  };

  const [securitySettings, setSecuritySettings] = useState({
    twoFactorAuth: true,
    passwordExpiry: false,
    sessionTimeout: true,
    loginNotifications: true
  });

  const [notificationSettings, setNotificationSettings] = useState({
    emailNotifications: true,
    pushNotifications: false,
    weeklyReports: true,
    productUpdates: true,
    marketingEmails: false
  });

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    console.log('Form field changed:', name, value);
  };

  const handleSave = async () => {
    if (!user) return;
    
    setIsLoading(true);
    try {
      const profileData = {
        userId: user.userId,
        firstname: user.firstname,
        lastname: user.lastname,
        email: user.email,
        phone: user.phone,
        company: user.company,
        industry: user.industry,
        bio: user.bio
      };

      const result = await userApi.updateProfile(profileData);
      if (result) {
        alert('Profile updated successfully!');
        setIsEditing(false);
      } else {
        alert('Failed to update profile. Please try again.');
      }
    } catch (error) {
      console.error('Error saving profile:', error);
      alert('Failed to update profile. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  const toggleSecuritySetting = (setting: keyof typeof securitySettings) => {
    setSecuritySettings(prev => ({
      ...prev,
      [setting]: !prev[setting]
    }));
  };

  const toggleNotificationSetting = (setting: keyof typeof notificationSettings) => {
    setNotificationSettings(prev => ({
      ...prev,
      [setting]: !prev[setting]
    }));
  };

  const handleDeleteAccount = () => {
    if (confirm('Are you sure you want to delete your account? This action cannot be undone.')) {
      console.log('Account deletion requested');
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  if (!user || dataLoading) {
    return (
      <div className={styles.container}>
        <div className={styles.loading}>
          <div className={styles.loadingSpinner}></div>
          <p>{!user ? 'Loading user data...' : 'Loading profile data...'}</p>
        </div>
      </div>
    );
  }

  return (
    <ProtectedRoute>
      <Head>
        <title>Profile - AdSummaryBeast</title>
        <meta name="description" content="Manage your profile and account settings" />
      </Head>
      
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.headerContent}>
            <div className={styles.avatar}>
              {user?.firstname?.charAt(0)}{user?.lastname?.charAt(0)}
              <div className={styles.avatarEdit}>✏️</div>
            </div>
            <div className={styles.userInfo}>
              <h1 className={styles.userName}>{user?.firstname} {user?.lastname}</h1>
              <p className={styles.userEmail}>{user?.email}</p>
              <span className={styles.userRole}>{user?.role || 'User'}</span>
            </div>
            <div className={styles.headerActions}>
              <button
                className={`${styles.actionButton} ${styles.secondaryAction}`}
                onClick={() => setIsEditing(!isEditing)}
              >
                {isEditing ? 'Cancel' : 'Edit Profile'}
              </button>
              {isEditing && (
                <button
                  className={`${styles.actionButton} ${styles.primaryAction}`}
                  onClick={handleSave}
                  disabled={isLoading}
                >
                  {isLoading ? 'Saving...' : 'Save Changes'}
                </button>
              )}
            </div>
          </div>
        </div>

        <div className={styles.content}>
          {/* Token Wallet Section - Enhanced */}
          <div className={styles.section}>
            <h2 className={styles.sectionTitle}>
              <span className={styles.sectionIcon}>💰</span>
              Token Wallet
            </h2>
            
            <div className={styles.tokenWalletCard}>
              <div className={styles.tokenBalance}>
                <div className={styles.tokenValue}>{tokenBalance}</div>
                <div className={styles.tokenLabel}>Available Tokens</div>
              </div>
              <div className={styles.tokenActions}>
                <Link 
                  href="/subscription"
                  style={{
                    padding: '0.75rem 1.5rem',
                    background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                    color: 'white',
                    borderRadius: '8px',
                    textDecoration: 'none',
                    fontWeight: 600,
                    display: 'inline-block'
                  }}
                >
                  Buy More Tokens
                </Link>
              </div>
            </div>

            {/* Wallet Statistics */}
            {walletStats && (
              <div style={{
                marginTop: '1.5rem',
                padding: '1.5rem',
                backgroundColor: '#f7fafc',
                borderRadius: '12px',
                border: '1px solid #e2e8f0'
              }}>
                <h4 style={{ marginBottom: '1rem', fontSize: '1.1rem', fontWeight: 600 }}>
                  Wallet Statistics
                </h4>
                <div style={{
                  display: 'grid',
                  gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
                  gap: '1rem'
                }}>
                  <div>
                    <div style={{ color: '#718096', fontSize: '0.9rem' }}>Total Transactions</div>
                    <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#1a202c' }}>
                      {walletStats.totalElements || 0}
                    </div>
                  </div>
                  <div>
                    <div style={{ color: '#718096', fontSize: '0.9rem' }}>Total Consumed</div>
                    <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#1a202c' }}>
                      {organizationStats?.total_consumed || 0}
                    </div>
                  </div>
                  <div>
                    <div style={{ color: '#718096', fontSize: '0.9rem' }}>Total Purchased</div>
                    <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#1a202c' }}>
                      {organizationStats?.total_tokens_purchased || 0}
                    </div>
                  </div>
                </div>
              </div>
            )}

            {/* Recent Transactions */}
            {recentTransactions.length > 0 && (
              <div style={{
                marginTop: '1.5rem',
                padding: '1.5rem',
                backgroundColor: 'white',
                borderRadius: '12px',
                border: '1px solid #e2e8f0'
              }}>
                <div style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  marginBottom: '1rem'
                }}>
                  <h4 style={{ fontSize: '1.1rem', fontWeight: 600 }}>Recent Transactions</h4>
                  <Link 
                    href="/subscription"
                    style={{ color: '#667eea', textDecoration: 'none', fontSize: '0.9rem', fontWeight: 600 }}
                  >
                    View All →
                  </Link>
                </div>
                <div>
                  {recentTransactions.slice(0, 5).map((transaction: any, index: number) => (
                    <div 
                      key={index}
                      style={{
                        padding: '1rem',
                        borderBottom: index < 4 ? '1px solid #f7fafc' : 'none',
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'center'
                      }}
                    >
                      <div>
                        <div style={{ fontWeight: 600, color: '#1a202c' }}>
                          {transaction.transactionType || 'Transaction'}
                        </div>
                        <div style={{ fontSize: '0.85rem', color: '#718096' }}>
                          {formatDate(transaction.timestamp)}
                        </div>
                      </div>
                      <div style={{
                        fontWeight: 700,
                        color: transaction.amount > 0 ? '#48bb78' : '#e53e3e'
                      }}>
                        {transaction.amount > 0 ? '+' : ''}{transaction.amount}
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>

          {/* Personal Information */}
          <div className={styles.section}>
            <h2 className={styles.sectionTitle}>
              <span className={styles.sectionIcon}>👤</span>
              Personal Information
            </h2>
            <form className={styles.form}>
              <div className={styles.formRow}>
                <div className={styles.formGroup}>
                  <label htmlFor="firstName" className={styles.label}>First Name</label>
                  <input
                    type="text"
                    id="firstName"
                    name="firstName"
                    value={user?.firstname || ''}
                    onChange={handleInputChange}
                    className={styles.input}
                    disabled={!isEditing}
                  />
                </div>
                <div className={styles.formGroup}>
                  <label htmlFor="lastName" className={styles.label}>Last Name</label>
                  <input
                    type="text"
                    id="lastName"
                    name="lastName"
                    value={user?.lastname || ''}
                    onChange={handleInputChange}
                    className={styles.input}
                    disabled={!isEditing}
                  />
                </div>
              </div>

              <div className={styles.formRow}>
                <div className={styles.formGroup}>
                  <label htmlFor="email" className={styles.label}>Email Address</label>
                  <input
                    type="email"
                    id="email"
                    name="email"
                    value={user?.email || ''}
                    onChange={handleInputChange}
                    className={styles.input}
                    disabled={!isEditing}
                  />
                </div>
                <div className={styles.formGroup}>
                  <label htmlFor="phone" className={styles.label}>Phone Number</label>
                  <input
                    type="tel"
                    id="phone"
                    name="phone"
                    value={user?.phone || ''}
                    onChange={handleInputChange}
                    className={styles.input}
                    disabled={!isEditing}
                  />
                </div>
              </div>

              <div className={styles.formRow}>
                <div className={styles.formGroup}>
                  <label htmlFor="company" className={styles.label}>Company</label>
                  <input
                    type="text"
                    id="company"
                    name="company"
                    value={user?.company || ''}
                    onChange={handleInputChange}
                    className={styles.input}
                    disabled={!isEditing}
                  />
                </div>
                <div className={styles.formGroup}>
                  <label htmlFor="industry" className={styles.label}>Industry</label>
                  <select
                    id="industry"
                    name="industry"
                    value={user?.industry || ''}
                    onChange={handleInputChange}
                    className={styles.select}
                    disabled={!isEditing}
                  >
                    <option value="Technology">Technology</option>
                    <option value="Healthcare">Healthcare</option>
                    <option value="Finance">Finance</option>
                    <option value="Education">Education</option>
                    <option value="Manufacturing">Manufacturing</option>
                    <option value="Retail">Retail</option>
                    <option value="Consulting">Consulting</option>
                    <option value="Real Estate">Real Estate</option>
                    <option value="Media & Entertainment">Media & Entertainment</option>
                    <option value="Non-profit">Non-profit</option>
                    <option value="Other">Other</option>
                  </select>
                </div>
              </div>

              <div className={styles.formGroup}>
                <label htmlFor="bio" className={styles.label}>Bio</label>
                <textarea
                  id="bio"
                  name="bio"
                  value={user?.bio || ''}
                  onChange={handleInputChange}
                  className={styles.textarea}
                  disabled={!isEditing}
                  rows={4}
                />
              </div>
            </form>
          </div>

          {/* Usage & Billing */}
          <div className={styles.section}>
            <h2 className={styles.sectionTitle}>
              <span className={styles.sectionIcon}>📊</span>
              Usage & Billing
            </h2>
            
            <div className={styles.statsGrid}>
              <div className={styles.statCard}>
                <div className={styles.statValue}>{getUsageStats().reportsGenerated}</div>
                <div className={styles.statLabel}>Reports Generated</div>
              </div>
              <div className={styles.statCard}>
                <div className={styles.statValue}>{getUsageStats().apiCalls.toLocaleString()}</div>
                <div className={styles.statLabel}>API Calls</div>
              </div>
              <div className={styles.statCard}>
                <div className={styles.statValue}>{getUsageStats().storageUsed}</div>
                <div className={styles.statLabel}>Storage Used</div>
              </div>
              <div className={styles.statCard}>
                <div className={styles.statValue}>{getUsageStats().teamMembers}</div>
                <div className={styles.statLabel}>Team Members</div>
              </div>
            </div>

            <div className={styles.billingSection}>
              <div className={styles.billingCard}>
                <div className={styles.billingHeader}>
                  <div className={styles.planName}>{getBillingInfo().plan}</div>
                  <div className={styles.planPrice}>{getBillingInfo().price}</div>
                </div>
                <div className={styles.billingDetails}>
                  <span>Status: {getBillingInfo().status}</span>
                  <span className={styles.nextBilling}>Next billing: {getBillingInfo().nextBilling}</span>
                </div>
              </div>
            </div>
          </div>

          {/* Security Settings - keep rest of the sections unchanged */}
          <div className={styles.section}>
            <h2 className={styles.sectionTitle}>
              <span className={styles.sectionIcon}>🔒</span>
              Security Settings
            </h2>
            
            <div className={styles.securitySection}>
              <div className={styles.securityItem}>
                <div className={styles.securityInfo}>
                  <div className={styles.securityTitle}>Two-Factor Authentication</div>
                  <div className={styles.securityDescription}>Add an extra layer of security to your account</div>
                </div>
                <div 
                  className={`${styles.toggleSwitch} ${securitySettings.twoFactorAuth ? styles.active : ''}`}
                  onClick={() => toggleSecuritySetting('twoFactorAuth')}
                ></div>
              </div>
              
              <div className={styles.securityItem}>
                <div className={styles.securityInfo}>
                  <div className={styles.securityTitle}>Password Expiry</div>
                  <div className={styles.securityDescription}>Require password changes every 90 days</div>
                </div>
                <div 
                  className={`${styles.toggleSwitch} ${securitySettings.passwordExpiry ? styles.active : ''}`}
                  onClick={() => toggleSecuritySetting('passwordExpiry')}
                ></div>
              </div>
              
              <div className={styles.securityItem}>
                <div className={styles.securityInfo}>
                  <div className={styles.securityTitle}>Session Timeout</div>
                  <div className={styles.securityDescription}>Automatically log out after 8 hours of inactivity</div>
                </div>
                <div 
                  className={`${styles.toggleSwitch} ${securitySettings.sessionTimeout ? styles.active : ''}`}
                  onClick={() => toggleSecuritySetting('sessionTimeout')}
                ></div>
              </div>
              
              <div className={styles.securityItem}>
                <div className={styles.securityInfo}>
                  <div className={styles.securityTitle}>Login Notifications</div>
                  <div className={styles.securityDescription}>Get notified of new login attempts</div>
                </div>
                <div 
                  className={`${styles.toggleSwitch} ${securitySettings.loginNotifications ? styles.active : ''}`}
                  onClick={() => toggleSecuritySetting('loginNotifications')}
                ></div>
              </div>
            </div>
          </div>

          {/* Notification Preferences */}
          <div className={styles.section}>
            <h2 className={styles.sectionTitle}>
              <span className={styles.sectionIcon}>🔔</span>
              Notification Preferences
            </h2>
            
            <div className={styles.notificationsSection}>
              <div className={styles.notificationItem}>
                <div className={styles.notificationLabel}>Email Notifications</div>
                <div 
                  className={`${styles.notificationToggle} ${notificationSettings.emailNotifications ? styles.active : ''}`}
                  onClick={() => toggleNotificationSetting('emailNotifications')}
                ></div>
              </div>
              
              <div className={styles.notificationItem}>
                <div className={styles.notificationLabel}>Push Notifications</div>
                <div 
                  className={`${styles.notificationToggle} ${notificationSettings.pushNotifications ? styles.active : ''}`}
                  onClick={() => toggleNotificationSetting('pushNotifications')}
                ></div>
              </div>
              
              <div className={styles.notificationItem}>
                <div className={styles.notificationLabel}>Weekly Reports</div>
                <div 
                  className={`${styles.notificationToggle} ${notificationSettings.weeklyReports ? styles.active : ''}`}
                  onClick={() => toggleNotificationSetting('weeklyReports')}
                ></div>
              </div>
              
              <div className={styles.notificationItem}>
                <div className={styles.notificationLabel}>Product Updates</div>
                <div 
                  className={`${styles.notificationToggle} ${notificationSettings.productUpdates ? styles.active : ''}`}
                  onClick={() => toggleNotificationSetting('productUpdates')}
                ></div>
              </div>
              
              <div className={styles.notificationItem}>
                <div className={styles.notificationLabel}>Marketing Emails</div>
                <div 
                  className={`${styles.notificationToggle} ${notificationSettings.marketingEmails ? styles.active : ''}`}
                  onClick={() => toggleNotificationSetting('marketingEmails')}
                ></div>
              </div>
            </div>
          </div>

          {/* Delete Account */}
          <div className={styles.section}>
            <div className={styles.dangerZone}>
              <h3 className={styles.dangerTitle}>Delete Account</h3>
              <p className={styles.dangerDescription}>
                Once you delete your account, there is no going back. Please be certain.
                This action will permanently delete your account and all associated data.
              </p>
              <button
                className={styles.deleteButton}
                onClick={handleDeleteAccount}
              >
                Delete Account
              </button>
            </div>
          </div>
        </div>
      </div>
    </ProtectedRoute>
  );
}