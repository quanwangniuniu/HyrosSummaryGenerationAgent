import { useState, useEffect } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import { useRouter } from 'next/router';
import styles from '../../styles/reports/list.module.css';

interface Report {
  uploadId: number;
  fileName: string;
  status: 'processing' | 'completed' | 'failed' | 'pending';
  createdAt: string;
  industry: string;
  description: string;
  reportingStart: string;
  reportingEnd: string;
  fileSizeBytes: number;
  ownerUserId: number;
  organizationId: number;
  isPublic: boolean;
  // Legacy fields for compatibility
  id?: string;
  name?: string;
  uploadDate?: string;
  lastModified?: string;
  fileSize?: string;
  dateRange?: string;
  totalRevenue?: number;
  totalCost?: number;
  totalClicks?: number;
  totalBudget?: number;
  roas?: number;
  ctr?: number;
  cpc?: number;
  owner?: string;
  tags?: string[];
}

// Reports data will be populated from API

const industries = [
  'All Industries',
  'Technology',
  'Healthcare',
  'Finance',
  'Education',
  'Manufacturing',
  'Retail',
  'Consulting',
  'Real Estate',
  'Media & Entertainment',
  'Non-profit',
  'E-commerce',
  'SaaS'
];

const statuses = [
  'All Statuses',
  'completed',
  'processing',
  'failed',
  'pending'
];

