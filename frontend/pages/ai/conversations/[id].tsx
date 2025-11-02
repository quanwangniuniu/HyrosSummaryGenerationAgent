import Link from 'next/link';
import { useRouter } from 'next/router';
import { useEffect, useMemo, useState } from 'react';
import AppLayout from '../../../components/AppLayout';
import ConversationOverviewCards from '../../../components/ai-conversations/ConversationOverviewCards';
import JsonViewerCard from '../../../components/ai-conversations/JsonViewerCard';
import layoutStyles from '../../../styles/ai/conversations/detail.module.css';
import { fetchConversation } from '../../../api/ai-conversations';
import { AIConversationDetail } from '../../../types/ai-conversation';

export default function ConversationDetailPage() {
  const router = useRouter();
  const { id } = router.query;
  const [detail, setDetail] = useState<AIConversationDetail>();
  const [isLoading, setIsLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string>();

  const conversationId = useMemo(() => {
    if (!id) {
      return undefined;
    }
    return Array.isArray(id) ? id[0] : id;
  }, [id]);

  useEffect(() => {
    if (!conversationId) {
      return;
    }

    setIsLoading(true);
    setErrorMessage(undefined);

    fetchConversation(conversationId)
      .then((response) => {
        setDetail(response);
      })
      .catch((error) => {
        setErrorMessage(error.message || 'Failed to load conversation detail.');
        setDetail(undefined);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [conversationId]);

  return (
    <AppLayout title="AI Conversation Detail">
      <div className={layoutStyles.pageContainer}>
        <header className={layoutStyles.header}>
          <div className={layoutStyles.headerContent}>
            <div className={layoutStyles.breadcrumbRow}>
              <Link href="/ai/conversations" className={layoutStyles.backButton}>
                ← Back to Conversations
              </Link>
            </div>
            <div className={layoutStyles.headerTitle}>
              <h1>Conversation Detail</h1>
              {detail && (
                <span className={`${layoutStyles.badge} ${layoutStyles.statusBadge}`}>
                  {detail.status || 'Unknown'}
                </span>
              )}
            </div>
            {detail && (
              <p>Log UUID: {detail.id}</p>
            )}
          </div>
        </header>

        <main className={layoutStyles.content}>
          {isLoading && (
            <div className={layoutStyles.section}>
              <p>Loading conversation...</p>
            </div>
          )}

          {errorMessage && !isLoading && (
            <div className={layoutStyles.section}>
              <p className={layoutStyles.alertText}>{errorMessage}</p>
            </div>
          )}

          {!isLoading && detail && (
            <>
              <section className={layoutStyles.section}>
                <div className={layoutStyles.sectionHeader}>
                  <div className={layoutStyles.sectionTitle}>Overview</div>
                </div>
                <ConversationOverviewCards detail={detail} />
              </section>

              <section className={layoutStyles.section}>
                <div className={layoutStyles.sectionHeader}>
                  <div className={layoutStyles.sectionTitle}>Usage & Cost</div>
                </div>
                <div className={layoutStyles.gridTwoColumns}>
                  <div className={layoutStyles.infoCard}>
                    <div className={layoutStyles.infoTitle}>Total Tokens</div>
                    <div className={layoutStyles.infoValue}>{detail.usage.totalTokens}</div>
                  </div>
                  <div className={layoutStyles.infoCard}>
                    <div className={layoutStyles.infoTitle}>Price (USD)</div>
                    <div className={layoutStyles.infoValue}>{detail.usage.totalPriceUsd}</div>
                  </div>
                  <div className={layoutStyles.infoCard}>
                    <div className={layoutStyles.infoTitle}>Price (AUD)</div>
                    <div className={layoutStyles.infoValue}>{detail.usage.totalPriceAud}</div>
                  </div>
                  <div className={layoutStyles.infoCard}>
                    <div className={layoutStyles.infoTitle}>Duration</div>
                    <div className={layoutStyles.infoValue}>{detail.durationMs} ms</div>
                  </div>
                </div>
              </section>

              <section className={layoutStyles.section}>
                <div className={layoutStyles.sectionHeader}>
                  <div className={layoutStyles.sectionTitle}>JSON Payloads</div>
                </div>
                <div className={layoutStyles.gridTwoColumns}>
                  <JsonViewerCard
                    title="Request Payload"
                    data={detail.requestPayload}
                    fileName={`conversation_${detail.id}_request.json`}
                  />
                  <JsonViewerCard
                    title="Response Payload"
                    data={detail.responsePayload}
                    fileName={`conversation_${detail.id}_response.json`}
                  />
                </div>
                <div style={{ marginTop: '1.5rem' }}>
                  <JsonViewerCard
                    title="Raw Events"
                    data={detail.rawEvents}
                    defaultCollapsed
                    fileName={`conversation_${detail.id}_events.json`}
                  />
                </div>
              </section>
            </>
          )}
        </main>
      </div>
    </AppLayout>
  );
}
