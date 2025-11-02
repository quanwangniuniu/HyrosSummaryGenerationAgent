import Link from 'next/link';
import CopyButton from './CopyButton';
import { AIConversationDetail } from '../../types/ai-conversation';
import styles from '../../styles/ai/conversations/detail.module.css';

interface ConversationOverviewCardsProps {
  detail: AIConversationDetail;
}

const renderValue = (value: string | number | null | undefined) => {
  if (value === null || value === undefined || value === '') {
    return <span className={styles.mutedText}>Not available</span>;
  }
  return <span className={styles.infoValue}>{value}</span>;
};

const renderBoolean = (value: boolean) => {
  return <span className={styles.infoValue}>{value ? 'Yes' : 'No'}</span>;
};

export default function ConversationOverviewCards({ detail }: ConversationOverviewCardsProps) {
  return (
    <div className={styles.gridTwoColumns}>
      <div className={styles.infoCard}>
        <div className={styles.infoTitle}>Identifiers</div>
        <div className={styles.infoValue}>
          <div className={styles.badgeRow}>
            <span className={`${styles.badge} ${styles.statusBadge}`}>{detail.status || 'Unknown'}</span>
            {detail.aiEnhancement && <span className={styles.badge}>AI Enhancement</span>}
            {detail.errorMessage && <span className={`${styles.badge} ${styles.alertBadge}`}>Error Recorded</span>}
          </div>
        </div>
        <div className={styles.infoValue} style={{ marginTop: '0.75rem' }}>
          <div className={styles.cellRow}>
            <span className={styles.mutedText}>Log ID</span>
            <CopyButton value={detail.id} label="Copy" />
          </div>
          <div className={styles.monoLine}>{detail.id}</div>
        </div>
        <div className={styles.infoValue} style={{ marginTop: '0.75rem' }}>
          <div className={styles.cellRow}>
            <span className={styles.mutedText}>Conversation ID</span>
            <CopyButton value={detail.conversationId} label="Copy" />
          </div>
          <div className={styles.monoLine}>{detail.conversationId}</div>
        </div>
        <div className={styles.infoValue} style={{ marginTop: '0.75rem' }}>
          <div className={styles.cellRow}>
            <span className={styles.mutedText}>Created</span>
            {renderValue(new Date(detail.createdAt).toLocaleString())}
          </div>
          <div className={styles.cellRow}>
            <span className={styles.mutedText}>Updated</span>
            {renderValue(new Date(detail.updatedAt).toLocaleString())}
          </div>
        </div>
      </div>

      <div className={styles.infoCard}>
        <div className={styles.infoTitle}>Request Context</div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Mode</span>
          {renderValue(detail.mode)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Tone</span>
          {renderValue(detail.tone)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Granularity</span>
          {renderValue(detail.granularity)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Industry</span>
          {renderValue(detail.industry)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Reporting Window</span>
          {renderValue(`${detail.startDate} → ${detail.endDate}`)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Description</span>
          {renderValue(detail.description)}
        </div>
      </div>

      <div className={styles.infoCard}>
        <div className={styles.infoTitle}>Associations</div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Organization</span>
          {renderValue(detail.organizationId)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>User</span>
          {renderValue(detail.userId)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Upload</span>
          {renderValue(detail.uploadId)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Summary</span>
          {detail.reportRef ? (
            <Link href={`/dashboard/summary/view?summaryId=${detail.reportRef.summaryId}`} className={styles.summaryLink}>
              View Summary #{detail.reportRef.summaryId}
            </Link>
          ) : (
            <span className={styles.mutedText}>Not linked</span>
          )}
        </div>
      </div>

      <div className={styles.infoCard}>
        <div className={styles.infoTitle}>Status & Diagnostics</div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>AI Enhancement</span>
          {renderBoolean(detail.aiEnhancement)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Duration</span>
          {renderValue(`${detail.durationMs} ms`)}
        </div>
        <div className={styles.cellRow}>
          <span className={styles.mutedText}>Error</span>
          {detail.errorMessage ? (
            <span className={styles.alertText}>{detail.errorMessage}</span>
          ) : (
            <span className={styles.mutedText}>No error recorded</span>
          )}
        </div>
      </div>
    </div>
  );
}
