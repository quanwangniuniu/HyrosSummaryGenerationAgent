import { useState, useEffect } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../styles/subscription/subscription.module.css';
import { useAuth } from '../hooks/useAuth';
import ProtectedRoute from '../components/ProtectedRoute';
import { walletApi, paymentApi } from '../utils/api';

interface CurrentSubscription {
    planName: string;
    price: number;
    period: 'monthly' | 'yearly';
    status: 'active' | 'canceled' | 'past_due';
    renewalDate: string;
    features: string[];
}

interface QuickStat {
    label: string;
    value: string | number;
    change?: number;
    trend?: 'up' | 'down' | 'neutral';
    type: 'currency' | 'usage' | 'date' | 'status';
}

interface NavigationCard {
    title: string;
    description: string;
    href: string;
    icon: string;
    stats?: string;
    actionText: string;
}

// Mock data for current subscription
const mockCurrentSubscription: CurrentSubscription = {
    planName: 'Professional',
    price: 99,
    period: 'monthly',
    status: 'active',
    renewalDate: '2024-01-15',
    features: [
        'Up to 25 team members',
        'Advanced AI summaries',
        'Custom templates',
        'Priority support',
        'Advanced analytics',
        '10GB storage'
    ]
};

// Mock data for quick stats
const mockQuickStats: QuickStat[] = [
    {
        label: 'Monthly Cost',
        value: 1188.00,
        change: 3.2,
        trend: 'up',
        type: 'currency'
    },
    {
        label: 'Usage This Month',
        value: 856,
        change: 8.5,
        trend: 'up',
        type: 'usage'
    },
    {
        label: 'Next Billing',
        value: 'Jan 15, 2024',
        type: 'date'
    },
    {
        label: 'Account Status',
        value: 'Active',
        type: 'status'
    }
];

// Navigation cards data
const mockNavigationCards: NavigationCard[] = [
    {
        title: 'Subscription Plans',
        description: 'Compare and upgrade your subscription plan to unlock more features',
        href: '/subscription/plans',
        icon: '📋',
        stats: 'Currently on Professional Plan',
        actionText: 'Manage Plans'
    },
    {
        title: 'Billing & Payment',
        description: 'Manage payment methods, view invoices, and update billing information',
        href: '/subscription/billing',
        icon: '💳',
        stats: 'Next payment: $1,188.00 on Jan 15',
        actionText: 'View Billing'
    },
    {
        title: 'Usage Analytics',
        description: 'Track usage patterns, monitor costs, and find optimization opportunities',
        href: '/subscription/usage',
        icon: '📊',
        stats: '86% of AI summaries used this month',
        actionText: 'View Analytics'
    }
];

// Recent activity data
const mockRecentActivity = [
    {
        type: 'payment',
        title: 'Payment Successful',
        description: 'Monthly subscription renewed - Professional Plan',
        amount: '$1,188.00',
        date: '2023-12-01',
        status: 'success'
    },
    {
        type: 'usage',
        title: 'Usage Alert',
        description: 'API usage has exceeded 100% of monthly limit',
        amount: '+$45.60',
        date: '2024-01-03',
        status: 'warning'
    },
    {
        type: 'upgrade',
        title: 'Plan Upgrade Available',
        description: 'Enterprise plan features now available',
        amount: '',
        date: '2024-01-05',
        status: 'info'
    },
    {
        type: 'team',
        title: 'Team Member Added',
        description: 'New team member joined - Sarah Wilson',
        amount: '',
        date: '2024-01-07',
        status: 'success'
    }
];

