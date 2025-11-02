import { useState, useEffect } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../../../styles/dashboard/summary/library.module.css';
import { apiRequest } from '../../../utils/api';

interface Summary {
  id: string;
  summaryId?: number;
  title: string;
  name?: string;
  description: string;
  type: string;
  generatedDate: string;
  dataPeriod: string;
  revenue: string;
  roas: string;
  clicks: string;
  leads: string;
  status: 'active' | 'archived' | 'draft' | 'COMPLETED' | 'PENDING' | 'FAILED';
}

export default function SummaryLibrary() {
  const router = useRouter();
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedType, setSelectedType] = useState('all');
  const [selectedStatus, setSelectedStatus] = useState('all');
  const [selectedDateRange, setSelectedDateRange] = useState('all');
  const [selectedSummaries, setSelectedSummaries] = useState<string[]>([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [viewMode, setViewMode] = useState<'grid' | 'list'>('grid');
  const [summaries, setSummaries] = useState<Summary[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string>('');
  const [downloadingIds, setDownloadingIds] = useState<Set<number>>(new Set());

  // Load summaries from API
  useEffect(() => {
    loadSummaries();
  }, []);

  const loadSummaries = async () => {
    setIsLoading(true);
    setError('');
    
    try {
      console.log('Loading summaries...');
      const response = await apiRequest('/summaries/user');
      
      if (!response.ok) {
        if (response.status === 401) {
          setError('Authentication required. Please log in again.');
        } else {
          setError('Failed to load summaries. Please try again.');
        }
        setSummaries([]);
        setIsLoading(false);
        return;
      }

      const data = await response.json();
      console.log('Summaries data:', data);
      
      // Transform backend data to match frontend interface
      const transformedSummaries = data.map((summary: any) => {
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
          type: 'Generated Summary',
          generatedDate: new Date(summary.generatedAt || summary.createdAt).toISOString().split('T')[0],
          dataPeriod: summary.uploadId ? `From Upload #${summary.uploadId}` : 'Generated data',
          revenue: csvMetrics?.totalRevenue ? `$${csvMetrics.totalRevenue.toLocaleString()}` : 'N/A',
          roas: csvMetrics?.roas ? `${csvMetrics.roas.toFixed(2)}x` : 'N/A',
          clicks: csvMetrics?.totalClicks ? csvMetrics.totalClicks.toLocaleString() : 'N/A',
          leads: csvMetrics?.totalLeads ? csvMetrics.totalLeads.toLocaleString() : 'N/A',
          status: summary.status || 'COMPLETED'
        };
      });
      setSummaries(transformedSummaries);
    } catch (error) {
      console.error('Failed to load summaries:', error);
      setError('Network error. Please check your connection and try again.');
      setSummaries([]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleDownload = async (summaryId: number) => {
    setDownloadingIds(prev => new Set(prev).add(summaryId));
    
    try {
      const response = await apiRequest(`/summaries/${summaryId}/download`);
      
      if (!response.ok) {
        throw new Error('Failed to download PDF');
      }

      // Create blob and download
      const blob = await response.blob();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.style.display = 'none';
      a.href = url;
      a.download = `summary_report_${summaryId}.pdf`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);

    } catch (error) {
      console.error('Download error:', error);
      setError('Failed to download PDF. Please try again.');
    } finally {
      setDownloadingIds(prev => {
        const newSet = new Set(prev);
        newSet.delete(summaryId);
        return newSet;
      });
    }
  };

  const summaryTypes = [
    { value: 'all', label: 'All Types' },
    { value: 'default', label: 'Default Summary' },
    { value: 'metric-specific', label: 'Metric-Specific' },
    { value: 'comparative', label: 'Comparative' },
    { value: 'forecasting', label: 'Forecasting' }
  ];

  const statusOptions = [
    { value: 'all', label: 'All Status' },
    { value: 'active', label: 'Active' },
    { value: 'archived', label: 'Archived' },
    { value: 'draft', label: 'Draft' }
  ];

  const dateRanges = [
    { value: 'all', label: 'All Time' },
    { value: '7d', label: 'Last 7 Days' },
    { value: '30d', label: 'Last 30 Days' },
    { value: '90d', label: 'Last 90 Days' },
    { value: '1y', label: 'Last Year' }
  ];

  const filteredSummaries = summaries.filter(summary => {
    const matchesSearch = summary.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         summary.description.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesType = selectedType === 'all' || summary.type.toLowerCase().includes(selectedType);
    const matchesStatus = selectedStatus === 'all' || summary.status === selectedStatus;
    
    return matchesSearch && matchesType && matchesStatus;
  });

  const handleSummarySelect = (summaryId: string) => {
    setSelectedSummaries(prev =>
      prev.includes(summaryId)
        ? prev.filter(id => id !== summaryId)
        : [...prev, summaryId]
    );
  };

  const handleSelectAll = () => {
    if (selectedSummaries.length === filteredSummaries.length) {
      setSelectedSummaries([]);
    } else {
      setSelectedSummaries(filteredSummaries.map(s => s.id));
    }
  };

  const handleBulkAction = (action: string) => {
    console.log(`Bulk action: ${action} on summaries:`, selectedSummaries);
    setSelectedSummaries([]);
  };

  const handleSummaryClick = (summaryId: string) => {
    router.push(`/dashboard/summary/view?id=${summaryId}`);
  };

  const itemsPerPage = 8;
  const totalPages = Math.ceil(filteredSummaries.length / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const endIndex = startIndex + itemsPerPage;
  const currentSummaries = filteredSummaries.slice(startIndex, endIndex);

    return (
        <>
            <Head>
                <title>Summary Library - Enterprise Platform</title>
                <meta name="description" content="Browse and manage your AI-generated performance summaries" />
            </Head>

            <div className={styles.container}>
                <div className={styles.header}>
                    <div className={styles.headerContent}>
                        <div className={styles.headerInfo}>
                            <h1>Summary Library</h1>
                            <p>Browse and manage your AI-generated performance summaries</p>
                        </div>
                        <div className={styles.headerActions}>
                            <Link href="/dashboard/summary/generate" className={styles.actionButton}>
                                ➕ Generate New
                            </Link>
                            <Link href="/dashboard" className={styles.actionButton}>
                                ← Back to Dashboard
                            </Link>
                        </div>
                    </div>
                </div>

                <div className={styles.content}>
                    {/* Error State */}
                    {error && (
                        <div className={styles.errorMessage}>
                            <div className={styles.errorContent}>
                                <span className={styles.errorIcon}>⚠️</span>
                                <span className={styles.errorText}>{error}</span>
                                <button
                                    className={styles.retryButton}
                                    onClick={loadSummaries}
                                    disabled={isLoading}
                                >
                                    Try Again
                                </button>
                            </div>
                        </div>
                    )}

                    {/* Loading State */}
                    {isLoading && !error && (
                        <div className={styles.loadingState}>
                            <div className={styles.loadingSpinner}></div>
                            <p>Loading summaries...</p>
                        </div>
                    )}

                    {/* Filters Section */}
                    {!isLoading && !error && (
                        <div className={styles.filtersSection}>
                            <div className={styles.filtersHeader}>
                                <h2 className={styles.filtersTitle}>Filters & Search</h2>
                                <button className={styles.clearFilters} onClick={() => {
                                    setSearchTerm('');
                                    setSelectedType('all');
                                    setSelectedStatus('all');
                                    setSelectedDateRange('all');
                                }}>
                                    Clear All Filters
                                </button>
                            </div>
                            <div className={styles.filtersGrid}>
                                {/* ... inputs and selects ... */}
                            </div>
                        </div>
                    )}

          {/* Bulk Actions */}
          {!isLoading && !error && selectedSummaries.length > 0 && (
            <div className={styles.bulkActions}>
              <div className={styles.bulkActionsHeader}>
                <div className={styles.bulkActionsTitle}>
                  Bulk Actions
                </div>
                <div className={styles.bulkActionsCount}>
                  {selectedSummaries.length} summary selected
                </div>
              </div>
              <div className={styles.bulkActionsButtons}>
                <button 
                  className={styles.bulkButton}
                  onClick={() => handleBulkAction('download')}
                >
                  📥 Download Selected
                </button>
                <button 
                  className={styles.bulkButton}
                  onClick={() => handleBulkAction('share')}
                >
                  📧 Share Selected
                </button>
                <button 
                  className={styles.bulkButton}
                  onClick={() => handleBulkAction('archive')}
                >
                  📁 Archive Selected
                </button>
                <button 
                  className={`${styles.bulkButton} ${styles.danger}`}
                  onClick={() => handleBulkAction('delete')}
                >
                  🗑️ Delete Selected
                </button>
              </div>
            </div>
          )}

          {/* Summary Grid */}
          {!isLoading && error ==='' ?  (

            currentSummaries.length > 0 ? (

              <div className={styles.summaryGrid}>
                {currentSummaries.map(summary => (
                  <div
                    key={summary.id}
                    className={styles.summaryCard}
                    onClick={() => handleSummaryClick(summary.id)}
                  >
                    <div className={styles.summaryCardHeader}>
                      <h3 className={styles.summaryCardTitle}>{summary.title}</h3>
                      <div className={styles.summaryCardMeta}>
                        <div className={styles.summaryCardMetaItem}>
                          📅 {summary.generatedDate}
                        </div>
                        <div className={styles.summaryCardMetaItem}>
                          📊 {summary.dataPeriod}
                        </div>
                      </div>
                      <div className={styles.summaryCardType}>
                        {summary.type}
                      </div>
                    </div>
                    <div className={styles.summaryCardBody}>
                      <p className={styles.summaryCardDescription}>
                        {summary.description}
                      </p>
                      <div className={styles.summaryCardStats}>
                        <div className={styles.statItem}>
                          <div className={styles.statValue}>{summary.revenue}</div>
                          <div className={styles.statLabel}>Revenue</div>
                        </div>
                        <div className={styles.statItem}>
                          <div className={styles.statValue}>{summary.roas}</div>
                          <div className={styles.statLabel}>ROAS</div>
                        </div>
                        <div className={styles.statItem}>
                          <div className={styles.statValue}>{summary.clicks}</div>
                          <div className={styles.statLabel}>Clicks</div>
                        </div>
                        <div className={styles.statItem}>
                          <div className={styles.statValue}>{summary.leads}</div>
                          <div className={styles.statLabel}>Leads</div>
                        </div>
                      </div>
                      <div className={styles.summaryCardActions}>
                        <button
                          className={styles.cardButton}
                          onClick={(e) => {
                            e.stopPropagation();
                            if (summary.summaryId) {
                              router.push(`/dashboard/summary/view?summaryId=${summary.summaryId}`);
                            } else {
                              handleSummaryClick(summary.id);
                            }
                          }}
                        >
                          👁️ View
                        </button>
                        <button
                          className={`${styles.cardButton} ${styles.secondary}`}
                          onClick={(e) => {
                            e.stopPropagation();
                            // Handle edit
                          }}
                        >
                          ✏️ Edit
                        </button>
                        <button
                          className={`${styles.cardButton} ${styles.secondary}`}
                          onClick={(e) => {
                            e.stopPropagation();
                            if (summary.summaryId && summary.status === 'COMPLETED') {
                              handleDownload(summary.summaryId);
                            } else {
                              alert('Summary is not ready for download');
                            }
                          }}
                          disabled={!summary.summaryId || summary.status !== 'COMPLETED' || (summary.summaryId ? downloadingIds.has(summary.summaryId) : false)}
                        >
                          {summary.summaryId && downloadingIds.has(summary.summaryId) ? '⏳ Downloading...' : '📥 Download'}
                        </button>
                        <button
                          className={`${styles.cardButton} ${styles.danger}`}
                          onClick={(e) => {
                            e.stopPropagation();
                            // Handle delete
                          }}
                        >
                          🗑️ Delete
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
            </div>
            )
           : (
            <div className={styles.emptyState}>
              <div className={styles.emptyStateIcon}>📊</div>
              <h3 className={styles.emptyStateTitle}>No Summaries Found</h3>
              <p className={styles.emptyStateDescription}>
                No summaries match your current filters. Try adjusting your search criteria or generate a new summary.
              </p>
              <Link href="/dashboard/summary/generate" className={styles.emptyStateButton}>
                ➕ Generate New Summary
              </Link>
            </div>
          )
          ):null}

          {/* Empty State for no summaries */}
          {!isLoading && !error && currentSummaries.length === 0 && (
            <div className={styles.emptyState}>
              <div className={styles.emptyStateIcon}>📊</div>
              <h3 className={styles.emptyStateTitle}>No Summaries Found</h3>
              <p className={styles.emptyStateDescription}>
                No summaries match your current filters. Try adjusting your search criteria or generate a new summary.
              </p>
              <Link href="/dashboard/summary/generate" className={styles.emptyStateButton}>
                ➕ Generate New Summary
              </Link>
            </div>
          )}

          {/* Pagination */}
          {!isLoading && !error && totalPages > 1 && (
            <div className={styles.pagination}>
              <button
                className={styles.paginationButton}
                onClick={() => setCurrentPage(prev => Math.max(prev - 1, 1))}
                disabled={currentPage === 1}
              >
                ← Previous
              </button>
              
              {Array.from({ length: totalPages }, (_, i) => i + 1).map(page => (
                <button
                  key={page}
                  className={`${styles.paginationButton} ${currentPage === page ? styles.active : ''}`}
                  onClick={() => setCurrentPage(page)}
                >
                  {page}
                </button>
              ))}
              
              <button
                className={styles.paginationButton}
                onClick={() => setCurrentPage(prev => Math.min(prev + 1, totalPages))}
                disabled={currentPage === totalPages}
              >
                Next →
              </button>
              
              <div className={styles.paginationInfo}>
                Showing {startIndex + 1}-{Math.min(endIndex, filteredSummaries.length)} of {filteredSummaries.length} summaries
              </div>
            </div>
          )}
        </div>
      </div>
    </>
  );
}
