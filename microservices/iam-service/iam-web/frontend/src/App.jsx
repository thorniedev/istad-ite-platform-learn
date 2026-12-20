import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import MainLayout from './layouts/MainLayout';
import { isAdminUser } from './lib/api';

import { AuthProvider } from './context/AuthContext';
import { useAuth } from './context/useAuth';

import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import VerifyEmail from './pages/auth/VerifyEmail';
import VerifyTwoFactor from './pages/auth/VerifyTwoFactor';
import ForgotPassword from './pages/auth/ForgotPassword';

import Overview from './pages/account/Overview';
import Profile from './pages/account/Profile';
import SecurityPassword from './pages/account/SecurityPassword';
import LinkedAccounts from './pages/account/LinkedAccounts';
import ActiveSessions from './pages/account/ActiveSessions';
import AccountActivity from './pages/account/AccountActivity';

import AdminOverview from './pages/admin/AdminOverview';
import AdminSessions from './pages/admin/AdminSessions';
import AdminAuditLogs from './pages/admin/AdminAuditLogs';
import UserList from './pages/admin/UserList';
import UserDetail from './pages/admin/UserDetail';
import ClientList from './pages/admin/ClientList';
import RegisterClient from './pages/admin/RegisterClient';
import RoleManagement from './pages/admin/RoleManagement';
import PermissionManagement from './pages/admin/PermissionManagement';
import SystemSecurityPolicy from './pages/admin/SystemSecurityPolicy';

function FullPageSpinner() {
  return (
      <div className="h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900">
        <div className="w-8 h-8 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin" />
      </div>
  );
}

function ProtectedRoute() {
  const { user, loading } = useAuth();
  if (loading) return <FullPageSpinner />;
  if (!user) return <Navigate to="/login" replace />;
  return <MainLayout user={user} />;
}

function AdminRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <FullPageSpinner />;
  if (!isAdminUser(user)) return <Navigate to="/account/overview" replace />;
  return children;
}

function PublicAuthRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <FullPageSpinner />;
  if (user) return <Navigate to="/account/overview" replace />;
  return children;
}

export default function App() {
  return (
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<PublicAuthRoute><Login /></PublicAuthRoute>} />
            <Route path="/register" element={<PublicAuthRoute><Register /></PublicAuthRoute>} />
            <Route path="/verify-email" element={<PublicAuthRoute><VerifyEmail /></PublicAuthRoute>} />
            <Route path="/verify-2fa" element={<PublicAuthRoute><VerifyTwoFactor /></PublicAuthRoute>} />
            <Route path="/forgot-password" element={<PublicAuthRoute><ForgotPassword /></PublicAuthRoute>} />

            <Route element={<ProtectedRoute />}>
              <Route path="/" element={<Navigate to="/account/overview" replace />} />
              <Route path="/account/overview" element={<Overview />} />
              <Route path="/account/profile" element={<Profile />} />
              <Route path="/account/security" element={<SecurityPassword />} />
              <Route path="/account/linked-accounts" element={<LinkedAccounts />} />
              <Route path="/account/sessions" element={<ActiveSessions />} />
              <Route path="/account/activity" element={<AccountActivity />} />

              <Route path="/admin/overview" element={<AdminRoute><AdminOverview /></AdminRoute>} />
              <Route path="/admin/users" element={<AdminRoute><UserList /></AdminRoute>} />
              <Route path="/admin/users/:id" element={<AdminRoute><UserDetail /></AdminRoute>} />
              <Route path="/admin/clients" element={<AdminRoute><ClientList /></AdminRoute>} />
              <Route path="/admin/clients/new" element={<AdminRoute><RegisterClient /></AdminRoute>} />
              <Route path="/admin/roles" element={<AdminRoute><RoleManagement /></AdminRoute>} />
              <Route path="/admin/permissions" element={<AdminRoute><PermissionManagement /></AdminRoute>} />
              <Route path="/admin/audit" element={<AdminRoute><AdminAuditLogs /></AdminRoute>} />
              <Route path="/admin/security" element={<AdminRoute><SystemSecurityPolicy /></AdminRoute>} />
              <Route path="/admin/sessions" element={<AdminRoute><AdminSessions /></AdminRoute>} />
            </Route>

            <Route path="*" element={<Navigate to="/account/overview" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
  );
}