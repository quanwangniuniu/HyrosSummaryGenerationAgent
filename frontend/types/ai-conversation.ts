export interface ReportReference {
  summaryId: number;
  url: string;
}

export interface AIConversationListItem {
  id: string;
  conversationId: string;
  mode: string;
  tone: string;
  granularity: string;
  industry: string;
  startDate: string;
  endDate: string;
  description: string | null;
  descriptionRedacted: boolean;
  status: string | null;
  totalTokens: string;
  totalPriceUsd: string;
  totalPriceAud: string;
  durationMs: number;
  createdAt: string;
  reportRef: ReportReference | null;
}

export interface UsageSummary {
  totalTokens: string;
  totalPriceUsd: string;
  totalPriceAud: string;
}

export interface AIConversationDetail extends AIConversationListItem {
  organizationId: number;
  userId: number;
  summaryId: number | null;
  uploadId: number | null;
  aiEnhancement: boolean;
  errorMessage: string | null;
  updatedAt: string;
  requestPayload: unknown;
  responsePayload: unknown;
  rawEvents: unknown;
  usage: UsageSummary;
}

export interface PagedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  pageNumber: number;
  pageSize: number;
}

export interface ConversationQueryParams {
  page?: number;
  size?: number;
  sort?: string[];
  conversationId?: string;
  userId?: number;
  summaryId?: number;
  uploadId?: number;
  mode?: string;
  tone?: string;
  granularity?: string;
  status?: string;
  dateFrom?: string;
  dateTo?: string;
}
