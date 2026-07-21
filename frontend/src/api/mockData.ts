import { Incident, Postmortem, SourceDocument, MttrData, KnowledgeGapData, AuthResponse, WarRoomMessage } from '../types';

// ── Simulated latency ──
const delay = (ms: number) => new Promise(r => setTimeout(r, ms));

// ── Demo user ──
const DEMO_USER = {
  userId: 'u-001',
  email: 'demo@sentinelrag.io',
  fullName: 'Jane Doe',
  role: 'ADMIN',
  teamId: 't-001',
  teamName: 'Platform Engineering',
};

let accessTokenCounter = 1;

export function mockLogin(_email: string, _password: string): AuthResponse {
  return {
    accessToken: `mock-access-${accessTokenCounter++}`,
    refreshToken: `mock-refresh-${accessTokenCounter}`,
    ...DEMO_USER,
  };
}

export function mockRegister(email: string, _password: string, fullName: string): AuthResponse {
  return {
    accessToken: `mock-access-${accessTokenCounter++}`,
    refreshToken: `mock-refresh-${accessTokenCounter}`,
    userId: 'u-' + Math.random().toString(36).slice(2, 8),
    email,
    fullName,
    role: 'RESPONDER',
    teamId: 't-001',
    teamName: 'Platform Engineering',
  };
}

// ── Incidents ──
let incidentIdCounter = 7;
const mockIncidents: Incident[] = [
  {
    id: 'inc-001', teamId: 't-001', title: 'PostgreSQL primary node unresponsive',
    description: 'Primary database node stopped accepting connections. All write operations are failing.',
    severity: 'SEV1', status: 'INVESTIGATING', serviceTag: 'postgres-primary',
    declaredBy: 'u-001', declaredAt: new Date(Date.now() - 25 * 60000).toISOString(),
  },
  {
    id: 'inc-002', teamId: 't-001', title: 'API Gateway latency spike >5s',
    description: 'Gateway P99 latency exceeded 5 seconds affecting all downstream services.',
    severity: 'SEV2', status: 'DECLARED', serviceTag: 'api-gateway',
    declaredBy: 'u-001', declaredAt: new Date(Date.now() - 12 * 60000).toISOString(),
  },
  {
    id: 'inc-003', teamId: 't-001', title: 'Kafka consumer lag >100k on order-events',
    description: 'Consumer group order-processor has accumulated over 100k lag.',
    severity: 'SEV2', status: 'MITIGATED', serviceTag: 'kafka-cluster',
    declaredBy: 'u-001', declaredAt: new Date(Date.now() - 90 * 60000).toISOString(),
  },
  {
    id: 'inc-004', teamId: 't-001', title: 'Redis cache hit rate dropped to 12%',
    severity: 'SEV3', status: 'DECLARED', serviceTag: 'redis-cache',
    declaredBy: 'u-001', declaredAt: new Date(Date.now() - 45 * 60000).toISOString(),
  },
  {
    id: 'inc-005', teamId: 't-001', title: 'Auth service JWT validation failures',
    severity: 'SEV2', status: 'RESOLVED', serviceTag: 'auth-service',
    declaredBy: 'u-001', declaredAt: new Date(Date.now() - 3 * 3600000).toISOString(),
    resolvedAt: new Date(Date.now() - 2 * 3600000).toISOString(),
  },
  {
    id: 'inc-006', teamId: 't-001', title: 'CDN cache invalidation stuck for 2h',
    severity: 'SEV3', status: 'RESOLVED', serviceTag: 'cdn-edge',
    declaredBy: 'u-001', declaredAt: new Date(Date.now() - 8 * 3600000).toISOString(),
    resolvedAt: new Date(Date.now() - 6 * 3600000).toISOString(),
  },
];

export async function mockGetIncidents(): Promise<Incident[]> {
  await delay(300);
  return [...mockIncidents];
}

export async function mockGetIncident(id: string): Promise<Incident> {
  await delay(200);
  const inc = mockIncidents.find(i => i.id === id);
  if (!inc) throw new Error('Incident not found');
  return { ...inc };
}

export async function mockCreateIncident(data: { title: string; description?: string; severity: string; serviceTag: string }): Promise<Incident> {
  await delay(400);
  const newInc: Incident = {
    id: `inc-${String(incidentIdCounter++).padStart(3, '0')}`,
    teamId: 't-001',
    title: data.title,
    description: data.description,
    severity: data.severity as any,
    status: 'DECLARED',
    serviceTag: data.serviceTag,
    declaredBy: 'u-001',
    declaredAt: new Date().toISOString(),
  };
  mockIncidents.unshift(newInc);
  return newInc;
}