export default function ReportList() {
  const router = useRouter();
  const [reports, setReports] = useState<Report[]>([]);
  const [filteredReports, setFilteredReports] = useState<Report[]>([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedIndustry, setSelectedIndustry] = useState('All Industries');
  const [selectedStatus, setSelectedStatus] = useState('All Statuses');
  const [sortBy, setSortBy] = useState('uploadDate');
  const [sortOrder, setSortOrder] = useState<'asc' | 'desc'>('desc');
  const [viewMode, setViewMode] = useState<'grid' | 'list'>('grid');
  const [selectedReports, setSelectedReports] = useState<string[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  // Load reports from API
  useEffect(() => {
    loadReports();
  }, []);

  const loadReports = async () => {
    try {
      const response = await fetch('/api/reports/list');
      if (response.ok) {
        const data = await response.json();
        // Transform backend data to match frontend interface
        const transformedReports = data.map((report: any) => ({
          ...report,
          id: report.uploadId.toString(),
          name: report.fileName,
          uploadDate: report.createdAt,
          lastModified: report.createdAt,
          fileSize: formatFileSize(report.fileSizeBytes),
          dateRange: `${report.reportingStart} - ${report.reportingEnd}`,
          totalRevenue: report.metrics?.totalRevenue || 0,
          totalCost: report.metrics?.totalCost || 0,
          totalClicks: report.metrics?.totalClicks || 0,
          totalBudget: report.metrics?.totalCost || 0, // Use cost as budget estimate
          roas: report.metrics?.roas || 0,
          ctr: 0, // CTR not available in current CSV format
          cpc: report.metrics?.cpc || 0,
          owner: `User ${report.ownerUserId}`,
          tags: []
        }));
        setReports(transformedReports);
        setFilteredReports(transformedReports);
      } else {
        console.error('Failed to load reports');
        setReports([]);
        setFilteredReports([]);
      }
    } catch (error) {
      console.error('Error loading reports:', error);
      setReports([]);
      setFilteredReports([]);
    } finally {
      setIsLoading(false);
    }
  };

  const formatFileSize = (bytes: number): string => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'completed': return '✅';
      case 'processing': return '⏳';
      case 'failed': return '❌';
      case 'pending': return '⏸️';
      default: return '📄';
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'completed': return styles.completed;
      case 'processing': return styles.processing;
      case 'failed': return styles.failed;
      case 'pending': return styles.pending;
      default: return styles.default;
    }
  };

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

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const handleSearch = (value: string) => {
    setSearchTerm(value);
    filterReports(value, selectedIndustry, selectedStatus);
  };

  const handleIndustryFilter = (industry: string) => {
    setSelectedIndustry(industry);
    filterReports(searchTerm, industry, selectedStatus);
  };

  const handleStatusFilter = (status: string) => {
    setSelectedStatus(status);
    filterReports(searchTerm, selectedIndustry, status);
  };

  const filterReports = (search: string, industry: string, status: string) => {
    let filtered = reports;

    // Search filter
    if (search) {
      filtered = filtered.filter(report =>
        report.name?.toLowerCase().includes(search.toLowerCase()) ||
        report.id?.toLowerCase().includes(search.toLowerCase()) ||
        report.owner?.toLowerCase().includes(search.toLowerCase()) ||
        report.tags?.some(tag => tag.toLowerCase().includes(search.toLowerCase()))
      );
    }

    // Industry filter
    if (industry !== 'All Industries') {
      filtered = filtered.filter(report => report.industry === industry);
    }

    // Status filter
    if (status !== 'All Statuses') {
      filtered = filtered.filter(report => report.status === status);
    }

    setFilteredReports(filtered);
  };

  const handleSort = (field: string) => {
    if (sortBy === field) {
      setSortOrder(sortOrder === 'asc' ? 'desc' : 'asc');
    } else {
      setSortBy(field);
      setSortOrder('desc');
    }
  };

  const sortedReports = [...filteredReports].sort((a, b) => {
    let aValue: any = a[sortBy as keyof Report];
    let bValue: any = b[sortBy as keyof Report];

    if (typeof aValue === 'string') {
      aValue = aValue.toLowerCase();
      bValue = bValue.toLowerCase();
    }

    if (aValue < bValue) return sortOrder === 'asc' ? -1 : 1;
    if (aValue > bValue) return sortOrder === 'asc' ? 1 : -1;
    return 0;
  });

  const handleReportSelect = (reportId: string) => {
    setSelectedReports(prev =>
      prev.includes(reportId)
        ? prev.filter(id => id !== reportId)
        : [...prev, reportId]
    );
  };

  const handleSelectAll = () => {
    if (selectedReports.length === sortedReports.length) {
      setSelectedReports([]);
    } else {
      setSelectedReports(sortedReports.map(report => report.id).filter((id): id is string => id !== undefined));
    }
  };

  const handleBulkAction = (action: string) => {
    console.log(`Bulk action: ${action} for reports:`, selectedReports);
    setSelectedReports([]);
  };

  const handleReportClick = (report: Report) => {
    if (report.status === 'completed') {
      router.push(`/reports/view/${report.id}`);
    } else if (report.status === 'processing') {
      router.push(`/reports/validation?id=${report.id}`);
    }
  };

  return (
    <>
      <Head>
        <title>Reports - Enterprise Platform</title>
        <meta name="description" content="Manage and view your ad performance reports" />
      </Head>
      
      <div className={styles.container}>
        <div className={styles.header}>
          <div className={styles.headerContent}>
            <div className={styles.headerInfo}>
              <h1>Reports</h1>
              <p>Manage and analyze your ad performance reports</p>
            </div>
            <div className={styles.headerActions}>
              <Link href="/reports/upload" className={styles.uploadButton}>
                📤 Upload Report
              </Link>
            </div>
          </div>
        </div>

        <div className={styles.content}>
          {/* Filters and Search */}
          <div className={styles.filters}>
            <div className={styles.searchSection}>
              <div className={styles.searchBox}>
                <span className={styles.searchIcon}>🔍</span>
                <input
                  type="text"
                  placeholder="Search reports by name, ID, owner, or tags..."
                  value={searchTerm}
                  onChange={(e) => handleSearch(e.target.value)}
                  className={styles.searchInput}
                />
              </div>
            </div>

            <div className={styles.filterSection}>
              <div className={styles.filterGroup}>
                <label className={styles.filterLabel}>Industry:</label>
                <select
                  value={selectedIndustry}
                  onChange={(e) => handleIndustryFilter(e.target.value)}
                  className={styles.filterSelect}
                >
                  {industries.map(industry => (
                    <option key={industry} value={industry}>{industry}</option>
                  ))}
                </select>
              </div>

              <div className={styles.filterGroup}>
                <label className={styles.filterLabel}>Status:</label>
                <select
                  value={selectedStatus}
                  onChange={(e) => handleStatusFilter(e.target.value)}
                  className={styles.filterSelect}
                >
                  {statuses.map(status => (
                    <option key={status} value={status}>
                      {status === 'All Statuses' ? 'All Statuses' : status.charAt(0).toUpperCase() + status.slice(1)}
                    </option>
                  ))}
                </select>
              </div>

              <div className={styles.viewToggle}>
                <button
                  className={`${styles.viewButton} ${viewMode === 'grid' ? styles.active : ''}`}
                  onClick={() => setViewMode('grid')}
                >
                  📊 Grid
                </button>
                <button
                  className={`${styles.viewButton} ${viewMode === 'list' ? styles.active : ''}`}
                  onClick={() => setViewMode('list')}
                >
                  📋 List
                </button>
              </div>
            </div>
          </div>

          {/* Bulk Actions */}
          {selectedReports.length > 0 && (
            <div className={styles.bulkActions}>
              <div className={styles.bulkInfo}>
                {selectedReports.length} report{selectedReports.length !== 1 ? 's' : ''} selected
              </div>
              <div className={styles.bulkButtons}>
                <button
                  className={styles.bulkButton}
                  onClick={() => handleBulkAction('download')}
                >
                  📥 Download
                </button>
                <button
                  className={styles.bulkButton}
                  onClick={() => handleBulkAction('share')}
                >
                  📤 Share
                </button>
                <button
                  className={styles.bulkButton}
                  onClick={() => handleBulkAction('delete')}
                >
                  🗑️ Delete
                </button>
              </div>
            </div>
          )}

          {/* Reports Grid/List */}
          <div className={`${styles.reportsContainer} ${styles[viewMode]}`}>
            {viewMode === 'grid' ? (
              <div className={styles.reportsGrid}>
                {sortedReports.map(report => (
                  <div
                    key={report.id}
                    className={`${styles.reportCard} ${getStatusColor(report.status)}`}
                    onClick={() => handleReportClick(report)}
                  >
                    <div className={styles.cardHeader}>
                      <div className={styles.cardStatus}>
                        <span className={styles.statusIcon}>{getStatusIcon(report.status)}</span>
                        <span className={styles.statusText}>{report.status}</span>
                      </div>
                      <input
                        type="checkbox"
                        checked={report.id ? selectedReports.includes(report.id) : false}
                        onChange={(e) => {
                          e.stopPropagation();
                          if (report.id) {
                            handleReportSelect(report.id);
                          }
                        }}
                        className={styles.cardCheckbox}
                      />
                    </div>

                    <div className={styles.cardContent}>
                      <h3 className={styles.cardTitle}>{report.name}</h3>
                      <div className={styles.cardMeta}>
                        <span className={styles.cardId}>{report.id}</span>
                        <span className={styles.cardSize}>{report.fileSize}</span>
                      </div>
                      
                      <div className={styles.cardStats}>
                        <div className={styles.stat}>
                          <span className={styles.statLabel}>Revenue</span>
                          <span className={styles.statValue}>{formatCurrency(report.totalRevenue || 0)}</span>
                        </div>
                        <div className={styles.stat}>
                          <span className={styles.statLabel}>ROAS</span>
                          <span className={styles.statValue}>{(report.roas || 0).toFixed(2)}</span>
                        </div>
                        <div className={styles.stat}>
                          <span className={styles.statLabel}>Clicks</span>
                          <span className={styles.statValue}>{formatNumber(report.totalClicks || 0)}</span>
                        </div>
                      </div>

                      <div className={styles.cardInfo}>
                        <div className={styles.infoItem}>
                          <span className={styles.infoLabel}>Industry:</span>
                          <span className={styles.infoValue}>{report.industry}</span>
                        </div>
                        <div className={styles.infoItem}>
                          <span className={styles.infoLabel}>Owner:</span>
                          <span className={styles.infoValue}>{report.owner}</span>
                        </div>
                        <div className={styles.infoItem}>
                          <span className={styles.infoLabel}>Uploaded:</span>
                          <span className={styles.infoValue}>{formatDate(report.uploadDate || new Date().toISOString())}</span>
                        </div>
                      </div>

                      <div className={styles.cardTags}>
                        {(report.tags || []).slice(0, 3).map(tag => (
                          <span key={tag} className={styles.tag}>{tag}</span>
                        ))}
                        {(report.tags || []).length > 3 && (
                          <span className={styles.tagMore}>+{(report.tags || []).length - 3}</span>
                        )}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className={styles.reportsList}>
                <div className={styles.listHeader}>
                  <div className={styles.listCheckbox}>
                    <input
                      type="checkbox"
                      checked={selectedReports.length === sortedReports.length && sortedReports.length > 0}
                      onChange={handleSelectAll}
                    />
                  </div>
                  <div className={styles.listColumn} onClick={() => handleSort('name')}>
                    Name {sortBy === 'name' && (sortOrder === 'asc' ? '↑' : '↓')}
                  </div>
                  <div className={styles.listColumn} onClick={() => handleSort('status')}>
                    Status {sortBy === 'status' && (sortOrder === 'asc' ? '↑' : '↓')}
                  </div>
                  <div className={styles.listColumn} onClick={() => handleSort('industry')}>
                    Industry {sortBy === 'industry' && (sortOrder === 'asc' ? '↑' : '↓')}
                  </div>
                  <div className={styles.listColumn} onClick={() => handleSort('totalRevenue')}>
                    Revenue {sortBy === 'totalRevenue' && (sortOrder === 'asc' ? '↑' : '↓')}
                  </div>
                  <div className={styles.listColumn} onClick={() => handleSort('uploadDate')}>
                    Upload Date {sortBy === 'uploadDate' && (sortOrder === 'asc' ? '↑' : '↓')}
                  </div>
                  <div className={styles.listColumn}>Actions</div>
                </div>

                {sortedReports.map(report => (
                  <div key={report.id} className={styles.listRow}>
                    <div className={styles.listCheckbox}>
                      <input
                        type="checkbox"
                        checked={report.id ? selectedReports.includes(report.id) : false}
                        onChange={() => report.id && handleReportSelect(report.id)}
                      />
                    </div>
                    <div className={styles.listCell}>
                      <div className={styles.cellContent}>
                        <div className={styles.cellTitle}>{report.name}</div>
                        <div className={styles.cellSubtitle}>{report.id}</div>
                      </div>
                    </div>
                    <div className={styles.listCell}>
                      <span className={`${styles.statusBadge} ${getStatusColor(report.status)}`}>
                        {getStatusIcon(report.status)} {report.status}
                      </span>
                    </div>
                    <div className={styles.listCell}>{report.industry}</div>
                    <div className={styles.listCell}>{formatCurrency(report.totalRevenue || 0)}</div>
                    <div className={styles.listCell}>{formatDate(report.uploadDate || new Date().toISOString())}</div>
                    <div className={styles.listCell}>
                      <div className={styles.cellActions}>
                        <button className={styles.actionButton}>👁️</button>
                        <button className={styles.actionButton}>📥</button>
                        <button className={styles.actionButton}>⚙️</button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>

          {/* Empty State */}
          {sortedReports.length === 0 && (
            <div className={styles.emptyState}>
              <div className={styles.emptyIcon}>📊</div>
              <h3>No reports found</h3>
              <p>Try adjusting your search criteria or upload a new report</p>
              <Link href="/reports/upload" className={styles.emptyButton}>
                Upload Your First Report
              </Link>
            </div>
          )}

          {/* Pagination */}
          {sortedReports.length > 0 && (
            <div className={styles.pagination}>
              <div className={styles.paginationInfo}>
                Showing {sortedReports.length} of {reports.length} reports
              </div>
              <div className={styles.paginationControls}>
                <button className={styles.paginationButton} disabled>← Previous</button>
                <button className={`${styles.paginationButton} ${styles.active}`}>1</button>
                <button className={styles.paginationButton}>2</button>
                <button className={styles.paginationButton}>3</button>
                <button className={styles.paginationButton}>Next →</button>
              </div>
            </div>
          )}
        </div>
      </div>
    </>
  );
}
