import { useEffect, useRef } from 'react';
import { WarRoomMessage } from '../../types';

export default function TimelineFeed({ messages }: { messages: WarRoomMessage[] }) {
  const endRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages.length]);

  return (
    <div className="flex-1 overflow-y-auto space-y-1 pr-2">
      {messages.map((msg, i) => (
        <div key={msg.id || i} className="animate-fade-in flex gap-3 py-3 px-4 hover:bg-white/[0.02] rounded-xl transition-colors">
          {msg.type === 'system' ? (
            <div className="w-full text-center">
              <span className="text-xs text-gray-500 italic">{msg.content}</span>
            </div>
          ) : (
            <>
              <div className="flex flex-col items-center">
                <div className="w-8 h-8 rounded-full bg-gradient-to-br from-cyan-400/30 to-blue-500/30 border border-cyan-500/20 flex items-center justify-center text-xs font-bold text-cyan-300 shrink-0">
                  {msg.senderName?.charAt(0) || '?'}
                </div>
                <div className="w-px flex-1 bg-white/5 mt-2" />
              </div>
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <span className="text-sm font-medium text-white">{msg.senderName}</span>
                  <span className="text-xs text-gray-500 mono">
                    {new Date(msg.createdAt).toLocaleTimeString('en-US', { hour12: false, hour: '2-digit', minute: '2-digit' })}
                  </span>
                  {msg.messageType !== 'CHAT' && (
                    <span className="text-[10px] uppercase tracking-wider text-cyan-400/60 bg-cyan-500/10 px-1.5 py-0.5 rounded">{msg.messageType}</span>
                  )}
                </div>
                <p className="text-sm text-gray-300 leading-relaxed">{msg.content}</p>
              </div>
            </>
          )}
        </div>
      ))}
      <div ref={endRef} />
    </div>
  );
}