export async function mockUpdateStatus(id: string, status: string): Promise<Incident> {
  await delay(300);
  const inc = mockIncidents.find(i => i.id === id);
  if (!inc) throw new Error('Not found');
  inc.status = status as any;
  if (status === 'RESOLVED') inc.resolvedAt = new Date().toISOString();
  return { ...inc };
}

// ── War Room Messages ──
const warRoomHistory: Record<string, WarRoomMessage[]> = {
  'inc-001': [
    { id: 'msg-1', incidentId: 'inc-001', senderName: 'Jane Doe', content: 'Primary node health check failing. Initiating investigation.', messageType: 'CHAT', createdAt: new Date(Date.now() - 24 * 60000).toISOString(), type: 'message' },
    { id: 'msg-2', incidentId: 'inc-001', senderName: 'System', content: 'Incident escalated to SEV1', messageType: 'SYSTEM', createdAt: new Date(Date.now() - 23 * 60000).toISOString(), type: 'system' },
    { id: 'msg-3', incidentId: 'inc-001', senderName: 'Alex Kim', content: 'Running `pg_isready` — getting "no response". Checking replication lag on standby.', messageType: 'CHAT', createdAt: new Date(Date.now() - 20 * 60000).toISOString(), type: 'message' },
    { id: 'msg-4', incidentId: 'inc-001', senderName: 'Jane Doe', content: 'Disk usage on primary at 98%. Suspecting WAL accumulation.', messageType: 'CHAT', createdAt: new Date(Date.now() - 15 * 60000).toISOString(), type: 'message' },
    { id: 'msg-5', incidentId: 'inc-001', senderName: 'Alex Kim', content: 'Confirmed — pg_wal directory consuming 180GB. Archiver process is stuck.', messageType: 'CHAT', createdAt: new Date(Date.now() - 10 * 60000).toISOString(), type: 'message' },
  ],
  'inc-002': [
    { id: 'msg-6', incidentId: 'inc-002', senderName: 'Jane Doe', content: 'Gateway P99 latency at 5.2s. Checking upstream services.', messageType: 'CHAT', createdAt: new Date(Date.now() - 11 * 60000).toISOString(), type: 'message' },
    { id: 'msg-7', incidentId: 'inc-002', senderName: 'Sam Chen', content: 'Rate limiter Redis connection pool exhausted. Seeing timeouts in logs.', messageType: 'CHAT', createdAt: new Date(Date.now() - 8 * 60000).toISOString(), type: 'message' },
  ],
};

export function mockGetWarRoomMessages(incidentId: string): WarRoomMessage[] {
  return warRoomHistory[incidentId] || [];
}

export function mockAddWarRoomMessage(incidentId: string, content: string, senderName: string): WarRoomMessage {
  const msg: WarRoomMessage = {
    id: `msg-${Date.now()}`,
    incidentId,
    senderName,
    content,
    messageType: 'CHAT',
    createdAt: new Date().toISOString(),
    type: 'message',
  };
  if (!warRoomHistory[incidentId]) warRoomHistory[incidentId] = [];
  warRoomHistory[incidentId].push(msg);
  return msg;
}

