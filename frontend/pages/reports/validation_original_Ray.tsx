import { useState, useEffect } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../../styles/reports/validation_original.module.css';

interface ValidationIssue {
  id: string;
  type: 'error' | 'warning' | 'info';
  message: string;
  field?: string;
  row?: number;
  column?: string;
  suggestion?: string;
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

export default function ReportValidation() {
  const router = useRouter();
  const { status } = router.query;
  
  const [isLoading, setIsLoading] = useState(true);
  const [validationComplete, setValidationComplete] = useState(false);
  const [currentStep, setCurrentStep] = useState(1);
  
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
      suggestion: 'Add Total Revenue column or rename existing revenue column'
    },
    {
      id: '2',
      type: 'error',
      message: 'Invalid data type in Budget column',
      field: 'Budget',
      row: 23,
      suggestion: 'Ensure all budget values are numeric'
    },
    {
      id: '3',
      type: 'error',
      message: 'Negative values found in Clicks column',
      field: 'Clicks',
      row: 67,
      suggestion: 'Clicks should be non-negative integers'
    },
    {
      id: '4',
      type: 'warning',
      message: 'Unusually high cost value detected',
      field: 'Cost',
      row: 89,
      suggestion: 'Verify cost value of $15,750.00'
    },
    {
      id: '5',
      type: 'warning',
      message: 'Missing status values in 15 rows',
      field: 'Status',
      suggestion: 'Fill in status for all campaigns'
    },
    {
      id: '6',
      type: 'info',
      message: 'Duplicate campaign names detected',
      field: 'Name',
      suggestion: 'Consider adding unique identifiers'
    },
    {
      id: '7',
      type: 'error',
      message: 'Date format inconsistency',
      field: 'Date',
      row: 156,
      suggestion: 'Use consistent date format (YYYY-MM-DD)'
    },
    {
      id: '8',
      type: 'warning',
      message: 'Budget exceeds typical range',
      field: 'Budget',
      row: 234,
      suggestion: 'Verify budget allocation of $50,000'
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
    // Simulate validation process
    const timer = setTimeout(() => {
      setIsLoading(false);
      setValidationComplete(true);
    }, 3000);

    return () => clearTimeout(timer);
  }, []);

  const getStatusIcon = (type: string) => {
    switch (type) {
      case 'error': return '❌';
      case 'warning': return '⚠️';
      case 'info': return 'ℹ️';
      default: return '✅';
    }
  };

  const getStatusColor = (type: string) => {
    switch (type) {
      case 'error': return styles.error;
      case 'warning': return styles.warning;
      case 'info': return styles.info;
      default: return styles.success;
    }
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount);
  };

  const formatNumber = (num: number) => {
    return new Intl.NumberFormat('en-US').format(num);
  };

  const handleContinue = () => {
    router.push('/reports/list');
  };

  const handleFixIssues = () => {
    // In a real app, this would open an editor or redirect to fix issues
    console.log('Opening issue fix interface');
  };

  const handleDownloadReport = () => {
    // In a real app, this would trigger a download
    console.log('Downloading validation report');
  };

  if (isLoading) {
    return (
      <>
        <Head>
          <title>Validating Report - Enterprise Platform</title>
        </Head>
        <div className={styles.container}>
          <div className={styles.loadingContainer}>
            <div className={styles.loadingIcon}>🔍</div>
            <h2>Validating Your Report</h2>
            <p>Analyzing data structure and content...</p>
            <div className={styles.progressBar}>
              <div className={styles.progressFill}></div>
            </div>
            <div className={styles.loadingSteps}>
              <div className={styles.step}>Checking file format...</div>
              <div className={styles.step}>Validating column headers...</div>
              <div className={styles.step}>Analyzing data types...</div>
              <div className={styles.step}>Checking for anomalies...</div>
            </div>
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
        <div className={styles.header}>
          <div className={styles.headerContent}>
            <div className={styles.headerIcon}>
              {validationStats.successRate >= 90 ? '✅' : '⚠️'}
            </div>
            <div className={styles.headerInfo}>
              <h1>Validation Complete</h1>
              <p>Your report has been analyzed and validated</p>
            </div>
          </div>
        </div>

        <div className={styles.content}>
          {/* Summary Card */}
          <div className={styles.summaryCard}>
            <div className={styles.summaryHeader}>
              <h2>Validation Summary</h2>
              <div className={`${styles.statusBadge} ${validationStats.successRate >= 90 ? styles.success : styles.warning}`}>
                {validationStats.successRate >= 90 ? 'Ready to Process' : 'Needs Attention'}
              </div>
            </div>
            
            <div className={styles.summaryStats}>
              <div className={styles.statItem}>
                <div className={styles.statValue}>{validationStats.totalRows}</div>
                <div className={styles.statLabel}>Total Rows</div>
              </div>
              <div className={styles.statItem}>
                <div className={styles.statValue}>{validationStats.validRows}</div>
                <div className={styles.statLabel}>Valid Rows</div>
              </div>
              <div className={styles.statItem}>
                <div className={styles.statValue}>{validationStats.errorRows}</div>
                <div className={styles.statLabel}>Errors</div>
              </div>
              <div className={styles.statItem}>
                <div className={styles.statValue}>{validationStats.warningRows}</div>
                <div className={styles.statLabel}>Warnings</div>
              </div>
              <div className={styles.statItem}>
                <div className={`${styles.statValue} ${styles.successRate}`}>
                  {validationStats.successRate}%
                </div>
                <div className={styles.statLabel}>Success Rate</div>
              </div>
            </div>
          </div>

          {/* Report Details */}
          <div className={styles.section}>
            <h2 className={styles.sectionTitle}>Report Details</h2>
            <div className={styles.reportDetails}>
              <div className={styles.detailRow}>
                <span className={styles.detailLabel}>Report ID:</span>
                <span className={styles.detailValue}>{reportData.id}</span>
              </div>
              <div className={styles.detailRow}>
                <span className={styles.detailLabel}>File Name:</span>
                <span className={styles.detailValue}>{reportData.name}</span>
              </div>
              <div className={styles.detailRow}>
                <span className={styles.detailLabel}>Upload Date:</span>
                <span className={styles.detailValue}>{reportData.uploadDate}</span>
              </div>
              <div className={styles.detailRow}>
                <span className={styles.detailLabel}>File Size:</span>
                <span className={styles.detailValue}>{reportData.fileSize}</span>
              </div>
              <div className={styles.detailRow}>
                <span className={styles.detailLabel}>Industry:</span>
                <span className={styles.detailValue}>{reportData.industry}</span>
              </div>
              <div className={styles.detailRow}>
                <span className={styles.detailLabel}>Date Range:</span>
                <span className={styles.detailValue}>{reportData.dateRange}</span>
              </div>
            </div>
          </div>

          {/* Data Overview */}
          <div className={styles.section}>
            <h2 className={styles.sectionTitle}>Data Overview</h2>
            <div className={styles.dataOverview}>
              <div className={styles.dataCard}>
                <div className={styles.dataIcon}>💰</div>
                <div className={styles.dataInfo}>
                  <div className={styles.dataValue}>{formatCurrency(reportData.totalRevenue)}</div>
                  <div className={styles.dataLabel}>Total Revenue</div>
                </div>
              </div>
              <div className={styles.dataCard}>
                <div className={styles.dataIcon}>💸</div>
                <div className={styles.dataInfo}>
                  <div className={styles.dataValue}>{formatCurrency(reportData.totalCost)}</div>
                  <div className={styles.dataLabel}>Total Cost</div>
                </div>
              </div>
              <div className={styles.dataCard}>
                <div className={styles.dataIcon}>👆</div>
                <div className={styles.dataInfo}>
                  <div className={styles.dataValue}>{formatNumber(reportData.totalClicks)}</div>
                  <div className={styles.dataLabel}>Total Clicks</div>
                </div>
              </div>
              <div className={styles.dataCard}>
                <div className={styles.dataIcon}>📊</div>
                <div className={styles.dataInfo}>
                  <div className={styles.dataValue}>{formatCurrency(reportData.totalBudget)}</div>
                  <div className={styles.dataLabel}>Total Budget</div>
                </div>
              </div>
            </div>
          </div>

          {/* Validation Issues */}
          <div className={styles.section}>
            <div className={styles.sectionHeader}>
              <h2 className={styles.sectionTitle}>Validation Issues</h2>
              <div className={styles.issueFilters}>
                <button className={`${styles.filterButton} ${styles.active}`}>All</button>
                <button className={styles.filterButton}>Errors</button>
                <button className={styles.filterButton}>Warnings</button>
                <button className={styles.filterButton}>Info</button>
              </div>
            </div>
            
            <div className={styles.issuesList}>
              {validationIssues.map(issue => (
                <div key={issue.id} className={`${styles.issueItem} ${getStatusColor(issue.type)}`}>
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
                </div>
              ))}
            </div>
          </div>

          {/* Action Buttons */}
          <div className={styles.actions}>
            <button 
              className={`${styles.actionButton} ${styles.primary}`}
              onClick={handleContinue}
              disabled={validationStats.errorRows > 0}
            >
              Continue to Analysis
            </button>
            
            {validationStats.errorRows > 0 && (
              <button 
                className={`${styles.actionButton} ${styles.secondary}`}
                onClick={handleFixIssues}
              >
                Fix Issues
              </button>
            )}
            
            <button 
              className={`${styles.actionButton} ${styles.outline}`}
              onClick={handleDownloadReport}
            >
              Download Report
            </button>
            
            <Link href="/reports/upload" className={`${styles.actionButton} ${styles.outline}`}>
              Upload Another Report
            </Link>
          </div>
        </div>
      </div>
    </>
  );
}
