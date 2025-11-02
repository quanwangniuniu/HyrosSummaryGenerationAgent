import { useState, useEffect } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../../styles/dashboard/summary.module.css';
import { useAuth } from '../../hooks/useAuth';
import { walletApi, apiRequest } from '../../utils/api';

// Import the individual page components
import SummaryGenerate from './summary/generate';
import SummaryLibrary from './summary/library';
import SummaryTemplates from './summary/templates';
import SummaryView from './summary/view';



interface NavigationTab {
    id: string;
    label: string;
    title: string;
    subtitle: string;
    icon: string;
    route: string;
}

interface SummaryItem {
    id: string;
    summaryId?: number;
    title: string;
    name?: string;
    description: string;
    createdAt: string;
    generatedAt?: string;
    type: string;
    status: 'active' | 'archived' | 'draft' | 'COMPLETED' | 'PENDING' | 'FAILED';
    revenue: string;
    roas: string;
    clicks?: string;
    leads?: string;
    tokenCost?: number;
}

const AI_ENHANCED_COST = 50;

export default function Summary() {
    const router = useRouter();
    const { user } = useAuth();
    const [activeTab, setActiveTab] = useState('library');
    const [searchTerm, setSearchTerm] = useState('');
    const [selectedFilter, setSelectedFilter] = useState('all');
    const [tokenBalance, setTokenBalance] = useState(0);
    const [walletId, setWalletId] = useState<number | null>(null);
    const [isLoadingBalance, setIsLoadingBalance] = useState(true);

    // Summary data - populated from API
    const [summaryData, setSummaryData] = useState<SummaryItem[]>([]);
    const [isLoadingSummaries, setIsLoadingSummaries] = useState(false);
    const [summaryError, setSummaryError] = useState<string>('');

    const navigationTabs: NavigationTab[] = [
        {
            id: 'generate',
            label: 'Generate',
            title: 'Generate Summary',
            subtitle: 'Create AI-powered performance summaries with customizable options',
            icon: '🚀',
            route: '/dashboard/summary/generate'
        },
        {
            id: 'library',
            label: 'Library',
            title: 'Summary Library',
            subtitle: 'Browse and manage your AI-generated performance summaries',
            icon: '📚',
            route: '/dashboard/summary/library'
        },
        {
            id: 'templates',
            label: 'Templates',
            title: 'Summary Templates',
            subtitle: 'Browse and manage templates for AI-generated performance summaries',
            icon: '📄',
            route: '/dashboard/summary/templates'
        }
    ];

    // Fetch wallet balance
    useEffect(() => {
        const fetchWalletBalance = async () => {
            if (!user?.userId || !user?.orgId) {
                setIsLoadingBalance(false);
                return;
            }

            try {
                console.log('Fetching wallet balance...');
                const walletResponse = await walletApi.getWallet(user.userId, user.orgId);
                
                if (!walletResponse.ok) {
                    console.error('Failed to fetch wallet');
                    setIsLoadingBalance(false);
                    return;
                }

                const wallet = await walletResponse.json();
                console.log('Wallet data:', wallet);
                setWalletId(wallet.walletId);
                setTokenBalance(wallet.balance || 0);
                setIsLoadingBalance(false);
            } catch (error) {
                console.error('Error fetching wallet balance:', error);
                setIsLoadingBalance(false);
            }
        };

        fetchWalletBalance();
    }, [user]);

    // Fetch summaries data
    const fetchSummaries = async () => {
        setIsLoadingSummaries(true);
        setSummaryError('');
        
        try {
            console.log('Fetching summaries...');
            const response = await apiRequest('/summaries/user');
            
            if (!response.ok) {
                if (response.status === 401) {
                    setSummaryError('Authentication required. Please log in again.');
                } else {
                    setSummaryError('Failed to fetch summaries. Please try again.');
                }
                setIsLoadingSummaries(false);
                return;
            }

            const summaries = await response.json();
            console.log('Summaries data:', summaries);
            
            // Transform backend data to match frontend interface
            const transformedSummaries: SummaryItem[] = summaries.map((summary: any) => {
                // Parse CSV metrics if they exist as JSON string
                let csvMetrics = summary.csvMetrics;
                if (typeof csvMetrics === 'string') {
                    try {
                        csvMetrics = JSON.parse(csvMetrics);
                    } catch (e) {
                        csvMetrics = null;
                    }
                }
                
                return {
                    id: summary.summaryId.toString(),
                    summaryId: summary.summaryId,
                    title: summary.name || summary.title || 'Generated Summary',
                    name: summary.name,
                    description: summary.content || 'Generated summary report',
                    createdAt: new Date(summary.createdAt).toLocaleDateString(),
                    generatedAt: summary.generatedAt,
                    type: 'Generated Summary',
                    status: summary.status || 'COMPLETED',
                    revenue: csvMetrics?.totalRevenue ? `$${csvMetrics.totalRevenue.toLocaleString()}` : 'N/A',
                    roas: csvMetrics?.roas ? `${csvMetrics.roas.toFixed(2)}x` : 'N/A',
                    clicks: csvMetrics?.totalClicks ? csvMetrics.totalClicks.toLocaleString() : 'N/A',
                    leads: csvMetrics?.totalLeads ? csvMetrics.totalLeads.toLocaleString() : 'N/A',
                    tokenCost: summary.tokenCost || 0
                };
            });
            
            setSummaryData(transformedSummaries);
        } catch (error) {
            console.error('Error fetching summaries:', error);
            setSummaryError('Network error. Please check your connection and try again.');
        } finally {
            setIsLoadingSummaries(false);
        }
    };

    // Load summaries when component mounts or user changes
    useEffect(() => {
        if (user && activeTab === 'library') {
            fetchSummaries();
        }
    }, [user, activeTab]);

    // Check if AI Enhanced is available
    const checkAIEnhancedAvailable = (): { available: boolean; message: string } => {
        if (isLoadingBalance) {
            return {
                available: false,
                message: 'Loading wallet balance...'
            };
        }

        if (tokenBalance < AI_ENHANCED_COST) {
            return {
                available: false,
                message: `Insufficient balance. You need ${AI_ENHANCED_COST} tokens but only have ${tokenBalance} tokens. Please recharge to use AI Enhanced report.`
            };
        }

        return {
            available: true,
            message: ''
        };
    };

    // Deduct tokens
    const deductTokens = async (amount: number): Promise<boolean> => {
        if (!walletId) {
            console.error('Wallet ID not available');
            return false;
        }

        try {
            console.log(`Deducting ${amount} tokens from wallet ${walletId}...`);
            
            const referenceId = `AI_ENHANCED_${Date.now()}`;
            
            const response = await walletApi.consumeTokens(
                walletId, 
                amount, 
                'AI Enhanced Report Generation',
                referenceId
            );
            
            if (!response.ok) {
                console.error('Failed to deduct tokens');
                const errorData = await response.text();
                console.error('Error details:', errorData);
                return false;
            }

            const result = await response.json();
            console.log('Tokens deducted successfully:', result);
            
            setTokenBalance(prev => prev - amount);
            
            return true;
        } catch (error) {
            console.error('Error deducting tokens:', error);
            return false;
        }
    };

    // Handle AI Enhanced selection
    const handleAIEnhancedSelect = async (): Promise<boolean> => {
        const check = checkAIEnhancedAvailable();
        
        if (!check.available) {
            alert(check.message);
            return false;
        }

        const success = await deductTokens(AI_ENHANCED_COST);
        
        if (!success) {
            alert('Failed to deduct tokens. Please try again or contact support.');
            return false;
        }

        alert(`Successfully deducted ${AI_ENHANCED_COST} tokens. Remaining balance: ${tokenBalance - AI_ENHANCED_COST} tokens.`);
        return true;
    };

    const currentTab = navigationTabs.find(tab => tab.id === activeTab) || navigationTabs[1];

    const filteredSummaries = summaryData.filter(summary => {
        const matchesSearch = summary.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
            summary.description.toLowerCase().includes(searchTerm.toLowerCase());
        const matchesFilter = selectedFilter === 'all' || summary.status === selectedFilter;
        return matchesSearch && matchesFilter;
    });

    const handleTabChange = (tabId: string) => {
        setActiveTab(tabId);
        // Refresh summaries when switching to library tab
        if (tabId === 'library' && user) {
            fetchSummaries();
        }
    };

    const handleSummaryClick = (summaryId: string) => {
        setActiveTab('view');
    };

    const renderTabContent = () => {
        switch (activeTab) {
            case 'generate':
                return (
                    <SummaryGenerate 
                        tokenBalance={tokenBalance}
                        isLoadingBalance={isLoadingBalance}
                        onAIEnhancedSelect={handleAIEnhancedSelect}
                        aiEnhancedCost={AI_ENHANCED_COST}
                        onSummaryGenerated={fetchSummaries}
                    />
                );
            case 'templates':
                return <SummaryTemplates />;
            case 'view':
                return <SummaryView />;
            case 'library':
            default:
                return (
                    <div className={styles.libraryContent}>
                        <div className={styles.filtersSection}>
                            <div className={styles.searchContainer}>
                                <input
                                    type="text"
                                    className={styles.searchInput}
                                    placeholder="Search summaries..."
                                    value={searchTerm}
                                    onChange={(e) => setSearchTerm(e.target.value)}
                                />
                                <select
                                    className={styles.filterSelect}
                                    value={selectedFilter}
                                    onChange={(e) => setSelectedFilter(e.target.value)}
                                >
                                    <option value="all">All Status</option>
                                    <option value="COMPLETED">Completed</option>
                                    <option value="PENDING">Pending</option>
                                    <option value="FAILED">Failed</option>
                                </select>
                                <button
                                    className={styles.refreshButton}
                                    onClick={fetchSummaries}
                                    disabled={isLoadingSummaries}
                                >
                                    {isLoadingSummaries ? '⏳' : '🔄'} Refresh
                                </button>
                            </div>
                        </div>

                        {/* Error State */}
                        {summaryError && (
                            <div className={styles.errorMessage}>
                                <div className={styles.errorContent}>
                                    <span className={styles.errorIcon}>⚠️</span>
                                    <span className={styles.errorText}>{summaryError}</span>
                                    <button
                                        className={styles.retryButton}
                                        onClick={fetchSummaries}
                                        disabled={isLoadingSummaries}
                                    >
                                        Try Again
                                    </button>
                                </div>
                            </div>
                        )}

                        {/* Loading State */}
                        {isLoadingSummaries && !summaryError && (
                            <div className={styles.loadingState}>
                                <div className={styles.loadingSpinner}></div>
                                <p>Loading summaries...</p>
                            </div>
                        )}

                        {/* Summary Grid */}
                        {!isLoadingSummaries && !summaryError && (
                            <div className={styles.summaryGrid}>
                                {filteredSummaries.map(summary => (
                                    <div
                                        key={summary.id}
                                        className={styles.summaryCard}
                                        onClick={() => handleSummaryClick(summary.id)}
                                    >
                                        <div className={styles.cardHeader}>
                                            <h3 className={styles.cardTitle}>{summary.title}</h3>
                                            <div className={styles.cardMeta}>
                                                <span className={styles.cardType}>{summary.type}</span>
                                                <span className={`${styles.cardStatus} ${styles[summary.status.toLowerCase()]}`}>
                                                    {summary.status}
                                                </span>
                                                {summary.tokenCost && summary.tokenCost > 0 && (
                                                    <span className={styles.aiBadge}>🤖 AI Enhanced</span>
                                                )}
                                            </div>
                                        </div>
                                        <div className={styles.cardBody}>
                                            <p className={styles.cardDescription}>{summary.description}</p>
                                            <div className={styles.cardStats}>
                                                <div className={styles.statItem}>
                                                    <span className={styles.statLabel}>Revenue</span>
                                                    <span className={styles.statValue}>{summary.revenue}</span>
                                                </div>
                                                <div className={styles.statItem}>
                                                    <span className={styles.statLabel}>ROAS</span>
                                                    <span className={styles.statValue}>{summary.roas}</span>
                                                </div>
                                                {summary.clicks && (
                                                    <div className={styles.statItem}>
                                                        <span className={styles.statLabel}>Clicks</span>
                                                        <span className={styles.statValue}>{summary.clicks}</span>
                                                    </div>
                                                )}
                                                {summary.leads && (
                                                    <div className={styles.statItem}>
                                                        <span className={styles.statLabel}>Leads</span>
                                                        <span className={styles.statValue}>{summary.leads}</span>
                                                    </div>
                                                )}
                                                <div className={styles.statItem}>
                                                    <span className={styles.statLabel}>Created</span>
                                                    <span className={styles.statValue}>{summary.createdAt}</span>
                                                </div>
                                            </div>
                                        </div>
                                        <div className={styles.cardActions}>
                                            <button 
                                                className={styles.cardButton}
                                                onClick={(e) => {
                                                    e.stopPropagation();
                                                    router.push(`/dashboard/summary/view?summaryId=${summary.summaryId}`);
                                                }}
                                            >
                                                👁️ View
                                            </button>
                                            <button 
                                                className={`${styles.cardButton} ${styles.secondary}`}
                                                onClick={(e) => {
                                                    e.stopPropagation();
                                                    // TODO: Implement download functionality
                                                    console.log('Download summary:', summary.summaryId);
                                                }}
                                            >
                                                📥 Download
                                            </button>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        )}

                        {/* Empty State */}
                        {!isLoadingSummaries && !summaryError && filteredSummaries.length === 0 && (
                            <div className={styles.emptyState}>
                                <div className={styles.emptyStateIcon}>📊</div>
                                <h3 className={styles.emptyStateTitle}>No Summaries Found</h3>
                                <p className={styles.emptyStateDescription}>
                                    {searchTerm || selectedFilter !== 'all'
                                        ? 'No summaries match your current filters. Try adjusting your search criteria.'
                                        : 'You haven\'t generated any summaries yet. Create your first summary to get started.'
                                    }
                                </p>
                                <button
                                    className={styles.emptyStateButton}
                                    onClick={() => handleTabChange('generate')}
                                >
                                    ➕ Generate New Summary
                                </button>
                            </div>
                        )}
                    </div>
                );
        }
    };

    return (
        <>
            <Head>
                <title>Summary Dashboard - Enterprise Platform</title>
                <meta name="description" content="AI-powered performance summary dashboard" />
            </Head>

            <div className={styles.container}>
                <div className={styles.header}>
                    <div className={styles.headerContent}>
                        <div className={styles.headerInfo}>
                            <h1>{currentTab.title}</h1>
                            <p>{currentTab.subtitle}</p>
                        </div>
                        <div className={styles.headerActions}>
                            {!isLoadingBalance && (
                                <div style={{ 
                                    marginRight: '1rem', 
                                    padding: '0.5rem 1rem',
                                    background: '#f0f0f0',
                                    borderRadius: '8px',
                                    fontWeight: 'bold'
                                }}>
                                    💰 Tokens: {tokenBalance}
                                </div>
                            )}
                            <Link href="/dashboard" className={styles.actionButton}>
                                ← Back to Dashboard
                            </Link>
                        </div>
                    </div>
                </div>

                <div className={styles.navigation}>
                    <div className={styles.navContainer}>
                        <div className={styles.navTabs}>
                            {navigationTabs.map(tab => (
                                <button
                                    key={tab.id}
                                    className={`${styles.navTab} ${activeTab === tab.id ? styles.active : ''}`}
                                    onClick={() => handleTabChange(tab.id)}
                                >
                                    <span className={styles.navTabIcon}>{tab.icon}</span>
                                    <span className={styles.navTabLabel}>{tab.label}</span>
                                </button>
                            ))}
                        </div>
                    </div>
                </div>

                <div className={styles.content}>
                    {activeTab === 'library' ? renderTabContent() : (
                        <div className={styles.tabContentWrapper}>
                            {renderTabContent()}
                        </div>
                    )}
                </div>
            </div>
        </>
    );
}