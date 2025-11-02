import { useCallback, useEffect, useMemo, useState } from 'react';
import { useRouter } from 'next/router';
import AppLayout from '../../../components/AppLayout';
import ConversationFilters, {
  ConversationFiltersValue,
} from '../../../components/ai-conversations/ConversationFilters';
import ConversationTable from '../../../components/ai-conversations/ConversationTable';
import layoutStyles from '../../../styles/ai/conversations/layout.module.css';
import { fetchConversations } from '../../../api/ai-conversations';
import {
  AIConversationListItem,
  ConversationQueryParams,
  PagedResponse,
} from '../../../types/ai-conversation';

const defaultFilters: ConversationFiltersValue = {
  conversationId: '',
  userId: '',
  summaryId: '',
  uploadId: '',
  mode: '',
  tone: '',
  granularity: '',
  status: '',
  dateFrom: '',
  dateTo: '',
};

const parseNumberParam = (value: string | string[] | undefined): number | undefined => {
  if (!value) {
    return undefined;
  }
  const parsed = Number(Array.isArray(value) ? value[0] : value);
  return Number.isNaN(parsed) ? undefined : parsed;
};

const parseStringParam = (value: string | string[] | undefined): string => {
  if (!value) {
    return '';
  }
  return Array.isArray(value) ? value[0] : value;
};

export default function ConversationsListPage() {
  const router = useRouter();
  const [filters, setFilters] = useState<ConversationFiltersValue>(defaultFilters);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [data, setData] = useState<PagedResponse<AIConversationListItem>>();
  const [isLoading, setIsLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string>();

  const queryReady = useMemo(() => router.isReady, [router.isReady]);

  const applyQueryParams = useCallback(() => {
    if (!router.isReady) {
      return;
    }

    const { query } = router;
    const nextFilters: ConversationFiltersValue = {
      conversationId: parseStringParam(query.conversationId),
      userId: parseStringParam(query.userId),
      summaryId: parseStringParam(query.summaryId),
      uploadId: parseStringParam(query.uploadId),
      mode: parseStringParam(query.mode),
      tone: parseStringParam(query.tone),
      granularity: parseStringParam(query.granularity),
      status: parseStringParam(query.status),
      dateFrom: parseStringParam(query.dateFrom),
      dateTo: parseStringParam(query.dateTo),
    };

    setFilters(nextFilters);

    const nextPage = parseNumberParam(query.page);
    const nextSize = parseNumberParam(query.size);

    setPage(typeof nextPage === 'number' ? nextPage : 0);
    setSize(typeof nextSize === 'number' ? nextSize : 20);
  }, [router]);

  useEffect(() => {
    applyQueryParams();
  }, [applyQueryParams]);

  const buildQueryParams = useCallback(
    (params?: { resetPage?: boolean; pageOverride?: number; sizeOverride?: number }) => {
      const searchParams: Record<string, string> = {};

      Object.entries(filters).forEach(([key, value]) => {
        if (value && value.trim().length > 0) {
          searchParams[key] = value;
        }
      });

      const nextPage = typeof params?.pageOverride === 'number'
        ? params.pageOverride
        : params?.resetPage
        ? 0
        : page;
      const nextSize = typeof params?.sizeOverride === 'number' ? params.sizeOverride : size;

      if (nextPage > 0) {
        searchParams.page = String(nextPage);
      }
      if (nextSize !== 20) {
        searchParams.size = String(nextSize);
      }

      router.push({ pathname: '/ai/conversations', query: searchParams }, undefined, {
        shallow: true,
      });
    },
    [filters, page, router, size],
  );

  useEffect(() => {
    if (!queryReady) {
      return;
    }

    const params: ConversationQueryParams = {
      page,
      size,
    };

    Object.entries(filters).forEach(([key, value]) => {
      if (value && value.trim().length > 0) {
        if (key === 'userId' || key === 'summaryId' || key === 'uploadId') {
          const numericValue = Number(value);
          if (!Number.isNaN(numericValue)) {
            (params as any)[key] = numericValue;
          }
        } else {
          (params as any)[key] = value;
        }
      }
    });

    setIsLoading(true);
    setErrorMessage(undefined);

    fetchConversations(params)
      .then((response) => {
        setData(response);
      })
      .catch((error) => {
        setErrorMessage(error.message || 'Failed to load conversations.');
        setData(undefined);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [filters, page, size, queryReady]);

  const handleFilterChange = (next: ConversationFiltersValue) => {
    setFilters(next);
  };

  const handleFilterSubmit = () => {
    setPage(0);
    buildQueryParams({ resetPage: true, pageOverride: 0 });
  };

  const handleFilterReset = () => {
    setFilters(defaultFilters);
    setPage(0);
    setSize(20);
    router.push({ pathname: '/ai/conversations' }, undefined, { shallow: true });
  };

  const handlePageChange = (nextPage: number) => {
    setPage(nextPage);
    buildQueryParams({ pageOverride: nextPage });
  };

  const handlePageSizeChange = (nextSize: number) => {
    setSize(nextSize);
    setPage(0);
    buildQueryParams({ pageOverride: 0, sizeOverride: nextSize });
  };

  const conversations = data?.content ?? [];
  const totalElements = data?.totalElements ?? 0;
  const totalPages = data?.totalPages ?? 0;

  return (
    <AppLayout title="AI Conversations">
      <div className={layoutStyles.pageContainer}>
        <header className={layoutStyles.header}>
          <div className={layoutStyles.headerContent}>
            <div className={layoutStyles.headerInfo}>
              <h1>AI Conversations Audit</h1>
              <p>Review Dify conversation logs, usage metrics, and linked summaries.</p>
            </div>
          </div>
        </header>

        <main className={layoutStyles.content}>
          <ConversationFilters
            value={filters}
            onChange={handleFilterChange}
            onSubmit={handleFilterSubmit}
            onReset={handleFilterReset}
          />

          <ConversationTable
            data={conversations}
            isLoading={isLoading}
            errorMessage={errorMessage}
            page={page}
            size={size}
            totalElements={totalElements}
            totalPages={totalPages}
            onChangePage={handlePageChange}
            onChangeSize={handlePageSizeChange}
          />
        </main>
      </div>
    </AppLayout>
  );
}
