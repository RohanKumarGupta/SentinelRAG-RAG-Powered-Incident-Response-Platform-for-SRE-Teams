import { apiFetch, isDemoMode } from './client';
import { Postmortem } from '../types';
import { mockGetPostmortem, mockApprovePostmortem } from './mockData';

export const getPostmortemByIncident = async (incidentId: string): Promise<Postmortem> => {
  if (isDemoMode()) {
    const pm = await mockGetPostmortem(incidentId);
    if (!pm) throw new Error('No postmortem found');
    return pm;
  }
  return apiFetch<Postmortem>(`/api/postmortems/incident/${incidentId}`);
};

export const updatePostmortem = async (id: string, data: Partial<Postmortem>): Promise<Postmortem> => {
  if (isDemoMode()) {
    // just return the data back in demo mode
    return { ...data, id } as Postmortem;
  }
  return apiFetch<Postmortem>(`/api/postmortems/${id}`, { method: 'PATCH', body: JSON.stringify(data) });
};

export const approvePostmortem = async (id: string): Promise<Postmortem> => {
  if (isDemoMode()) return mockApprovePostmortem(id);
  return apiFetch<Postmortem>(`/api/postmortems/${id}/approve`, { method: 'POST' });
};
