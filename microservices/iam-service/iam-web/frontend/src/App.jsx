import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import MainLayout from './layouts/MainLayout';
import VerifyEmail from './pages/auth/VerifyEmail';
import VerifyTwoFactor from './pages/auth/VerifyTwoFactor';
import ForgotPassword from './pages/auth/ForgotPassword';

// Auth Pages
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import AdminSessions from './pages/admin/AdminSessions';

// Account Pages (All Users)
import Overview from './pages/account/Overview';
import Profile from './pages/account/Profile';
import SecurityPassword from './pages/account/SecurityPassword';
import LinkedAccounts from './pages/account/LinkedAccounts';
import ActiveSessions from './pages/account/ActiveSessions';
import AccountActivity from './pages/account/AccountActivity';
import SystemSecurityPolicy from './pages/admin/SystemSecurityPolicy';

// Admin Pages (Admins Only)
import AdminOverview from './pages/admin/AdminOverview';
import UserList from './pages/admin/UserList';
import UserDetail from './pages/admin/UserDetail';
import ClientList from './pages/admin/ClientList';
import RegisterClient from './pages/admin/RegisterClient';
import RoleManagement from './pages/admin/RoleManagement';
import PermissionManagement from './pages/admin/PermissionManagement';

function ProtectedRoute() {
  const { user, loading } = useAuth();

  if (loading) {
    return (
        <div className="h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900">
          <div className="w-8 h-8 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin"></div>
        </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  return <MainLayout user={user} />;
}

// Route Guard: Only allows users with ADMIN authority
function AdminRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) return null;

  const userRoles = Array.isArray(user?.roles) ? user.roles : (user?.roles ? Array.from(user.roles) : []);
  const isAdmin = userRoles.some(r => r === 'ADMIN' || r === 'ROLE_ADMIN' || r?.name === 'ADMIN' || r?.name === 'ROLE_ADMIN');

  if (!isAdmin) {
    return <Navigate to="/account/overview" replace />;
  }

  return children;
}

function PublicAuthRoute({ children }) {
  const { user, loading } = useAuth();
  if (loading) return null;
  if (user) return <Navigate to="/account/overview" replace />;
  return children;
}

export default function App() {
  return (
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* Public Auth Pages */}
            <Route path="/login" element={<PublicAuthRoute><Login /></PublicAuthRoute>} />
            <Route path="/register" element={<PublicAuthRoute><Register /></PublicAuthRoute>} />
            <Route path="/verify-email" element={<PublicAuthRoute><VerifyEmail /></PublicAuthRoute>} />
            <Route path="/verify-2fa" element={<PublicAuthRoute><VerifyTwoFactor /></PublicAuthRoute>} />
            <Route path="/forgot-password" element={<PublicAuthRoute><ForgotPassword /></PublicAuthRoute>} />


            {/* Protected Pages */}
            <Route element={<ProtectedRoute />}>
              {/* Account Portal (Available to all users) */}
              <Route path="/" element={<Navigate to="/account/overview" replace />} />
              <Route path="/account/overview" element={<Overview />} />
              <Route path="/account/profile" element={<Profile />} />
              <Route path="/account/security" element={<SecurityPassword />} />
              <Route path="/account/linked-accounts" element={<LinkedAccounts />} />
              <Route path="/account/sessions" element={<ActiveSessions />} />
              <Route path="/account/activity" element={<AccountActivity />} />

              {/* Administration Portal (Admins Only) */}
              <Route path="/admin/overview" element={<AdminRoute><AdminOverview /></AdminRoute>} />
              <Route path="/admin/users" element={<AdminRoute><UserList /></AdminRoute>} />
              <Route path="/admin/users/:id" element={<AdminRoute><UserDetail /></AdminRoute>} />
              <Route path="/admin/clients" element={<AdminRoute><ClientList /></AdminRoute>} />
              <Route path="/admin/clients/new" element={<AdminRoute><RegisterClient /></AdminRoute>} />
              <Route path="/admin/roles" element={<AdminRoute><RoleManagement /></AdminRoute>} />
              <Route path="/admin/permissions" element={<AdminRoute><PermissionManagement /></AdminRoute>} />
              <Route path="/admin/audit" element={<AdminRoute><AccountActivity /></AdminRoute>} />
              <Route path="/admin/security" element={<AdminRoute><SystemSecurityPolicy /></AdminRoute>} />
              <Route path="/admin/sessions" element={<AdminRoute><AdminSessions /></AdminRoute>} />

            </Route>

            <Route path="*" element={<Navigate to="/account/overview" replace />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
  );
}



