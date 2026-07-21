import { useEffect, useState } from 'react';
import { useAuthStore } from '../store/authStore';
import { useIncidentStore } from '../store/incidentStore';
import { getIncidents, createIncident } from '../api/incidentApi';
import { getMttr } from '../api/analyticsApi';
import IncidentCard from '../components/incident/IncidentCard';
import MttrChart from '../components/charts/MttrChart';
import { Incident, ServiceMttr } from '../types';

export default function DashboardPage() {
  const user = useAuthStore((s) => s.user);
  const { incidents, setIncidents } = useIncidentStore();
  const [mttrData, setMttrData] = useState<ServiceMttr[]>([]);
  const [overallMttr, setOverallMttr] = useState(0);
  const [showCreate, setShowCreate] = useState(false);
  const [creating, setCreating] = useState(false);
  const [form, setForm] = useState({ title: '', description: '', severity: 'SEV2', serviceTag: '' });

  useEffect(() => {
    if (user?.teamId) {
      getIncidents(user.teamId).then(setIncidents).catch(console.error);
      getMttr(user.teamId).then((d) => { setMttrData(d.byService); setOverallMttr(d.overallMttrMinutes); }).catch(() => {});
    }
  }, [user?.teamId]);

  const activeIncidents = incidents.filter((i) => i.status !== 'RESOLVED');
  const resolvedIncidents = incidents.filter((i) => i.status === 'RESOLVED');

  const handleCreate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.title || !form.serviceTag) return;
    setCreating(true);
    try {
      const created = await createIncident(form);
      setIncidents([created, ...incidents]);
      setShowCreate(false);
      setForm({ title: '', description: '', severity: 'SEV2', serviceTag: '' });
    } catch (err) { console.error(err); }
    setCreating(false);
  };

  return (
    <div className="space-y-6 max-w-7xl mx-auto">
      {/* Stats Row */}
      <div className="grid grid-cols-4 gap-4">
        {[
          { label: 'Active Incidents', value: activeIncidents.length, color: 'from-red-400 to-red-600', icon: '🔴' },
          { label: 'Total Incidents', value: incidents.length, color: 'from-cyan-400 to-blue-500', icon: '◆' },
          { label: 'MTTR (avg)', value: `${overallMttr.toFixed(0)}m`, color: 'from-amber-400 to-orange-500', icon: '⏱' },
          { label: 'Documents', value: '-', color: 'from-violet-400 to-purple-500', icon: '📚' },
        ].map(({ label, value, color, icon }) => (
          <div key={label} className="glass-panel-hover p-5">
            <div className="flex items-center justify-between mb-2">
              <span className="text-xl">{icon}</span>
              <span className={`text-2xl font-bold bg-gradient-to-r ${color} bg-clip-text text-transparent`}>{value}</span>
            </div>
            <p className="text-xs text-gray-400">{label}</p>
          </div>
        ))}
      </div>

      {/* Action Bar */}
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold text-white">Active Incidents</h2>
        <button onClick={() => setShowCreate(true)} className="btn-primary flex items-center gap-2">
          <span className="text-lg">+</span> Declare Incident
        </button>
      </div>

      {/* Create Incident Modal */}
      {showCreate && (
        <div className="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50" onClick={() => setShowCreate(false)}>
          <div className="glass-panel w-full max-w-lg p-6 animate-slide-up" onClick={(e) => e.stopPropagation()}>
            <h3 className="text-lg font-semibold text-white mb-4">🚨 Declare New Incident</h3>
            <form onSubmit={handleCreate} className="space-y-4">
              <div>
                <label className="block text-xs text-gray-400 mb-1 uppercase tracking-wider">Title</label>
                <input value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} className="input-dark" placeholder="Database primary down" required />
              </div>
              <div>
                <label className="block text-xs text-gray-400 mb-1 uppercase tracking-wider">Description</label>
                <textarea value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} className="input-dark h-20 resize-none" placeholder="What's happening?" />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs text-gray-400 mb-1 uppercase tracking-wider">Severity</label>
                  <select value={form.severity} onChange={(e) => setForm({ ...form, severity: e.target.value })} className="input-dark">
                    <option value="SEV1">SEV1 - Critical</option>
                    <option value="SEV2">SEV2 - High</option>
                    <option value="SEV3">SEV3 - Medium</option>
                    <option value="SEV4">SEV4 - Low</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs text-gray-400 mb-1 uppercase tracking-wider">Service Tag</label>
                  <input value={form.serviceTag} onChange={(e) => setForm({ ...form, serviceTag: e.target.value })} className="input-dark" placeholder="api-gateway" required />
                </div>
              </div>
              <div className="flex gap-3 pt-2">
                <button type="button" onClick={() => setShowCreate(false)} className="flex-1 py-2.5 rounded-xl border border-white/10 text-gray-400 hover:bg-white/5 text-sm">Cancel</button>
                <button type="submit" disabled={creating} className="flex-1 py-2.5 rounded-xl bg-gradient-to-r from-red-500 to-orange-500 text-white font-semibold text-sm">
                  {creating ? 'Declaring...' : '🚨 Declare'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Incident Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {activeIncidents.map((inc) => <IncidentCard key={inc.id} incident={inc} />)}
        {activeIncidents.length === 0 && (
          <div className="col-span-3 glass-panel p-12 text-center">
            <span className="text-4xl mb-3 block">✨</span>
            <p className="text-gray-400">No active incidents. All systems operational.</p>
          </div>
        )}
      </div>

      {/* MTTR Chart */}
      {mttrData.length > 0 && <MttrChart data={mttrData} />}

      {/* Resolved */}
      {resolvedIncidents.length > 0 && (
        <>
          <h2 className="text-lg font-semibold text-white mt-6">Recently Resolved</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 opacity-60">
            {resolvedIncidents.slice(0, 6).map((inc) => <IncidentCard key={inc.id} incident={inc} />)}
          </div>
        </>
      )}
    </div>
  );
}
