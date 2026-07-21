import { useState } from 'react';
import { useRagStream } from '../../hooks/useRagStream';
import CitationChip from './CitationChip';
import StreamingAnswer from './StreamingAnswer';

interface Props {
  teamId: string;
  incidentId?: string;
}

export default function CopilotPanel({ teamId, incidentId }: Props) {
  const [query, setQuery] = useState('');
  const { answer, citations, isStreaming, error, query: sendQuery } = useRagStream();

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!query.trim() || isStreaming) return;
    sendQuery(query.trim(), teamId, incidentId);
  };

  return (
    <div className="glass-panel flex flex-col h-full">
      {/* Header */}
      <div className="p-4 border-b border-white/[0.06]">
        <div className="flex items-center gap-2">
          <span className="text-lg">✦</span>
          <h3 className="font-semibold text-white">AI Copilot</h3>
          <span className="text-[10px] text-cyan-400/60 bg-cyan-500/10 px-2 py-0.5 rounded-full uppercase tracking-wider">
            RAG-Powered
          </span>
        </div>
        <p className="text-xs text-gray-500 mt-1">Ask questions grounded in your team's runbooks & postmortems</p>
      </div>

      {/* Answer area */}
      <div className="flex-1 overflow-y-auto p-4">
        {answer && <StreamingAnswer text={answer} isStreaming={isStreaming} />}
        {error && (
          <div className="p-3 rounded-xl bg-red-500/10 border border-red-500/20 text-sm text-red-300">{error}</div>
        )}
        {citations.length > 0 && (
          <div className="mt-4">
            <p className="text-xs text-gray-500 uppercase tracking-wider mb-2">Sources</p>
            <div className="flex flex-wrap gap-2">
              {citations.map((c, i) => <CitationChip key={i} citation={c} />)}
            </div>
          </div>
        )}
        {!answer && !error && !isStreaming && (
          <div className="flex flex-col items-center justify-center h-full text-center opacity-40">
            <span className="text-4xl mb-3">✦</span>
            <p className="text-sm text-gray-400">Ask the copilot about past incidents,<br />runbooks, or troubleshooting steps</p>
          </div>
        )}
      </div>

      {/* Query input */}
      <form onSubmit={handleSubmit} className="p-4 border-t border-white/[0.06]">
        <div className="flex gap-2">
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Ask the copilot..."
            className="input-dark flex-1 text-sm"
            disabled={isStreaming}
          />
          <button type="submit" disabled={isStreaming || !query.trim()} className="btn-primary px-4 disabled:opacity-30">
            {isStreaming ? '...' : '→'}
          </button>
        </div>
      </form>
    </div>
  );
}
