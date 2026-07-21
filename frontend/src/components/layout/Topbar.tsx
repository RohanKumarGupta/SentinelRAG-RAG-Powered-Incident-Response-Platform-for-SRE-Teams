import { useLocation, useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';

const pageTitles: Record<string, string> = {
  '/': 'Dashboard',
  '/knowledge-base': 'Knowledge Base',
  '/ingestion': 'Document Ingestion',
  '/analytics/gaps': 'Analytics & Knowledge Gaps',
};

export default function Topbar() {
  const location = useLocation();
  const navigate = useNavigate();
  const logout = useAuthStore((s) => s.logout);

  const title = pageTitles[location.pathname] ||
    (location.pathname.startsWith('/incidents/') ? 'War Room' :
     location.pathname.startsWith('/postmortems/') ? 'Postmortem Editor' : 'SentinelRAG');

  return (
    <header className="h-16 border-b border-white/[0.06] bg-black/20 backdrop-blur-sm flex items-center justify-between px-6 shrink-0">
      <div className="flex items-center gap-3">
        <h2 className="text-lg font-semibold text-white">{title}</h2>
        <div className="flex items-center gap-1.5 ml-4">
          <div className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
          <span className="text-xs text-gray-500 mono">SYSTEM ONLINE</span>
        </div>
      </div>
      <div className="flex items-center gap-4">
        <span className="text-xs text-gray-500 mono">
          {new Date().toLocaleTimeString('en-US', { hour12: false })}
        </span>
        <button
          onClick={() => { logout(); navigate('/login'); }}
          className="text-xs text-gray-400 hover:text-red-400 transition-colors px-3 py-1.5 rounded-lg hover:bg-red-500/10"
        >
          Logout
        </button>
      </div>
    </header>
  );
}
