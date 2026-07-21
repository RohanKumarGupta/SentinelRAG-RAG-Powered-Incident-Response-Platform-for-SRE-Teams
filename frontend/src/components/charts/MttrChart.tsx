import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, Cell } from 'recharts';
import { ServiceMttr } from '../../types';

export default function MttrChart({ data }: { data: ServiceMttr[] }) {
  return (
    <div className="glass-panel p-6">
      <h3 className="text-sm font-semibold text-white mb-1">Mean Time to Resolve (MTTR)</h3>
      <p className="text-xs text-gray-500 mb-4">Average resolution time by service (minutes)</p>
      <ResponsiveContainer width="100%" height={250}>
        <BarChart data={data} margin={{ top: 5, right: 20, bottom: 5, left: 0 }}>
          <XAxis dataKey="serviceTag" tick={{ fill: '#9ca3af', fontSize: 11 }} axisLine={false} tickLine={false} />
          <YAxis tick={{ fill: '#6b7280', fontSize: 11 }} axisLine={false} tickLine={false} />
          <Tooltip
            contentStyle={{ background: '#1f2937', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '12px', color: '#fff' }}
            cursor={{ fill: 'rgba(34,211,238,0.05)' }}
          />
          <Bar dataKey="mttrMinutes" radius={[6, 6, 0, 0]}>
            {data.map((_, i) => (
              <Cell key={i} fill={`hsl(${185 + i * 15}, 80%, ${55 - i * 3}%)`} />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}
