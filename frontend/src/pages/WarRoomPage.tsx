import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { useAuthStore } from '../store/authStore';
import { getIncident, updateIncidentStatus, addTimelineEvent } from '../api/incidentApi';
import { useWarRoomSocket } from '../hooks/useWarRoomSocket';
import CopilotPanel from '../components/copilot/CopilotPanel';
import TimelineFeed from '../components/incident/TimelineFeed';
import SeverityBadge from '../components/incident/SeverityBadge';
import StatusBadge from '../components/incident/StatusBadge';
import { Incident } from '../types';

export default function WarRoomPage() {
  const { id } = useParams<{ id: string }>();
  const user = useAuthStore((s) => s.user);
  const [incident, setIncident] = useState<Incident | null>(null);
  const [messageInput, setMessageInput] = useState('');
  const { messages, sendMessage, isConnected } = useWarRoomSocket(id || '');

  useEffect(() => {
    if (id) getIncident(id).then(setIncident).catch(console.error);
  }, [id]);

  const handleSendMessage = (e: React.FormEvent) => {
    e.preventDefault();
    if (!messageInput.trim()) return;
    sendMessage(messageInput.trim(), user?.fullName || 'Anonymous', user?.userId);
    setMessageInput('');
  };

  const handleStatusChange = async (status: string) => {
    if (!id) return;
    try {
      const updated = await updateIncidentStatus(id, status);
      setIncident(updated);
    } catch (err) { console.error(err); }
  };

  if (!incident) return <div className="flex items-center justify-center h-full text-gray-500">Loading...</div>;

  return (
    <div className="flex gap-4 h-[calc(100vh-112px)]">
      {/* Left: War Room */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Header */}
        <div className="glass-panel p-5 mb-4 shrink-0">
          <div className="flex items-start justify-between">
            <div>
              <h2 className="text-xl font-bold text-white mb-2">{incident.title}</h2>
              <div className="flex items-center gap-3">
                <SeverityBadge severity={incident.severity} />
                <StatusBadge status={incident.status} />
                <span className="text-xs text-gray-400 mono bg-white/5 px-2 py-0.5 rounded">{incident.serviceTag}</span>
                <span className="flex items-center gap-1.5 text-xs">
                  <span className={`w-2 h-2 rounded-full ${isConnected ? 'bg-emerald-400' : 'bg-red-400'}`} />
                  <span className="text-gray-500">{isConnected ? 'Connected' : 'Reconnecting...'}</span>
                </span>
              </div>
            </div>
            <div className="flex gap-2">
              {incident.status !== 'RESOLVED' && (
                <>
                  {incident.status === 'DECLARED' && (
                    <button onClick={() => handleStatusChange('INVESTIGATING')} className="btn-primary text-xs">Start Investigating</button>
                  )}
                  {incident.status === 'INVESTIGATING' && (
                    <button onClick={() => handleStatusChange('MITIGATED')} className="btn-primary text-xs">Mark Mitigated</button>
                  )}
                  <button onClick={() => handleStatusChange('RESOLVED')} className="btn-success text-xs">Resolve</button>
                </>
              )}
            </div>
          </div>
        </div>

        {/* Message Feed */}
        <div className="glass-panel flex-1 flex flex-col min-h-0 overflow-hidden">
          <div className="p-4 border-b border-white/[0.06] shrink-0 flex items-center gap-2">
            <span className="text-xs text-gray-400 uppercase tracking-wider font-semibold">War Room</span>
            <span className="text-xs text-gray-600 mono">{messages.length} messages</span>
          </div>
          <div className="flex-1 overflow-y-auto">
            <TimelineFeed messages={messages} />
          </div>
          <form onSubmit={handleSendMessage} className="p-4 border-t border-white/[0.06] shrink-0">
            <div className="flex gap-2">
              <input
                type="text" value={messageInput} onChange={(e) => setMessageInput(e.target.value)}
                placeholder="Type a message..." className="input-dark flex-1 text-sm" disabled={!isConnected}
              />
              <button type="submit" disabled={!isConnected || !messageInput.trim()} className="btn-primary px-4 disabled:opacity-30">
                Send
              </button>
            </div>
          </form>
        </div>
      </div>

      {/* Right: Copilot Panel */}
      <div className="w-[380px] shrink-0">
        <CopilotPanel teamId={user?.teamId || ''} incidentId={id} />
      </div>
    </div>
  );
}
