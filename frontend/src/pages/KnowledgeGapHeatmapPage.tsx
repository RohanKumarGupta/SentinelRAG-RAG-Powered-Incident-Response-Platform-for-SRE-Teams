import { useEffect, useState } from 'react';
import { useAuthStore } from '../store/authStore';
import { getKnowledgeGaps, getMttr } from '../api/analyticsApi';
import GapHeatmap from '../components/charts/GapHeatmap';
import MttrChart from '../components/charts/MttrChart';
import { GapEntry, ServiceMttr } from '../types';

export default function KnowledgeGapHeatmapPage() {
  const user = useAuthStore((s) => s.user);
  const [gaps, setGaps] = useState<GapEntry[]>([]);
  const [mttrData, setMttrData] = useState<ServiceMttr[]>([]);
  const [selectedGap, setSelectedGap] = useState<GapEntry | null>(null);

  useEffect(() => {
    if (user?.teamId) {
      getKnowledgeGaps(user.teamId).then((d) => setGaps(d.gaps)).catch(() => {});
      getMttr(user.teamId).then((d) => setMttrData(d.byService)).catch(() => {});
    }
  }, [user?.teamId]);

  return (
    <div className="max-w-6xl mx-auto space-y-6">
      <div className="glass-panel p-6">
        <h2 className="text-lg font-semibold text-white mb-2">Analytics & Knowledge Gaps</h2>
        <p className="text-sm text-gray-400">
          Identify services with high incident rates but low documentation coverage.
          The gap radar helps prioritize runbook and postmortem creation.
        </p>
      </div>

      <div className="grid grid-cols-2 gap-6">
        <GapHeatmap data={gaps} onSelect={setSelectedGap} />
        <MttrChart data={mttrData} />
      </div>

      {/* Selected gap detail */}
      {selectedGap && (
        <div className="glass-panel p-6 animate-fade-in">
          <h3 className="text-sm font-semibold text-white mb-3">{selectedGap.serviceTag} — Detail</h3>
          <div className="grid grid-cols-3 gap-4">
            <div className="bg-white/[0.03] rounded-xl p-4 text-center">
              <span className="text-2xl font-bold text-red-400">{selectedGap.incidentCount}</span>
              <p className="text-xs text-gray-500 mt-1">Incidents</p>
            </div>
            <div className="bg-white/[0.03] rounded-xl p-4 text-center">
              <span className="text-2xl font-bold text-cyan-400">{selectedGap.documentCount}</span>
              <p className="text-xs text-gray-500 mt-1">Documents</p>
            </div>
            <div className="bg-white/[0.03] rounded-xl p-4 text-center">
              <span className={`text-2xl font-bold ${selectedGap.gapScore > 3 ? 'text-red-400' : selectedGap.gapScore > 1 ? 'text-amber-400' : 'text-emerald-400'}`}>
                {selectedGap.gapScore.toFixed(1)}
              </span>
              <p className="text-xs text-gray-500 mt-1">Gap Score</p>
            </div>
          </div>
        </div>
      )}

      {/* Gap Table */}
      <div className="glass-panel">
        <div className="p-4 border-b border-white/[0.06]">
          <h3 className="text-sm font-semibold text-white">Gap Breakdown</h3>
        </div>
        <table className="w-full text-sm">
          <thead>
            <tr className="text-xs text-gray-400 uppercase tracking-wider">
              <th className="text-left p-4">Service</th>
              <th className="text-right p-4">Incidents</th>
              <th className="text-right p-4">Documents</th>
              <th className="text-right p-4">Gap Score</th>
              <th className="text-right p-4">Status</th>
            </tr>
          </thead>
          <tbody>
            {gaps.map((g) => (
              <tr key={g.serviceTag} className="border-t border-white/[0.04] hover:bg-white/[0.02]">
                <td className="p-4 text-white font-medium">{g.serviceTag}</td>
                <td className="p-4 text-right mono text-gray-300">{g.incidentCount}</td>
                <td className="p-4 text-right mono text-gray-300">{g.documentCount}</td>
                <td className="p-4 text-right mono font-semibold">
                  <span className={g.gapScore > 3 ? 'text-red-400' : g.gapScore > 1 ? 'text-amber-400' : 'text-emerald-400'}>
                    {g.gapScore.toFixed(2)}
                  </span>
                </td>
                <td className="p-4 text-right">
                  <span className={`text-xs px-2 py-0.5 rounded ${g.gapScore > 3 ? 'bg-red-500/10 text-red-300' : g.gapScore > 1 ? 'bg-amber-500/10 text-amber-300' : 'bg-emerald-500/10 text-emerald-300'}`}>
                    {g.gapScore > 3 ? 'Critical' : g.gapScore > 1 ? 'Needs Docs' : 'Good'}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {gaps.length === 0 && (
          <div className="p-12 text-center text-gray-500">No gap data available yet. Resolve some incidents to populate analytics.</div>
        )}
      </div>
    </div>
  );
}
