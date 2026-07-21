export interface User {
  userId: string;
  email: string;
  fullName: string;
  role: string;
  teamId: string;
  teamName: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  userId: string;
  email: string;
  fullName: string;
  role: string;
  teamId: string;
  teamName: string;
}

export type IncidentSeverity = 'SEV1' | 'SEV2' | 'SEV3' | 'SEV4';
export type IncidentStatus = 'DECLARED' | 'INVESTIGATING' | 'MITIGATED' | 'RESOLVED';

export interface Incident {
  id: string;
  teamId: string;
  title: string;
  description?: string;
  severity: IncidentSeverity;
  status: IncidentStatus;
  serviceTag: string;
  declaredBy?: string;
  declaredAt: string;
  resolvedAt?: string;
  timelineEvents?: TimelineEvent[];
}

export interface TimelineEvent {
  id: string;
  incidentId: string;
  authorId?: string;
  authorName?: string;
  content: string;
  eventType: string;
  createdAt: string;
}

export interface WarRoomMessage {
  id: string;
  incidentId: string;
  senderId?: string;
  senderName: string;
  content: string;
  messageType: string;
  createdAt: string;
  type?: string; // 'message' | 'history' | 'system'
}

export interface SourceDocument {
  id: string;
  teamId: string;
  title: string;
  sourceType: string;
  originalFilename?: string;
  status: string;
  chunkCount: number;
  createdAt: string;
}

export interface RagCitation {
  documentId: string;
  title: string;
  sourceType: string;
  snippet: string;
  similarityScore: number;
}

export interface Postmortem {
  id: string;
  incidentId: string;
  teamId: string;
  incidentTitle: string;
  summary: string;
  timelineSummary: string;
  rootCause: string;
  contributingFactors: string;
  actionItems: string;
  lessonsLearned: string;
  status: string;
  generatedBy: string;
  approvedBy?: string;
  approvedAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface MttrData {
  teamId: string;
  overallMttrMinutes: number;
  byService: ServiceMttr[];
}

export interface ServiceMttr {
  serviceTag: string;
  mttrMinutes: number;
  incidentCount: number;
}

export interface GapEntry {
  serviceTag: string;
  incidentCount: number;
  documentCount: number;
  gapScore: number;
}

export interface KnowledgeGapData {
  teamId: string;
  gaps: GapEntry[];
}