// ── RAG Copilot ──
const ragResponses: Record<string, { answer: string; citations: any[] }> = {
  default: {
    answer: `Based on your team's documentation, here are the relevant findings:

**Root Cause Analysis Pattern**
From previous incidents with similar symptoms, the most common root causes were:
1. **Resource exhaustion** — disk, memory, or connection pool limits reached
2. **Configuration drift** — recent deployments changed timeout or pool size settings
3. **Upstream dependency failure** — cascading failures from dependent services

**Recommended Actions**
1. Check resource utilization (disk, memory, CPU) on affected nodes
2. Review recent deployments in the last 24 hours for config changes
3. Verify connection pool settings match expected load
4. Check if circuit breakers have tripped on dependent services

**From Runbook: "Database Emergency Response v3"**
> When the primary database becomes unresponsive, first check disk utilization. WAL accumulation is a common cause — verify the archiver process is running and the archive destination has space.

**From Postmortem: "2024-03 Database Outage"**
> Root cause was identified as WAL segment accumulation due to a failed archive command. Resolution involved manually clearing old WAL files and restarting the archiver.`,
    citations: [
      { documentId: 'doc-001', title: 'Database Emergency Response v3', sourceType: 'RUNBOOK', snippet: 'When the primary database becomes unresponsive, first check disk utilization. WAL accumulation is the #1 cause...', similarityScore: 0.94 },
      { documentId: 'doc-002', title: '2024-03 Database Outage Postmortem', sourceType: 'POSTMORTEM', snippet: 'Root cause: WAL segment accumulation due to failed archive_command. pg_wal grew to 200GB...', similarityScore: 0.89 },
      { documentId: 'doc-003', title: 'PostgreSQL Monitoring Runbook', sourceType: 'RUNBOOK', snippet: 'Alert when pg_wal exceeds 50GB. Check archive_status for .ready files accumulating...', similarityScore: 0.82 },
      { documentId: 'doc-004', title: 'Incident #847 Resolution Notes', sourceType: 'SLACK_THREAD', snippet: 'Fixed by running pg_archivecleanup and restarting the archiver process...', similarityScore: 0.76 },
    ],
  },
};

export function mockStreamRag(
  _query: string,
  onToken: (token: string) => void,
  onCitations: (citations: any[]) => void,
  onDone: () => void,
) {
  const { answer, citations } = ragResponses.default;
  let i = 0;
  const words = answer.split(/(?<=\s)/); // split keeping whitespace

  const interval = setInterval(() => {
    if (i < words.length) {
      onToken(words[i]);
      i++;
    } else {
      clearInterval(interval);
      onCitations(citations);
      onDone();
    }
  }, 30);

  return () => clearInterval(interval);
}

// ── Documents ──
const mockDocuments: SourceDocument[] = [
  { id: 'doc-001', teamId: 't-001', title: 'Database Emergency Response v3', sourceType: 'RUNBOOK', originalFilename: 'db-emergency-runbook.md', status: 'INDEXED', chunkCount: 24, createdAt: new Date(Date.now() - 30 * 86400000).toISOString() },
  { id: 'doc-002', teamId: 't-001', title: '2024-03 Database Outage Postmortem', sourceType: 'POSTMORTEM', originalFilename: '2024-03-db-outage.md', status: 'INDEXED', chunkCount: 18, createdAt: new Date(Date.now() - 90 * 86400000).toISOString() },
  { id: 'doc-003', teamId: 't-001', title: 'PostgreSQL Monitoring Runbook', sourceType: 'RUNBOOK', originalFilename: 'pg-monitoring.pdf', status: 'INDEXED', chunkCount: 31, createdAt: new Date(Date.now() - 60 * 86400000).toISOString() },
  { id: 'doc-004', teamId: 't-001', title: 'Kubernetes Scaling Playbook', sourceType: 'RUNBOOK', originalFilename: 'k8s-scaling.md', status: 'INDEXED', chunkCount: 42, createdAt: new Date(Date.now() - 15 * 86400000).toISOString() },
  { id: 'doc-005', teamId: 't-001', title: 'API Gateway Troubleshooting Guide', sourceType: 'RUNBOOK', originalFilename: 'gateway-troubleshooting.md', status: 'INDEXED', chunkCount: 19, createdAt: new Date(Date.now() - 7 * 86400000).toISOString() },
  { id: 'doc-006', teamId: 't-001', title: '2024-06 Kafka Lag Incident', sourceType: 'POSTMORTEM', originalFilename: 'kafka-lag-incident.md', status: 'PROCESSING', chunkCount: 0, createdAt: new Date(Date.now() - 2 * 86400000).toISOString() },
];

export async function mockGetDocuments(): Promise<SourceDocument[]> {
  await delay(300);
  return [...mockDocuments];
}

export async function mockUploadDocument(title: string, sourceType: string): Promise<SourceDocument> {
  await delay(800);
  const doc: SourceDocument = {
    id: `doc-${Date.now()}`,
    teamId: 't-001',
    title,
    sourceType,
    status: 'PROCESSING',
    chunkCount: 0,
    createdAt: new Date().toISOString(),
  };
  mockDocuments.unshift(doc);
  // Simulate processing completing after 3s
  setTimeout(() => { doc.status = 'INDEXED'; doc.chunkCount = Math.floor(Math.random() * 30) + 5; }, 3000);
  return doc;
}

