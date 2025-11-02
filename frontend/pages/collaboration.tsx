import { useState, useEffect } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../styles/collaboration/collaboration.module.css';

interface CollaborationStat {
    label: string;
    value: string | number;
    change: string;
    trend: 'up' | 'down' | 'neutral';
}

interface QuickAction {
    id: string;
    title: string;
    description: string;
    icon: string;
    href: string;
    color: string;
}

interface RecentActivity {
    id: string;
    user: string;
    action: string;
    target: string;
    timestamp: string;
    type: 'team' | 'sharing' | 'workspace';
    avatar: string;
}

interface TeamOverview {
    totalMembers: number;
    activeNow: number;
    pendingInvites: number;
    onlineUsers: Array<{
        id: string;
        name: string;
        avatar: string;
        status: 'online' | 'away' | 'busy';
    }>;
}

const mockStats: CollaborationStat[] = [
    {
        label: 'Active Collaborators',
        value: 24,
        change: '+12%',
        trend: 'up'
    },
    {
        label: 'Shared Reports',
        value: 156,
        change: '+8%',
        trend: 'up'
    },
    {
        label: 'Total Views',
        value: '2.4k',
        change: '+15%',
        trend: 'up'
    },
    {
        label: 'Active Sessions',
        value: 8,
        change: '-2%',
        trend: 'down'
    }
];

const mockQuickActions: QuickAction[] = [
    {
        id: '1',
        title: 'Team Management',
        description: 'Manage team members, roles and permissions',
        icon: '👥',
        href: '/collaboration/team',
        color: '#667eea'
    },
    {
        id: '2',
        title: 'Sharing & Permissions',
        description: 'Control access and sharing settings',
        icon: '🔗',
        href: '/collaboration/sharing',
        color: '#48bb78'
    },
    {
        id: '3',
        title: 'Workspace',
        description: 'Real-time collaborative editing',
        icon: '⚡',
        href: '/collaboration/workspace',
        color: '#ed8936'
    }
];

const mockRecentActivity: RecentActivity[] = [
    {
        id: '1',
        user: 'Sarah Johnson',
        action: 'shared',
        target: 'Q4 Marketing Report',
        timestamp: '2 minutes ago',
        type: 'sharing',
        avatar: 'SJ'
    },
    {
        id: '2',
        user: 'Michael Chen',
        action: 'invited',
        target: 'Emily Rodriguez to team',
        timestamp: '15 minutes ago',
        type: 'team',
        avatar: 'MC'
    },
    {
        id: '3',
        user: 'Emily Rodriguez',
        action: 'started editing',
        target: 'Budget Analysis Dashboard',
        timestamp: '1 hour ago',
        type: 'workspace',
        avatar: 'ER'
    },
    {
        id: '4',
        user: 'David Kim',
        action: 'commented on',
        target: 'ROI Performance Report',
        timestamp: '2 hours ago',
        type: 'workspace',
        avatar: 'DK'
    },
    {
        id: '5',
        user: 'Lisa Thompson',
        action: 'downloaded',
        target: 'Campaign Summary',
        timestamp: '3 hours ago',
        type: 'sharing',
        avatar: 'LT'
    }
];

const mockTeamOverview: TeamOverview = {
    totalMembers: 24,
    activeNow: 8,
    pendingInvites: 3,
    onlineUsers: [
        { id: '1', name: 'Sarah Johnson', avatar: 'SJ', status: 'online' },
        { id: '2', name: 'Michael Chen', avatar: 'MC', status: 'online' },
        { id: '3', name: 'Emily Rodriguez', avatar: 'ER', status: 'away' },
        { id: '4', name: 'David Kim', avatar: 'DK', status: 'busy' },
        { id: '5', name: 'Lisa Thompson', avatar: 'LT', status: 'online' }
    ]
};

