import { useEffect, useState } from 'react';
import { ArrowLeft, ArrowRight, CalendarDays, Clock3, Info, ShieldCheck, Stethoscope } from 'lucide-react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { DoctorAvatar, EmptyState, ErrorMessage, Spinner } from '../../components/UI';
import { api } from '../../lib/api';
import type { Availability, Doctor, TimeSlot } from '../../lib/types';
import { formatDate, formatTime, formatWeekday, todayIstanbul, weekdays } from '../../lib/utils';
import { useToast } from '../../contexts/ToastContext';

export default function DoctorBooking() {
  const { doctorId = '' } = useParams<{ doctorId: string }>();
  const [doctor, setDoctor] = useState<Doctor | null>(null);
  const [availability, setAvailability] = useState<Availability[]>([]);
  const [date, setDate] = useState(todayIstanbul());
  const [slots, setSlots] = useState<TimeSlot[]>([]);
  const [selected, setSelected] = useState('');
  const [loadingDoctor, setLoadingDoctor] = useState(true);
  const [loadingSlots, setLoadingSlots] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [doctorError, setDoctorError] = useState('');
  const [slotError, setSlotError] = useState('');
  const [submitError, setSubmitError] = useState('');
  const { notify } = useToast();
  const navigate = useNavigate();
  useEffect(() => { let active = true; Promise.allSettled([api.doctor(doctorId), api.availability(doctorId)]).then(([d, a]) => {
    if (!active) return;
    if (d.status === 'fulfilled') setDoctor(d.value);
    else setDoctorError(d.reason instanceof Error ? d.reason.message : 'Could not load doctor.');
    if (a.status === 'fulfilled') setAvailability(a.value);
  }).finally(() => { if (active) setLoadingDoctor(false); }); return () => { active = false; }; }, [doctorId]);
  useEffect(() => { let active = true; setSelected(''); setSlotError(''); setLoadingSlots(true);
    api.slots(doctorId, date).then(s => { if (active) setSlots(s); }).catch(e => { if (active) { setSlots([]); setSlotError(e.message); } }).finally(() => { if (active) setLoadingSlots(false); });
    return () => { active = false; };
  }, [doctorId, date]);
  const book = async () => {
    if (!selected || submitting) return;
    setSubmitting(true); setSubmitError('');
    try { await api.book({ doctorId, appointmentDate: date, startTime: selected }); notify('Appointment requested. Awaiting administrator confirmation.'); navigate('/patient/appointments'); }
    catch (e) { setSubmitError(e instanceof Error ? e.message : 'Unable to book appointment.'); }
    finally { setSubmitting(false); }
  };
  const chosen = slots.find(s => s.startTime === selected);
  return <div className="space-y-7"><Link to="/patient/doctors" className="inline-flex items-center gap-2 text-sm font-bold text-muted hover:text-sea"><ArrowLeft size={17}/> Back to doctors</Link>
    {doctorError && <ErrorMessage text={doctorError}/>}
    {loadingDoctor ? <Spinner text="Loading doctor profile..."/> : doctor ? <>
      <div className="panel flex flex-col gap-5 sm:flex-row sm:items-center sm:justify-between"><div className="flex items-center gap-5"><DoctorAvatar doctor={doctor}/><div><p className="eyebrow">Book a consultation</p><h1 className="mt-1 text-2xl font-extrabold text-ink">{doctor.fullName}</h1><p className="mt-1.5 flex items-center gap-2 text-sm font-semibold text-sea"><Stethoscope size={16}/>{doctor.specialty}</p></div></div><span className="inline-flex w-fit items-center gap-2 rounded-full bg-[#eaf7f2] px-4 py-2 text-xs font-extrabold text-sea"><Clock3 size={15}/>{doctor.consultationMinutes || 30}-minute visits</span></div>
      <div className="grid gap-6 xl:grid-cols-[minmax(0,1fr)_310px]"><div className="space-y-6"><div className="panel"><div className="mb-5 flex items-start gap-3"><span className="grid h-11 w-11 place-items-center rounded-xl bg-[#e6f6ee] text-sea"><CalendarDays size={22}/></span><div><h2 className="text-lg font-extrabold text-ink">Choose a date</h2><p className="muted mt-1">All times follow Europe/Istanbul.</p></div></div><label htmlFor="booking-date" className="field-label">Appointment date</label><input id="booking-date" type="date" className="input-field max-w-sm" value={date} min={todayIstanbul()} onChange={e => setDate(e.target.value)}/><p className="mt-3 text-sm font-semibold text-[#607e89]">{date ? `${formatWeekday(date)}, ${formatDate(date)}` : 'Select a date'}</p></div>
        <div className="panel"><div className="mb-5 flex items-start gap-3"><span className="grid h-11 w-11 place-items-center rounded-xl bg-[#e6f6ee] text-sea"><Clock3 size={22}/></span><div><h2 className="text-lg font-extrabold text-ink">Choose an available time</h2><p className="muted mt-1">Times shown here are currently bookable.</p></div></div>
          {slotError && <ErrorMessage text={slotError}/>} {loadingSlots ? <Spinner text="Checking available times..."/> : slots.length ? <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-4">{slots.map(slot => <button key={`${slot.startTime}-${slot.endTime}`} type="button" onClick={() => setSelected(slot.startTime)} aria-pressed={selected === slot.startTime} className={`min-h-[52px] rounded-xl border px-3 py-3 text-sm font-bold transition focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-emerald-100 ${selected === slot.startTime ? 'border-sea bg-sea text-white shadow-md' : 'border-slate-200 bg-white text-[#36576a] hover:border-sea hover:bg-emerald-50'}`}>{formatTime(slot.startTime)}</button>)}</div> : <EmptyState icon={<CalendarDays size={28}/>} title="No times available" description="Try another date. The doctor may not work that day, or all available slots may be booked."/>}
        </div></div>
        <div className="space-y-5"><div className="panel xl:sticky xl:top-[105px]"><p className="eyebrow">Appointment summary</p><h2 className="mt-2 text-xl font-extrabold">Your booking</h2><div className="mt-6 space-y-5"><div className="flex gap-3"><CalendarDays size={19} className="shrink-0 text-sea"/><div><p className="text-xs text-muted">Date</p><p className="mt-1 text-sm font-bold">{formatDate(date)}</p></div></div><div className="flex gap-3"><Clock3 size={19} className="shrink-0 text-sea"/><div><p className="text-xs text-muted">Time</p><p className="mt-1 text-sm font-bold">{chosen ? `${formatTime(chosen.startTime)} – ${formatTime(chosen.endTime)}` : 'Select an available time'}</p></div></div><div className="flex gap-3"><Stethoscope size={19} className="shrink-0 text-sea"/><div><p className="text-xs text-muted">Specialist</p><p className="mt-1 text-sm font-bold">{doctor.fullName}</p><p className="text-xs text-muted">{doctor.specialty}</p></div></div></div><div className="mt-6 border-t border-slate-100 pt-5"><p className="mb-4 flex items-start gap-2 rounded-xl bg-[#f0f8f5] p-3 text-xs leading-5 text-[#43786e]"><Info size={16} className="mt-0.5 shrink-0"/> Your booking will start as PENDING until confirmed by an administrator.</p>{submitError && <div className="mb-4"><ErrorMessage text={submitError}/></div>}<button type="button" disabled={!selected || submitting} onClick={book} className="btn-primary w-full">{submitting ? 'Requesting appointment...' : 'Request appointment'}<ArrowRight size={17}/></button><p className="mt-3 flex items-center justify-center gap-1.5 text-[11px] text-muted"><ShieldCheck size={14}/> Protected patient appointment request</p></div></div>
          {availability.length > 0 && <div className="panel !p-5"><h3 className="mb-3 text-sm font-extrabold">Weekly consulting hours</h3><div className="space-y-2">{availability.filter(a => a.active !== false).map((a, i) => <div key={`${a.availabilityId || i}`} className="flex justify-between gap-2 text-xs"><span className="font-semibold text-muted">{weekdays.find(day => day.value === a.dayOfWeek)?.label || `Day ${a.dayOfWeek}`}</span><span className="font-bold text-ink">{formatTime(a.startTime)} – {formatTime(a.endTime)}</span></div>)}</div></div>}
        </div></div>
    </> : <EmptyState icon={<Stethoscope size={27}/>} title="Doctor not found" description="Go back to the directory and choose another doctor." action={<Link to="/patient/doctors" className="btn-primary"><ArrowLeft size={16}/> Doctor directory</Link>}/>}
  </div>;
}
