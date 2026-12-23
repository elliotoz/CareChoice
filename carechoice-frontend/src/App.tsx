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
import AdminDashboard from './pages/admin/AdminDashboard';
import AdminAppointments from './pages/admin/AdminAppointments';
import AdminDoctors from './pages/admin/AdminDoctors';
import NotFound from './pages/NotFound';
import type { Role } from './lib/types';

function RequireRole({ role }: { role: Role }) {
  const { user, loading } = useAuth();
  if (loading) return <FullScreenSpinner/>;
  if (!user) return <Navigate to="/login" replace/>;
  if (user.role !== role) return <Navigate to={user.role === 'PATIENT' ? '/patient' : '/admin'} replace/>;
  return <DashboardLayout/>;
}

export default function App() {
  return <Routes>
    <Route path="/" element={<Home/>}/>
    <Route path="/login" element={<Login/>}/>
    <Route path="/register" element={<Register/>}/>
    <Route element={<RequireRole role="PATIENT"/>}>
      <Route path="/patient" element={<PatientDashboard/>}/>
      <Route path="/patient/doctors" element={<Doctors/>}/>
      <Route path="/patient/doctors/:doctorId" element={<DoctorBooking/>}/>
      <Route path="/patient/appointments" element={<MyAppointments/>}/>
    </Route>
    <Route element={<RequireRole role="ADMIN"/>}>
      <Route path="/admin" element={<AdminDashboard/>}/>
      <Route path="/admin/appointments" element={<AdminAppointments/>}/>
      <Route path="/admin/doctors" element={<AdminDoctors/>}/>
    </Route>
    <Route path="*" element={<NotFound/>}/>
  </Routes>;
}
