import { useState } from 'react';
import Head from 'next/head';
import Link from 'next/link';
import styles from '../../styles/collaboration/sharing.module.css';

interface SharedItem {
  id: string;
  title: string;
  type: 'Report' | 'Dashboard' | 'Summary';
  owner: string;
  accessLevel: 'Public' | 'Private' | 'Restricted';
  views: number;
  downloads: number;
  createdDate: string;
  lastAccessed: string;
}

interface SharedLink {
  id: string;
  url: string;
  itemTitle: string;
  accessLevel: 'Public' | 'Private' | 'Restricted';
  expiresAt: string;
  views: number;
  downloads: number;
  createdDate: string;
}

const mockSharedItems: SharedItem[] = [
  {
    id: '1',
    title: 'Q4 Marketing Campaign Report',
    type: 'Report',
    owner: 'Sarah Johnson',
    accessLevel: 'Public',
    views: 156,
    downloads: 23,
    createdDate: '2023-12-01',
    lastAccessed: '2 hours ago'
  },
  {
    id: '2',
    title: 'Monthly Performance Dashboard',
    type: 'Dashboard',
    owner: 'Michael Chen',
    accessLevel: 'Restricted',
    views: 89,
    downloads: 12,
    createdDate: '2023-11-28',
    lastAccessed: '1 day ago'
  },
  {
    id: '3',
    title: 'AI-Generated Campaign Summary',
    type: 'Summary',
    owner: 'Emily Rodriguez',
    accessLevel: 'Private',
    views: 45,
    downloads: 8,
    createdDate: '2023-12-05',
    lastAccessed: '3 hours ago'
  },
  {
    id: '4',
    title: 'Budget Analysis Report',
    type: 'Report',
    owner: 'David Kim',
    accessLevel: 'Restricted',
    views: 67,
    downloads: 15,
    createdDate: '2023-11-30',
    lastAccessed: '5 hours ago'
  },
  {
    id: '5',
    title: 'ROI Performance Dashboard',
    type: 'Dashboard',
    owner: 'Sarah Johnson',
    accessLevel: 'Public',
    views: 234,
    downloads: 34,
    createdDate: '2023-12-02',
    lastAccessed: '30 minutes ago'
  }
];

const mockSharedLinks: SharedLink[] = [
  {
    id: '1',
    url: 'https://adsummarybeast.com/share/abc123',
    itemTitle: 'Q4 Marketing Campaign Report',
    accessLevel: 'Public',
    expiresAt: '2024-01-15',
    views: 156,
    downloads: 23,
    createdDate: '2023-12-01'
  },
  {
    id: '2',
    url: 'https://adsummarybeast.com/share/def456',
    itemTitle: 'Monthly Performance Dashboard',
    accessLevel: 'Restricted',
    expiresAt: '2024-01-20',
    views: 89,
    downloads: 12,
    createdDate: '2023-11-28'
  },
  {
    id: '3',
    url: 'https://adsummarybeast.com/share/ghi789',
    itemTitle: 'AI-Generated Campaign Summary',
    accessLevel: 'Private',
    expiresAt: '2024-01-10',
    views: 45,
    downloads: 8,
    createdDate: '2023-12-05'
  }
];

