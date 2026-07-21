import { IncidentSeverity } from '../../types';

const severityStyles: Record<IncidentSeverity, string> = {
  SEV1: 'bg-red-500/20 text-red-300 border-red-500/30 animate-pulse',
  SEV2: 'bg-orange-500/20 text-orange-300 border-orange-500/30',
  SEV3: 'bg-yellow-500/20 text-yellow-300 border-yellow-500/30',
  SEV4: 'bg-blue-500/20 text-blue-300 border-blue-500/30',
};

export default function SeverityBadge({ severity }: { severity: IncidentSeverity }) {
  return (
    <span className={`px-2 py-0.5 text-xs font-bold mono rounded-md border ${severityStyles[severity] || severityStyles.SEV4}`}>
      {severity}
    </span>
  );
}
