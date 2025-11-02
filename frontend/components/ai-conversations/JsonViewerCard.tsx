import { useMemo, useState } from 'react';
import styles from '../../styles/ai/conversations/detail.module.css';

interface JsonViewerCardProps {
  title: string;
  data: unknown;
  defaultCollapsed?: boolean;
  fileName: string;
}

const formatJson = (value: unknown): string => {
  try {
    return JSON.stringify(value, null, 2);
  } catch (error) {
    return String(value);
  }
};

const downloadJson = (content: string, fileName: string) => {
  const blob = new Blob([content], { type: 'application/json' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
};

export default function JsonViewerCard({ title, data, defaultCollapsed = false, fileName }: JsonViewerCardProps) {
  const [collapsed, setCollapsed] = useState(defaultCollapsed);
  const jsonText = useMemo(() => formatJson(data), [data]);

  const handleCopy = () => {
    navigator.clipboard
      .writeText(jsonText)
      .catch((error) => console.error('Failed to copy JSON payload', error));
  };

  const handleDownload = () => {
    downloadJson(jsonText, fileName);
  };

  return (
    <div className={styles.jsonCard}>
      <div className={styles.jsonHeader}>
        <div className={styles.jsonTitle}>{title}</div>
        <div className={styles.jsonActions}>
          <button type="button" className={styles.jsonButton} onClick={handleCopy}>
            Copy JSON
          </button>
          <button type="button" className={styles.jsonButton} onClick={handleDownload}>
            Download JSON
          </button>
          <button
            type="button"
            className={styles.jsonButton}
            onClick={() => setCollapsed((prev) => !prev)}
          >
            {collapsed ? 'Expand' : 'Collapse'}
          </button>
        </div>
      </div>
      <div className={`${styles.jsonBody} ${collapsed ? styles.jsonCollapsed : ''}`}>
        <pre>{jsonText}</pre>
      </div>
    </div>
  );
}