export default function SharingPermissions() {
  const [sharedItems, setSharedItems] = useState<SharedItem[]>(mockSharedItems);
  const [sharedLinks, setSharedLinks] = useState<SharedLink[]>(mockSharedLinks);
  const [selectedItems, setSelectedItems] = useState<string[]>([]);
  const [showLinkForm, setShowLinkForm] = useState(false);
  const [linkForm, setLinkForm] = useState({
    itemId: '',
    accessLevel: 'Private',
    expiresAt: '2024-01-31'
  });

  const handleItemSelect = (itemId: string) => {
    setSelectedItems(prev => 
      prev.includes(itemId) 
        ? prev.filter(id => id !== itemId)
        : [...prev, itemId]
    );
  };

  const handleBulkAction = (action: string) => {
    console.log(`Performing ${action} on ${selectedItems.length} items`);
    setSelectedItems([]);
  };

  const handleCreateLink = (e: React.FormEvent) => {
    e.preventDefault();
    console.log('Creating new link:', linkForm);
    setLinkForm({ itemId: '', accessLevel: 'Private', expiresAt: '2024-01-31' });
    setShowLinkForm(false);
  };

  const handleRevokeAccess = (itemId: string) => {
    setSharedItems(prev => prev.filter(item => item.id !== itemId));
  };

  const handleDeleteLink = (linkId: string) => {
    setSharedLinks(prev => prev.filter(link => link.id !== linkId));
  };

  const getAccessLevelClass = (level: string) => {
    switch (level) {
      case 'Public': return styles.accessPublic;
      case 'Private': return styles.accessPrivate;
      case 'Restricted': return styles.accessRestricted;
      default: return styles.accessPrivate;
    }
  };

  const getItemIcon = (type: string) => {
    switch (type) {
      case 'Report': return '📊';
      case 'Dashboard': return '📈';
      case 'Summary': return '📋';
      default: return '📄';
    }
  };

  const getIconClass = (type: string) => {
    switch (type) {
      case 'Report': return styles.iconReport;
      case 'Dashboard': return styles.iconDashboard;
      case 'Summary': return styles.iconSummary;
      default: return styles.iconReport;
    }
  };

  const analytics = [
    { label: 'Total Views', value: '591' },
    { label: 'Total Downloads', value: '92' },
    { label: 'Active Links', value: '3' },
    { label: 'Public Items', value: '2' }
  ];

  return (
    <div className={styles.container}>
      <Head>
        <title>Sharing & Permissions - AdSummaryBeast</title>
        <meta name="description" content="Manage shared reports, dashboards, and permissions" />
      </Head>

      <div className={styles.header}>
        <h1>Sharing & Permissions</h1>
        <p>Manage shared content, access controls, and collaboration links</p>
      </div>

      <div className={styles.content}>
        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>📊</span>
            Shared Items
          </div>

          <div className={styles.actions}>
            <button className={`${styles.btn} ${styles.btnPrimary}`}>
              <span>🔗</span>
              Create Share Link
            </button>
            <button className={`${styles.btn} ${styles.btnSecondary}`}>
              <span>📤</span>
              Export Sharing Data
            </button>
            {selectedItems.length > 0 && (
              <div className={styles.bulkActions}>
                <span>{selectedItems.length} selected</span>
                <button 
                  className={`${styles.btn} ${styles.btnSecondary}`}
                  onClick={() => handleBulkAction('change-access')}
                >
                  Change Access
                </button>
                <button 
                  className={`${styles.btn} ${styles.btnDanger}`}
                  onClick={() => handleBulkAction('revoke')}
                >
                  Revoke Access
                </button>
              </div>
            )}
          </div>

          <div className={styles.sharedItemsGrid}>
            {sharedItems.map((item) => (
              <div key={item.id} className={styles.sharedItemCard}>
                <div className={styles.itemHeader}>
                  <div className={`${styles.itemIcon} ${getIconClass(item.type)}`}>
                    {getItemIcon(item.type)}
                  </div>
                  <div className={styles.itemInfo}>
                    <h3>{item.title}</h3>
                    <p>Owner: {item.owner}</p>
                    <span className={`${styles.accessLevel} ${getAccessLevelClass(item.accessLevel)}`}>
                      {item.accessLevel}
                    </span>
                    <p style={{ fontSize: '0.8rem', color: '#718096', marginTop: '0.25rem' }}>
                      Created: {item.createdDate} • Last accessed: {item.lastAccessed}
                    </p>
                  </div>
                </div>
                
                <div className={styles.itemStats}>
                  <div className={styles.stat}>
                    <div className={styles.statNumber}>{item.views}</div>
                    <div className={styles.statLabel}>Views</div>
                  </div>
                  <div className={styles.stat}>
                    <div className={styles.statNumber}>{item.downloads}</div>
                    <div className={styles.statLabel}>Downloads</div>
                  </div>
                  <div className={styles.stat}>
                    <div className={styles.statNumber}>{item.type}</div>
                    <div className={styles.statLabel}>Type</div>
                  </div>
                </div>

                <div className={styles.itemActions}>
                  <button className={`${styles.btn} ${styles.btnSecondary}`}>
                    <span>👁️</span>
                    View
                  </button>
                  <button className={`${styles.btn} ${styles.btnSecondary}`}>
                    <span>🔗</span>
                    Share
                  </button>
                  <button className={`${styles.btn} ${styles.btnSecondary}`}>
                    <span>⚙️</span>
                    Settings
                  </button>
                  <button 
                    className={`${styles.btn} ${styles.btnDanger}`}
                    onClick={() => handleRevokeAccess(item.id)}
                  >
                    <span>❌</span>
                    Revoke
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>🔗</span>
            Link Management
          </div>

          <div className={styles.linkManagement}>
            <div className={styles.linkForm}>
              <div className={styles.formGroup}>
                <label>Select Item</label>
                <select
                  value={linkForm.itemId}
                  onChange={(e) => setLinkForm(prev => ({ ...prev, itemId: e.target.value }))}
                >
                  <option value="">Choose an item to share...</option>
                  {sharedItems.map(item => (
                    <option key={item.id} value={item.id}>{item.title}</option>
                  ))}
                </select>
              </div>
              <div className={styles.formGroup}>
                <label>Access Level</label>
                <select
                  value={linkForm.accessLevel}
                  onChange={(e) => setLinkForm(prev => ({ ...prev, accessLevel: e.target.value }))}
                >
                  <option value="Private">Private</option>
                  <option value="Restricted">Restricted</option>
                  <option value="Public">Public</option>
                </select>
              </div>
              <button 
                className={`${styles.btn} ${styles.btnPrimary}`}
                onClick={handleCreateLink}
              >
                Create Link
              </button>
            </div>

            <div className={styles.linkList}>
              {sharedLinks.map((link) => (
                <div key={link.id} className={styles.linkItem}>
                  <div className={styles.linkInfo}>
                    <div className={styles.linkUrl}>{link.url}</div>
                    <div className={styles.linkMeta}>
                      {link.itemTitle} • {link.accessLevel} • Expires: {link.expiresAt}
                    </div>
                  </div>
                  <div className={styles.linkActions}>
                    <button className={`${styles.btn} ${styles.btnSecondary}`}>
                      Copy
                    </button>
                    <button className={`${styles.btn} ${styles.btnSecondary}`}>
                      Edit
                    </button>
                    <button 
                      className={`${styles.btn} ${styles.btnDanger}`}
                      onClick={() => handleDeleteLink(link.id)}
                    >
                      Delete
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>

        <div className={styles.section}>
          <div className={styles.sectionTitle}>
            <span>📈</span>
            Sharing Analytics
          </div>

          <div className={styles.analyticsSection}>
            <div className={styles.analyticsGrid}>
              {analytics.map((stat, index) => (
                <div key={index} className={styles.analyticsCard}>
                  <div className={styles.analyticsNumber}>{stat.value}</div>
                  <div className={styles.analyticsLabel}>{stat.label}</div>
                </div>
              ))}
            </div>

            <div className={styles.chartContainer}>
              <h3>Sharing Activity Over Time</h3>
              <div className={styles.chartPlaceholder}>
                Interactive Chart: Views and Downloads Trends
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
