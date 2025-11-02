import { useState } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../../styles/subscription/usage.module.css';

interface UsageMetric {
  label: string;
  value: number;
  previousValue: number;
  trend: 'up' | 'down' | 'neutral';
  unit: string;
  limit?: number;
}

interface CostBreakdown {
  category: string;
  amount: number;
  percentage: number;
  change: number;
}

interface UsageProjection {
  period: string;
  projectedCost: number;
  currentCost: number;
  savings: number;
  type: 'warning' | 'danger' | 'normal';
}

interface Optimization {
  title: string;
  description: string;
  potentialSavings: number;
  action: string;
}

const mockUsageOverview: UsageMetric[] = [
  {
    label: 'Total Cost',
    value: 1188.00,
    previousValue: 1150.00,
    trend: 'up',
    unit: 'USD'
  },
  {
    label: 'Reports Generated',
    value: 342,
    previousValue: 298,
    trend: 'up',
    unit: 'reports',
    limit: 500
  },
  {
    label: 'AI Summaries',
    value: 856,
    previousValue: 789,
    trend: 'up',
    unit: 'summaries',
    limit: 1000
  },
  {
    label: 'Storage Used',
    value: 6.8,
    previousValue: 5.2,
    trend: 'up',
    unit: 'GB',
    limit: 10
  }
];

const mockCostBreakdown: CostBreakdown[] = [
  {
    category: 'Base Subscription',
    amount: 950.40,
    percentage: 80,
    change: 0
  },
  {
    category: 'Additional Team Members',
    amount: 237.60,
    percentage: 20,
    change: 15.2
  },
  {
    category: 'Overages',
    amount: 0,
    percentage: 0,
    change: -100
  },
  {
    category: 'Add-ons',
    amount: 0,
    percentage: 0,
    change: 0
  }
];

const mockUsageBreakdown = [
  {
    feature: 'Reports Generated',
    used: 342,
    limit: 500,
    percentage: 68,
    cost: 0,
    trend: 'up'
  },
  {
    feature: 'AI Summaries',
    used: 856,
    limit: 1000,
    percentage: 86,
    cost: 0,
    trend: 'up'
  },
  {
    feature: 'Storage Used',
    used: 6.8,
    limit: 10,
    percentage: 68,
    cost: 0,
    trend: 'up'
  },
  {
    feature: 'API Calls',
    used: 12450,
    limit: 10000,
    percentage: 125,
    cost: 45.60,
    trend: 'up'
  },
  {
    feature: 'Team Members',
    used: 8,
    limit: 25,
    percentage: 32,
    cost: 0,
    trend: 'neutral'
  }
];

const mockProjections: UsageProjection[] = [
  {
    period: 'Next Month',
    projectedCost: 1250.00,
    currentCost: 1188.00,
    savings: 0,
    type: 'warning'
  },
  {
    period: 'Next Quarter',
    projectedCost: 3800.00,
    currentCost: 3564.00,
    savings: 236.00,
    type: 'normal'
  },
  {
    period: 'Next Year',
    projectedCost: 15000.00,
    currentCost: 14256.00,
    savings: 744.00,
    type: 'normal'
  }
];

const mockOptimizations: Optimization[] = [
  {
    title: 'Optimize API Usage',
    description: 'Reduce API calls by 20% by implementing caching strategies',
    potentialSavings: 120.00,
    action: 'View API Analytics'
  },
  {
    title: 'Archive Unused Reports',
    description: 'Archive old reports to free up storage space',
    potentialSavings: 50.00,
    action: 'Review Storage'
  },
  {
    title: 'Upgrade to Annual Billing',
    description: 'Switch to annual billing to save 20% on subscription costs',
    potentialSavings: 237.60,
    action: 'View Annual Plans'
  }
];

const mockAlerts = [
  {
    title: 'API Usage Limit Approaching',
    message: 'You\'ve used 125% of your monthly API limit. Consider upgrading your plan.',
    type: 'warning',
    action: 'Upgrade Plan'
  },
  {
    title: 'Storage Usage High',
    message: 'You\'re using 68% of your storage limit. Consider archiving old data.',
    type: 'info',
    action: 'Manage Storage'
  }
];

