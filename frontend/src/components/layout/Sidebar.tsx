import { NavLink, useLocation } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';

const navItems = [
  { path: '/', label: 'Dashboard', icon: '◆' },
  { path: '/knowledge-base', label: 'Knowledge Base', icon: '◈' },
  { path: '/ingestion', label: 'Ingestion', icon: '⬡' },
  { path: '/analytics/gaps', label: 'Analytics', icon: '◎' },
];

export default function Sidebar() {
  const user = useAuthStore((s) => s.user);
  const location = useLocation();

  return (
    <aside className="fixed left-0 top-0 h-screen w-64 glass-panel rounded-none border-r border-white/[0.08] flex flex-col z-50">
      {/* Logo */}
      <div className="p-6 border-b border-white/[0.08]">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-gradient-to-br from-cyan-400 to-blue-500 flex items-center justify-center text-lg font-bold animate-pulse-glow">
            S
          </div>
          <div>
            <h1 className="text-lg font-bold bg-gradient-to-r from-cyan-300 to-blue-400 bg-clip-text text-transparent">
              SentinelRAG
            </h1>
            <p className="text-[10px] text-gray-500 uppercase tracking-widest">Incident Response AI</p>
          </div>
        </div>
      </div>

      {/* Navigation */}
      <nav className="flex-1 p-4 space-y-1">
        {navItems.map((item) => {
          const isActive = item.path === '/' ? location.pathname === '/' : location.pathname.startsWith(item.path);
          return (
            <NavLink
              key={item.path}
              to={item.path}
              className={`flex items-center gap-3 px-4 py-3 rounded-xl text-sm font-medium transition-all duration-200 ${
                isActive
                  ? 'bg-cyan-500/10 text-cyan-300 border border-cyan-500/20 shadow-lg shadow-cyan-500/5'
                  : 'text-gray-400 hover:text-white hover:bg-white/[0.05]'
              }`}
            >
              <span className={`text-lg ${isActive ? 'text-cyan-400' : ''}`}>{item.icon}</span>
              {item.label}
            </NavLink>
          );
        })}
      </nav>

      {/* User info */}
      {user && (
        <div className="p-4 border-t border-white/[0.08]">
          <div className="flex items-center gap-3 px-3 py-2">
            <div className="w-8 h-8 rounded-full bg-gradient-to-br from-violet-400 to-purple-500 flex items-center justify-center text-xs font-bold">
              {user.fullName?.charAt(0) || '?'}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium text-white truncate">{user.fullName}</p>
              <p className="text-xs text-gray-500">{user.role}</p>
            </div>
          </div>
        </div>
      )}
    </aside>
  );
}