export default function Collaboration() {
    const [stats] = useState<CollaborationStat[]>(mockStats);
    const [recentActivity] = useState<RecentActivity[]>(mockRecentActivity);
    const [teamOverview] = useState<TeamOverview>(mockTeamOverview);
    const [searchQuery, setSearchQuery] = useState('');
    const [activeFilter, setActiveFilter] = useState('all');

    // Simulate real-time updates
    useEffect(() => {
        const interval = setInterval(() => {
            // In a real app, this would fetch latest data from API
            console.log('Fetching latest collaboration data...');
        }, 30000);

        return () => clearInterval(interval);
    }, []);

    const getActivityIcon = (type: string) => {
        switch (type) {
            case 'team': return '👥';
            case 'sharing': return '🔗';
            case 'workspace': return '⚡';
            default: return '📄';
        }
    };

    const getActivityColor = (type: string) => {
        switch (type) {
            case 'team': return '#667eea';
            case 'sharing': return '#48bb78';
            case 'workspace': return '#ed8936';
            default: return '#718096';
        }
    };

    const getStatusColor = (status: string) => {
        switch (status) {
            case 'online': return '#48bb78';
            case 'away': return '#ed8936';
            case 'busy': return '#e53e3e';
            default: return '#718096';
        }
    };

    const filteredActivity = recentActivity.filter(activity => {
        const matchesSearch = activity.user.toLowerCase().includes(searchQuery.toLowerCase()) ||
            activity.target.toLowerCase().includes(searchQuery.toLowerCase());
        const matchesFilter = activeFilter === 'all' || activity.type === activeFilter;
        return matchesSearch && matchesFilter;
    });

    return (
        <div className={styles.container}>
            <Head>
                <title>Collaboration Hub - AdSummaryBeast</title>
                <meta name="description" content="Collaboration hub for team management, sharing, and real-time workspace" />
            </Head>

            <div className={styles.header}>
                <div className={styles.headerContent}>
                    <div className={styles.headerText}>
                        <h1>Collaboration Hub</h1>
                        <p>Manage your team, share content, and collaborate in real-time</p>
                    </div>
                    <div className={styles.headerActions}>
                        <button className={`${styles.btn} ${styles.btnPrimary}`}>
                            <span>➕</span>
                            New Project
                        </button>
                        <button className={`${styles.btn} ${styles.btnSecondary}`}>
                            <span>⚙️</span>
                            Settings
                        </button>
                    </div>
                </div>

                <div className={styles.statsGrid}>
                    {stats.map((stat, index) => (
                        <div key={index} className={styles.statCard}>
                            <div className={styles.statContent}>
                                <div className={styles.statNumber}>{stat.value}</div>
                                <div className={styles.statLabel}>{stat.label}</div>
                            </div>
                            <div className={`${styles.statTrend} ${styles[`trend${stat.trend.charAt(0).toUpperCase() + stat.trend.slice(1)}`]}`}>
                                <span>{stat.trend === 'up' ? '📈' : stat.trend === 'down' ? '📉' : '➖'}</span>
                                {stat.change}
                            </div>
                        </div>
                    ))}
                </div>
            </div>

            <div className={styles.content}>
                    <div className={styles.Column}>
                        <div className={styles.section}>
                            <div className={styles.sectionTitle}>
                                <span>🚀</span>
                                Quick Actions
                            </div>

                            <div className={styles.quickActionsGrid}>
                                {mockQuickActions.map((action) => (
                                    <Link key={action.id} href={action.href} className={styles.quickActionCard}>
                                        <div
                                            className={styles.quickActionIcon}
                                            style={{ background: `linear-gradient(135deg, ${action.color} 0%, ${action.color}dd 100%)` }}
                                        >
                                            {action.icon}
                                        </div>
                                        <div className={styles.quickActionContent}>
                                            <h3>{action.title}</h3>
                                            <p>{action.description}</p>
                                        </div>
                                        <div className={styles.quickActionArrow}>→</div>
                                    </Link>
                                ))}
                            </div>
                        </div>

                        <div className={styles.section}>
                            <div className={styles.sectionTitle}>
                                <span>📊</span>
                                Collaboration Overview
                            </div>

                            <div className={styles.overviewGrid}>
                                <div className={styles.overviewCard}>
                                    <div className={styles.overviewHeader}>
                                        <span>👥</span>
                                        <h4>Team Status</h4>
                                    </div>
                                    <div className={styles.overviewContent}>
                                        <div className={styles.overviewStat}>
                                            <span className={styles.overviewNumber}>{teamOverview.totalMembers}</span>
                                            <span className={styles.overviewLabel}>Total Members</span>
                                        </div>
                                        <div className={styles.overviewStat}>
                                            <span className={styles.overviewNumber}>{teamOverview.activeNow}</span>
                                            <span className={styles.overviewLabel}>Active Now</span>
                                        </div>
                                        <div className={styles.overviewStat}>
                                            <span className={styles.overviewNumber}>{teamOverview.pendingInvites}</span>
                                            <span className={styles.overviewLabel}>Pending</span>
                                        </div>
                                    </div>
                                    <Link href="/collaboration/team" className={styles.overviewAction}>
                                        Manage Team →
                                    </Link>
                                </div>

                                <div className={styles.overviewCard}>
                                    <div className={styles.overviewHeader}>
                                        <span>🔗</span>
                                        <h4>Sharing Activity</h4>
                                    </div>
                                    <div className={styles.overviewContent}>
                                        <div className={styles.sharingMetrics}>
                                            <div className={styles.metricItem}>
                                                <span className={styles.metricIcon}>👁️</span>
                                                <span>591 views today</span>
                                            </div>
                                            <div className={styles.metricItem}>
                                                <span className={styles.metricIcon}>⬇️</span>
                                                <span>92 downloads</span>
                                            </div>
                                            <div className={styles.metricItem}>
                                                <span className={styles.metricIcon}>🔗</span>
                                                <span>3 active links</span>
                                            </div>
                                        </div>
                                    </div>
                                    <Link href="/collaboration/sharing" className={styles.overviewAction}>
                                        Manage Sharing →
                                    </Link>
                                </div>

                                <div className={styles.overviewCard}>
                                    <div className={styles.overviewHeader}>
                                        <span>⚡</span>
                                        <h4>Active Workspaces</h4>
                                    </div>
                                    <div className={styles.overviewContent}>
                                        <div className={styles.workspaceList}>
                                            <div className={styles.workspaceItem}>
                                                <span className={styles.workspaceStatus}>🟢</span>
                                                <span>Q4 Marketing Report</span>
                                            </div>
                                            <div className={styles.workspaceItem}>
                                                <span className={styles.workspaceStatus}>🟡</span>
                                                <span>Budget Analysis</span>
                                            </div>
                                            <div className={styles.workspaceItem}>
                                                <span className={styles.workspaceStatus}>🟢</span>
                                                <span>ROI Dashboard</span>
                                            </div>
                                        </div>
                                    </div>
                                    <Link href="/collaboration/workspace" className={styles.overviewAction}>
                                        Join Workspace →
                                    </Link>
                                </div>
                            </div>
                        </div>
                        <div className={styles.section}>
                            <div className={styles.sectionTitle}>
                                <span>👥</span>
                                Online Team Members
                            </div>

                            <div className={styles.onlineUsers}>
                                {teamOverview.onlineUsers.map((user) => (
                                    <div key={user.id} className={styles.onlineUser}>
                                        <div className={styles.userAvatar}>{user.avatar}</div>
                                        <div className={styles.userInfo}>
                                            <div className={styles.userName}>{user.name}</div>
                                            <div className={styles.userStatus}>
                                                <div
                                                    className={styles.statusDot}
                                                    style={{ backgroundColor: getStatusColor(user.status) }}
                                                />
                                                {user.status}
                                            </div>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        </div>

                        <div className={styles.section}>
                            <div className={styles.sectionTitle}>
                                <span>🔔</span>
                                Recent Activity
                            </div>

                            <div className={styles.activityControls}>
                                <div className={styles.searchBox}>
                                    <input
                                        type="text"
                                        placeholder="Search activity..."
                                        value={searchQuery}
                                        onChange={(e) => setSearchQuery(e.target.value)}
                                        className={styles.searchInput}
                                    />
                                    <span className={styles.searchIcon}>🔍</span>
                                </div>

                                <div className={styles.filterTabs}>
                                    {['all', 'team', 'sharing', 'workspace'].map((filter) => (
                                        <button
                                            key={filter}
                                            className={`${styles.filterTab} ${activeFilter === filter ? styles.active : ''}`}
                                            onClick={() => setActiveFilter(filter)}
                                        >
                                            {filter.charAt(0).toUpperCase() + filter.slice(1)}
                                        </button>
                                    ))}
                                </div>
                            </div>

                            <div className={styles.activityFeed}>
                                {filteredActivity.map((activity) => (
                                    <div key={activity.id} className={styles.activityItem}>
                                        <div
                                            className={styles.activityIcon}
                                            style={{ backgroundColor: getActivityColor(activity.type) }}
                                        >
                                            {getActivityIcon(activity.type)}
                                        </div>
                                        <div className={styles.activityContent}>
                                            <div className={styles.activityText}>
                                                <strong>{activity.user}</strong> {activity.action} <em>{activity.target}</em>
                                            </div>
                                            <div className={styles.activityTime}>{activity.timestamp}</div>
                                        </div>
                                        <div className={styles.activityAvatar}>{activity.avatar}</div>
                                    </div>
                                ))}
                            </div>
                        </div>
                    </div>
                </div>

                <div className={styles.bottomSection}>
                    <div className={styles.section}>
                        <div className={styles.sectionTitle}>
                            <span>📈</span>
                            Collaboration Analytics
                        </div>

                        <div className={styles.analyticsContainer}>
                            <div className={styles.chartArea}>
                                <h4>Team Activity Over Time</h4>
                                <div className={styles.chartPlaceholder}>
                                    <div className={styles.chartBars}>
                                        <div className={styles.chartBar} style={{ height: '60%' }}></div>
                                        <div className={styles.chartBar} style={{ height: '80%' }}></div>
                                        <div className={styles.chartBar} style={{ height: '45%' }}></div>
                                        <div className={styles.chartBar} style={{ height: '90%' }}></div>
                                        <div className={styles.chartBar} style={{ height: '75%' }}></div>
                                        <div className={styles.chartBar} style={{ height: '85%' }}></div>
                                        <div className={styles.chartBar} style={{ height: '70%' }}></div>
                                    </div>
                                    <div className={styles.chartLabels}>
                                        <span>Mon</span>
                                        <span>Tue</span>
                                        <span>Wed</span>
                                        <span>Thu</span>
                                        <span>Fri</span>
                                        <span>Sat</span>
                                        <span>Sun</span>
                                    </div>
                                </div>
                            </div>

                            <div className={styles.analyticsCards}>
                                <div className={styles.analyticsCard}>
                                    <div className={styles.cardIcon}>📊</div>
                                    <div className={styles.cardContent}>
                                        <div className={styles.cardNumber}>156</div>
                                        <div className={styles.cardLabel}>Reports Shared</div>
                                    </div>
                                </div>
                                <div className={styles.analyticsCard}>
                                    <div className={styles.cardIcon}>💬</div>
                                    <div className={styles.cardContent}>
                                        <div className={styles.cardNumber}>342</div>
                                        <div className={styles.cardLabel}>Comments</div>
                                    </div>
                                </div>
                                <div className={styles.analyticsCard}>
                                    <div className={styles.cardIcon}>🔄</div>
                                    <div className={styles.cardContent}>
                                        <div className={styles.cardNumber}>28</div>
                                        <div className={styles.cardLabel}>Versions</div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
        </div>
    );
}