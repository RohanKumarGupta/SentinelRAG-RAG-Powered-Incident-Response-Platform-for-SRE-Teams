import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuthStore } from './store/authStore';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import WarRoomPage from './pages/WarRoomPage';
import KnowledgeBasePage from './pages/KnowledgeBasePage';
import IngestionAdminPage from './pages/IngestionAdminPage';
import PostmortemEditorPage from './pages/PostmortemEditorPage';
import KnowledgeGapHeatmapPage from './pages/KnowledgeGapHeatmapPage';
import Sidebar from './components/layout/Sidebar';
import Topbar from './components/layout/Topbar';

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return <>{children}</>;
}

function AppLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="flex h-screen overflow-hidden">
      <Sidebar />
      <div className="flex-1 flex flex-col overflow-hidden ml-64">
        <Topbar />
        <main className="flex-1 overflow-y-auto p-6">{children}</main>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/" element={<ProtectedRoute><AppLayout><DashboardPage /></AppLayout></ProtectedRoute>} />
      <Route path="/incidents/:id" element={<ProtectedRoute><AppLayout><WarRoomPage /></AppLayout></ProtectedRoute>} />
      <Route path="/knowledge-base" element={<ProtectedRoute><AppLayout><KnowledgeBasePage /></AppLayout></ProtectedRoute>} />
      <Route path="/ingestion" element={<ProtectedRoute><AppLayout><IngestionAdminPage /></AppLayout></ProtectedRoute>} />
      <Route path="/postmortems/:incidentId" element={<ProtectedRoute><AppLayout><PostmortemEditorPage /></AppLayout></ProtectedRoute>} />
      <Route path="/analytics/gaps" element={<ProtectedRoute><AppLayout><KnowledgeGapHeatmapPage /></AppLayout></ProtectedRoute>} />
    </Routes>
  );
}
