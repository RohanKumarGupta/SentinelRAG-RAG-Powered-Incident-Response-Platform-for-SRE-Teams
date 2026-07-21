import { isDemoMode, getAccessToken, getBaseUrl } from './client';
import { RagCitation } from '../types';
import { mockStreamRag } from './mockData';

export function streamRagQuery(
  query: string,
  teamId: string,
  incidentId?: string
): {
  subscribe: (
    onToken: (token: string) => void,
    onCitations: (citations: RagCitation[]) => void,
    onDone: () => void,
    onError: (error: string) => void
  ) => () => void;
} {
  return {
    subscribe: (onToken, onCitations, onDone, onError) => {
      if (isDemoMode()) {
        return mockStreamRag(query, onToken, onCitations, onDone);
      }

      const controller = new AbortController();

      fetch(`${getBaseUrl()}/api/rag/query`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${getAccessToken()}`,
        },
        body: JSON.stringify({ query, teamId, incidentId }),
        signal: controller.signal,
      })
        .then(async (res) => {
          if (!res.ok) throw new Error(`HTTP ${res.status}`);
          const reader = res.body?.getReader();
          if (!reader) throw new Error('No reader');

          const decoder = new TextDecoder();
          let buffer = '';

          while (true) {
            const { done, value } = await reader.read();
            if (done) break;

            buffer += decoder.decode(value, { stream: true });
            const lines = buffer.split('\n\n');
            buffer = lines.pop() || '';

            for (const chunk of lines) {
              const eventMatch = chunk.match(/event: (\w+)/);
              const dataMatch = chunk.match(/data: ([\s\S]*)/);
              if (!eventMatch || !dataMatch) continue;

              const event = eventMatch[1];
              const data = dataMatch[1];

              if (event === 'token') onToken(data);
              else if (event === 'citations') {
                try { onCitations(JSON.parse(data)); } catch { onCitations([]); }
              }
              else if (event === 'done') onDone();
              else if (event === 'error') onError(data);
            }
          }
          onDone();
        })
        .catch((e) => {
          if (e.name !== 'AbortError') onError(e.message);
        });

      return () => controller.abort();
    },
  };
}
