import Link from 'next/link';
import { useMemo } from 'react';
import { AIConversationListItem } from '../../types/ai-conversation';
import styles from '../../styles/ai/conversations/table.module.css';
import CopyButton from './CopyButton';

interface ConversationTableProps {
  data: AIConversationListItem[];
  isLoading: boolean;
  errorMessage?: string;
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  onChangePage: (page: number) => void;
  onChangeSize: (size: number) => void;
}

interface StatusBadgeProps {
  value: string | null;
}

const StatusBadge = ({ value }: StatusBadgeProps) => {
  if (!value) {
    return <span className={`${styles.statusBadge} ${styles.statusNeutral}`}>Unknown</span>;
  }

  const normalized = value.toLowerCase();
  if (normalized === 'success') {
    return <span className={`${styles.statusBadge} ${styles.statusSuccess}`}>Success</span>;
  }
  if (normalized === 'fallback') {
    return <span className={`${styles.statusBadge} ${styles.statusWarning}`}>Fallback</span>;
  }
  if (normalized === 'error') {
    return <span className={`${styles.statusBadge} ${styles.statusDanger}`}>Error</span>;
  }
  return <span className={`${styles.statusBadge} ${styles.statusNeutral}`}>{value}</span>;
};

const formatNumber = (value: string) => {
  const parsed = Number(value);
  if (Number.isNaN(parsed)) {
    return value;
  }
  return new Intl.NumberFormat('en-US', { maximumFractionDigits: 0 }).format(parsed);
};

const formatCurrency = (value: string) => {
  const parsed = Number(value);
  if (Number.isNaN(parsed)) {
    return value;
  }
  return parsed.toLocaleString('en-US', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
};

const formatDuration = (value: number) => {
  return `${value} ms`;
};

const formatDateTime = (value: string) => {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return value;
  }
  return date.toLocaleString();
};

const formatDateRange = (start: string, end: string) => {
  return `${start} → ${end}`;
};

const renderDescription = (item: AIConversationListItem) => {
  if (!item.description || item.description.trim().length === 0) {
    return <span className={styles.mutedText}>No description</span>;
  }
  if (item.descriptionRedacted) {
    return <span className={styles.mutedText}>[Redacted]</span>;
  }
  return item.description;
};

export default function ConversationTable({
  data,
  isLoading,
  errorMessage,
  page,
  size,
  totalElements,
  totalPages,
  onChangePage,
  onChangeSize,
}: ConversationTableProps) {
  const start = page * size + 1;
  const end = Math.min(start + size - 1, totalElements);

  const pageButtons = useMemo(() => {
    return Array.from({ length: totalPages }, (_, index) => index);
  }, [totalPages]);

  return (
    <div className={styles.tableWrapper}>
      {errorMessage && (
        <div className={styles.errorBanner}>
          <span>⚠️ {errorMessage}</span>
        </div>
      )}

      <div className={styles.tableContainer}>
        <table className={styles.table}>
          <thead>
            <tr>
              <th>ID</th>
              <th>Conversation</th>
              <th>Status</th>
              <th>Mode</th>
              <th>Tone</th>
              <th>Granularity</th>
              <th>Industry</th>
              <th>Date Range</th>
              <th>Tokens</th>
              <th>Price (USD)</th>
              <th>Price (AUD)</th>
              <th>Duration</th>
              <th>Created</th>
              <th>Description</th>
              <th>Summary</th>
            </tr>
          </thead>
          <tbody>
            {isLoading && (
              <tr>
                <td colSpan={15}>
                  <div className={styles.loadingRow}>Loading conversations...</div>
                </td>
              </tr>
            )}

            {!isLoading && data.length === 0 && (
              <tr>
                <td colSpan={15}>
                  <div className={styles.emptyState}>
                    <div className={styles.emptyIcon}>🤖</div>
                    <h3>No conversations found</h3>
                    <p>Adjust your filters and try again.</p>
                  </div>
                </td>
              </tr>
            )}

            {!isLoading &&
              data.map((item) => (
                <tr key={item.id}>
                  <td>
                    <div className={styles.cellValue}>
                      <span className={styles.monoText}>{item.id}</span>
                      <CopyButton value={item.id} label="Copy" />
                    </div>
                  </td>
                  <td>
                    <div className={styles.cellValue}>
                      <span className={styles.monoText}>{item.conversationId}</span>
                      <CopyButton value={item.conversationId} label="Copy" />
                    </div>
                  </td>
                  <td>
                    <StatusBadge value={item.status} />
                  </td>
                  <td>{item.mode}</td>
                  <td>{item.tone}</td>
                  <td>{item.granularity}</td>
                  <td>{item.industry}</td>
                  <td>{formatDateRange(item.startDate, item.endDate)}</td>
                  <td>{formatNumber(item.totalTokens)}</td>
                  <td>{formatCurrency(item.totalPriceUsd)}</td>
                  <td>{formatCurrency(item.totalPriceAud)}</td>
                  <td>{formatDuration(item.durationMs)}</td>
                  <td>{formatDateTime(item.createdAt)}</td>
                  <td>{renderDescription(item)}</td>
                  <td>
                    {item.reportRef ? (
                      <Link href={`/dashboard/summary/view?summaryId=${item.reportRef.summaryId}`} className={styles.summaryLink}>
                        View Summary
                      </Link>
                    ) : (
                      <span className={styles.mutedText}>Not linked</span>
                    )}
                  </td>
                </tr>
              ))}
          </tbody>
        </table>
      </div>

      {!isLoading && data.length > 0 && (
        <div className={styles.tableFooter}>
          <div className={styles.paginationInfo}>
            Showing {start}-{end} of {totalElements} conversations
          </div>
          <div className={styles.paginationControls}>
            <button
              type="button"
              className={styles.paginationButton}
              onClick={() => onChangePage(Math.max(page - 1, 0))}
              disabled={page === 0}
            >
              ← Previous
            </button>
            {pageButtons.map((index) => (
              <button
                key={index}
                type="button"
                className={`${styles.paginationButton} ${index === page ? styles.paginationActive : ''}`}
                onClick={() => onChangePage(index)}
              >
                {index + 1}
              </button>
            ))}
            <button
              type="button"
              className={styles.paginationButton}
              onClick={() => onChangePage(Math.min(page + 1, totalPages - 1))}
              disabled={page >= totalPages - 1}
            >
              Next →
            </button>
          </div>
          <div className={styles.pageSizeSelector}>
            <label htmlFor="pageSize">Rows per page</label>
            <select
              id="pageSize"
              value={size}
              onChange={(event) => onChangeSize(Number(event.target.value))}
              className={styles.pageSizeSelect}
            >
              {[10, 20, 50].map((option) => (
                <option key={option} value={option}>
                  {option}
                </option>
              ))}
            </select>
          </div>
        </div>
      )}
    </div>
  );
}
