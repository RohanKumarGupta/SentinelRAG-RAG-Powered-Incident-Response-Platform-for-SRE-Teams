import { IncidentStatus } from '../../types';

const statusStyles: Record<IncidentStatus, string> = {
  DECLARED: 'bg-red-500/15 text-red-300 border-red-500/30',
  INVESTIGATING: 'bg-amber-500/15 text-amber-300 border-amber-500/30',
  MITIGATED: 'bg-cyan-500/15 text-cyan-300 border-cyan-500/30',
  RESOLVED: 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30',
};

export default function StatusBadge({ status }: { status: IncidentStatus }) {
  return (
    <span className={`px-2.5 py-1 text-xs font-semibold mono rounded-lg border ${statusStyles[status]}`}>
      {status === 'DECLARED' && <span className="inline-block w-1.5 h-1.5 rounded-full bg-red-400 mr-1.5 animate-pulse" />}
      {status === 'INVESTIGATING' && <span className="inline-block w-1.5 h-1.5 rounded-full bg-amber-400 mr-1.5 animate-pulse" />}
      {status}
    </span>
  );
}
