import { apiRequest } from '../utils/api';
import {
  AIConversationDetail,
  AIConversationListItem,
  ConversationQueryParams,
  PagedResponse,
} from '../types/ai-conversation';

const buildQueryString = (params: ConversationQueryParams): string => {
  const searchParams = new URLSearchParams();

  if (typeof params.page === 'number') {
    searchParams.append('page', params.page.toString());
  }

  if (typeof params.size === 'number') {
    searchParams.append('size', params.size.toString());
  }

  if (params.sort && params.sort.length > 0) {
    params.sort.forEach((value) => {
      searchParams.append('sort', value);
    });
  }

  if (params.conversationId) {
    searchParams.append('conversationId', params.conversationId);
  }

  if (typeof params.userId === 'number') {
    searchParams.append('userId', params.userId.toString());
  }

  if (typeof params.summaryId === 'number') {
    searchParams.append('summaryId', params.summaryId.toString());
  }

  if (typeof params.uploadId === 'number') {
    searchParams.append('uploadId', params.uploadId.toString());
  }

  if (params.mode) {
    searchParams.append('mode', params.mode);
  }

  if (params.tone) {
    searchParams.append('tone', params.tone);
  }

  if (params.granularity) {
    searchParams.append('granularity', params.granularity);
  }

  if (params.status) {
    searchParams.append('status', params.status);
  }

  if (params.dateFrom) {
    searchParams.append('dateFrom', params.dateFrom);
  }

  if (params.dateTo) {
    searchParams.append('dateTo', params.dateTo);
  }

  const queryString = searchParams.toString();
  return queryString ? `?${queryString}` : '';
};

export const fetchConversations = async (
  params: ConversationQueryParams,
): Promise<PagedResponse<AIConversationListItem>> => {
  const query = buildQueryString(params);
  const response = await apiRequest(`/ai/conversations${query}`);

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || 'Failed to load AI conversations');
  }

  return response.json();
};

export const fetchConversation = async (id: string): Promise<AIConversationDetail> => {
  const response = await apiRequest(`/ai/conversations/${id}`);

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || 'Failed to load AI conversation detail');
  }

  return response.json();
};

export const fetchLatestConversationForSummary = async (
  summaryId: number | string,
): Promise<AIConversationListItem | null> => {
  const searchParams = new URLSearchParams();
  searchParams.append('summaryId', String(summaryId));
  searchParams.append('size', '1');
  searchParams.append('page', '0');
  searchParams.append('sort', 'createdAt,desc');

  const response = await apiRequest(`/ai/conversations?${searchParams.toString()}`);

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || 'Failed to load latest AI conversation');
  }

  const payload: PagedResponse<AIConversationListItem> = await response.json();
  if (!payload.content || payload.content.length === 0) {
    return null;
  }

  return payload.content[0] || null;
};
