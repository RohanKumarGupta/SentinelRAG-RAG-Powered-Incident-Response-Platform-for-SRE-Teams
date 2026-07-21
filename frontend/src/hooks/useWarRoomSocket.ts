import { useState, useEffect, useCallback, useRef } from 'react';
import { WarRoomMessage } from '../types';
import { getWsBaseUrl, isDemoMode } from '../api/client';
import { mockGetWarRoomMessages, mockAddWarRoomMessage } from '../api/mockData';

export function useWarRoomSocket(incidentId: string) {
  const [messages, setMessages] = useState<WarRoomMessage[]>([]);
  const [isConnected, setIsConnected] = useState(false);
  const wsRef = useRef<WebSocket | null>(null);

  useEffect(() => {
    if (!incidentId) return;

    // Demo mode — load mock messages, no WebSocket needed
    if (isDemoMode()) {
      const history = mockGetWarRoomMessages(incidentId);
      setMessages(history);
      setIsConnected(true);
      return;
    }

    const ws = new WebSocket(`${getWsBaseUrl()}/ws/war-room/${incidentId}`);
    wsRef.current = ws;

    ws.onopen = () => setIsConnected(true);
    ws.onclose = () => {
      setIsConnected(false);
      setTimeout(() => {
        if (wsRef.current === ws) {
          wsRef.current = new WebSocket(`${getWsBaseUrl()}/ws/war-room/${incidentId}`);
        }
      }, 3000);
    };
    ws.onmessage = (event) => {
      try {
        const msg: WarRoomMessage = JSON.parse(event.data);
        if (msg.type === 'history') {
          setMessages((prev) => [...prev, msg]);
        } else if (msg.type === 'message' || msg.type === 'system') {
          setMessages((prev) => [...prev, msg]);
        }
      } catch {}
    };

    return () => {
      ws.close();
      wsRef.current = null;
    };
  }, [incidentId]);

  const sendMessage = useCallback((content: string, senderName: string, senderId?: string) => {
    if (isDemoMode()) {
      const msg = mockAddWarRoomMessage(incidentId, content, senderName);
      setMessages((prev) => [...prev, msg]);
      return;
    }
    if (wsRef.current?.readyState === WebSocket.OPEN) {
      wsRef.current.send(JSON.stringify({ content, senderName, senderId }));
    }
  }, [incidentId]);

  return { messages, sendMessage, isConnected };
}
