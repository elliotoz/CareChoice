import { useCallback, useEffect, useMemo, useState } from 'react';
import { CalendarCheck2, ClipboardList, RefreshCw, Search } from 'lucide-react';
import { AppointmentCard } from '../../components/AppointmentCard';
import { EmptyState, ErrorMessage, Spinner } from '../../components/UI';
import { api } from '../../lib/api';
import type { AdminAppointment, AppointmentStatus } from '../../lib/types';
import { isUpcoming } from '../../lib/utils';
import { useToast } from '../../contexts/ToastContext';

type Filter = 'ALL' | AppointmentStatus;
const filters: Filter[] = ['ALL', 'PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED'];
export default function AdminAppointments() {
  const [data, setData] = useState<AdminAppointment[]>([]);
  const [filter, setFilter] = useState<Filter>('ALL');
  const [query, setQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState<string | null>(null);
  const { notify } = useToast();
  const load = useCallback(async () => { setError(''); try { setData(await api.adminAppointments()); } catch (e) { setError(e instanceof Error ? e.message : 'Could not retrieve appointments.'); } finally { setLoading(false); } }, []);
  useEffect(() => { void load(); }, [load]);
  const visible = useMemo(() => data.filter(a => (filter === 'ALL' || a.status === filter) && `${a.patientEmail} ${a.doctorName} ${a.specialty}`.toLowerCase().includes(query.toLowerCase())).sort((a, b) => `${b.appointmentDate}${b.startTime}`.localeCompare(`${a.appointmentDate}${a.startTime}`)), [data, filter, query]);
  const confirm = async (appointmentId: string) => { if (busyId) return; setBusyId(appointmentId); try { await api.confirmAppointment(appointmentId); notify('Appointment confirmed.'); await load(); } catch (e) { notify(e instanceof Error ? e.message : 'Could not confirm appointment.', 'error'); } finally { setBusyId(null); } };
  return <div className="space-y-6"><div className="flex flex-wrap items-center justify-between gap-4"><div><p className="eyebrow">Care operations</p><h1 className="page-title mt-2">Manage appointments.</h1><p className="muted mt-2">Review patient requests and confirm future visits.</p></div><button type="button" onClick={() => void load()} className="btn-outline"><RefreshCw size={17}/> Refresh</button></div>
    <div className="panel space-y-4 !p-4"><div className="relative"><Search size={18} className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"/><input className="input-field !pl-11" placeholder="Search patient email, doctor, or specialty" aria-label="Search appointments" value={query} onChange={e => setQuery(e.target.value)}/></div><div className="hide-scrollbar flex gap-2 overflow-x-auto" role="group" aria-label="Filter by status">{filters.map(f => <button key={f} onClick={() => setFilter(f)} type="button" aria-pressed={filter === f} className={`shrink-0 rounded-xl px-4 py-2.5 text-xs font-bold transition ${filter === f ? 'bg-[#e4f4ee] text-sea' : 'bg-[#f5f7f8] text-muted hover:text-ink'}`}>{f === 'ALL' ? 'All' : f[0] + f.slice(1).toLowerCase()}</button>)}</div></div>
    {error && <ErrorMessage text={error} onRetry={() => void load()}/>}
    {loading ? <Spinner text="Retrieving appointments..."/> : <><p className="text-sm font-bold text-muted">Showing {visible.length} of {data.length} appointments</p>{visible.length ? <div className="grid gap-4 xl:grid-cols-2">{visible.map(a => <AppointmentCard key={a.appointmentId} appointment={a} admin action={a.status === 'PENDING' && isUpcoming(a.appointmentDate, a.startTime) ? <div className="flex justify-end"><button type="button" disabled={busyId === a.appointmentId} onClick={() => void confirm(a.appointmentId)} className="btn-primary"><CalendarCheck2 size={17}/>{busyId === a.appointmentId ? 'Confirming...' : 'Confirm booking'}</button></div> : undefined}/>)}</div> : <EmptyState icon={<ClipboardList size={28}/>} title="No matching appointments" description={data.length ? 'Try adjusting your search or status filter.' : 'Patient bookings will appear here once they are created.'}/> }</>}
  </div>;
}
