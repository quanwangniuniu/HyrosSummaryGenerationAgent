import { useState, useMemo } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../styles/reports/reports.module.css';

interface NavigationCard {
    id: string;
    title: string;
    description: string;
    href: string;
    icon: string;
    color: 'primary' | 'secondary' | 'tertiary';
}

interface ReportData {
    id: string;
    name: string;
    status: string;
    uploadDate: string;
    lastModified: string;
    fileSize: string;
    industry: string;
    dateRange: string;
    totalRevenue: number;
    totalCost: number;
    totalClicks: number;
    totalBudget: number;
    roas: number;
    ctr: number;
    cpc: number;
    isPublic: boolean;
    owner: string;
    tags: string[];
}

export default function Reports() {
    const router = useRouter();
    const [hoveredCard, setHoveredCard] = useState<string | null>(null);

    // Reports data - populated from API
    const [reports, setReports] = useState<ReportData[]>([]);

    const navigationCards: NavigationCard[] = [
        {
            id: 'upload',
            title: 'Upload Report',
            description: 'Upload new data files for analysis and processing',
            href: '/reports/upload',
            icon: '📤',
            color: 'primary'
        },
        {
            id: 'validation',
            title: 'Validation',
            description: 'Review and validate uploaded report data',
            href: '/reports/validation',
            icon: '🔍',
            color: 'secondary'
        },
        {
            id: 'list',
            title: 'Report List',
            description: 'View and manage all your uploaded reports',
            href: '/reports/list',
            icon: '📊',
            color: 'tertiary'
        }
    ];

    // Get the 6 most recent reports
    const recentReports = useMemo(() => {
        return [...reports]
            .sort((a, b) => new Date(b.uploadDate).getTime() - new Date(a.uploadDate).getTime())
            .slice(0, 6);
    }, [reports]);

    // Calculate stats from reports data
    const stats = useMemo(() => {
        const totalReports = reports.length;
        const validated = reports.filter(r => r.status === 'validated').length;
        const processing = reports.filter(r => r.status === 'processing').length;
        const failed = reports.filter(r => r.status === 'failed').length;

        return {
            totalReports,
            validated,
            processing,
            failed
        };
    }, [reports]);

    const handleCardClick = (href: string) => {
        router.push(href);
    };

    const formatDate = (dateString: string) => {
        const date = new Date(dateString);
        return date.toLocaleDateString('en-US', {
            month: 'short',
            day: 'numeric',
            year: 'numeric'
        });
    };

    const formatCurrency = (amount: number) => {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD',
            minimumFractionDigits: 0,
            maximumFractionDigits: 0
        }).format(amount);
    };

    const getStatusColor = (status: string) => {
        switch (status) {
            case 'validated': return styles.statusValid;
            case 'processing': return styles.statusProcessing;
            case 'failed': return styles.statusFailed;
            default: return styles.statusDefault;
        }
    };

    const getStatusIcon = (status: string) => {
        switch (status) {
            case 'validated': return '✅';
            case 'processing': return '⏳';
            case 'failed': return '❌';
            default: return '📄';
        }
    };

    return (
        <>
            <Head>
                <title>Reports - Enterprise Platform</title>
                <meta name="description" content="Report management dashboard - upload, validate and manage your data reports" />
            </Head>

            <div className={styles.container}>
                {/* Header */}
                <div className={styles.header}>
                    <div className={styles.headerContent}>
                        <div className={styles.headerInfo}>
                            <h1>Reports</h1>
                            <p>Manage your data reports and analytics</p>
                        </div>
                        <div className={styles.headerActions}>
                            <Link href="/dashboard" className={styles.secondaryButton}>
                                Back to Dashboard
                            </Link>
                        </div>
                    </div>
                </div>

                {/* Main Navigation Cards */}
                <div className={styles.navigationGrid}>
                    {navigationCards.map((card) => (
                        <div
                            key={card.id}
                            className={`${styles.navigationCard} ${styles[card.color]} ${hoveredCard === card.id ? styles.hovered : ''}`}
                            onMouseEnter={() => setHoveredCard(card.id)}
                            onMouseLeave={() => setHoveredCard(null)}
                            onClick={() => handleCardClick(card.href)}
                            role="button"
                            tabIndex={0}
                            onKeyDown={(e) => {
                                if (e.key === 'Enter' || e.key === ' ') {
                                    e.preventDefault();
                                    handleCardClick(card.href);
                                }
                            }}
                        >
                            <div className={styles.cardIcon}>
                                {card.icon}
                            </div>
                            <div className={styles.cardContent}>
                                <h3 className={styles.cardTitle}>{card.title}</h3>
                                <p className={styles.cardDescription}>{card.description}</p>
                            </div>
                            <div className={styles.cardArrow}>
                                →
                            </div>
                        </div>
                    ))}
                </div>

                {/* Quick Stats Overview */}
                <div className={styles.statsSection}>
                    <h2 className={styles.sectionTitle}>Quick Overview</h2>
                    <div className={styles.statsGrid}>
                        <div className={styles.statCard}>
                            <div className={styles.statIcon}>📁</div>
                            <div className={styles.statContent}>
                                <div className={styles.statValue}>{stats.totalReports}</div>
                                <div className={styles.statLabel}>Total Reports</div>
                            </div>
                        </div>
                        <div className={styles.statCard}>
                            <div className={styles.statIcon}>✅</div>
                            <div className={styles.statContent}>
                                <div className={styles.statValue}>{stats.validated}</div>
                                <div className={styles.statLabel}>Validated</div>
                            </div>
                        </div>
                        <div className={styles.statCard}>
                            <div className={styles.statIcon}>⏳</div>
                            <div className={styles.statContent}>
                                <div className={styles.statValue}>{stats.processing}</div>
                                <div className={styles.statLabel}>Processing</div>
                            </div>
                        </div>
                        <div className={styles.statCard}>
                            <div className={styles.statIcon}>⚠</div>
                            <div className={styles.statContent}>
                                <div className={styles.statValue}>{stats.failed}</div>
                                <div className={styles.statLabel}>Need Attention</div>
                            </div>
                        </div>
                    </div>
                </div>

                {/* Recent Reports */}
                <div className={styles.recentSection}>
                    <div className={styles.sectionHeader}>
                        <h2 className={styles.sectionTitle}>Recent Activity</h2>
                        <Link href="/reports/list" className={styles.viewAllLink}>
                            View All Reports
                        </Link>
                    </div>
                    <div className={styles.reportsGrid}>
                        {recentReports.map((report) => (
                            <div key={report.id} className={styles.reportCard}>
                                <div className={styles.reportHeader}>
                                    <div className={styles.reportInfo}>
                                        <h3 className={styles.reportTitle}>{report.name}</h3>
                                        <div className={styles.reportMeta}>
                                            <span className={styles.reportDate}>Uploaded at {formatDate(report.uploadDate)}</span>
                                            <span className={styles.reportDate}>Modified at {formatDate(report.lastModified)}</span>
                                        </div>
                                    </div>
                                    <div className={`${styles.statusBadge} ${getStatusColor(report.status)}`}>
                                        <span className={styles.statusIcon}>{getStatusIcon(report.status)}</span>
                                        {report.status}
                                    </div>
                                </div>

                                <div className={styles.reportStats}>
                                    <div className={styles.reportStat}>
                                        <span className={styles.statLabel}>Owner</span>
                                        <span className={styles.statValue}>{report.owner}</span>
                                    </div>
                                    <div className={styles.reportStat}>
                                        <span className={styles.statLabel}>Industry</span>
                                        <span className={styles.statValue}>{report.industry}</span>
                                    </div>
                                </div>

                                <div className={styles.reportActions}>
                                    <Link
                                        href={`/reports/${report.id}`}
                                        className={styles.viewButton}
                                    >
                                        View Details
                                    </Link>
                                    {report.status === 'validated' && (
                                        <Link
                                            href={`/reports/view/${report.id}`}
                                            className={styles.analyzeButton}
                                        >
                                            Analyze
                                        </Link>
                                    )}
                                    {report.status === 'processing' && (
                                        <Link
                                            href={`/reports/validation?id=${report.id}`}
                                            className={styles.analyzeButton}
                                        >
                                            Validation
                                        </Link>
                                    )}
                                </div>
                            </div>
                        ))}
                    </div>
                </div>
            </div>
        </>
    );
}