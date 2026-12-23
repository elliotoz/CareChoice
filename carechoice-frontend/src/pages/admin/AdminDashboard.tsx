import { useCallback, useEffect, useState } from 'react';
import { ArrowRight, CalendarCheck2, CalendarClock, ClipboardList, Stethoscope, UserPlus, Users } from 'lucide-react';
import { Link } from 'react-router-dom';
import { AppointmentCard } from '../../components/AppointmentCard';
import { EmptyState, ErrorMessage, MetricCard, SectionHeading, Spinner } from '../../components/UI';
import { api } from '../../lib/api';
import type { AdminAppointment } from '../../lib/types';
import { isUpcoming } from '../../lib/utils';
import { useToast } from '../../contexts/ToastContext';

export default function AdminDashboard() {
  const [appointments, setAppointments] = useState<AdminAppointment[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<string | null>(null);
  const { notify } = useToast();
  const load = useCallback(async () => { setError(''); try { setAppointments(await api.adminAppointments()); } catch (e) { setError(e instanceof Error ? e.message : 'Unable to load appointments.'); } finally { setLoading(false); } }, []);
  useEffect(() => { void load(); }, [load]);
  const pending = appointments.filter(a => a.status === 'PENDING');
  const confirmed = appointments.filter(a => a.status === 'CONFIRMED').length;
  const cancelled = appointments.filter(a => a.status === 'CANCELLED').length;
  const doctors = new Set(appointments.map(a => a.doctorId)).size;
  const recent = [...appointments].sort((a, b) => `${b.appointmentDate}${b.startTime}`.localeCompare(`${a.appointmentDate}${a.startTime}`)).slice(0, 4);
  const confirm = async (id: string) => { if (busyId) return; setBusyId(id); try { await api.confirmAppointment(id); notify('Appointment confirmed successfully.'); await load(); } catch (e) { notify(e instanceof Error ? e.message : 'Confirmation failed.', 'error'); } finally { setBusyId(null); } };
  return <div className="space-y-8"><div className="flex flex-wrap items-center justify-between gap-4"><div><p className="eyebrow">Administrator dashboard</p><h1 className="page-title mt-2">CareChoice overview.</h1><p className="muted mt-2">Review patient bookings and manage doctor schedules.</p></div><Link className="btn-primary" to="/admin/doctors"><UserPlus size={18}/> Register doctor</Link></div>
    <div className="relative overflow-hidden rounded-[27px] bg-gradient-to-r from-[#143a4c] to-[#206474] px-6 py-7 text-white sm:px-9 sm:py-9"><div className="absolute -right-4 -top-24 h-60 w-60 rounded-full border-[30px] border-white/5"/><div className="relative flex flex-wrap items-center justify-between gap-5"><div><p className="text-xs font-extrabold uppercase tracking-[.16em] text-[#8be4d2]">Care operations</p><h2 className="mt-3 text-2xl font-extrabold sm:text-3xl">Make every appointment count.</h2><p className="mt-2 max-w-xl text-sm leading-7 text-white/70">Monitor requests, confirm upcoming visits, and keep your team's availability organized.</p></div><Link className="btn bg-white text-ink hover:bg-emerald-50" to="/admin/appointments">Manage appointments <ArrowRight size={18}/></Link></div></div>
    {error && <ErrorMessage text={error} onRetry={() => void load()}/>}
    {loading ? <Spinner text="Loading your operations dashboard..."/> : <>
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4"><MetricCard title="All appointments" value={appointments.length} icon={<ClipboardList size={22}/>}/><MetricCard title="Pending review" value={pending.length} icon={<CalendarClock size={22}/>} accent="amber"/><MetricCard title="Confirmed" value={confirmed} icon={<CalendarCheck2 size={22}/>} accent="blue"/><MetricCard title="Cancelled" value={cancelled} icon={<Stethoscope size={22}/>}/></div>
      <div className="grid gap-4 sm:grid-cols-2"><div className="panel flex items-center gap-4"><span className="grid h-14 w-14 place-items-center rounded-2xl bg-[#e4f4ee] text-sea"><Users size={25}/></span><div><p className="text-sm font-bold text-muted">Doctors with appointment records</p><p className="mt-1 text-2xl font-extrabold">{doctors}</p><p className="mt-0.5 text-xs text-muted">Does not include doctors without bookings</p></div></div><Link to="/admin/doctors" className="panel flex items-center justify-between gap-4 transition hover:border-emerald-200"><div><h3 className="font-extrabold">Doctor management</h3><p className="muted mt-1">Register a doctor or add consultation hours.</p><span className="mt-3 inline-flex items-center gap-1 text-sm font-extrabold text-sea">Manage doctors <ArrowRight size={16}/></span></div><span className="grid h-14 w-14 shrink-0 place-items-center rounded-2xl bg-[#e8f5ef] text-sea"><UserPlus size={25}/></span></Link></div>
      <div><SectionHeading title="Recent appointments" description="Upcoming requests can be confirmed from here." action={<Link to="/admin/appointments" className="inline-flex items-center gap-2 text-sm font-extrabold text-sea">View all <ArrowRight size={17}/></Link>}/>{recent.length ? <div className="grid gap-4 xl:grid-cols-2">{recent.map(a => <AppointmentCard appointment={a} key={a.appointmentId} admin action={a.status === 'PENDING' && isUpcoming(a.appointmentDate, a.startTime) ? <button type="button" disabled={busyId === a.appointmentId} className="btn-primary w-full" onClick={() => void confirm(a.appointmentId)}><CalendarCheck2 size={17}/>{busyId === a.appointmentId ? 'Confirming...' : 'Confirm appointment'}</button> : undefined}/>)}</div> : <EmptyState title="No appointments yet" description="Patient appointment requests will show up here after they are booked."/>}</div>
    </>}
  </div>;
}
