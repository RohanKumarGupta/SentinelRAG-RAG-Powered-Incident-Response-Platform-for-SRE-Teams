import { Treemap, ResponsiveContainer, Tooltip } from 'recharts';
import { GapEntry } from '../../types';

function getColor(score: number): string {
  if (score > 5) return '#ef4444';
  if (score > 3) return '#f97316';
  if (score > 1.5) return '#eab308';
  if (score > 0.5) return '#22d3ee';
  return '#10b981';
}

interface TreemapContent {
  x: number; y: number; width: number; height: number;
  name: string; gapScore: number; incidentCount: number; documentCount: number;
}

function CustomContent(props: TreemapContent) {
  const { x, y, width, height, name, gapScore, incidentCount, documentCount } = props;
  if (width < 40 || height < 30) return null;
  return (
    <g>
      <rect x={x} y={y} width={width} height={height} rx={8} fill={getColor(gapScore)} fillOpacity={0.3}
        stroke={getColor(gapScore)} strokeWidth={1} strokeOpacity={0.5} />
      <text x={x + width / 2} y={y + height / 2 - 8} textAnchor="middle" fill="#fff" fontSize={12} fontWeight={600}>
        {name}
      </text>
      <text x={x + width / 2} y={y + height / 2 + 10} textAnchor="middle" fill="rgba(255,255,255,0.5)" fontSize={10}>
        {incidentCount}i / {documentCount}d
      </text>
    </g>
  );
}

export default function GapHeatmap({ data, onSelect }: { data: GapEntry[]; onSelect?: (entry: GapEntry) => void }) {
  const treeData = data.map((d) => ({
    name: d.serviceTag,
    size: Math.max(d.gapScore * 100, 50),
    gapScore: d.gapScore,
    incidentCount: d.incidentCount,
    documentCount: d.documentCount,
  }));

  return (
    <div className="glass-panel p-6">
      <h3 className="text-sm font-semibold text-white mb-1">Knowledge Gap Radar</h3>
      <p className="text-xs text-gray-500 mb-4">Red = high incidents, low docs | Green = well documented</p>
      <ResponsiveContainer width="100%" height={300}>
        <Treemap
          data={treeData}
          dataKey="size"
          stroke="rgba(255,255,255,0.05)"
          content={<CustomContent x={0} y={0} width={0} height={0} name="" gapScore={0} incidentCount={0} documentCount={0} />}
          onClick={(node: any) => onSelect?.({ serviceTag: node.name, gapScore: node.gapScore, incidentCount: node.incidentCount, documentCount: node.documentCount })}
        />
      </ResponsiveContainer>
      <div className="flex items-center gap-4 mt-4 justify-center">
        {[{ label: 'Critical Gap', color: '#ef4444' }, { label: 'High Gap', color: '#f97316' }, { label: 'Medium', color: '#eab308' }, { label: 'Low', color: '#22d3ee' }, { label: 'Covered', color: '#10b981' }]
          .map(({ label, color }) => (
            <div key={label} className="flex items-center gap-1.5 text-[10px] text-gray-400">
              <div className="w-2.5 h-2.5 rounded-sm" style={{ background: color, opacity: 0.6 }} />
              {label}
            </div>
          ))}
      </div>
    </div>
  );
}
