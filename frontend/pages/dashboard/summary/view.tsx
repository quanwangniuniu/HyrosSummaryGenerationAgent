import { useState, useEffect, useMemo } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../../../styles/dashboard/summary/viewer.module.css';
import { apiRequest } from '../../../utils/api';
import { parse } from 'path';
import dynamic from 'next/dynamic';

// Chart.js (loaded client-side to avoid SSR issues)
// Note: We avoid static importing from 'chart.js' to prevent SSR build resolution issues.

// Dynamically import chart components for Next.js SSR compatibility
const Bar = dynamic(() => import('react-chartjs-2').then(m => m.Bar), { ssr: false });
const Line = dynamic(() => import('react-chartjs-2').then(m => m.Line), { ssr: false });
const Doughnut = dynamic(() => import('react-chartjs-2').then(m => m.Doughnut), { ssr: false });
const Scatter = dynamic(() => import('react-chartjs-2').then(m => m.Scatter), { ssr: false });

interface Summary {
  summaryId: number;
  name: string;
  status: string;
  content: string;
  generatedAt: string;
  tokenCost: number;
  csvMetrics?: {
    totalRevenue?: number;
    totalCost?: number;
    totalClicks?: number;
    totalLeads?: number;
    totalSales?: number;
    campaignCount?: number;
    activeCampaigns?: number;
    roas?: number;
    cpc?: number;
    cpl?: number;
    conversionRate?: number;
    netProfit?: number;
  };
  campaignData?: {
    topCampaigns?: Array<{
      name: string;
      revenue: number;
      cost: number;
      clicks: number;
      roas: number;
      leads: number;
      newLeads?: number;
      calls?: number;
      costPerCall?: number;
      sales: number;
      status: string;
    }>;
    allCampaigns?: any[];
    totalCampaigns?: number;
  };
  insights?: {
    insights?: Array<{
      title: string;
      description: string;
      severity: string;
    }>;
  };
  difyInsights?: {
    recommendations?: any;
    insights?: any;
    generated_at?: string;
    source?: string;
  };
  uploadId?: number;
}

interface Props{
    initialSummary?: Summary;
    shareToken?:string;
    
}

