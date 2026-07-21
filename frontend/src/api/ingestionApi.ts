import { apiFetch, apiFormFetch, isDemoMode } from './client';
import { SourceDocument } from '../types';
import { mockGetDocuments, mockUploadDocument } from './mockData';

export const uploadDocument = async (file: File, title: string, sourceType: string): Promise<SourceDocument> => {
  if (isDemoMode()) return mockUploadDocument(title, sourceType);
  const formData = new FormData();
  formData.append('file', file);
  formData.append('title', title);
  formData.append('sourceType', sourceType);
  return apiFormFetch<SourceDocument>('/api/ingestion/documents', formData);
};

export const getDocuments = async (teamId: string): Promise<SourceDocument[]> => {
  if (isDemoMode()) return mockGetDocuments();
  return apiFetch<SourceDocument[]>(`/api/ingestion/documents?teamId=${teamId}`);
};
