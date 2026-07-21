import { useState, useEffect } from 'react';
import { useAuthStore } from '../store/authStore';
import { uploadDocument, getDocuments } from '../api/ingestionApi';
import { SourceDocument } from '../types';

const typeIcons: Record<string, string> = {
  RUNBOOK: '📘', POSTMORTEM: '📄', SLACK_THREAD: '💬', GIT_COMMIT: '🔀', OTHER: '📎',
};

export default function IngestionAdminPage() {
  const user = useAuthStore((s) => s.user);
  const [documents, setDocuments] = useState<SourceDocument[]>([]);
  const [uploading, setUploading] = useState(false);
  const [file, setFile] = useState<File | null>(null);
  const [title, setTitle] = useState('');
  const [sourceType, setSourceType] = useState('RUNBOOK');
  const [error, setError] = useState('');

  useEffect(() => {
    if (user?.teamId) getDocuments(user.teamId).then(setDocuments).catch(() => {});
  }, [user?.teamId]);

  const handleUpload = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!file || !title) return;
    setUploading(true);
    setError('');
    try {
      const doc = await uploadDocument(file, title, sourceType);
      setDocuments([doc, ...documents]);
      setFile(null);
      setTitle('');
    } catch (err: any) {
      setError(err.message);
    }
    setUploading(false);
  };

  return (
    <div className="max-w-5xl mx-auto space-y-6">
      {/* Upload Form */}
      <div className="glass-panel p-6">
        <h3 className="text-lg font-semibold text-white mb-4">📤 Upload Document</h3>
        {error && <div className="mb-4 p-3 rounded-xl bg-red-500/10 border border-red-500/20 text-sm text-red-300">{error}</div>}
        <form onSubmit={handleUpload} className="grid grid-cols-3 gap-4">
          <div className="col-span-3 md:col-span-1">
            <label className="block text-xs text-gray-400 mb-1 uppercase tracking-wider">Title</label>
            <input value={title} onChange={(e) => setTitle(e.target.value)} className="input-dark" placeholder="Kubernetes Runbook v2" required />
          </div>
          <div>
            <label className="block text-xs text-gray-400 mb-1 uppercase tracking-wider">Type</label>
            <select value={sourceType} onChange={(e) => setSourceType(e.target.value)} className="input-dark">
              <option value="RUNBOOK">Runbook</option>
              <option value="POSTMORTEM">Postmortem</option>
              <option value="SLACK_THREAD">Slack Thread</option>
              <option value="GIT_COMMIT">Git Commit</option>
              <option value="OTHER">Other</option>
            </select>
          </div>
          <div>
            <label className="block text-xs text-gray-400 mb-1 uppercase tracking-wider">File</label>
            <input type="file" onChange={(e) => setFile(e.target.files?.[0] || null)} accept=".pdf,.md,.txt,.json,.csv"
              className="text-sm text-gray-400 file:mr-3 file:py-2 file:px-4 file:rounded-xl file:border file:border-white/10 file:text-sm file:bg-white/5 file:text-gray-300 hover:file:bg-white/10 cursor-pointer" />
          </div>
          <div className="col-span-3 flex justify-end">
            <button type="submit" disabled={uploading || !file} className="btn-primary disabled:opacity-30">
              {uploading ? 'Uploading...' : '⬆ Upload & Ingest'}
            </button>
          </div>
        </form>
      </div>

      {/* Documents List */}
      <div className="glass-panel">
        <div className="p-4 border-b border-white/[0.06]">
          <h3 className="text-sm font-semibold text-white">Indexed Documents</h3>
          <p className="text-xs text-gray-500">{documents.length} documents</p>
        </div>
        <div className="divide-y divide-white/[0.04]">
          {documents.map((doc) => (
            <div key={doc.id} className="px-5 py-4 flex items-center gap-4 hover:bg-white/[0.02] transition-colors">
              <span className="text-2xl">{typeIcons[doc.sourceType] || '📎'}</span>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium text-white truncate">{doc.title}</p>
                <p className="text-xs text-gray-500">{doc.sourceType} · {doc.chunkCount} chunks</p>
              </div>
              <span className={`text-xs px-2 py-0.5 rounded mono ${doc.status === 'INDEXED' ? 'bg-emerald-500/10 text-emerald-300' : doc.status === 'PROCESSING' ? 'bg-amber-500/10 text-amber-300 animate-pulse' : 'bg-gray-500/10 text-gray-400'}`}>
                {doc.status}
              </span>
              <span className="text-xs text-gray-500 mono">{new Date(doc.createdAt).toLocaleDateString()}</span>
            </div>
          ))}
          {documents.length === 0 && (
            <div className="p-12 text-center text-gray-500">
              <span className="text-3xl block mb-2">📭</span>
              No documents uploaded yet. Upload runbooks, postmortems, or Slack threads to power RAG.
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
