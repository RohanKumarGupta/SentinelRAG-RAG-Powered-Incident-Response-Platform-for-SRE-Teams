import { RagCitation } from '../../types';

const typeIcons: Record<string, string> = {
  RUNBOOK: '📘', POSTMORTEM: '📄', SLACK_THREAD: '💬', GIT_COMMIT: '🔀', OTHER: '📎',
};

export default function CitationChip({ citation }: { citation: RagCitation }) {
  return (
    <div className="group relative inline-flex items-center gap-1.5 px-2.5 py-1.5 bg-cyan-500/10 border border-cyan-500/20 rounded-lg cursor-pointer hover:bg-cyan-500/20 transition-colors text-xs">
      <span>{typeIcons[citation.sourceType] || '📎'}</span>
      <span className="text-cyan-300 font-medium max-w-[120px] truncate">{citation.title}</span>
      <span className="text-cyan-400/40 mono text-[10px]">{(citation.similarityScore * 100).toFixed(0)}%</span>
      {/* Tooltip */}
      <div className="absolute bottom-full left-0 mb-2 w-64 p-3 glass-panel text-xs text-gray-300 opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none z-50">
        <p className="font-medium text-white mb-1">{citation.title}</p>
        <p className="text-gray-400 line-clamp-3">{citation.snippet}</p>
      </div>
    </div>
  );
}
