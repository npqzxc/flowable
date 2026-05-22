import React from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { BrowserRouter } from 'react-router-dom';

import { AuthProvider, useAuth } from './context/AuthContext';
import ErrorBoundary from './components/ErrorBoundary';
import AppLayout from './components/AppLayout';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import FormDesignerPage from './pages/FormDesignerPage';
import ProcessDesignerPage from './pages/ProcessDesignerPage';
import WorkOrderLaunchPage from './pages/WorkOrderLaunchPage';
import ApprovalPage from './pages/ApprovalPage';
import WorkOrderHistoryPage from './pages/WorkOrderHistoryPage';

function ProtectedRoute({ children }) {
  const { isLogin } = useAuth();
  if (!isLogin) {
    return <Navigate to="/login" replace />;
  }
  return children;
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<DashboardPage />} />
        <Route path="forms" element={<FormDesignerPage />} />
        <Route path="processes" element={<ProcessDesignerPage />} />
        <Route path="launch" element={<WorkOrderLaunchPage />} />
        <Route path="approvals" element={<ApprovalPage />} />
        <Route path="history" element={<WorkOrderHistoryPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <ErrorBoundary>
      <AuthProvider>
        <BrowserRouter>
          <AppRoutes />
        </BrowserRouter>
      </AuthProvider>
    </ErrorBoundary>
  );
}
