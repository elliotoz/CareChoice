import { useEffect, useMemo, useState } from 'react';
import { ArrowRight, Clock3, Search, SlidersHorizontal, Stethoscope } from 'lucide-react';
import { Link } from 'react-router-dom';
import { DoctorAvatar, EmptyState, ErrorMessage, Spinner } from '../../components/UI';
import { api } from '../../lib/api';
import type { Doctor } from '../../lib/types';

export default function Doctors() {
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [search, setSearch] = useState('');
  const [specialty, setSpecialty] = useState('All specialties');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  useEffect(() => { let active = true; api.doctors().then(list => { if (active) setDoctors(list); }).catch(err => { if (active) setError(err.message); }).finally(() => { if (active) setLoading(false); }); return () => { active = false; }; }, []);
  const specialties = useMemo(() => ['All specialties', ...Array.from(new Set(doctors.map(d => d.specialty).filter(Boolean))).sort()], [doctors]);
  const filtered = useMemo(() => doctors.filter(d => (specialty === 'All specialties' || d.specialty === specialty) && `${d.fullName} ${d.specialty}`.toLowerCase().includes(search.trim().toLowerCase())), [doctors, search, specialty]);
  return <div className="space-y-7"><div><p className="eyebrow">Healthcare professionals</p><h1 className="page-title mt-2">Find your doctor.</h1><p className="muted mt-2">Explore specialists and book an available appointment.</p></div>
    <div className="panel flex flex-col gap-4 !p-4 sm:flex-row sm:!p-5"><div className="relative flex-1"><Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={19}/><input className="input-field !pl-12" placeholder="Search by doctor or specialty..." value={search} onChange={e => setSearch(e.target.value)} aria-label="Search doctors"/></div><div className="relative sm:w-[240px]"><SlidersHorizontal className="pointer-events-none absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18}/><select className="input-field !pl-11" value={specialty} onChange={e => setSpecialty(e.target.value)} aria-label="Filter specialty">{specialties.map(s => <option key={s}>{s}</option>)}</select></div></div>
    {error && <ErrorMessage text={error} onRetry={() => window.location.reload()}/>}
    {loading ? <Spinner text="Finding doctors..."/> : <><div className="flex items-center justify-between"><p className="text-sm font-bold text-[#577583]">{filtered.length} {filtered.length === 1 ? 'doctor' : 'doctors'} found</p><span className="text-xs text-muted">Bookable appointments depend on availability</span></div>
      {filtered.length ? <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">{filtered.map(d => <div key={d.doctorId} className="panel flex flex-col transition hover:border-emerald-100 hover:shadow-lg"><div className="flex items-center gap-4"><DoctorAvatar doctor={d}/><div className="min-w-0"><h3 className="text-base font-extrabold text-ink">{d.fullName}</h3><p className="mt-1 text-sm font-semibold text-sea">{d.specialty}</p></div></div><div className="mt-6 flex flex-wrap items-center gap-2"><span className="inline-flex items-center gap-1.5 rounded-full bg-[#eaf7f2] px-3 py-1.5 text-xs font-bold text-[#287e73]"><Stethoscope size={14}/> Specialist</span><span className="inline-flex items-center gap-1.5 rounded-full bg-slate-100 px-3 py-1.5 text-xs font-bold text-muted"><Clock3 size={14}/>{d.consultationMinutes || 30} min</span></div><p className="muted mt-5 flex-1">Choose a date to see this doctor's available consultation times.</p><Link to={`/patient/doctors/${d.doctorId}`} className="btn-primary mt-5 w-full">View available times <ArrowRight size={17}/></Link></div>)}</div> : <EmptyState icon={<Search size={27}/>} title={doctors.length ? 'No matching doctors' : 'No doctors available yet'} description={doctors.length ? 'Try another search or specialty.' : 'An administrator needs to register doctors first.'} action={doctors.length ? <button className="btn-outline" onClick={() => { setSearch(''); setSpecialty('All specialties'); }}>Clear filters</button> : undefined}/>}
    </>}
  </div>;
}