export default function Subscription() {
    const { user } = useAuth();
    const [currentSubscription, setCurrentSubscription] = useState<CurrentSubscription>(mockCurrentSubscription);
    const [quickStats, setQuickStats] = useState<QuickStat[]>(mockQuickStats);
    const [recentActivity, setRecentActivity] = useState(mockRecentActivity);
    const [loading, setLoading] = useState(true);
    const [tokenBalance, setTokenBalance] = useState(0);
    const [walletTransactions, setWalletTransactions] = useState([]);
    const [paymentStatus, setPaymentStatus] = useState<'success' | 'canceled' | null>(null);

    useEffect(() => {
        const urlParams = new URLSearchParams(window.location.search);
        const payment = urlParams.get('payment');
        
        if (payment === 'success') {
            setPaymentStatus('success');
            window.history.replaceState({}, '', '/subscription');
        } else if (payment === 'canceled') {
            setPaymentStatus('canceled');
            window.history.replaceState({}, '', '/subscription');
        }
    }, []);

    const fetchCurrentSubscription = async () => {
        if (!user?.orgId) {
            console.log('❌ No orgId, skipping fetch');
            return null;
        }
        
        console.log('📡 Fetching subscription for orgId:', user.orgId);
        
        try {
            const response = await paymentApi.getOrganizationStats(user.orgId);
            if (!response.ok) throw new Error('Failed to fetch subscription data');
            const data = await response.json();
            console.log('✅ Subscription data:', data);
            return data;
        } catch (error) {
            console.error('❌ Error fetching subscription data:', error);
            return null;
        }
    };

    const fetchWalletStats = async () => {
        if (!user?.userId || !user?.orgId) {
            console.log('❌ Missing userId or orgId, skipping fetch');
            return null;
        }
        
        console.log('📡 Fetching wallet for userId:', user.userId, 'orgId:', user.orgId);
        
        try {
            const walletResponse = await walletApi.getWallet(user.userId, user.orgId);
            if (!walletResponse.ok) {
                console.error('❌ Wallet fetch failed:', walletResponse.status);
                throw new Error('Failed to fetch wallet');
            }
            
            const wallet = await walletResponse.json();
            console.log('✅ Wallet data:', wallet);
            
            const statsResponse = await walletApi.getTransactions(wallet.walletId);
            if (!statsResponse.ok) {
                console.error('❌ Transactions fetch failed:', statsResponse.status);
                throw new Error('Failed to fetch wallet stats');
            }
            
            const stats = await statsResponse.json();
            console.log('✅ Stats data:', stats);
            
            return { wallet, stats };
        } catch (error) {
            console.error('❌ Error fetching wallet stats:', error);
            return null;
        }
    };

    const fetchPurchaseHistory = async () => {
        if (!user?.orgId) {
            console.log('❌ No orgId, skipping fetch');
            return [];
        }
        
        console.log('📡 Fetching purchase history for orgId:', user.orgId);
        
        try {
            const response = await paymentApi.getPurchaseHistory(user.orgId);
            if (!response.ok) throw new Error('Failed to fetch purchase history');
            const data = await response.json();
            console.log('✅ Purchase history:', data);
            return data.content || [];
        } catch (error) {
            console.error('❌ Error fetching purchase history:', error);
            return [];
        }
    };

    const createCheckoutSession = async (packageName: string) => {
        if (!user?.userId || !user?.orgId) {
            console.error('❌ Missing user data');
            alert('User information is incomplete. Please try logging in again.');
            return null;
        }
        
        console.log('📡 Creating checkout session');
        console.log('  userId:', user.userId);
        console.log('  orgId:', user.orgId);
        console.log('  package:', packageName);
        
        try {
            const successUrl = `${window.location.origin}/subscription?payment=success`;
            const cancelUrl = `${window.location.origin}/subscription?payment=canceled`;
            
            const response = await paymentApi.createCheckoutSession(
                user.userId, 
                user.orgId, 
                packageName,
                successUrl,  
                cancelUrl    
            );
            
            if (!response.ok) {
                const errorText = await response.text();
                console.error('❌ Response error:', errorText);
                throw new Error('Failed to create checkout session');
            }
            
            const data = await response.json();
            console.log('✅ Checkout session created:', data);
            return data;
        } catch (error) {
            console.error('❌ Error creating checkout session:', error);
            return null;
        }
    };

    const handleUpgradePlan = async (packageName: string) => {
        console.log('🛒 handleUpgradePlan called:', packageName);
        
        try {
            const sessionData = await createCheckoutSession(packageName);
            if (sessionData?.sessionUrl) {
                console.log('🔗 Redirecting to:', sessionData.sessionUrl);
                window.location.href = sessionData.sessionUrl;
            } else {
                console.error('❌ No session URL received');
                alert('Failed to create payment session. Please try again.');
            }
        } catch (error) {
            console.error('❌ Payment initiation failed:', error);
            alert('Failed to initiate payment. Please try again.');
        }
    };

    useEffect(() => {
        const fetchSubscriptionData = async () => {
            if (!user?.userId || !user?.orgId) {
                console.log('❌ User not ready, skipping data fetch');
                console.log('  user:', user);
                setLoading(false);
                return;
            }

            try {
                console.log('✅ Starting data fetch...');
                setLoading(true);
                
                const [subscriptionData, walletData, purchaseHistory] = await Promise.all([
                    fetchCurrentSubscription(),
                    fetchWalletStats(),
                    fetchPurchaseHistory()
                ]);

                console.log('📊 All data fetched:', {
                    subscriptionData,
                    walletData,
                    purchaseHistory
                });

                // Transform and set data
                if (subscriptionData) {
                    setCurrentSubscription(transformPurchaseData(subscriptionData));
                    setQuickStats(transformWalletStats(subscriptionData));
                }

                if (walletData) {
                    setTokenBalance(walletData.wallet.balance);
                    setWalletTransactions(walletData.stats.content || []);
                }

                if (purchaseHistory.length > 0) {
                    setRecentActivity(purchaseHistory.slice(0, 4));
                }

                setLoading(false);
            } catch (error) {
                console.error('❌ Error in fetchSubscriptionData:', error);
                setCurrentSubscription(mockCurrentSubscription);
                setQuickStats(mockQuickStats);
                setRecentActivity(mockRecentActivity);
                setLoading(false);
            }
        };

        fetchSubscriptionData();
    }, [user]);

    // Data transformation functions
    const transformPurchaseData = (purchaseData: any) => {
        return {
            planName: purchaseData?.packageName || 'Professional',
            price: purchaseData?.amountPaid || 99,
            period: 'monthly' as const,
            status: purchaseData?.status === 'COMPLETED' ? 'active' as const : 'canceled' as const,
            renewalDate: purchaseData?.createdAt ? new Date(purchaseData.createdAt).toISOString().split('T')[0] : '2024-01-15',
            features: ['Up to 25 team members', 'Advanced AI summaries', 'Custom templates', 'Priority support', 'Advanced analytics', '10GB storage']
        };
    };

    const transformWalletStats = (walletStats: any) => {
        return [
            {
                label: 'Monthly Cost',
                value: walletStats?.total_revenue || 1188.00,
                change: 3.2,
                trend: 'up' as const,
                type: 'currency' as const
            },
            {
                label: 'Usage This Month',
                value: walletStats?.total_consumed || 856,
                change: 8.5,
                trend: 'up' as const,
                type: 'usage' as const
            },
            {
                label: 'Next Billing',
                value: 'Jan 15, 2024',
                type: 'date' as const
            },
            {
                label: 'Account Status',
                value: 'Active',
                type: 'status' as const
            }
        ];
    };

    // Load real data from backend
    useEffect(() => {
        const fetchSubscriptionData = async () => {
            if (!user?.userId || !user?.orgId) {
                setLoading(false);
                return;
            }

            try {
                setLoading(true);
                
                // Fetch all data in parallel
                const [subscriptionData, walletData, purchaseHistory] = await Promise.all([
                    fetchCurrentSubscription(),
                    fetchWalletStats(),
                    fetchPurchaseHistory()
                ]);

                // Transform and set data
                if (subscriptionData) {
                    setCurrentSubscription(transformPurchaseData(subscriptionData));
                    setQuickStats(transformWalletStats(subscriptionData));
                }

                if (walletData) {
                    setTokenBalance(walletData.wallet.balance);
                    setWalletTransactions(walletData.stats.content || []);
                }

                if (purchaseHistory.length > 0) {
                    setRecentActivity(purchaseHistory.slice(0, 4));
                }

                setLoading(false);
            } catch (error) {
                console.error('Error fetching subscription data:', error);
                // Fallback to mock data on error
                setCurrentSubscription(mockCurrentSubscription);
                setQuickStats(mockQuickStats);
                setRecentActivity(mockRecentActivity);
                setLoading(false);
            }
        };

        fetchSubscriptionData();
    }, [user?.userId, user?.orgId]);

    const formatCurrency = (amount: number) => {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(amount);
    };

    const formatDate = (dateString: string) => {
        return new Date(dateString).toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    };

    const getTrendIcon = (trend?: string) => {
        switch (trend) {
            case 'up': return '↗️';
            case 'down': return '↘️';
            default: return '→';
        }
    };

    const getTrendClass = (trend?: string) => {
        switch (trend) {
            case 'up': return styles.trendUp;
            case 'down': return styles.trendDown;
            default: return styles.trendNeutral;
        }
    };

    const getStatusClass = (status: string) => {
        switch (status) {
            case 'active': return styles.statusActive;
            case 'canceled': return styles.statusCanceled;
            case 'past_due': return styles.statusPastDue;
            default: return styles.statusActive;
        }
    };

    const getActivityIcon = (type: string) => {
        switch (type) {
            case 'payment': return '💳';
            case 'usage': return '📊';
            case 'upgrade': return '⬆️';
            case 'team': return '👥';
            default: return '📋';
        }
    };

    const getActivityStatusClass = (status: string) => {
        switch (status) {
            case 'success': return styles.activitySuccess;
            case 'warning': return styles.activityWarning;
            case 'info': return styles.activityInfo;
            default: return styles.activitySuccess;
        }
    };

    // Show loading state if user data is not yet loaded or subscription data is loading
    if (!user || loading) {
        return (
            <div className={styles.container}>
                <div className={styles.loading}>
                    <div className={styles.loadingSpinner}></div>
                    <p>{!user ? 'Loading user data...' : 'Loading subscription data...'}</p>
                </div>
            </div>
        );
    }

    return (
        <ProtectedRoute>
            <div className={styles.container}>
                <Head>
                    <title>Subscription - AdSummaryBeast</title>
                    <meta name="description" content="Manage your subscription, billing, and usage analytics" />
                </Head>

                {paymentStatus === 'success' && (
                    <div className={styles.successAlert}>
                        ✅ Payment successful! Your token balance has been updated.
                        <button 
                            onClick={() => setPaymentStatus(null)}
                            className={styles.closeAlert}
                        >
                            ×
                        </button>
                    </div>
                )}

                {paymentStatus === 'canceled' && (
                    <div className={styles.warningAlert}>
                        ⚠️ Payment was canceled. No charges were made.
                        <button 
                            onClick={() => setPaymentStatus(null)}
                            className={styles.closeAlert}
                        >
                            ×
                        </button>
                    </div>
                )}

                <div className={styles.header}>
                    <h1>Subscription Management</h1>
                    <p>Manage your subscription, billing, and monitor usage analytics</p>
                </div>

                <div className={styles.content}>
                {/* Token Balance Overview */}
                    <div className={styles.section}>
                        <div className={styles.sectionTitle}>
                            <span>💰</span>
                            Token Wallet
                        </div>
                        <div className={styles.tokenWalletCard}>
                            <div className={styles.tokenBalance}>
                                <div className={styles.tokenValue}>{tokenBalance}</div>
                                <div className={styles.tokenLabel}>Available Tokens</div>
                            </div>
                            <div className={styles.tokenActions}>
                                <button 
                                    className={`${styles.btn} ${styles.btnPrimary}`}
                                    onClick={() => handleUpgradePlan('one-time-token')}
                                >
                                    Buy More Tokens
                                </button>
                            </div>
                        </div>
                    </div>

                {/* Quick Stats Overview */}
                    <div className={styles.quickStats}>
                        {quickStats.map((stat, index) => (
                            <div key={index} className={styles.statCard}>
                                <div className={styles.statValue}>
                                    {stat.type === 'currency' ? formatCurrency(stat.value as number) : stat.value}
                                </div>
                                <div className={styles.statLabel}>{stat.label}</div>
                                {stat.change && (
                                    <div className={`${styles.statChange} ${getTrendClass(stat.trend)}`}>
                                        {getTrendIcon(stat.trend)} {Math.abs(stat.change)}% from last period
                                    </div>
                                )}
                            </div>
                        ))}
                    </div>

                {/* Current Subscription Card */}
                    <div className={styles.section}>
                        <div className={styles.sectionTitle}>
                            <span>📋</span>
                            Current Subscription
                        </div>

                        <div className={styles.currentSubscription}>
                            <div className={styles.subscriptionHeader}>
                                <div className={styles.subscriptionInfo}>
                                    <h3>{currentSubscription.planName} Plan</h3>
                                    <div className={styles.subscriptionPrice}>
                                        {formatCurrency(currentSubscription.price)}/{currentSubscription.period}
                                    </div>
                                    <div className={`${styles.subscriptionStatus} ${getStatusClass(currentSubscription.status)}`}>
                                        {currentSubscription.status.toUpperCase()}
                                    </div>
                                </div>
                                <div className={styles.subscriptionActions}>
                                    <button 
                                        className={`${styles.btn} ${styles.btnPrimary}`}
                                        onClick={() => handleUpgradePlan('one-time-token')}
                                    >
                                        Buy More Tokens
                                    </button>
                                    <Link href="/subscription/plans" className={`${styles.btn} ${styles.btnSecondary}`}>
                                        View Plans
                                    </Link>
                                </div>
                            </div>

                            <div className={styles.subscriptionDetails}>
                                <div className={styles.renewalInfo}>
                                    <strong>Next Renewal:</strong> {formatDate(currentSubscription.renewalDate)}
                                </div>
                                <div className={styles.featuresList}>
                                    <h4>Current Plan Features:</h4>
                                    <ul>
                                        {currentSubscription.features.map((feature, index) => (
                                            <li key={index}>{feature}</li>
                                        ))}
                                    </ul>
                                </div>
                            </div>
                        </div>
                    </div>

                {/* Navigation Cards */}
                    <div className={styles.section}>
                        <div className={styles.sectionTitle}>
                            <span>🔧</span>
                            Management Tools
                        </div>

                        <div className={styles.navigationGrid}>
                            {mockNavigationCards.map((card, index) => (
                                <Link key={index} href={card.href} className={styles.navigationCard}>
                                    <div className={styles.cardIcon}>{card.icon}</div>
                                    <div className={styles.cardContent}>
                                        <h3>{card.title}</h3>
                                        <p>{card.description}</p>
                                        {card.stats && (
                                            <div className={styles.cardStats}>{card.stats}</div>
                                        )}
                                    </div>
                                    <div className={styles.cardAction}>
                                        {card.actionText} →
                                    </div>
                                </Link>
                            ))}
                        </div>
                    </div>

                {/* Recent Activity */}
                    <div className={styles.section}>
                        <div className={styles.sectionTitle}>
                            <span>📋</span>
                            Recent Activity
                        </div>

                        <div className={styles.recentActivity}>
                            {recentActivity.map((activity, index) => (
                                <div key={index} className={`${styles.activityItem} ${getActivityStatusClass(activity.status)}`}>
                                    <div className={styles.activityIcon}>
                                        {getActivityIcon(activity.type)}
                                    </div>
                                    <div className={styles.activityContent}>
                                        <div className={styles.activityTitle}>{activity.title}</div>
                                        <div className={styles.activityDescription}>{activity.description}</div>
                                        <div className={styles.activityDate}>{formatDate(activity.date)}</div>
                                    </div>
                                    {activity.amount && (
                                        <div className={styles.activityAmount}>{activity.amount}</div>
                                    )}
                                </div>
                            ))}
                        </div>
                    </div>

                {/* Quick Actions */}
                    <div className={styles.section}>
                        <div className={styles.sectionTitle}>
                            <span>⚡</span>
                            Quick Actions
                        </div>

                        <div className={styles.quickActions}>
                            <button className={`${styles.btn} ${styles.btnPrimary}`}>
                                Download Invoice
                            </button>
                            <button className={`${styles.btn} ${styles.btnSecondary}`}>
                                Update Payment Method
                            </button>
                            <button className={`${styles.btn} ${styles.btnSecondary}`}>
                                View Usage Reports
                            </button>
                            <button className={`${styles.btn} ${styles.btnSecondary}`}>
                                Contact Support
                            </button>
                        </div>
                    </div>

                {/* Billing Summary */}
                    <div className={styles.section}>
                        <div className={styles.sectionTitle}>
                            <span>💰</span>
                            Billing Summary
                        </div>

                        <div className={styles.billingSummary}>
                            <div className={styles.summaryGrid}>
                                <div className={styles.summaryCard}>
                                    <div className={styles.summaryTitle}>Current Balance</div>
                                    <div className={styles.summaryValue}>$0.00</div>
                                    <div className={styles.summaryStatus}>No outstanding balance</div>
                                </div>
                                <div className={styles.summaryCard}>
                                    <div className={styles.summaryTitle}>Next Payment</div>
                                    <div className={styles.summaryValue}>$1,188.00</div>
                                    <div className={styles.summaryStatus}>Due Jan 15, 2024</div>
                                </div>
                                <div className={styles.summaryCard}>
                                    <div className={styles.summaryTitle}>Annual Savings</div>
                                    <div className={styles.summaryValue}>$237.60</div>
                                    <div className={styles.summaryStatus}>20% discount applied</div>
                                </div>
                            </div>
                        </div>
                    </div>

                {/* Subscription Health */}
                    <div className={styles.section}>
                        <div className={styles.sectionTitle}>
                            <span>🎯</span>
                            Subscription Health
                        </div>

                        <div className={styles.subscriptionHealth}>
                            <div className={styles.healthMetrics}>
                                <div className={styles.healthCard}>
                                    <div className={styles.healthIcon}>✅</div>
                                    <div className={styles.healthContent}>
                                        <h4>Payment Status</h4>
                                        <p>All payments up to date</p>
                                    </div>
                                </div>
                                <div className={styles.healthCard}>
                                    <div className={styles.healthIcon}>⚠️</div>
                                    <div className={styles.healthContent}>
                                        <h4>Usage Optimization</h4>
                                        <p>Consider upgrading for better value</p>
                                    </div>
                                </div>
                                <div className={styles.healthCard}>
                                    <div className={styles.healthIcon}>🎯</div>
                                    <div className={styles.healthContent}>
                                        <h4>Feature Utilization</h4>
                                        <p>You're using 68% of available features</p>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </ProtectedRoute>
    );
}