import { useState, useCallback, useRef } from 'react';
import { RagCitation } from '../types';
import { streamRagQuery } from '../api/ragApi';

export function useRagStream() {
  const [answer, setAnswer] = useState('');
  const [citations, setCitations] = useState<RagCitation[]>([]);
  const [isStreaming, setIsStreaming] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const cancelRef = useRef<(() => void) | null>(null);

  const query = useCallback((queryText: string, teamId: string, incidentId?: string) => {
    setAnswer('');
    setCitations([]);
    setError(null);
    setIsStreaming(true);

    const stream = streamRagQuery(queryText, teamId, incidentId);
    const cancel = stream.subscribe(
      (token) => setAnswer((prev) => prev + token),
      (cits) => setCitations(cits),
      () => setIsStreaming(false),
      (err) => { setError(err); setIsStreaming(false); }
    );
    cancelRef.current = cancel;
  }, []);

  const cancel = useCallback(() => {
    cancelRef.current?.();
    setIsStreaming(false);
  }, []);

  return { answer, citations, isStreaming, error, query, cancel };
}
