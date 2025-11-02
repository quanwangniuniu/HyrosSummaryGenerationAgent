import { useState } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../../styles/dashboard/analytics.module.css';

interface CampaignData {
  name: string;
  status: 'ACTIVE' | 'PAUSED' | 'REMOVED' | 'OTHER';
  budget: string;
  clicks: number;
  cost: number;
  totalRevenue: number;
  roas: number;
  ctr: number;
  cpc: number;
  leads: number;
  calls: number;
  costPerCall: number;
  platform: string;
}

export default function Analytics() {
  const [selectedMetrics, setSelectedMetrics] = useState(['revenue', 'cost', 'roas']);
  const [selectedTimeframe, setSelectedTimeframe] = useState('30d');
  const [selectedChartType, setSelectedChartType] = useState('line');
  const [selectedStatus, setSelectedStatus] = useState('all');
  const [selectedPlatform, setSelectedPlatform] = useState('all');

  // Campaign data - populated from API
  const [campaignData, setCampaignData] = useState<CampaignData[]>([]);

  const metrics = [
    { value: 'revenue', label: 'Revenue' },
    { value: 'cost', label: 'Cost' },
    { value: 'roas', label: 'ROAS' },
    { value: 'clicks', label: 'Clicks' },
    { value: 'ctr', label: 'CTR' },
    { value: 'cpc', label: 'CPC' },
    { value: 'leads', label: 'Leads' },
    { value: 'calls', label: 'Calls' },
    { value: 'costPerCall', label: 'Cost per Call' }
  ];

  const timeframes = [
    { value: '7d', label: '7 Days' },
    { value: '30d', label: '30 Days' },
    { value: '90d', label: '90 Days' },
    { value: 'custom', label: 'Custom' }
  ];

  const chartTypes = [
    { value: 'line', label: 'Line Chart' },
    { value: 'bar', label: 'Bar Chart' },
    { value: 'pie', label: 'Pie Chart' },
    { value: 'table', label: 'Data Table' }
  ];

  const statuses = [
    { value: 'all', label: 'All Statuses' },
    { value: 'ACTIVE', label: 'Active' },
    { value: 'PAUSED', label: 'Paused' },
    { value: 'REMOVED', label: 'Removed' },
    { value: 'OTHER', label: 'Other' }
  ];

  const platforms = [
    { value: 'all', label: 'All Platforms' },
    { value: 'META', label: 'Meta' },
    { value: 'YT', label: 'YouTube' },
    { value: 'TikTok', label: 'TikTok' },
    { value: 'Google', label: 'Google Ads' }
  ];

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(amount);
  };

  const formatNumber = (num: number) => {
    return new Intl.NumberFormat('en-US').format(num);
  };

  const formatPercentage = (num: number) => {
    return `${num.toFixed(1)}%`;
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'ACTIVE': return styles.active;
      case 'PAUSED': return styles.paused;
      case 'REMOVED': return styles.removed;
      default: return styles.other;
    }
  };

  const getPlatformIcon = (platform: string) => {
    switch (platform) {
      case 'META': return '📘';
      case 'YT': return '📺';
      case 'TikTok': return '🎵';
      case 'Google': return '🔍';
      default: return '📊';
    }
  };

  const filteredData = campaignData.filter(campaign => {
    const statusMatch = selectedStatus === 'all' || campaign.status === selectedStatus;
    const platformMatch = selectedPlatform === 'all' || campaign.platform === selectedPlatform;
    return statusMatch && platformMatch;
  });

  const sortedData = [...filteredData].sort((a, b) => {
    switch (selectedMetrics[0]) {
      case 'revenue':
        return b.totalRevenue - a.totalRevenue;
      case 'cost':
        return b.cost - a.cost;
      case 'roas':
        return b.roas - a.roas;
      case 'clicks':
        return b.clicks - a.clicks;
      case 'leads':
        return b.leads - a.leads;
      default:
        return b.totalRevenue - a.totalRevenue;
    }
  });

  return (
    <>
      <Head>
        <title>Analytics Dashboard - ADSummaryBeast</title>
        <meta name="description" content="Campaign analytics and performance insights" />
      </Head>

      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.headerContent}>
            <h1>Analytics Dashboard</h1>
            <p>Campaign performance analytics and insights</p>
          </div>
          <div className={styles.headerActions}>
            <Link href="/dashboard/summary/generate" className={styles.generateBtn}>
              Generate Summary
            </Link>
          </div>
        </div>

        <div className={styles.filters}>
          <div className={styles.filterGroup}>
            <label>Metrics</label>
            <div className={styles.metricChips}>
              {metrics.map(metric => (
                <button
                  key={metric.value}
                  className={`${styles.chip} ${selectedMetrics.includes(metric.value) ? styles.active : ''}`}
                  onClick={() => {
                    if (selectedMetrics.includes(metric.value)) {
                      setSelectedMetrics(selectedMetrics.filter(m => m !== metric.value));
                    } else {
                      setSelectedMetrics([...selectedMetrics, metric.value]);
                    }
                  }}
                >
                  {metric.label}
                </button>
              ))}
            </div>
          </div>

          <div className={styles.filterRow}>
            <div className={styles.filterGroup}>
              <label>Timeframe</label>
              <select
                value={selectedTimeframe}
                onChange={(e) => setSelectedTimeframe(e.target.value)}
                className={styles.select}
              >
                {timeframes.map(timeframe => (
                  <option key={timeframe.value} value={timeframe.value}>
                    {timeframe.label}
                  </option>
                ))}
              </select>
            </div>

            <div className={styles.filterGroup}>
              <label>Chart Type</label>
              <select
                value={selectedChartType}
                onChange={(e) => setSelectedChartType(e.target.value)}
                className={styles.select}
              >
                {chartTypes.map(type => (
                  <option key={type.value} value={type.value}>
                    {type.label}
                  </option>
                ))}
              </select>
            </div>

            <div className={styles.filterGroup}>
              <label>Status</label>
              <select
                value={selectedStatus}
                onChange={(e) => setSelectedStatus(e.target.value)}
                className={styles.select}
              >
                {statuses.map(status => (
                  <option key={status.value} value={status.value}>
                    {status.label}
                  </option>
                ))}
              </select>
            </div>

            <div className={styles.filterGroup}>
              <label>Platform</label>
              <select
                value={selectedPlatform}
                onChange={(e) => setSelectedPlatform(e.target.value)}
                className={styles.select}
              >
                {platforms.map(platform => (
                  <option key={platform.value} value={platform.value}>
                    {platform.label}
                  </option>
                ))}
              </select>
            </div>
          </div>
        </div>

        <div className={styles.content}>
          {campaignData.length === 0 ? (
            <div className={styles.emptyState}>
              <div className={styles.emptyIcon}>📊</div>
              <h3>No Campaign Data Available</h3>
              <p>Upload reports to see campaign analytics and performance insights.</p>
              <Link href="/reports/upload" className={styles.uploadBtn}>
                Upload Report
              </Link>
            </div>
          ) : (
            <>
              <div className={styles.chartSection}>
                <div className={styles.chartHeader}>
                  <h2>Performance Overview</h2>
                  <div className={styles.chartControls}>
                    <button className={styles.chartBtn}>📈 Line</button>
                    <button className={styles.chartBtn}>📊 Bar</button>
                    <button className={styles.chartBtn}>🥧 Pie</button>
                    <button className={styles.chartBtn}>📋 Table</button>
                  </div>
                </div>
                <div className={styles.chartPlaceholder}>
                  <div className={styles.chartIcon}>📈</div>
                  <p>Chart visualization will appear here</p>
                  <small>Based on selected metrics: {selectedMetrics.join(', ')}</small>
                </div>
              </div>

              <div className={styles.tableSection}>
                <div className={styles.tableHeader}>
                  <h2>Campaign Performance</h2>
                  <div className={styles.tableActions}>
                    <button className={styles.actionBtn}>📤 Export</button>
                    <button className={styles.actionBtn}>⚙️ Settings</button>
                  </div>
                </div>

                <div className={styles.tableContainer}>
                  <table className={styles.table}>
                    <thead>
                      <tr>
                        <th>Campaign Name</th>
                        <th>Status</th>
                        <th>Platform</th>
                        <th>Clicks</th>
                        <th>Cost</th>
                        <th>Revenue</th>
                        <th>ROAS</th>
                        <th>CTR</th>
                        <th>CPC</th>
                        <th>Leads</th>
                        <th>Calls</th>
                        <th>Cost/Call</th>
                      </tr>
                    </thead>
                    <tbody>
                      {sortedData.map((campaign, index) => (
                        <tr key={index}>
                          <td className={styles.campaignName}>
                            <div className={styles.campaignInfo}>
                              <span className={styles.name}>{campaign.name}</span>
                            </div>
                          </td>
                          <td>
                            <span className={`${styles.status} ${getStatusColor(campaign.status)}`}>
                              {campaign.status}
                            </span>
                          </td>
                          <td>
                            <div className={styles.platform}>
                              <span className={styles.platformIcon}>
                                {getPlatformIcon(campaign.platform)}
                              </span>
                              {campaign.platform}
                            </div>
                          </td>
                          <td>{formatNumber(campaign.clicks)}</td>
                          <td>{formatCurrency(campaign.cost)}</td>
                          <td>{formatCurrency(campaign.totalRevenue)}</td>
                          <td className={styles.roas}>
                            {campaign.roas.toFixed(2)}x
                          </td>
                          <td>{formatPercentage(campaign.ctr)}</td>
                          <td>{formatCurrency(campaign.cpc)}</td>
                          <td>{formatNumber(campaign.leads)}</td>
                          <td>{formatNumber(campaign.calls)}</td>
                          <td>{formatCurrency(campaign.costPerCall)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </>
          )}
        </div>
      </div>
    </>
  );
}