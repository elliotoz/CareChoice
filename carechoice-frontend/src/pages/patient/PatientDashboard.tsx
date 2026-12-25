import { useEffect, useState } from 'react';
import { ArrowRight, CalendarCheck, CalendarClock, Clock3, HeartPulse, Plus, Stethoscope, Users } from 'lucide-react';
import { Link } from 'react-router-dom';
import { AppointmentCard } from '../../components/AppointmentCard';
import { DoctorAvatar, EmptyState, ErrorMessage, MetricCard, SectionHeading, Spinner } from '../../components/UI';
import { useAuth } from '../../contexts/AuthContext';
import { api } from '../../lib/api';
import type { Appointment, Doctor } from '../../lib/types';
import { isUpcoming } from '../../lib/utils';

export default function PatientDashboard() {
  const { user } = useAuth();
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  useEffect(() => { let active = true; (async () => {
    const results = await Promise.allSettled([api.myAppointments(), api.doctors()]);
    if (!active) return;
    if (results[0].status === 'fulfilled') setAppointments(results[0].value);
    if (results[1].status === 'fulfilled') setDoctors(results[1].value);
    if (results.every(r => r.status === 'rejected')) setError('Unable to load your dashboard. Please check the backend connection.');
    setLoading(false);
  })(); return () => { active = false; }; }, []);
  const active = appointments.filter(a => ['PENDING', 'CONFIRMED'].includes(a.status) && isUpcoming(a.appointmentDate, a.startTime));
  const upcoming = [...active].sort((a, b) => `${a.appointmentDate}${a.startTime}`.localeCompare(`${b.appointmentDate}${b.startTime}`));
  const pending = active.filter(a => a.status === 'PENDING').length;
  const confirmed = active.filter(a => a.status === 'CONFIRMED').length;
  const greetingName = user?.fullName?.trim() || user?.email?.split('@')[0] || 'there';
  return <div className="space-y-8">
    <div className="flex flex-wrap items-center justify-between gap-4"><div><p className="eyebrow">Patient overview</p><h1 className="page-title mt-2">Hello, {greetingName}.</h1><p className="muted mt-2">Here's what's happening with your care.</p></div><Link to="/patient/doctors" className="btn-primary"><Plus size={18}/> Book appointment</Link></div>
    <div className="relative overflow-hidden rounded-[27px] bg-gradient-to-br from-[#174b59] via-[#17404f] to-[#103245] px-6 py-8 text-white sm:px-9 sm:py-10"><div className="absolute -right-10 -top-24 h-72 w-72 rounded-full border-[45px] border-white/5"/><div className="absolute bottom-0 right-14 hidden h-36 w-36 rounded-full bg-[#38c0aa]/20 blur-3xl sm:block"/><div className="relative flex flex-wrap items-center justify-between gap-5"><div><p className="text-xs font-extrabold uppercase tracking-[.18em] text-emerald-200">Your wellness journey</p><h2 className="mt-3 max-w-md text-2xl font-extrabold leading-snug sm:text-3xl">Good care starts with a simple choice.</h2><p className="mt-3 max-w-md text-sm leading-7 text-white/70">Find your specialist and make time for your health.</p><Link className="btn mt-5 bg-white text-ink hover:bg-emerald-50" to="/patient/doctors">Explore doctors <ArrowRight size={18}/></Link></div><div className="hidden h-28 w-28 place-items-center rounded-[30px] bg-white/10 text-emerald-200 sm:grid"><HeartPulse size={58}/></div></div></div>
    {error && <ErrorMessage text={error} onRetry={() => window.location.reload()}/>}
    {loading ? <Spinner text="Loading your care summary..."/> : <>
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3"><MetricCard title="Upcoming appointments" value={upcoming.length} icon={<CalendarClock size={22}/>}/><MetricCard title="Awaiting confirmation" value={pending} icon={<Clock3 size={22}/>} accent="amber"/><MetricCard title="Confirmed visits" value={confirmed} icon={<CalendarCheck size={22}/>} accent="blue"/></div>
      <div><SectionHeading title="Your next appointments" description="Keep track of your upcoming visits." action={<Link to="/patient/appointments" className="inline-flex items-center gap-1.5 text-sm font-extrabold text-sea hover:underline">View all <ArrowRight size={16}/></Link>}/>
        {upcoming.length ? <div className="grid gap-4 xl:grid-cols-2">{upcoming.slice(0, 4).map(a => <AppointmentCard key={a.appointmentId} appointment={a}/>)}</div> : <EmptyState title="No upcoming appointments" description="Your future visits will appear here once you book." action={<Link className="btn-primary" to="/patient/doctors"><Plus size={17}/> Find a doctor</Link>}/>}
      </div>
      <div><SectionHeading title="Meet our doctors" description="Find the right specialist for your needs." action={<Link to="/patient/doctors" className="inline-flex items-center gap-1.5 text-sm font-extrabold text-sea hover:underline">See all doctors <ArrowRight size={16}/></Link>}/>
        {doctors.length ? <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">{doctors.slice(0, 3).map(d => <Link to={`/patient/doctors/${d.doctorId}`} key={d.doctorId} className="panel block transition hover:-translate-y-0.5 hover:border-emerald-200 hover:shadow-lg"><div className="flex items-center gap-4"><DoctorAvatar doctor={d}/><div className="min-w-0"><h3 className="font-extrabold text-ink">{d.fullName}</h3><p className="mt-1 text-sm text-sea">{d.specialty}</p></div></div><div className="mt-5 flex items-center justify-between border-t border-slate-100 pt-4"><span className="inline-flex items-center gap-2 text-xs text-muted"><Stethoscope size={15}/>{d.consultationMinutes || 30}-min consultation</span><span className="text-sm font-extrabold text-sea">Book <ArrowRight className="inline" size={15}/></span></div></Link>)}</div> : <EmptyState icon={<Users size={27}/>} title="No doctors listed" description="An administrator can register a doctor to make appointments available."/>}
      </div>
    </>}
  </div>;
}
