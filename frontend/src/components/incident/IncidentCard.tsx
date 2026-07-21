import { useNavigate } from 'react-router-dom';
import { Incident } from '../../types';
import SeverityBadge from './SeverityBadge';
import StatusBadge from './StatusBadge';

function timeAgo(dateStr: string): string {
  const diff = Date.now() - new Date(dateStr).getTime();
  const mins = Math.floor(diff / 60000);
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.floor(mins / 60);
  if (hrs < 24) return `${hrs}h ago`;
  return `${Math.floor(hrs / 24)}d ago`;
}

const severityBorder: Record<string, string> = {
  SEV1: 'border-l-red-500', SEV2: 'border-l-orange-500',
  SEV3: 'border-l-yellow-500', SEV4: 'border-l-blue-500',
};

export default function IncidentCard({ incident }: { incident: Incident }) {
  const navigate = useNavigate();
  return (
    <div
      onClick={() => navigate(`/incidents/${incident.id}`)}
      className={`glass-panel-hover p-5 cursor-pointer border-l-4 ${severityBorder[incident.severity] || 'border-l-gray-500'} animate-fade-in`}
    >
      <div className="flex items-start justify-between mb-3">
        <h3 className="text-base font-semibold text-white leading-tight pr-4">{incident.title}</h3>
        <SeverityBadge severity={incident.severity} />
      </div>
      <div className="flex items-center gap-3 mb-3">
        <StatusBadge status={incident.status} />
        <span className="text-xs text-gray-400 mono bg-white/5 px-2 py-0.5 rounded">{incident.serviceTag}</span>
      </div>
      <div className="flex items-center justify-between text-xs text-gray-500">
        <span className="mono">{timeAgo(incident.declaredAt)}</span>
        {incident.status !== 'RESOLVED' && (
          <span className="flex items-center gap-1.5">
            <span className="w-2 h-2 rounded-full bg-red-400 animate-pulse" />
            Active
          </span>
        )}
      </div>
    </div>
  );
}
