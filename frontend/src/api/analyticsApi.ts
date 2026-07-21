import { apiFetch, isDemoMode } from './client';
import { MttrData, KnowledgeGapData } from '../types';
import { mockGetMttr, mockGetKnowledgeGaps } from './mockData';

export const getMttr = async (teamId: string): Promise<MttrData> => {
  if (isDemoMode()) return mockGetMttr();
  return apiFetch<MttrData>(`/api/analytics/mttr?teamId=${teamId}`);
};

export const getKnowledgeGaps = async (teamId: string): Promise<KnowledgeGapData> => {
  if (isDemoMode()) return mockGetKnowledgeGaps();
  return apiFetch<KnowledgeGapData>(`/api/analytics/knowledge-gaps?teamId=${teamId}`);
};
