import { useState } from 'react';
import AppLayout from '../../components/AppLayout';
import Link from 'next/link';
import styles from '../../styles/dashboard/main.module.css';

interface KPIData {
  title: string;
  value: string;
  change: string;
  changeType: 'positive' | 'negative' | 'neutral';
  icon: string;
  iconBg: string;
}

interface QuickStat {
  label: string;
  value: string;
}

interface ActivityItem {
  id: string;
  message: string;
  time: string;
  status: 'success' | 'warning' | 'error';
  icon: string;
  iconBg: string;
}

export default function Dashboard() {
  const [selectedPeriod, setSelectedPeriod] = useState('7d');
  const [isGenerating, setIsGenerating] = useState(false);

  // KPI data - populated from API
  const [kpiData, setKpiData] = useState<KPIData[]>([]);

  // Quick stats - populated from API
  const [quickStats, setQuickStats] = useState<QuickStat[]>([]);

  // Recent activity - populated from API
  const [recentActivity, setRecentActivity] = useState<ActivityItem[]>([]);

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(amount);
  };

  const handleGenerateSummary = async () => {
    setIsGenerating(true);
    // Simulate API call
    await new Promise(resolve => setTimeout(resolve, 3000));
    setIsGenerating(false);
    console.log('Summary generated successfully');
  };

  const handleExportSummary = (format: string) => {
    console.log(`Exporting summary as ${format}`);
  };

  return (
    <AppLayout title="Dashboard - Enterprise Platform">
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.headerContent}>
            <div className={styles.headerInfo}>
              <h1>Ad Performance Dashboard</h1>
              <p>Monitor your campaigns and generate comprehensive performance reports</p>
            </div>
            <div className={styles.headerActions}>
              <button 
                className={styles.generateButton}
                onClick={handleGenerateSummary}
                disabled={isGenerating}
              >
                {isGenerating ? (
                  <>
                    <span className={styles.loading}></span>
                    Generating...
                  </>
                ) : (
                  <>
                    📊 Generate Report Summary
                  </>
                )}
              </button>
            </div>
          </div>
        </div>

        <div className={styles.content}>
          {/* KPI Cards */}
          <div className={styles.kpiSection}>
            <div className={styles.kpiGrid}>
              {kpiData.map((kpi, index) => (
                <div key={index} className={styles.kpiCard}>
                  <div className={styles.kpiHeader}>
                    <span className={styles.kpiTitle}>{kpi.title}</span>
                    <div 
                      className={styles.kpiIcon}
                      style={{ backgroundColor: kpi.iconBg }}
                    >
                      {kpi.icon}
                    </div>
                  </div>
                  <div className={styles.kpiValue}>{kpi.value}</div>
                  <div className={`${styles.kpiChange} ${styles[kpi.changeType]}`}>
                    {kpi.changeType === 'positive' ? '↗' : kpi.changeType === 'negative' ? '↘' : '→'}
                    {kpi.change} from last period
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Quick Stats */}
          <div className={styles.quickStatsSection}>
            <div className={styles.quickStatsGrid}>
              {quickStats.map((stat, index) => (
                <div key={index} className={styles.quickStatCard}>
                  <div className={styles.quickStatValue}>{stat.value}</div>
                  <div className={styles.quickStatLabel}>{stat.label}</div>
                </div>
              ))}
            </div>
          </div>

          {/* Charts Section */}
          <div className={styles.chartsSection}>
            <div className={styles.chartsGrid}>
              <div className={styles.chartCard}>
                <div className={styles.chartHeader}>
                  <h3 className={styles.chartTitle}>Revenue Trends</h3>
                  <div className={styles.chartControls}>
                    <button 
                      className={`${styles.chartButton} ${selectedPeriod === '7d' ? styles.active : ''}`}
                      onClick={() => setSelectedPeriod('7d')}
                    >
                      7D
                    </button>
                    <button 
                      className={`${styles.chartButton} ${selectedPeriod === '30d' ? styles.active : ''}`}
                      onClick={() => setSelectedPeriod('30d')}
                    >
                      30D
                    </button>
                    <button 
                      className={`${styles.chartButton} ${selectedPeriod === '90d' ? styles.active : ''}`}
                      onClick={() => setSelectedPeriod('90d')}
                    >
                      90D
                    </button>
                  </div>
                </div>
                <div className={styles.chartPlaceholder}>
                  📈 Revenue trend chart will be displayed here
                  <br />
                  <small>Based on your CSV data: $151,212.88 total revenue</small>
                </div>
              </div>

              <div className={styles.chartCard}>
                <div className={styles.chartHeader}>
                  <h3 className={styles.chartTitle}>Campaign Performance</h3>
                </div>
                <div className={styles.chartPlaceholder}>
                  📊 Campaign performance distribution
                  <br />
                  <small>ACTIVE: 45% | PAUSED: 40% | REMOVED: 15%</small>
                </div>
              </div>
            </div>
          </div>

          {/* Summary Generation Section */}
          <div className={styles.summarySection}>
            <div className={styles.summaryHeader}>
              <h2 className={styles.summaryTitle}>Generate Performance Summary</h2>
              <p className={styles.summarySubtitle}>
                Create comprehensive reports based on your ad performance data
              </p>
            </div>

            <div className={styles.summaryControls}>
              <div className={styles.controlGroup}>
                <label className={styles.controlLabel}>Date Range</label>
                <select className={styles.controlInput}>
                  <option>Last 7 days</option>
                  <option>Last 30 days</option>
                  <option>Last 90 days</option>
                  <option>Custom range</option>
                </select>
              </div>

              <div className={styles.controlGroup}>
                <label className={styles.controlLabel}>Include Metrics</label>
                <select className={styles.controlInput}>
                  <option>All metrics</option>
                  <option>Revenue & Cost only</option>
                  <option>Performance metrics only</option>
                  <option>Custom selection</option>
                </select>
              </div>

              <div className={styles.controlGroup}>
                <label className={styles.controlLabel}>Campaign Status</label>
                <select className={styles.controlInput}>
                  <option>All campaigns</option>
                  <option>Active only</option>
                  <option>Paused only</option>
                  <option>Removed only</option>
                </select>
              </div>

              <div className={styles.controlGroup}>
                <label className={styles.controlLabel}>Platform</label>
                <select className={styles.controlInput}>
                  <option>All platforms</option>
                  <option>META only</option>
                  <option>YouTube only</option>
                  <option>TikTok only</option>
                </select>
              </div>
            </div>

            <div className={styles.summaryActions}>
              <button 
                className={`${styles.summaryButton} ${styles.primary}`}
                onClick={handleGenerateSummary}
                disabled={isGenerating}
              >
                {isGenerating ? 'Generating...' : '📊 Generate Summary'}
              </button>
              <button 
                className={`${styles.summaryButton} ${styles.secondary}`}
                onClick={() => handleExportSummary('PDF')}
              >
                📄 Export PDF
              </button>
              <button 
                className={`${styles.summaryButton} ${styles.secondary}`}
                onClick={() => handleExportSummary('CSV')}
              >
                📊 Export CSV
              </button>
              <button 
                className={`${styles.summaryButton} ${styles.secondary}`}
                onClick={() => handleExportSummary('Email')}
              >
                📧 Email Report
              </button>
            </div>
          </div>

          {/* Recent Activity */}
          <div className={styles.activitySection}>
            <div className={styles.activityHeader}>
              <h3 className={styles.activityTitle}>Recent Activity</h3>
              <Link href="/reports/list" className={styles.viewAllButton}>
                View All →
              </Link>
            </div>
            <div className={styles.activityList}>
              {recentActivity.map(activity => (
                <div key={activity.id} className={styles.activityItem}>
                  <div 
                    className={styles.activityIcon}
                    style={{ backgroundColor: activity.iconBg }}
                  >
                    {activity.icon}
                  </div>
                  <div className={styles.activityContent}>
                    <div className={styles.activityMessage}>{activity.message}</div>
                    <div className={styles.activityTime}>{activity.time}</div>
                  </div>
                  <span className={`${styles.activityStatus} ${styles[activity.status]}`}>
                    {activity.status}
                  </span>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </AppLayout>
  );
}