// import React from 'react';
// import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
// import { AuthProvider, useAuth } from './context/AuthContext';
// import MainLayout from './layouts/MainLayout';
//
// // Auth Pages
// import Login from './pages/auth/Login';
//
// // Account Pages
// import Overview from './pages/account/Overview';
// import Profile from './pages/account/Profile';
// import SecurityPassword from './pages/account/SecurityPassword';
// import LinkedAccounts from './pages/account/LinkedAccounts';
// import ActiveSessions from './pages/account/ActiveSessions';
// import AccountActivity from './pages/account/AccountActivity';
//
// // Admin Pages
// import AdminOverview from './pages/admin/AdminOverview';
// import UserList from './pages/admin/UserList';
// import UserDetail from './pages/admin/UserDetail';
// import ClientList from './pages/admin/ClientList';
// import RegisterClient from './pages/admin/RegisterClient';
// import RoleManagement from './pages/admin/RoleManagement';
// import PermissionManagement from './pages/admin/PermissionManagement';
//
// function ProtectedRoute() {
//   const { user, loading } = useAuth();
//
//   if (loading) {
//     return (
//         <div className="h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900">
//           <div className="w-8 h-8 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin"></div>
//         </div>
//     );
//   }
//
//   if (!user) {
//     return <Navigate to="/login" replace />;
//   }
//
//   return <MainLayout user={user} />;
// }
//
// function PublicAuthRoute({ children }) {
//   const { user, loading } = useAuth();
//   if (loading) return null;
//   if (user) return <Navigate to="/account/overview" replace />;
//   return children;
// }
//
// export default function App() {
//   return (
//       <AuthProvider>
//         <BrowserRouter>
//           <Routes>
//             {/* Public Auth Pages */}
//             <Route path="/login" element={<PublicAuthRoute><Login /></PublicAuthRoute>} />
//             <Route path="/register" element={<PublicAuthRoute><Login /></PublicAuthRoute>} />
//
//             {/* Protected Application Pages */}
//             <Route element={<ProtectedRoute />}>
//               <Route path="/" element={<Navigate to="/account/overview" replace />} />
//               <Route path="/account/overview" element={<Overview />} />
//               <Route path="/account/profile" element={<Profile />} />
//               <Route path="/account/security" element={<SecurityPassword />} />
//               <Route path="/account/linked-accounts" element={<LinkedAccounts />} />
//               <Route path="/account/sessions" element={<ActiveSessions />} />
//               <Route path="/account/activity" element={<AccountActivity />} />
//
//               <Route path="/admin/overview" element={<AdminOverview />} />
//               <Route path="/admin/users" element={<UserList />} />
//               <Route path="/admin/users/:id" element={<UserDetail />} />
//               <Route path="/admin/clients" element={<ClientList />} />
//               <Route path="/admin/clients/new" element={<RegisterClient />} />
//               <Route path="/admin/roles" element={<RoleManagement />} />
//               <Route path="/admin/permissions" element={<PermissionManagement />} />
//               <Route path="/admin/audit" element={<AccountActivity />} />
//             </Route>
//
//             <Route path="*" element={<Navigate to="/account/overview" replace />} />
//           </Routes>
//         </BrowserRouter>
//       </AuthProvider>
//   );
// }