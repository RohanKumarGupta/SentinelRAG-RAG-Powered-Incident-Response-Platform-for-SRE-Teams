export default function StreamingAnswer({ text, isStreaming }: { text: string; isStreaming: boolean }) {
  return (
    <div className="text-sm text-gray-200 leading-relaxed whitespace-pre-wrap">
      {text}
      {isStreaming && <span className="inline-block w-0.5 h-4 bg-cyan-400 ml-0.5 animate-blink align-middle" />}
    </div>
  );
}
