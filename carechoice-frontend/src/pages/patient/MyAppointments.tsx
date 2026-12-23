import { useCallback, useEffect, useMemo, useState } from 'react';
import { CalendarClock, CalendarX2, Plus, X } from 'lucide-react';
import { Link } from 'react-router-dom';
import { AppointmentCard } from '../../components/AppointmentCard';
import { EmptyState, ErrorMessage, Spinner } from '../../components/UI';
import { api } from '../../lib/api';
import type { Appointment } from '../../lib/types';
import { formatDate, formatTime, isUpcoming } from '../../lib/utils';
import { useToast } from '../../contexts/ToastContext';

type Tab = 'ALL' | 'UPCOMING' | 'PAST' | 'CANCELLED';
const tabs: { key: Tab; label: string }[] = [{ key: 'ALL', label: 'All appointments' }, { key: 'UPCOMING', label: 'Upcoming' }, { key: 'PAST', label: 'Past' }, { key: 'CANCELLED', label: 'Cancelled' }];
export default function MyAppointments() {
  const [data, setData] = useState<Appointment[]>([]);
  const [tab, setTab] = useState<Tab>('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cancelling, setCancelling] = useState<Appointment | null>(null);
  const [busy, setBusy] = useState(false);
  const { notify } = useToast();
  const load = useCallback(async () => { setError(''); try { setData(await api.myAppointments()); } catch (e) { setError(e instanceof Error ? e.message : 'Unable to retrieve appointments.'); } finally { setLoading(false); } }, []);
  useEffect(() => { void load(); }, [load]);
  const filtered = useMemo(() => [...data].filter(a => {
    if (tab === 'CANCELLED') return a.status === 'CANCELLED';
    if (tab === 'UPCOMING') return a.status !== 'CANCELLED' && isUpcoming(a.appointmentDate, a.startTime);
    if (tab === 'PAST') return a.status !== 'CANCELLED' && !isUpcoming(a.appointmentDate, a.startTime);
    return true;
  }).sort((a, b) => `${b.appointmentDate}${b.startTime}`.localeCompare(`${a.appointmentDate}${a.startTime}`)), [data, tab]);
  const cancel = async () => {
    if (!cancelling || busy) return;
    setBusy(true);
    try { await api.cancelAppointment(cancelling.appointmentId); notify('Appointment cancelled. The time slot is available again.'); setCancelling(null); await load(); }
    catch (e) { notify(e instanceof Error ? e.message : 'Could not cancel appointment.', 'error'); }
    finally { setBusy(false); }
  };
  return <div className="space-y-6"><div className="flex flex-wrap items-center justify-between gap-4"><div><p className="eyebrow">Your care history</p><h1 className="page-title mt-2">My appointments.</h1><p className="muted mt-2">View, track, and manage your visits.</p></div><Link to="/patient/doctors" className="btn-primary"><Plus size={18}/> New appointment</Link></div>
    <div className="hide-scrollbar flex gap-2 overflow-x-auto rounded-2xl bg-white p-2 shadow-sm" role="group" aria-label="Appointment filters">{tabs.map(item => <button key={item.key} type="button" onClick={() => setTab(item.key)} aria-pressed={tab === item.key} className={`shrink-0 rounded-xl px-4 py-2.5 text-xs font-bold transition sm:text-sm ${tab === item.key ? 'bg-[#e6f5f0] text-sea' : 'text-muted hover:bg-slate-50'}`}>{item.label}</button>)}</div>
    {error && <ErrorMessage text={error} onRetry={() => void load()}/>}
    {loading ? <Spinner text="Loading appointments..."/> : filtered.length ? <div className="grid gap-4 xl:grid-cols-2">{filtered.map(a => <AppointmentCard appointment={a} key={a.appointmentId} action={['PENDING', 'CONFIRMED'].includes(a.status) && isUpcoming(a.appointmentDate, a.startTime) ? <div className="flex justify-end"><button className="inline-flex min-h-11 items-center gap-2 rounded-xl border border-rose-200 px-4 text-xs font-extrabold text-rose-600 hover:bg-rose-50" onClick={() => setCancelling(a)} type="button"><CalendarX2 size={16}/> Cancel appointment</button></div> : undefined}/>)}</div> : <EmptyState icon={<CalendarClock size={27}/>} title={tab === 'ALL' ? 'No appointments yet' : `No ${tab.toLowerCase()} appointments`} description={tab === 'ALL' ? 'Your appointment history will appear here after your first booking.' : 'Nothing to show in this category.'} action={<Link to="/patient/doctors" className="btn-primary"><Plus size={17}/> Find a doctor</Link>}/>}
    {cancelling && <div className="fixed inset-0 z-[90] flex items-center justify-center bg-ink/60 px-4 py-6" role="presentation" onMouseDown={event => { if (event.target === event.currentTarget && !busy) setCancelling(null); }}><div role="dialog" aria-modal="true" aria-labelledby="cancel-title" className="w-full max-w-[440px] rounded-[28px] bg-white p-6 shadow-2xl sm:p-8"><div className="flex justify-between"><span className="grid h-14 w-14 place-items-center rounded-2xl bg-rose-50 text-rose-500"><CalendarX2 size={26}/></span><button disabled={busy} type="button" onClick={() => setCancelling(null)} className="grid h-10 w-10 place-items-center rounded-xl text-muted hover:bg-slate-100" aria-label="Close dialog"><X size={20}/></button></div><h2 id="cancel-title" className="mt-6 text-2xl font-extrabold text-ink">Cancel this appointment?</h2><p className="muted mt-3">Your booking with <strong>{cancelling.doctorName || 'your doctor'}</strong> on {formatDate(cancelling.appointmentDate)} at {formatTime(cancelling.startTime)} will be cancelled.</p><div className="mt-7 flex flex-col-reverse gap-3 sm:flex-row"><button type="button" disabled={busy} onClick={() => setCancelling(null)} className="btn-outline flex-1">Keep appointment</button><button type="button" disabled={busy} onClick={cancel} className="btn flex-1 bg-rose-600 text-white hover:bg-rose-700">{busy ? 'Cancelling...' : 'Yes, cancel'}</button></div></div></div>}
  </div>;
}
