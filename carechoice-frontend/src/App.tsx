import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './contexts/AuthContext';
import { DashboardLayout } from './components/Layout';
import { FullScreenSpinner } from './components/UI';

import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';

import PatientDashboard from './pages/patient/PatientDashboard';
import Doctors from './pages/patient/Doctors';
import DoctorBooking from './pages/patient/DoctorBooking';
import MyAppointments from './pages/patient/MyAppointments';
import PatientProfile from './pages/patient/PatientProfile';

import DoctorDashboard from './pages/doctor/DoctorDashboard';

import AdminDashboard from './pages/admin/AdminDashboard';
import AdminAppointments from './pages/admin/AdminAppointments';
import AdminDoctors from './pages/admin/AdminDoctors';

import NotFound from './pages/NotFound';
import type { Role } from './lib/types';

function dashboardPath(role: Role): string {
  if (role === 'PATIENT') return '/patient';
  if (role === 'DOCTOR') return '/doctor';
  return '/admin';
}

function RequireRole({ role }: { role: Role }) {
  const { user, loading } = useAuth();

  if (loading) {
    return <FullScreenSpinner />;
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (user.role !== role) {
    return (
      <Navigate
        to={dashboardPath(user.role)}
        replace
      />
    );
  }

  return <DashboardLayout />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      <Route element={<RequireRole role="PATIENT" />}>
        <Route
          path="/patient"
          element={<PatientDashboard />}
        />
        <Route
          path="/patient/doctors"
          element={<Doctors />}
        />
        <Route
          path="/patient/doctors/:doctorId"
          element={<DoctorBooking />}
        />
        <Route
          path="/patient/appointments"
          element={<MyAppointments />}
        />
        <Route
          path="/patient/profile"
          element={<PatientProfile />}
        />
      </Route>

      <Route element={<RequireRole role="DOCTOR" />}>
        <Route
          path="/doctor"
          element={<DoctorDashboard />}
        />
      </Route>

      <Route element={<RequireRole role="ADMIN" />}>
        <Route
          path="/admin"
          element={<AdminDashboard />}
        />
        <Route
          path="/admin/appointments"
          element={<AdminAppointments />}
        />
        <Route
          path="/admin/doctors"
          element={<AdminDoctors />}
        />
      </Route>

      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}
