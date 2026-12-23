import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { CalendarClock, CheckCircle2, ClipboardList, Info, Plus, ShieldCheck, UserPlus } from 'lucide-react';
import { DoctorAvatar, ErrorMessage, Spinner } from '../../components/UI';
import { api } from '../../lib/api';
import type { AdminAppointment, AvailabilityPayload, Doctor, DoctorPayload } from '../../lib/types';
import { useToast } from '../../contexts/ToastContext';
import { weekdays } from '../../lib/utils';

type Tab = 'register' | 'availability';
const defaultDoctor: DoctorPayload = { email: '', password: '', fullName: '', specialty: '', consultationMinutes: 30 };
const defaultAvailability: AvailabilityPayload = { dayOfWeek: 1, startTime: '09:00', endTime: '17:00' };

export default function AdminDoctors() {
  const [tab, setTab] = useState<Tab>('register');
  const [doctorForm, setDoctorForm] = useState<DoctorPayload>(defaultDoctor);
  const [availabilityForm, setAvailabilityForm] = useState<AvailabilityPayload>(defaultAvailability);
  const [doctorId, setDoctorId] = useState('');
  const [appointments, setAppointments] = useState<AdminAppointment[]>([]);
  const [newDoctor, setNewDoctor] = useState<Doctor | null>(null);
  const [loadingRecords, setLoadingRecords] = useState(true);
  const [doctorBusy, setDoctorBusy] = useState(false);
  const [availabilityBusy, setAvailabilityBusy] = useState(false);
  const [error, setError] = useState('');
  const { notify } = useToast();
  const load = useCallback(async () => { try { setAppointments(await api.adminAppointments()); } catch { /* Appointments are optional for manual doctor ID entry. */ } finally { setLoadingRecords(false); } }, []);
  useEffect(() => { void load(); }, [load]);
  const knownDoctors = useMemo(() => {
    const index = new Map<string, Doctor>();
    appointments.forEach(a => { if (a.doctorId) index.set(a.doctorId, { doctorId: a.doctorId, fullName: a.doctorName, specialty: a.specialty, consultationMinutes: 30 }); });
    if (newDoctor?.doctorId) index.set(newDoctor.doctorId, newDoctor);
    return [...index.values()].sort((a, b) => a.fullName.localeCompare(b.fullName));
  }, [appointments, newDoctor]);
  const register = async (event: FormEvent) => {
    event.preventDefault(); setError(''); setDoctorBusy(true);
    try {
      const response = await api.createDoctor({ ...doctorForm, consultationMinutes: Number(doctorForm.consultationMinutes) });
      const id = response.doctorId || (response as Doctor & { id?: string }).id;
      const created: Doctor = { doctorId: id || '', fullName: response.fullName || doctorForm.fullName, specialty: response.specialty || doctorForm.specialty, consultationMinutes: response.consultationMinutes || doctorForm.consultationMinutes };
      setNewDoctor(created); setDoctorForm(defaultDoctor);
      if (id) setDoctorId(id);
      notify(`Doctor ${created.fullName} registered successfully.`);
      setTab('availability');
    } catch (e) { setError(e instanceof Error ? e.message : 'Doctor registration failed.'); }
    finally { setDoctorBusy(false); }
  };
  const addAvailability = async (event: FormEvent) => {
    event.preventDefault(); setError('');
    if (!doctorId.trim()) { setError('Enter or select a doctor ID.'); return; }
    if (availabilityForm.endTime <= availabilityForm.startTime) { setError('End time must be after start time.'); return; }
    setAvailabilityBusy(true);
    try { await api.createAvailability(doctorId.trim(), { ...availabilityForm, dayOfWeek: Number(availabilityForm.dayOfWeek), startTime: `${availabilityForm.startTime}:00`.slice(0, 8), endTime: `${availabilityForm.endTime}:00`.slice(0, 8) }); notify('Doctor availability saved. Patients can now see matching time slots.'); }
    catch (e) { setError(e instanceof Error ? e.message : 'Unable to save the schedule.'); }
    finally { setAvailabilityBusy(false); }
  };
  return <div className="space-y-7"><div><p className="eyebrow">Healthcare team</p><h1 className="page-title mt-2">Doctor management.</h1><p className="muted mt-2">Register medical professionals and configure their consultation schedules.</p></div>
    <div className="grid gap-5 lg:grid-cols-[minmax(0,1fr)_315px]"><div className="space-y-5"><div className="grid grid-cols-2 gap-2 rounded-2xl bg-white p-2 shadow-sm" role="group" aria-label="Doctor management actions"><button type="button" className={`flex min-h-12 items-center justify-center gap-2 rounded-xl px-3 text-xs font-extrabold sm:text-sm ${tab === 'register' ? 'bg-[#e5f5ef] text-sea' : 'text-muted hover:bg-slate-50'}`} onClick={() => { setTab('register'); setError(''); }}><UserPlus size={17}/> Register doctor</button><button type="button" className={`flex min-h-12 items-center justify-center gap-2 rounded-xl px-3 text-xs font-extrabold sm:text-sm ${tab === 'availability' ? 'bg-[#e5f5ef] text-sea' : 'text-muted hover:bg-slate-50'}`} onClick={() => { setTab('availability'); setError(''); }}><CalendarClock size={17}/> Set availability</button></div>
      <div className="panel"><div className="mb-7"><p className="eyebrow">{tab === 'register' ? 'New medical professional' : 'Consultation hours'}</p><h2 className="mt-2 text-xl font-extrabold">{tab === 'register' ? 'Register a doctor' : 'Add a weekly schedule'}</h2><p className="muted mt-2">{tab === 'register' ? 'Provide the credentials and specialty for the doctor account.' : 'Choose the doctor, weekday, and working hours. You can add more than one schedule.'}</p></div>
        {error && <div className="mb-5"><ErrorMessage text={error}/></div>}
        {tab === 'register' ? <form onSubmit={register} className="grid gap-5 sm:grid-cols-2"><div className="sm:col-span-2"><label className="field-label" htmlFor="doctor-name">Full name</label><input id="doctor-name" required className="input-field" placeholder="Dr. Sarah Johnson" value={doctorForm.fullName} onChange={e => setDoctorForm({ ...doctorForm, fullName: e.target.value })}/></div>
          <div><label className="field-label" htmlFor="doctor-email">Email address</label><input id="doctor-email" required type="email" className="input-field" placeholder="doctor@example.com" value={doctorForm.email} onChange={e => setDoctorForm({ ...doctorForm, email: e.target.value })}/></div>
          <div><label className="field-label" htmlFor="doctor-specialty">Specialty</label><input id="doctor-specialty" required className="input-field" placeholder="Cardiology" value={doctorForm.specialty} onChange={e => setDoctorForm({ ...doctorForm, specialty: e.target.value })}/></div>
          <div><label className="field-label" htmlFor="doctor-password">Initial password</label><input id="doctor-password" required type="password" minLength={6} maxLength={12} autoComplete="new-password" className="input-field" placeholder="6–12 characters" value={doctorForm.password} onChange={e => setDoctorForm({ ...doctorForm, password: e.target.value })}/></div>
          <div><label className="field-label" htmlFor="doctor-duration">Consultation length</label><select id="doctor-duration" className="input-field" value={doctorForm.consultationMinutes} onChange={e => setDoctorForm({ ...doctorForm, consultationMinutes: Number(e.target.value) })}>{[15, 20, 30, 40, 45, 60].map(min => <option key={min} value={min}>{min} minutes</option>)}</select></div>
          <div className="sm:col-span-2"><button type="submit" disabled={doctorBusy} className="btn-primary w-full sm:w-auto"><UserPlus size={17}/>{doctorBusy ? 'Registering doctor...' : 'Register doctor'}</button></div></form> :
          <form onSubmit={addAvailability} className="space-y-5"><div><label htmlFor="availability-doctor" className="field-label">Doctor ID (UUID)</label><input id="availability-doctor" required className="input-field font-mono !text-xs" placeholder="xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx" value={doctorId} onChange={e => setDoctorId(e.target.value)} pattern="[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"/><p className="mt-2 text-xs text-muted">Use a doctor returned by registration or identified from an existing appointment.</p></div>
            {knownDoctors.length > 0 && <div><label htmlFor="known-doctors" className="field-label">Choose a known doctor</label><select id="known-doctors" className="input-field" value={knownDoctors.some(d => d.doctorId === doctorId) ? doctorId : ''} onChange={e => setDoctorId(e.target.value)}><option value="">Select from existing appointments...</option>{knownDoctors.map(d => <option key={d.doctorId} value={d.doctorId}>{d.fullName} — {d.specialty}</option>)}</select></div>}
            <div><label htmlFor="availability-day" className="field-label">Day of the week</label><select id="availability-day" className="input-field" value={availabilityForm.dayOfWeek} onChange={e => setAvailabilityForm({ ...availabilityForm, dayOfWeek: Number(e.target.value) })}>{weekdays.map(day => <option key={day.value} value={day.value}>{day.label}</option>)}</select></div>
            <div className="grid gap-4 sm:grid-cols-2"><div><label htmlFor="availability-start" className="field-label">Start time</label><input id="availability-start" required type="time" className="input-field" value={availabilityForm.startTime} onChange={e => setAvailabilityForm({ ...availabilityForm, startTime: e.target.value })}/></div><div><label htmlFor="availability-end" className="field-label">End time</label><input id="availability-end" required type="time" className="input-field" value={availabilityForm.endTime} onChange={e => setAvailabilityForm({ ...availabilityForm, endTime: e.target.value })}/></div></div>
            <div className="rounded-xl bg-emerald-50 p-3 text-xs leading-6 text-[#367669]"><Info size={16} className="mr-1 inline"/> Slots are generated from the doctor's availability and consultation length. Time zone: Europe/Istanbul.</div>
            <button type="submit" disabled={availabilityBusy} className="btn-primary w-full sm:w-auto"><Plus size={17}/>{availabilityBusy ? 'Saving schedule...' : 'Add weekly availability'}</button>
          </form>}
      </div></div>
      <div className="space-y-5"><div className="panel !p-5"><div className="flex items-center gap-3"><span className="grid h-11 w-11 place-items-center rounded-xl bg-[#e8f5ee] text-sea"><ShieldCheck size={22}/></span><div><h3 className="text-sm font-extrabold">Administrator-only actions</h3><p className="mt-1 text-xs text-muted">Restricted to authorized staff</p></div></div><p className="muted mt-4">Only administrators can create doctor profiles and working schedules. Patient accounts cannot access these actions.</p></div>
        {newDoctor?.doctorId && <div className="panel !p-5"><div className="mb-4 flex items-center gap-2 text-sea"><CheckCircle2 size={20}/><p className="text-sm font-extrabold">Just registered</p></div><div className="flex items-center gap-3"><DoctorAvatar doctor={newDoctor} size="sm"/><div><p className="text-sm font-extrabold">{newDoctor.fullName}</p><p className="text-xs text-muted">{newDoctor.specialty}</p></div></div><p className="mt-4 break-all rounded-xl bg-mist p-3 font-mono text-[11px] text-muted">{newDoctor.doctorId}</p><button type="button" onClick={() => { setTab('availability'); setDoctorId(newDoctor.doctorId); setError(''); }} className="btn-quiet mt-4 w-full"><CalendarClock size={16}/> Set working hours</button></div>}
        <div className="panel !p-5"><div className="flex items-center gap-2"><ClipboardList size={20} className="text-sea"/><h3 className="text-sm font-extrabold">Known doctors</h3></div><p className="mt-1 text-xs leading-5 text-muted">Shown from appointment records and this session's registrations. A full admin doctor directory requires a separate backend endpoint.</p>{loadingRecords ? <Spinner text="Looking up appointment records..."/> : knownDoctors.length ? <div className="mt-4 space-y-3">{knownDoctors.map(d => <button type="button" key={d.doctorId} onClick={() => { setDoctorId(d.doctorId); setTab('availability'); setError(''); }} className="flex w-full items-center gap-3 rounded-xl border border-slate-100 p-2 text-left hover:border-emerald-200 hover:bg-slate-50"><DoctorAvatar doctor={d} size="sm"/><div className="min-w-0"><p className="truncate text-sm font-extrabold">{d.fullName}</p><p className="truncate text-xs text-muted">{d.specialty}</p></div></button>)}</div> : <p className="muted mt-4">No doctor records available yet.</p>}</div>
      </div></div>
  </div>;
}