export default function UsageAnalytics() {
  const [selectedTimeframe, setSelectedTimeframe] = useState('30d');
  const [selectedMetric, setSelectedMetric] = useState('all');

  const getTrendIcon = (trend: string) => {
    switch (trend) {
      case 'up': return '↗️';
      case 'down': return '↘️';
      default: return '→';
    }
  };

  const getTrendClass = (trend: string) => {
    switch (trend) {
      case 'up': return styles.trendUp;
      case 'down': return styles.trendDown;
      default: return styles.trendNeutral;
    }
  };

  const getUsageClass = (percentage: number) => {
    if (percentage >= 90) return 'danger';
    if (percentage >= 75) return 'warning';
    return '';
  };

  return (
    <div className={styles.container}>
      <Head>
        <title>Usage Analytics - AdSummaryBeast</title>
        <meta name="description" content="Track your usage and optimize costs" />
      </Head>

      <div className={styles.header}>
        <h1>Usage Analytics</h1>
        <p>Track your usage patterns, costs, and optimization opportunities</p>
      </div>

      <div className={styles.content}>
        <div className={styles.usageOverview}>
          {mockUsageOverview.map((metric, index) => {
            const percentage = metric.limit ? Math.round((metric.value / metric.limit) * 100) : 0;
            const usageClass = getUsageClass(percentage);
            
            return (
              <div key={index} className={`${styles.overviewCard} ${usageClass ? styles[usageClass] : ''}`}>
                <div className={`${styles.cardValue} ${usageClass ? styles[usageClass] : ''}`}>
                  {metric.unit === 'USD' ? `$${metric.value.toFixed(2)}` : metric.value.toLocaleString()}
                </div>
                <div className={styles.cardLabel}>{metric.label}</div>
                <div className={`${styles.cardTrend} ${getTrendClass(metric.trend)}`}>
                  {getTrendIcon(metric.trend)} {Math.abs(metric.value - metric.previousValue).toFixed(1)} from last period
                </div>
                {metric.limit && (
                  <div className={styles.usageProgress}>
                    <div 
                      className={`${styles.usageProgressBar} ${usageClass ? styles[usageClass] : ''}`}
                      style={{ width: `${Math.min(percentage, 100)}%` }}
                    />
                  </div>
                )}
              </div>
            );
          })}
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>📊</span>
            Usage Analytics
          </div>

          <div className={styles.controls}>
            <div className={styles.controlGroup}>
              <label>Timeframe:</label>
              <select 
                value={selectedTimeframe} 
                onChange={(e) => setSelectedTimeframe(e.target.value)}
              >
                <option value="7d">Last 7 days</option>
                <option value="30d">Last 30 days</option>
                <option value="90d">Last 90 days</option>
                <option value="1y">Last year</option>
              </select>
            </div>
            <div className={styles.controlGroup}>
              <label>Metric:</label>
              <select 
                value={selectedMetric} 
                onChange={(e) => setSelectedMetric(e.target.value)}
              >
                <option value="all">All Metrics</option>
                <option value="reports">Reports</option>
                <option value="summaries">AI Summaries</option>
                <option value="storage">Storage</option>
                <option value="api">API Calls</option>
              </select>
            </div>
            <button className={`${styles.btn} ${styles.btnPrimary}`}>
              Export Data
            </button>
          </div>

          <div className={styles.chartsGrid}>
            <div className={styles.chartCard}>
              <div className={styles.chartHeader}>
                <div className={styles.chartTitle}>Usage Trends</div>
                <div className={styles.chartActions}>
                  <button className={`${styles.btn} ${styles.btnSecondary}`}>Line</button>
                  <button className={`${styles.btn} ${styles.btnSecondary}`}>Bar</button>
                </div>
              </div>
              <div className={styles.chartContainer}>
                <div className={styles.chartPlaceholder}>
                  Interactive Chart: Usage Trends Over Time
                </div>
              </div>
            </div>

            <div className={styles.chartCard}>
              <div className={styles.chartHeader}>
                <div className={styles.chartTitle}>Cost Breakdown</div>
                <div className={styles.chartActions}>
                  <button className={`${styles.btn} ${styles.btnSecondary}`}>Pie</button>
                  <button className={`${styles.btn} ${styles.btnSecondary}`}>Donut</button>
                </div>
              </div>
              <div className={styles.chartContainer}>
                <div className={styles.chartPlaceholder}>
                  Interactive Chart: Cost Distribution
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>📋</span>
            Usage Breakdown
          </div>

          <div className={styles.usageBreakdown}>
            <table className={styles.breakdownTable}>
              <thead>
                <tr>
                  <th>Feature</th>
                  <th>Used</th>
                  <th>Limit</th>
                  <th>Usage %</th>
                  <th>Cost</th>
                  <th>Trend</th>
                </tr>
              </thead>
              <tbody>
                {mockUsageBreakdown.map((item, index) => (
                  <tr key={index}>
                    <td>{item.feature}</td>
                    <td>{item.used.toLocaleString()}</td>
                    <td>{item.limit?.toLocaleString() || 'Unlimited'}</td>
                    <td>
                      <div className={styles.usageBar}>
                        <div 
                          className={`${styles.usageBarFill} ${getUsageClass(item.percentage) ? styles[getUsageClass(item.percentage)] : ''}`}
                          style={{ width: `${Math.min(item.percentage, 100)}%` }}
                        />
                      </div>
                      {item.percentage}%
                    </td>
                    <td>{item.cost > 0 ? `$${item.cost.toFixed(2)}` : 'Included'}</td>
                    <td className={getTrendClass(item.trend)}>
                      {getTrendIcon(item.trend)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>💰</span>
            Cost Analysis
          </div>

          <div className={styles.costAnalysis}>
            <div className={styles.costGrid}>
              {mockCostBreakdown.map((item, index) => (
                <div key={index} className={styles.costItem}>
                  <div className={styles.costValue}>${item.amount.toFixed(2)}</div>
                  <div className={styles.costLabel}>{item.category}</div>
                  <div className={styles.costChange}>
                    {item.change > 0 ? '+' : ''}{item.change}% from last period
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>📈</span>
            Cost Projections
          </div>

          <div className={styles.projections}>
            {mockProjections.map((projection, index) => (
              <div key={index} className={`${styles.projectionCard} ${projection.type ? styles[projection.type] : ''}`}>
                <div className={styles.projectionTitle}>{projection.period}</div>
                <div className={styles.projectionText}>
                  Based on current usage patterns, your projected cost is ${projection.projectedCost.toFixed(2)}
                </div>
                <div className={styles.projectionValue}>
                  Current: ${projection.currentCost.toFixed(2)} | Projected: ${projection.projectedCost.toFixed(2)}
                </div>
                {projection.savings > 0 && (
                  <div className={styles.projectionAction}>
                    Potential savings: ${projection.savings.toFixed(2)} →
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>💡</span>
            Optimization Recommendations
          </div>

          <div className={styles.optimization}>
            {mockOptimizations.map((opt, index) => (
              <div key={index} className={styles.optimizationCard}>
                <div className={styles.optimizationTitle}>{opt.title}</div>
                <div className={styles.optimizationText}>{opt.description}</div>
                <div className={styles.optimizationSavings}>
                  Potential savings: ${opt.potentialSavings.toFixed(2)}
                </div>
                <div className={styles.optimizationAction}>
                  {opt.action} →
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>⚠️</span>
            Usage Alerts
          </div>

          <div className={styles.alerts}>
            {mockAlerts.map((alert, index) => (
              <div key={index} className={`${styles.alertItem} ${alert.type === 'critical' ? styles.critical : ''}`}>
                <div className={`${styles.alertIcon} ${alert.type === 'critical' ? styles.critical : ''}`}>
                  {alert.type === 'critical' ? '🚨' : '⚠️'}
                </div>
                <div className={styles.alertContent}>
                  <div className={styles.alertTitle}>{alert.title}</div>
                  <div className={styles.alertMessage}>{alert.message}</div>
                </div>
                <div className={styles.alertActions}>
                  <button className={`${styles.btn} ${styles.btnSecondary}`}>
                    {alert.action}
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
