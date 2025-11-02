import { useState, useEffect } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../../styles/reports/validation.module.css';

interface ValidationIssue {
    id: string;
    type: 'error' | 'warning' | 'success' | 'info';
    message: string;
    field?: string;
    row?: number;
    suggestion?: string;
    dismissible?: boolean;
}

interface ValidationStats {
    totalRows: number;
    validRows: number;
    errorRows: number;
    warningRows: number;
    successRate: number;
}

interface ReportData {
    id: string;
    name: string;
    uploadDate: string;
    fileSize: string;
    status: 'processing' | 'validated' | 'failed';
    industry: string;
    dateRange: string;
    totalRevenue: number;
    totalCost: number;
    totalClicks: number;
    totalBudget: number;

}

export default function Validation() {
    const router = useRouter();

    const [isLoading, setIsLoading] = useState(true);
    const [dismissedIssues, setDismissedIssues] = useState<Set<string>>(new Set());
    const [activeFilter, setActiveFilter] = useState<string>('all');

    const [validationStats] = useState<ValidationStats>({
        totalRows: 1250,
        validRows: 1180,
        errorRows: 45,
        warningRows: 25,
        successRate: 94.4
    });

    const [validationIssues] = useState<ValidationIssue[]>([
        {
            id: '1',
            type: 'error',
            message: 'Missing required column: "Total Revenue"',
            field: 'Total Revenue',
            suggestion: 'Add Total Revenue column or rename existing revenue column',
            dismissible: false
        },
        {
            id: '2',
            type: 'error',
            message: 'Invalid data type in Budget column',
            field: 'Budget',
            row: 23,
            suggestion: 'Ensure all budget values are numeric',
            dismissible: false
        },
        {
            id: '3',
            type: 'error',
            message: 'Negative values found in Clicks column',
            field: 'Clicks',
            row: 67,
            suggestion: 'Clicks should be non-negative integers',
            dismissible: true
        },
        {
            id: '4',
            type: 'warning',
            message: 'Unusually high cost value detected',
            field: 'Cost',
            row: 89,
            suggestion: 'Verify cost value of $15,750.00',
            dismissible: true
        },
        {
            id: '5',
            type: 'warning',
            message: 'Missing status values in 15 rows',
            field: 'Status',
            suggestion: 'Fill in status for all campaigns',
            dismissible: false
        },
        {
            id: '6',
            type: 'info',
            message: 'Duplicate campaign names detected',
            field: 'Name',
            suggestion: 'Consider adding unique identifiers',
            dismissible: true
        },
        {
            id: '7',
            type: 'error',
            message: 'Date format inconsistency',
            field: 'Date',
            row: 156,
            suggestion: 'Use consistent date format (YYYY-MM-DD)',
            dismissible: false
        },
        {
            id: '8',
            type: 'warning',
            message: 'Budget exceeds typical range',
            field: 'Budget',
            row: 234,
            suggestion: 'Verify budget allocation of $50,000',
            dismissible: true
        },
        {
            id: '9',
            type: 'success',
            message: 'Date format validation passed',
            field: 'Date',
            dismissible: true
        },
        {
            id: '10',
            type: 'success',
            message: 'All required columns present',
            dismissible: true
        }
    ]);

    const [reportData] = useState<ReportData>({
        id: 'RPT-2024-001',
        name: 'Q4_2024_Ad_Performance_Report.csv',
        uploadDate: '2024-12-15 14:30:22',
        fileSize: '2.4 MB',
        status: 'validated',
        industry: 'Technology',
        dateRange: 'Oct 1, 2024 - Dec 31, 2024',
        totalRevenue: 1250000,
        totalCost: 450000,
        totalClicks: 125000,
        totalBudget: 500000
    });

    useEffect(() => {
        const timer = setTimeout(() => {
            setIsLoading(false);
        }, 2000);

        return () => clearTimeout(timer);
    }, []);

    const getStatusIcon = (type: string) => {
        switch (type) {
            case 'error': return '✕';
            case 'warning': return '⚠';
            case 'info': return 'ℹ';
            case 'success': return '✓';
            default: return '•';
        }
    };

    const dismissIssue = (issueId: string) => {
        setDismissedIssues(prev => new Set([...prev, issueId]));
    };

    const filteredIssues = validationIssues.filter(issue => {
        if (dismissedIssues.has(issue.id)) return false;
        if (activeFilter === 'all') return true;
        return issue.type === activeFilter;
    });

    const handleContinue = () => {
        router.push('/reports/list');
    };

    const handleFixIssues = () => {
        console.log('Opening issue fix interface');
    };

    if (isLoading) {
        return (
            <>
                <Head>
                    <title>Validating Report - Enterprise Platform</title>
                </Head>
                <div className={styles.container}>
                    <div className={styles.loadingCard}>
                        <div className={styles.loadingSpinner}></div>
                        <h2 className={styles.loadingTitle}>Validating Report</h2>
                        <p className={styles.loadingText}>Analyzing data structure and content...</p>
                    </div>
                </div>
            </>
        );
    }

    return (
        <>
            <Head>
                <title>Validation Results - Enterprise Platform</title>
                <meta name="description" content="Report validation results and feedback" />
            </Head>

            <div className={styles.container}>
                {/* Header */}
                <div className={styles.header}>
                    <div className={styles.headerContent}>
                        <div className={styles.headerInfo}>
                            <h1>Validation Results</h1>
                            <p>Report analysis complete for {reportData.name}</p>
                        </div>
                        <div className={styles.headerActions}>
                            <Link href="/reports/list/" className={styles.secondaryButton}>
                                Back to Reports List
                            </Link>
                        </div>
                    </div>
                </div>

                {/* Summary Stats */}
                <div className={styles.summaryCard}>
                    <div className={styles.summaryHeader}>
                        <h2>Validation Summary</h2>
                        <div className={`${styles.statusBadge} ${validationStats.errorRows === 0 ? styles.statusValid : styles.statusInvalid}`}>
                            {validationStats.errorRows === 0 ? 'Ready to Process' : 'Needs Attention'}
                        </div>
                    </div>

                    <div className={styles.statsGrid}>
                        <div className={styles.statCard}>
                            <div className={styles.statValue}>{validationStats.totalRows}</div>
                            <div className={styles.statLabel}>Total Rows</div>
                        </div>
                        <div className={styles.statCard}>
                            <div className={`${styles.statValue} ${styles.successValue}`}>{validationStats.validRows}</div>
                            <div className={styles.statLabel}>Valid Rows</div>
                        </div>
                        <div className={styles.statCard}>
                            <div className={`${styles.statValue} ${styles.errorValue}`}>{validationStats.errorRows}</div>
                            <div className={styles.statLabel}>Errors</div>
                        </div>
                        <div className={styles.statCard}>
                            <div className={`${styles.statValue} ${styles.warningValue}`}>{validationStats.warningRows}</div>
                            <div className={styles.statLabel}>Warnings</div>
                        </div>
                        <div className={styles.statCard}>
                            <div className={`${styles.statValue} ${styles.successValueValue}`}>{validationStats.successRate}</div>
                            <div className={styles.statLabel}>Success Rate</div>
                        </div>
                    </div>
                </div>

                {/* Issues Filter */}
                <div className={styles.filters}>
                    <h3 className={styles.filtersTitle}>Validation Issues</h3>
                    <div className={styles.filterButtons}>
                        {['all', 'error', 'warning', 'info', 'success'].map(filter => (
                            <button
                                key={filter}
                                className={`${styles.filterButton} ${activeFilter === filter ? styles.active : ''}`}
                                onClick={() => setActiveFilter(filter)}
                            >
                                {filter === 'all' ? 'All Issues' : filter.charAt(0).toUpperCase() + filter.slice(1)}
                            </button>
                        ))}
                    </div>
                </div>

                {/* Issues List */}
                <div className={styles.issuesContainer}>
                    {filteredIssues.length === 0 ? (
                        <div className={styles.emptyState}>
                            <div className={styles.emptyIcon}>✓</div>
                            <h3 className={styles.emptyTitle}>No Issues Found</h3>
                            <p className={styles.emptySubtitle}>All validation checks passed successfully</p>
                        </div>
                    ) : (
                        <div className={styles.issuesList}>
                            {filteredIssues.map(issue => (
                                <div key={issue.id} className={`${styles.issueCard} ${styles[issue.type]}`}>
                                    <div className={styles.issueIcon}>
                                        {getStatusIcon(issue.type)}
                                    </div>
                                    <div className={styles.issueContent}>
                                        <div className={styles.issueMessage}>{issue.message}</div>
                                        {issue.field && (
                                            <div className={styles.issueDetails}>
                                                <span className={styles.issueField}>Field: {issue.field}</span>
                                                {issue.row && <span className={styles.issueRow}>Row: {issue.row}</span>}
                                            </div>
                                        )}
                                        {issue.suggestion && (
                                            <div className={styles.issueSuggestion}>
                                                <strong>Suggestion:</strong> {issue.suggestion}
                                            </div>
                                        )}
                                    </div>
                                    {issue.dismissible && (
                                        <button
                                            className={styles.dismissButton}
                                            onClick={() => dismissIssue(issue.id)}
                                            aria-label="Dismiss issue"
                                        >
                                            ✕
                                        </button>
                                    )}
                                </div>
                            ))}
                        </div>
                    )}
                </div>

                {/* Report Metadata */}
                <div className={styles.reportInfo}>
                    <h3 className={styles.filtersTitle}>Report Details</h3>
                    <div className={styles.reportMeta}>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>Report ID:</span>
                            <span className={styles.metaValue}>{reportData.id}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>Upload Date:</span>
                            <span className={styles.metaValue}>{reportData.uploadDate}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>File Size:</span>
                            <span className={styles.metaValue}>{reportData.fileSize}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>Status:</span>
                            <span className={styles.metaValue}>{reportData.status}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>Industry:</span>
                            <span className={styles.metaValue}>{reportData.industry}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>Date Range:</span>
                            <span className={styles.metaValue}>{reportData.dateRange}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>Total Revenue:</span>
                            <span className={styles.metaValue}>{reportData.totalRevenue}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>Total Cost:</span>
                            <span className={styles.metaValue}>{reportData.totalCost}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>Total Clicks:</span>
                            <span className={styles.metaValue}>{reportData.totalClicks}</span>
                        </div>
                        <div className={styles.metaItem}>
                            <span className={styles.metaLabel}>Total Budget:</span>
                            <span className={styles.metaValue}>{reportData.totalBudget}</span>
                        </div>
                    </div>
                </div>

                {/* Action Buttons */}
                <div className={styles.actionButtons}>
                    <button
                        className={`${styles.primaryButton} ${validationStats.errorRows > 0 ? styles.disabled : ''}`}
                        onClick={handleContinue}
                        disabled={validationStats.errorRows > 0}
                    >
                        Continue to Analysis
                    </button>

                    {validationStats.errorRows > 0 && (
                        <button
                            className={styles.secondaryButton}
                            onClick={handleFixIssues}
                        >
                            Fix Issues
                        </button>
                    )}

                    <Link href="/reports/upload" className={styles.secondaryButton}>
                        Upload Another Report
                    </Link>
                </div>
            </div>
        </>
    );
}