// ── Analytics ──
export async function mockGetMttr(): Promise<MttrData> {
  await delay(300);
  return {
    teamId: 't-001',
    overallMttrMinutes: 47,
    byService: [
      { serviceTag: 'postgres-primary', mttrMinutes: 62, incidentCount: 8 },
      { serviceTag: 'api-gateway', mttrMinutes: 34, incidentCount: 12 },
      { serviceTag: 'kafka-cluster', mttrMinutes: 51, incidentCount: 5 },
      { serviceTag: 'redis-cache', mttrMinutes: 22, incidentCount: 9 },
      { serviceTag: 'auth-service', mttrMinutes: 28, incidentCount: 6 },
      { serviceTag: 'cdn-edge', mttrMinutes: 45, incidentCount: 3 },
      { serviceTag: 'payment-svc', mttrMinutes: 73, incidentCount: 4 },
    ],
  };
}

export async function mockGetKnowledgeGaps(): Promise<KnowledgeGapData> {
  await delay(300);
  return {
    teamId: 't-001',
    gaps: [
      { serviceTag: 'postgres-primary', incidentCount: 8, documentCount: 3, gapScore: 1.8 },
      { serviceTag: 'api-gateway', incidentCount: 12, documentCount: 2, gapScore: 4.2 },
      { serviceTag: 'kafka-cluster', incidentCount: 5, documentCount: 1, gapScore: 3.5 },
      { serviceTag: 'redis-cache', incidentCount: 9, documentCount: 1, gapScore: 5.8 },
      { serviceTag: 'auth-service', incidentCount: 6, documentCount: 4, gapScore: 0.7 },
      { serviceTag: 'cdn-edge', incidentCount: 3, documentCount: 0, gapScore: 7.0 },
      { serviceTag: 'payment-svc', incidentCount: 4, documentCount: 0, gapScore: 6.5 },
      { serviceTag: 'search-indexer', incidentCount: 2, documentCount: 3, gapScore: 0.3 },
    ],
  };
}

// ── Postmortem ──
const mockPostmortems: Record<string, Postmortem> = {
  'inc-005': {
    id: 'pm-001', incidentId: 'inc-005', teamId: 't-001',
    incidentTitle: 'Auth service JWT validation failures',
    summary: 'The auth service experienced widespread JWT validation failures for approximately 1 hour, affecting 34% of authenticated API requests. Root cause was a misconfigured key rotation schedule that invalidated active tokens prematurely.',
    timelineSummary: '14:02 UTC — First alerts for elevated 401 rates\n14:08 UTC — Incident declared as SEV2\n14:15 UTC — Identified JWT signing key mismatch between instances\n14:32 UTC — Hot-fix deployed to align key rotation window\n14:45 UTC — Error rates returned to baseline\n15:02 UTC — Incident resolved',
    rootCause: 'The JWT signing key rotation job was configured with a 15-minute overlap window, but the new deployment reduced this to 0 minutes. This caused tokens signed with the old key to be immediately rejected by instances that had already rotated.',
    contributingFactors: '1. No integration test covering key rotation overlap\n2. Key rotation config was hardcoded rather than externalized\n3. Canary deployment did not test authenticated endpoints',
    actionItems: '1. [P0] Externalize key rotation overlap window to config server\n2. [P1] Add integration test for JWT validation across key rotation boundary\n3. [P1] Include authenticated endpoint checks in canary pipeline\n4. [P2] Implement graceful key transition with dual-key validation',
    lessonsLearned: '1. Cryptographic configuration changes need explicit review even if they seem minor\n2. Canary deployments should exercise auth flows, not just health checks\n3. Zero-overlap key rotation is never safe in a distributed system',
    status: 'REVIEW', generatedBy: 'AI_RAG', createdAt: new Date(Date.now() - 2 * 3600000).toISOString(), updatedAt: new Date(Date.now() - 2 * 3600000).toISOString(),
  },
};

export async function mockGetPostmortem(incidentId: string): Promise<Postmortem | null> {
  await delay(300);
  return mockPostmortems[incidentId] || null;
}

export async function mockApprovePostmortem(id: string): Promise<Postmortem> {
  const pm = Object.values(mockPostmortems).find(p => p.id === id);
  if (!pm) throw new Error('Not found');
  pm.status = 'APPROVED';
  pm.approvedBy = 'u-001';
  pm.approvedAt = new Date().toISOString();
  return { ...pm };
}
