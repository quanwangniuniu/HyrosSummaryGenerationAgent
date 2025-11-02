import { FormEvent, useEffect, useMemo, useState } from 'react';
import styles from '../../styles/ai/conversations/filters.module.css';

export interface ConversationFiltersValue {
  conversationId: string;
  userId: string;
  summaryId: string;
  uploadId: string;
  mode: string;
  tone: string;
  granularity: string;
  status: string;
  dateFrom: string;
  dateTo: string;
}

interface ConversationFiltersProps {
  value: ConversationFiltersValue;
  onChange: (value: ConversationFiltersValue) => void;
  onSubmit: () => void;
  onReset: () => void;
}

const toneOptions = [
  { value: '', label: 'Any tone' },
  { value: 'professional', label: 'Professional' },
  { value: 'casual', label: 'Casual' },
  { value: 'technical', label: 'Technical' },
  { value: 'executive', label: 'Executive' },
];

const granularityOptions = [
  { value: '', label: 'Any granularity' },
  { value: 'summary', label: 'Summary' },
  { value: 'detailed', label: 'Detailed' },
  { value: 'comprehensive', label: 'Comprehensive' },
];

const statusOptions = [
  { value: '', label: 'Any status' },
  { value: 'success', label: 'Success' },
  { value: 'fallback', label: 'Fallback' },
  { value: 'error', label: 'Error' },
];

const modeOptions = [
  { value: '', label: 'Any mode' },
  { value: 'Default Summary', label: 'Default Summary' },
  { value: 'Metric-Specific', label: 'Metric-Specific' },
  { value: 'Comparative Analysis', label: 'Comparative Analysis' },
  { value: 'Forecasting & Trends', label: 'Forecasting & Trends' },
];

export default function ConversationFilters({ value, onChange, onSubmit, onReset }: ConversationFiltersProps) {
  const [localValue, setLocalValue] = useState(value);

  useEffect(() => {
    setLocalValue(value);
  }, [value]);

  const handleInputChange = (key: keyof ConversationFiltersValue, val: string) => {
    const updated = { ...localValue, [key]: val };
    setLocalValue(updated);
    onChange(updated);
  };

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit();
  };

  const resetDisabled = useMemo(() => {
    return Object.values(localValue).every((entry) => entry === '');
  }, [localValue]);

  return (
    <form className={styles.filtersContainer} onSubmit={handleSubmit}>
      <div className={styles.filtersHeader}>
        <div className={styles.filtersTitle}>Filters</div>
        <button
          type="button"
          className={styles.resetButton}
          onClick={onReset}
          disabled={resetDisabled}
        >
          Clear All
        </button>
      </div>

      <div className={styles.filtersGrid}>
        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>Conversation ID</label>
          <input
            type="text"
            value={localValue.conversationId}
            className={styles.filterInput}
            onChange={(event) => handleInputChange('conversationId', event.target.value)}
            placeholder="conversation-..."
          />
        </div>

        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>User ID</label>
          <input
            type="text"
            value={localValue.userId}
            className={styles.filterInput}
            onChange={(event) => handleInputChange('userId', event.target.value)}
            placeholder="Numeric user ID"
          />
        </div>

        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>Summary ID</label>
          <input
            type="text"
            value={localValue.summaryId}
            className={styles.filterInput}
            onChange={(event) => handleInputChange('summaryId', event.target.value)}
            placeholder="Summary ID"
          />
        </div>

        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>Upload ID</label>
          <input
            type="text"
            value={localValue.uploadId}
            className={styles.filterInput}
            onChange={(event) => handleInputChange('uploadId', event.target.value)}
            placeholder="Upload ID"
          />
        </div>

        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>Mode</label>
          <select
            value={localValue.mode}
            className={styles.filterSelect}
            onChange={(event) => handleInputChange('mode', event.target.value)}
          >
            {modeOptions.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>Tone</label>
          <select
            value={localValue.tone}
            className={styles.filterSelect}
            onChange={(event) => handleInputChange('tone', event.target.value)}
          >
            {toneOptions.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>Granularity</label>
          <select
            value={localValue.granularity}
            className={styles.filterSelect}
            onChange={(event) => handleInputChange('granularity', event.target.value)}
          >
            {granularityOptions.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>Status</label>
          <select
            value={localValue.status}
            className={styles.filterSelect}
            onChange={(event) => handleInputChange('status', event.target.value)}
          >
            {statusOptions.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>Date From</label>
          <input
            type="date"
            value={localValue.dateFrom}
            className={styles.filterInput}
            onChange={(event) => handleInputChange('dateFrom', event.target.value)}
          />
        </div>

        <div className={styles.filterGroup}>
          <label className={styles.filterLabel}>Date To</label>
          <input
            type="date"
            value={localValue.dateTo}
            className={styles.filterInput}
            onChange={(event) => handleInputChange('dateTo', event.target.value)}
          />
        </div>
      </div>

      <div className={styles.actionsRow}>
        <button type="submit" className={styles.applyButton}>
          Apply Filters
        </button>
      </div>
    </form>
  );
}