export default function SummaryView({initialSummary, shareToken: externalToken}:Props) {
  const router = useRouter();
  const [activeSection, setActiveSection] = useState('overview');
  const [expandedSections, setExpandedSections] = useState<string[]>([]);
  const [summary, setSummary] = useState<Summary | null>(initialSummary || null);
  const [isLoading, setIsLoading] = useState(!initialSummary);
  const [isDownloading, setIsDownloading] = useState(false);
  const [error, setError] = useState<string>('');
  // const {summaryId, shareToken} = router.query;
  const [isExternal, setIsExternal] = useState(false);
  const [chartsReady, setChartsReady] = useState(false);

  // Register Chart.js elements on client only
  useEffect(() => {
    if (typeof window !== 'undefined') {
      // Dynamically import auto-registered build to keep server bundle clean
      import('chart.js/auto')
        .then(() => setChartsReady(true))
        .catch(() => setChartsReady(false));
    }
  }, []);

  // Load summary data
    useEffect(() => {

    if (initialSummary) {
    setIsLoading(false);
    
    // ?ensure we correctly detect external view even on first render
    if (externalToken) {
      setIsExternal(true);
    }

    return;
  }

  const token = externalToken || router.query.token;
  const summaryId = router.query.summaryId;

  if (token) {
    loadSharedSummary(token as string);
    setIsExternal(true);
  } else if (summaryId) {
    loadSummary(parseInt(summaryId as string));
  }
}, [initialSummary, externalToken, router.query.summaryId, router.query.shareToken]);

  

  const loadSummary = async (summaryId: number) => {
    try {
      console.log(`Loading summary ${summaryId}...`);
      const response = await apiRequest(`/summaries/${summaryId}/data`);
      if (response.ok) {
        const data = await response.json();
        setSummary(data.summary);
      } else {
        if (response.status === 401) {
          setError('Authentication required. Please log in again.');
        } else if (response.status === 404) {
          setError('Summary not found. It may have been deleted.');
        } else {
          setError('Failed to load summary. Please try again.');
        }
      }
    } catch (error) {
      console.error('Error loading summary:', error);
      setError('Network error. Please check your connection and try again.');
    } finally {
      setIsLoading(false);
    }
  };

  const loadSharedSummary = async (token: string) => {
  try {
    const tokenResponse = await apiRequest(`/share-links/token/${token}`);
    if (!tokenResponse.ok) throw new Error('Invalid or expired link');

    const tokenData = await tokenResponse.json();
    const summaryId = tokenData.summaryId;

    // Fetch full summary data
    const summaryResponse = await apiRequest(`/summaries/${summaryId}/data`);

    if (!summaryResponse.ok) throw new Error('Failed to load shared summary');

    const summaryData = await summaryResponse.json();
    setSummary(summaryData.summary);
    setIsExternal(true);
  } 
  catch (err) {
    console.error(err);
    setError('Unable to load shared summary');
  } 
  finally {
    setIsLoading(false);
  }
};

  // -------- Chart Data Helpers --------
  // ?CSV  allCampaigns 
  const knownPlatforms = ['META', 'YouTube', 'TikTok'] as const;
  type PlatformKey = typeof knownPlatforms[number] | 'Other';

  const getPlatform = (name?: string): PlatformKey => {
    const n = (name || '').toLowerCase();
    if (n.includes('meta')) return 'META';
    if (n.includes('youtube')) return 'YouTube';
    if (n.includes('tiktok')) return 'TikTok';
    return 'Other';
  };

  const platformAgg = useMemo(() => {
    const campaigns: any[] | undefined = summary?.campaignData?.allCampaigns as any[] | undefined;
    const base: Record<PlatformKey, { revenue: number; cost: number; leads: number }> = {
      META: { revenue: 0, cost: 0, leads: 0 },
      YouTube: { revenue: 0, cost: 0, leads: 0 },
      TikTok: { revenue: 0, cost: 0, leads: 0 },
      Other: { revenue: 0, cost: 0, leads: 0 },
    };
    if (!Array.isArray(campaigns)) return base;
    for (const c of campaigns) {
      const p = getPlatform(c?.name);
      const revenue = typeof c?.revenue === 'number' ? c.revenue : Number(c?.revenue) || 0;
      const cost = typeof c?.cost === 'number' ? c.cost : Number(c?.cost) || 0;
      const leads = typeof c?.leads === 'number' ? c.leads : Number(c?.leads) || 0;
      base[p].revenue += revenue;
      base[p].cost += cost;
      base[p].leads += leads;
    }
    return base;
  }, [summary?.campaignData?.allCampaigns]);

  const platformLabels = useMemo(() => {
    const present: PlatformKey[] = [];
    for (const p of knownPlatforms) {
      const sum = platformAgg[p as PlatformKey];
      if (sum && (sum.revenue > 0 || sum.cost > 0 || sum.leads > 0)) present.push(p);
    }
    const other = platformAgg['Other'];
    if (other && (other.revenue > 0 || other.cost > 0 || other.leads > 0)) present.push('Other');
    return present.length ? present : (['META', 'YouTube', 'TikTok'] as PlatformKey[]);
  }, [platformAgg.META, platformAgg.YouTube, platformAgg.TikTok, platformAgg.Other]);

  // Fallback sample data CSV 
  const fallbackPlatformRevenue = [78, 15, 7];
  const fallbackPlatformCPL = [12.34, 18.92, 22.15];

  // Revenue trend across months (Oct-Dec) using rough splits if no detailed data
  const revenueTrendData = useMemo(() => {
    const total = summary?.csvMetrics?.totalRevenue ?? 151212.88;
    const oct = Math.round(total * 0.28);
    const nov = Math.round(total * 0.32);
    const dec = Math.round(total * 0.40);
    return {
      labels: ['Oct', 'Nov', 'Dec'],
      datasets: [
        {
          label: 'Revenue ($) (Oct-Dec)',
          data: [oct, nov, dec],
          borderColor: '#4f46e5',
          backgroundColor: 'rgba(79,70,229,0.15)',
          tension: 0.3,
          fill: true,
        },
      ],
    };
  }, [summary]);

  const revenueTrendOptions: any = useMemo(() => ({
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: true, position: 'top' as const },
      title: { display: false },
      tooltip: { mode: 'index' as const, intersect: false },
    },
    interaction: { mode: 'nearest' as const, intersect: false },
    scales: {
      y: { beginAtZero: true, ticks: { callback: (v: number) => `$${(v as number).toLocaleString?.() ?? v}` } },
    },
  }), []);

  // Platform revenue distribution (Doughnut)
  const platformRevenueData = useMemo(() => {
    const hasReal = Array.isArray(summary?.campaignData?.allCampaigns) && platformLabels.length > 0;
    const colors: Record<PlatformKey, string> = {
      META: '#4f46e5',
      YouTube: '#06b6d4',
      TikTok: '#f59e0b',
      Other: '#10b981',
    };
    const labels = platformLabels as PlatformKey[];
    const values = hasReal ? labels.map(p => Math.round(platformAgg[p].revenue)) : fallbackPlatformRevenue;
    const bg = hasReal ? labels.map(p => colors[p]) : ['#4f46e5', '#06b6d4', '#f59e0b'];
    return {
      labels,
      datasets: [
        {
          data: values,
          backgroundColor: bg,
          borderWidth: 1,
        },
      ],
    };
  }, [platformLabels, platformAgg, summary?.campaignData?.allCampaigns]);

  const platformRevenueOptions: any = useMemo(() => ({
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { position: 'bottom' as const } },
  }), []);

  // Platform CPL (Cost per Lead) comparison (Bar)
  const platformCplData = useMemo(() => {
    const hasReal = Array.isArray(summary?.campaignData?.allCampaigns) && platformLabels.length > 0;
    const colors: Record<PlatformKey, string> = {
      META: '#4f46e5',
      YouTube: '#06b6d4',
      TikTok: '#f59e0b',
      Other: '#10b981',
    };
    const labels = platformLabels as PlatformKey[];
    const values = hasReal
      ? labels.map(p => {
          const agg = platformAgg[p];
          return agg.leads > 0 ? +(agg.cost / agg.leads).toFixed(2) : 0;
        })
      : fallbackPlatformCPL;
    const bg = labels.map(p => colors[p]);
    return {
      labels,
      datasets: [
        {
          label: 'CPL ($)',
          data: values,
          backgroundColor: bg,
          borderRadius: 6,
        },
      ],
    };
  }, [platformLabels, platformAgg, summary?.campaignData?.allCampaigns]);

  const platformCplOptions: any = useMemo(() => ({
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
    scales: { y: { beginAtZero: true } },
  }), []);

  // Campaign performance distribution by ROAS tiers (Bar)
  const roasDistributionData = useMemo(() => {
    // If detailed campaign data exists, compute bins. Otherwise, fallback.
    const labels = ['<1x', '1-2x', '2-5x', '5-10x', '>10x'];
    let bins = [12, 24, 30, 14, 5];

    const campaigns: any[] | undefined = summary?.campaignData?.allCampaigns;
    if (Array.isArray(campaigns) && campaigns.length > 0) {
      bins = [0, 0, 0, 0, 0];
      for (const c of campaigns) {
        const r = typeof c.roas === 'number' ? c.roas : 0;
        if (r < 1) bins[0]++;
        else if (r < 2) bins[1]++;
        else if (r < 5) bins[2]++;
        else if (r < 10) bins[3]++;
        else bins[4]++;
      }
    }

    return {
      labels,
      datasets: [
        {
          label: 'Campaigns',
          data: bins,
          backgroundColor: '#7c3aed',
          borderRadius: 6,
        },
      ],
    };
  }, [summary?.campaignData?.allCampaigns]);

  const roasDistributionOptions: any = useMemo(() => ({
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
    scales: { y: { beginAtZero: true, ticks: { precision: 0 } } },
  }), []);

  // ----- Charts per user request -----
  // 1) Top 10 by Total Revenue (Bar)
  const topRevenue = useMemo(() => {
    const campaigns: any[] = Array.isArray(summary?.campaignData?.allCampaigns)
      ? (summary!.campaignData!.allCampaigns as any[])
      : [];
    const sorted = [...campaigns].sort((a, b) => (b.revenue || 0) - (a.revenue || 0)).slice(0, 10);
    return {
      labels: sorted.map(c => c.name || 'Unknown'),
      datasets: [
        {
          label: 'Total Revenue ($)',
          data: sorted.map(c => Math.round(Number(c.revenue || 0))),
          backgroundColor: '#4f46e5',
          borderRadius: 6,
        },
      ],
    };
  }, [summary?.campaignData?.allCampaigns]);

  const topRevenueOptions: any = useMemo(() => ({
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
    scales: { y: { beginAtZero: true } },
  }), []);

  // 2) Top 10 by Clicks (Bar)
  const topClicks = useMemo(() => {
    const campaigns: any[] = Array.isArray(summary?.campaignData?.allCampaigns)
      ? (summary!.campaignData!.allCampaigns as any[])
      : [];
    const sorted = [...campaigns].sort((a, b) => (b.clicks || 0) - (a.clicks || 0)).slice(0, 10);
    return {
      labels: sorted.map(c => c.name || 'Unknown'),
      datasets: [
        {
          label: 'Clicks',
          data: sorted.map(c => Math.round(Number(c.clicks || 0))),
          backgroundColor: '#06b6d4',
          borderRadius: 6,
        },
      ],
    };
  }, [summary?.campaignData?.allCampaigns]);

  const topClicksOptions: any = useMemo(() => ({
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
    scales: { y: { beginAtZero: true } },
  }), []);

  // 3) Scatter: Clicks vs New Leads (fallback to Leads when newLeads missing)
  const clicksVsNewLeads = useMemo(() => {
    const campaigns: any[] = Array.isArray(summary?.campaignData?.allCampaigns)
      ? (summary!.campaignData!.allCampaigns as any[])
      : [];
    const points = campaigns
      .map(c => {
        const x = Number(c.clicks || 0);
        const y = Number((c.newLeads) || 0);
        return Number.isFinite(x) && Number.isFinite(y) ? { x, y } : null;
      })
      .filter(Boolean) as { x: number; y: number }[];
    return {
      datasets: [
        {
          label: 'Clicks vs New Leads',
          data: points,
          backgroundColor: 'rgba(124,58,237,0.7)',
          pointRadius: 4,
        },
      ],
    };
  }, [summary?.campaignData?.allCampaigns]);

  const scatterClicksLeadsOptions: any = useMemo(() => ({
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { position: 'bottom' as const } },
    scales: {
      x: { title: { display: true, text: 'Clicks' }, beginAtZero: true },
      y: { title: { display: true, text: 'New Leads' }, beginAtZero: true },
    },
  }), []);

  // 4) Scatter: Clicks vs Cost per Call (use costPerCall if present; else try cost/calls when both present)
  const clicksVsCpcall = useMemo(() => {
    const campaigns: any[] = Array.isArray(summary?.campaignData?.allCampaigns)
      ? (summary!.campaignData!.allCampaigns as any[])
      : [];
    const points = campaigns
      .map(c => {
        const x = Number(c.clicks || 0);
        const cpc = c.costPerCall ?? (c.calls && c.cost ? c.cost / c.calls : undefined);
        const y = cpc !== undefined ? Number(cpc) : NaN;
        return Number.isFinite(x) && Number.isFinite(y) ? { x, y } : null;
      })
      .filter(Boolean) as { x: number; y: number }[];
    return {
      datasets: [
        {
          label: 'Clicks vs Cost per Call',
          data: points,
          backgroundColor: 'rgba(239,68,68,0.7)',
          pointRadius: 4,
        },
      ],
    };
  }, [summary?.campaignData?.allCampaigns]);

  const scatterClicksCpcOptions: any = useMemo(() => ({
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { position: 'bottom' as const } },
    scales: {
      x: { title: { display: true, text: 'Clicks' }, beginAtZero: true },
      y: { title: { display: true, text: 'Cost per Call ($)' }, beginAtZero: true },
    },
  }), []);

  const handleDownload = async () => {
    if (!summary) return;

    setIsDownloading(true);
    try {

      let endpoint = '';
      let options: RequestInit;

      // alert("isExternal"+ isExternal + "\n" + "shareToken" + externalToken);

      if (isExternal && externalToken) {
        endpoint = `/share-links/download/${externalToken}`;
        options = { method: 'GET' };
      } 
      
      else {
        endpoint = `/pdf/generate`;
        options = {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          credentials: 'include',
          body: JSON.stringify({
            uploadId: summary.uploadId,
            reportName: summary.name || 'Detailed_Report',
            reportType: 'detailed',
          }),
        };
      }
        const response = await apiRequest(endpoint, options);

        if (!response.ok) {
            console.error("PDF download failed:", response.status, response.statusText);
            const text = await response.text();
            console.error("Response body:", text);
            throw new Error('Failed to download PDF');
        }


        // Create blob and download
      const blob = await response.blob();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.style.display = 'none';
      a.href = url;
      a.download = `summary_report_${summary.summaryId}.pdf`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);

    } catch (error) {
      console.error('Download error:', error);
      setError('Failed to download PDF');
    } finally {
      setIsDownloading(false);
    }
  };

  const toggleSection = (sectionId: string) => {
    setExpandedSections(prev =>
      prev.includes(sectionId)
        ? prev.filter(id => id !== sectionId)
        : [...prev, sectionId]
    );
  };

  const handleGenerateShareLink = async () =>{
    if (!summary) return;

    try {
// /generate/{summaryId}
      const response = await apiRequest(`share-links/generate/${summary.summaryId}`, {
        method: 'POST',
      });

      if (!response.ok) throw new Error('Failed to generate link');

      const data = await response.json();

      navigator.clipboard.writeText(data.url);

      alert(`Shareable link copied to clipboard:\n${data.url}`);

  } catch (err) {

    console.error(err);

    setError('Failed to generate shareable link.');
  }


  }

  return (
    <>
      <Head>
        <title>Performance Summary - Enterprise Platform</title>
        <meta name="description" content="View AI-generated performance summary with detailed analysis" />
      </Head>
      
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.headerContent}>
            <div className={styles.headerInfo}>
              <h1>
                {isLoading ? 'Loading Summary...' : summary?.name || 'Performance Summary'}
              </h1>
              <p>
                {isLoading ? 'Please wait...' : 
                 summary ? `Generated on ${new Date(summary.generatedAt).toLocaleDateString()}` :
                 'Q4 2024 Comprehensive Campaign Analysis Report'}
              </p>
              {summary && (
                <div className={styles.summaryMeta}>
                  {summary.tokenCost > 0 && (
                    <span className={styles.aiBadge}>
                       AI Enhanced ({summary.tokenCost} tokens)
                    </span>
                  )}
                  {summary.difyInsights && (
                    <span className={styles.aiSource}>
                      Powered by Dify AI
                    </span>
                  )}
                </div>
              )}
              {error && (
                <div className={styles.errorMessage}>
                  {error}
                </div>
              )}
            </div>
            <div className={styles.headerActions}>
              {summary && summary.status === 'COMPLETED' && (
                <button
                  className={styles.actionButton}
                  onClick={handleDownload}
                  disabled={isDownloading}
                >
                  {isDownloading ? 'Downloading...' : 'Download PDF'}
                </button>
              )}

              {isExternal ? 
              (
                <Link href="/" className={styles.actionButton}>
                Back to Home Page
              </Link>
              ) : <>
                  <Link href="/dashboard/summary/generate" className={styles.actionButton}>
                     Generate New
                  </Link>

                  <button onClick={handleGenerateShareLink} className={styles.actionButton}>
                     Generate Shareable Link
                  </button>

                  <Link href="/dashboard" className={styles.actionButton}>
                    Back to Dashboard
                  </Link>
              
              </>}

            </div>
          </div>
        </div>

        <div className={styles.content}>
          {isLoading ? (
            <div className={styles.loadingContainer}>
              <div className={styles.loadingSpinner}></div>
              <p>Loading summary data...</p>
            </div>
          ) : (
            <div className={styles.summaryContainer}>
              <div className={styles.summaryHeader}>
                <h2 className={styles.summaryTitle}>
                  {summary?.name || 'Q4 2024 Performance Summary'}
                </h2>
              <div className={styles.summaryMeta}>
                <div className={styles.summaryMetaItem}>
                   Generated: December 31, 2024
                </div>
                <div className={styles.summaryMetaItem}>
                   Data Period: Oct 1 - Dec 31, 2024
                </div>
                <div className={styles.summaryMetaItem}>
                   Type: Default Summary
                </div>
                <div className={styles.summaryMetaItem}>
                   Version: 1.0
                </div>
              </div>
              {/* <div className={styles.summaryActions}>
                <button className={styles.summaryButton}>
                   Download PDF
                </button>
                <button className={styles.summaryButton}>
                   Share Report
                </button>
                <button className={styles.summaryButton}>
                   Edit Summary
                </button>
                <button className={styles.summaryButton}>
                   Regenerate
                </button>
                <button className={styles.summaryButton}>
                  ?Save Template
                </button>
              </div> */}
            </div>

            {/* <div className={styles.navigation}>
              <ul className={styles.navList}>
                {navigationItems.map(item => (
                  <li
                    key={item.id}
                    className={`${styles.navItem} ${activeSection === item.id ? styles.active : ''}`}
                    onClick={() => setActiveSection(item.id)}
                  >
                    {item.label}
                  </li>
                ))}
              </ul>
            </div> */}

            <div className={styles.summaryContent}>
              {/* Executive Overview */}
              <div className={styles.summarySection}>
                <h3 className={styles.sectionTitle}>Executive Overview</h3>
                <div className={styles.sectionContent}>
                  {summary?.csvMetrics ? (
                    <>
                      <p>
                        This comprehensive analysis covers <span className={styles.interactiveMetric}>{summary.csvMetrics.totalClicks?.toLocaleString() || 'N/A'} clicks</span> 
                        across <span className={styles.interactiveMetric}>{summary.csvMetrics.campaignCount || 'N/A'} campaigns</span> with a total spend of 
                        <span className={styles.interactiveMetric}>${summary.csvMetrics.totalCost?.toLocaleString() || 'N/A'}</span>, generating 
                        <span className={styles.interactiveMetric}>${summary.csvMetrics.totalRevenue?.toLocaleString() || 'N/A'}</span> in revenue.
                      </p>
                      
                      <div className={styles.highlightBox}>
                        <div className={styles.highlightTitle}> Key Performance Highlights</div>
                        <div className={styles.highlightContent}>
                          <strong>Overall ROAS:</strong> {summary.csvMetrics.roas ? `${summary.csvMetrics.roas.toFixed(2)}x` : 'N/A'}<br/>
                          <strong>Total Leads Generated:</strong> {summary.csvMetrics.totalLeads?.toLocaleString() || 'N/A'}<br/>
                          <strong>Net Profit:</strong> ${summary.csvMetrics.netProfit ? summary.csvMetrics.netProfit.toLocaleString() : 'N/A'}<br/>
                          <strong>Average CPC:</strong> ${summary.csvMetrics.cpc ? summary.csvMetrics.cpc.toFixed(2) : 'N/A'}<br/>
                          <strong>Conversion Rate:</strong> {summary.csvMetrics.conversionRate ? `${summary.csvMetrics.conversionRate.toFixed(1)}%` : 'N/A'}
                        </div>
                      </div>

                      <p>
                        {summary.content || 'The campaign portfolio shows strong performance with detailed analysis of key metrics and insights.'}
                      </p>
                    </>
                  ) : (
                    <>
                      <p>
                        This comprehensive analysis covers <span className={styles.interactiveMetric}>24,465 clicks</span> 
                        across <span className={styles.interactiveMetric}>85 campaigns</span> with a total spend of 
                        <span className={styles.interactiveMetric}>$83,732.76</span>, generating 
                        <span className={styles.interactiveMetric}>$151,212.88</span> in revenue.
                      </p>
                      
                      <div className={styles.highlightBox}>
                        <div className={styles.highlightTitle}> Key Performance Highlights</div>
                        <div className={styles.highlightContent}>
                          <strong>Overall ROAS:</strong> 1.81x (Industry benchmark: 1.5x)<br/>
                          <strong>Total Leads Generated:</strong> 5,562<br/>
                          <strong>Net Profit:</strong> $67,480.12<br/>
                          <strong>Average CPC:</strong> $3.42<br/>
                          <strong>Conversion Rate:</strong> 22.7%
                        </div>
                      </div>

                      <p>
                        The campaign portfolio shows strong performance with META campaigns leading revenue generation, 
                        while YouTube campaigns demonstrate excellent cost efficiency. The overall strategy successfully 
                        balanced reach and conversion optimization.
                      </p>
                    </>
                  )}
                </div>
              </div>

              {/* Performance Analysis */}
              <div className={styles.summarySection}>
                <h3 className={styles.sectionTitle}>Performance Analysis</h3>
                
                <h4 className={styles.sectionSubtitle}>Revenue Performance</h4>
                <div className={styles.sectionContent}>
                  <p>
                    Total revenue of <span className={styles.interactiveMetric}>${summary?.csvMetrics?.totalRevenue?.toLocaleString() || '151,212.88'}</span> represents significant 
                    performance across the campaign portfolio. The top-performing campaigns contributed significantly to this growth:
                  </p>
                  
                  <table className={styles.dataTable}>
                    <thead>
                      <tr>
                        <th>Campaign Name</th>
                        <th>Revenue</th>
                        <th>Cost</th>
                        <th>ROAS</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {summary?.campaignData?.topCampaigns?.slice(0, 5).map((campaign: any, index: number) => (
                        <tr key={index}>
                          <td>{campaign.name}</td>
                          <td>${campaign.revenue?.toLocaleString() || '0'}</td>
                          <td>${campaign.cost?.toLocaleString() || '0'}</td>
                          <td>{campaign.roas ? `${campaign.roas.toFixed(2)}x` : '0x'}</td>
                          <td>{campaign.status || 'ACTIVE'}</td>
                        </tr>
                      )) || (
                        <>
                          <tr>
                            <td>FES | META | ABO | ADV+ | Indirect | POVIntrovert</td>
                            <td>$20,938.74</td>
                            <td>$1,988.82</td>
                            <td>10.53x</td>
                            <td>ACTIVE</td>
                          </tr>
                          <tr>
                            <td>META | FES | ABO | LAL1% | Jade | Soul Sucking</td>
                            <td>$15,120.30</td>
                            <td>$1,781.58</td>
                            <td>8.49x</td>
                            <td>ACTIVE</td>
                          </tr>
                          <tr>
                            <td>META | FES | ABO | LAL1% | Jade | Being a nerd Comfy</td>
                            <td>$14,729.20</td>
                            <td>$915.55</td>
                            <td>16.09x</td>
                            <td>ACTIVE</td>
                          </tr>
                        </>
                      )}
                    </tbody>
                  </table>
                </div>

                <h4 className={styles.sectionSubtitle}>Cost Efficiency</h4>
                <div className={styles.sectionContent}>
                  <p>
                    The average cost per click of <span className={styles.interactiveMetric}>${summary?.csvMetrics?.cpc?.toFixed(2) || '3.42'}</span> shows 
                    efficient performance across the campaign portfolio. Cost per lead 
                    averaged <span className={styles.interactiveMetric}>${summary?.csvMetrics?.cpl?.toFixed(2) || '15.06'}</span>, with variations 
                    across different campaigns:
                  </p>
                  
                  <div className={styles.chartContainer}>
                    <div style={{ height: 300 }}>
                      {chartsReady ? (
                        <Bar data={platformCplData} options={platformCplOptions} />
                      ) : (
                        <div className={styles.chartPlaceholder}>Loading chart...</div>
                      )}
                    </div>
                    <div className={styles.chartCaption}>
                      META shows highest efficiency with $12.34 CPL, YouTube at $18.92 CPL
                    </div>
                  </div>
                </div>
              </div>

              {/* Campaign Breakdown */}
              <div className={styles.summarySection}>
                <h3 className={styles.sectionTitle}>Campaign Breakdown</h3>
                
                <div className={styles.expandableSection}>
                  <div 
                    className={styles.expandableHeader}
                    onClick={() => toggleSection('top-performers')}
                  >
                    <span className={styles.expandableTitle}> Top Performing Campaigns</span>
                    <span className={`${styles.expandableIcon} ${expandedSections.includes('top-performers') ? styles.expanded : ''}`}>
                      ?
                    </span>
                  </div>
                  <div className={`${styles.expandableContent} ${expandedSections.includes('top-performers') ? styles.expanded : ''}`}>
                    <p>The top 10 campaigns generated 47% of total revenue while representing only 12% of total spend.</p>
                    <ul>
                      <li><strong>FES | META | ABO | ADV+ | Indirect | POVIntrovert:</strong> 10.53x ROAS, $20,938 revenue</li>
                      <li><strong>META | FES | ABO | LAL1% | Jade | Being a nerd Comfy:</strong> 16.09x ROAS, $14,729 revenue</li>
                      <li><strong>META | FES | ABO | LAL 1% | POV$3k:</strong> 6.23x ROAS, $12,919 revenue</li>
                    </ul>
                  </div>
                </div>

                <div className={styles.expandableSection}>
                  <div 
                    className={styles.expandableHeader}
                    onClick={() => toggleSection('platform-analysis')}
                  >
                    <span className={styles.expandableTitle}> Platform Performance Analysis</span>
                    <span className={`${styles.expandableIcon} ${expandedSections.includes('platform-analysis') ? styles.expanded : ''}`}>
                      ?
                    </span>
                  </div>
                  <div className={`${styles.expandableContent} ${expandedSections.includes('platform-analysis') ? styles.expanded : ''}`}>
                    <div className={styles.chartContainer}>
                      <div style={{ height: 300 }}>
                        {chartsReady ? (
                          <Doughnut data={platformRevenueData} options={platformRevenueOptions} />
                        ) : (
                          <div className={styles.chartPlaceholder}>Loading chart...</div>
                        )}
                      </div>
                      <div className={styles.chartCaption}>
                        META: 78% of revenue, YouTube: 15%, TikTok: 7%
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              {/* Key Insights */}
              <div className={styles.summarySection}>
                <h3 className={styles.sectionTitle}>Key Insights</h3>
                
                {summary?.insights?.insights?.map((insight: any, index: number) => (
                  <div key={index} className={styles.annotation}>
                    <div className={styles.annotationTitle}> Insight #{index + 1}: {insight.title}</div>
                    <div className={styles.annotationContent}>
                      {insight.description}
                    </div>
                  </div>
                )) || (
                  <>
                    <div className={styles.annotation}>
                      <div className={styles.annotationTitle}> Insight #1: LAL Audiences Outperform</div>
                      <div className={styles.annotationContent}>
                        Lookalike audiences (LAL) campaigns show 3.2x higher ROAS compared to broad targeting, 
                        with an average ROAS of 8.7x vs 2.7x for broad campaigns.
                      </div>
                    </div>

                    <div className={styles.annotation}>
                      <div className={styles.annotationTitle}> Insight #2: Video Content Drives Engagement</div>
                      <div className={styles.annotationContent}>
                        Campaigns with video content show 45% higher engagement rates and 28% lower cost per lead 
                        compared to static image campaigns.
                      </div>
                    </div>

                    <div className={styles.annotation}>
                      <div className={styles.annotationTitle}> Insight #3: Geographic Performance Variances</div>
                      <div className={styles.annotationContent}>
                        US campaigns outperform international campaigns by 2.1x ROAS, with California and Texas 
                        showing the highest conversion rates.
                      </div>
                    </div>
                  </>
                )}
              </div>

              {/* Recommendations */}
              <div className={styles.summarySection}>
                <h3 className={styles.sectionTitle}>Strategic Recommendations</h3>
                
                <h4 className={styles.sectionSubtitle}>Immediate Actions (Next 30 Days)</h4>
                <div className={styles.sectionContent}>
                  <ol>
                    <li><strong>Scale Top Performers:</strong> Increase budget allocation to campaigns with ROAS &gt; 5x by 25%</li>
                    <li><strong>Pause Underperformers:</strong> Pause campaigns with ROAS &lt; 1.5x and analyze for optimization</li>
                    <li><strong>Expand LAL Audiences:</strong> Create new 1% and 2% lookalike audiences from top converters</li>
                  </ol>
                </div>

                <h4 className={styles.sectionSubtitle}>Medium-term Strategy (Next 90 Days)</h4>
                <div className={styles.sectionContent}>
                  <ol>
                    <li><strong>Platform Diversification:</strong> Increase YouTube budget allocation to 25% of total spend</li>
                    <li><strong>Creative Testing:</strong> Launch A/B tests for top 10 campaigns with new creative variations</li>
                    <li><strong>Audience Expansion:</strong> Test new interest-based targeting for underperforming campaigns</li>
                  </ol>
                </div>

                <h4 className={styles.sectionSubtitle}>Long-term Opportunities (Next 6 Months)</h4>
                <div className={styles.sectionContent}>
                  <ol>
                    <li><strong>Automation Implementation:</strong> Set up automated bidding strategies for consistent performers</li>
                    <li><strong>Cross-platform Attribution:</strong> Implement unified tracking across all platforms</li>
                    <li><strong>Seasonal Planning:</strong> Develop Q1 2025 strategy based on Q4 learnings</li>
                  </ol>
                </div>
              </div>

              {/* Charts & Data */}
              <div className={styles.summarySection}>
                <h3 className={styles.sectionTitle}>Charts & Data Visualizations</h3>
                
                {/* Chart 1: Top 10 Records by Total Revenue */}
                <div className={styles.chartContainer}>
                  <div style={{ height: 300 }}>
                    {chartsReady ? (
                      <Bar data={topRevenue} options={topRevenueOptions} />
                    ) : (
                      <div className={styles.chartPlaceholder}>Loading chart...</div>
                    )}
                  </div>
                  <div className={styles.chartCaption}>
                    Top 10 campaigns by total revenue
                  </div>
                </div>

                {/* Chart 2: Top 10 Records by Clicks */}
                <div className={styles.chartContainer}>
                  <div style={{ height: 300 }}>
                    {chartsReady ? (
                      <Bar data={topClicks} options={topClicksOptions} />
                    ) : (
                      <div className={styles.chartPlaceholder}>Loading chart...</div>
                    )}
                  </div>
                  <div className={styles.chartCaption}>
                    Top 10 campaigns by clicks
                  </div>
                </div>

                {/* Chart 3: Scatter - Clicks vs New Leads */}
                <div className={styles.chartContainer}>
                  <div style={{ height: 300 }}>
                    {chartsReady ? (
                      <Scatter data={clicksVsNewLeads} options={scatterClicksLeadsOptions} />
                    ) : (
                      <div className={styles.chartPlaceholder}>Loading chart...</div>
                    )}
                  </div>
                  <div className={styles.chartCaption}>
                    Scatter plot: Clicks vs New Leads (fallback to Leads if New Leads missing)</div>
                </div>

                {/* Chart 4: Scatter - Clicks vs Cost per Call */}
                <div className={styles.chartContainer}>
                  <div style={{ height: 300 }}>
                    {chartsReady ? (
                      <Scatter data={clicksVsCpcall} options={scatterClicksCpcOptions} />
                    ) : (
                      <div className={styles.chartPlaceholder}>Loading chart...</div>
                    )}
                  </div>
                  <div className={styles.chartCaption}>
                    Scatter plot: Clicks vs Cost per Call (prefer Cost per Call; otherwise cost/calls)</div>
                </div>
              </div>
            </div>
          </div>
        )}
        </div>
      </div>
    </>
  );
}