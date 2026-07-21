import { apiFetch, isDemoMode } from './client';
import { Incident, TimelineEvent } from '../types';
import { mockGetIncidents, mockGetIncident, mockCreateIncident, mockUpdateStatus } from './mockData';

export const getIncidents = async (teamId?: string, status?: string): Promise<Incident[]> => {
  if (isDemoMode()) return mockGetIncidents();
  const params = new URLSearchParams();
  if (teamId) params.set('teamId', teamId);
  if (status) params.set('status', status);
  return apiFetch<Incident[]>(`/api/incidents?${params}`);
};

export const getIncident = async (id: string): Promise<Incident> => {
  if (isDemoMode()) return mockGetIncident(id);
  return apiFetch<Incident>(`/api/incidents/${id}`);
};

export const createIncident = async (data: { title: string; description?: string; severity: string; serviceTag: string }): Promise<Incident> => {
  if (isDemoMode()) return mockCreateIncident(data);
  return apiFetch<Incident>('/api/incidents', { method: 'POST', body: JSON.stringify(data) });
};

export const updateIncidentStatus = async (id: string, status: string): Promise<Incident> => {
  if (isDemoMode()) return mockUpdateStatus(id, status);
  return apiFetch<Incident>(`/api/incidents/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) });
};

export const addTimelineEvent = (id: string, content: string, eventType = 'UPDATE') =>
  apiFetch<TimelineEvent>(`/api/incidents/${id}/timeline`, { method: 'POST', body: JSON.stringify({ content, eventType }) });
