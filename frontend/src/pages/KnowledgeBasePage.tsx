import CopilotPanel from '../components/copilot/CopilotPanel';
import { useAuthStore } from '../store/authStore';

export default function KnowledgeBasePage() {
  const user = useAuthStore((s) => s.user);

  return (
    <div className="max-w-4xl mx-auto h-[calc(100vh-112px)]">
      <div className="glass-panel p-6 mb-6">
        <h2 className="text-lg font-semibold text-white mb-2">Knowledge Base Explorer</h2>
        <p className="text-sm text-gray-400">
          Query your team's runbooks, postmortems, and operational documents using AI-powered RAG search.
          Results are grounded in your team's actual documentation with inline citations.
        </p>
      </div>
      <div className="h-[calc(100%-120px)]">
        <CopilotPanel teamId={user?.teamId || ''} />
      </div>
    </div>
  );
}
