import { AlertCircle, CalendarClock, Check, HeartPulse, Loader2, ShieldCheck, Stethoscope } from 'lucide-react';
import { Link } from 'react-router-dom';
import type { ReactNode } from 'react';
import type { AppointmentStatus, Doctor } from '../lib/types';
import { initials } from '../lib/utils';

export function Logo({ light = false }: { light?: boolean }) {
  return <Link to="/" className="inline-flex items-center gap-2.5" aria-label="CareChoice home">
    <span className="grid h-10 w-10 shrink-0 place-items-center rounded-[14px] bg-[#37bda4] text-white shadow-sm"><HeartPulse size={23} strokeWidth={2.6}/></span>
    <span className={`font-['Manrope'] text-xl font-extrabold tracking-[-.055em] ${light ? 'text-white' : 'text-ink'}`}>Care<span className={light ? 'text-emerald-200' : 'text-sea'}>Choice</span></span>
  </Link>;
}

export function Spinner({ text = 'Loading...' }: { text?: string }) {
  return <div className="flex min-h-[220px] flex-col items-center justify-center gap-3 text-center" role="status">
    <Loader2 className="animate-spin text-sea" size={31}/>
    <p className="muted">{text}</p>
  </div>;
}

export function FullScreenSpinner() {
  return <div className="flex min-h-screen flex-col items-center justify-center gap-5 bg-mist"><Logo/><Spinner text="Connecting to CareChoice..."/></div>;
}

export function ErrorMessage({ text, onRetry }: { text: string; onRetry?: () => void }) {
  return <div role="alert" className="flex flex-col items-start gap-3 rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-800 sm:flex-row sm:items-center">
    <AlertCircle size={19} className="shrink-0 text-rose-600"/>
    <span className="flex-1 leading-6">{text}</span>
    {onRetry && <button type="button" className="font-bold underline underline-offset-4" onClick={onRetry}>Try again</button>}
  </div>;
}

export function EmptyState({ title, description, icon, action }: {
  title: string; description: string; icon?: ReactNode; action?: ReactNode;
}) {
  return <div className="flex flex-col items-center justify-center rounded-3xl border border-dashed border-slate-200 bg-white px-5 py-14 text-center">
    <div className="mb-5 grid h-16 w-16 place-items-center rounded-2xl bg-[#e9f5f1] text-sea">{icon || <CalendarClock size={27}/>}</div>
    <h3 className="text-lg font-extrabold text-ink">{title}</h3>
    <p className="mt-2 max-w-md muted">{description}</p>
    {action && <div className="mt-6">{action}</div>}
  </div>;
}

export function StatusBadge({ status }: { status: AppointmentStatus }) {
  const variants: Record<AppointmentStatus, string> = {
    PENDING: 'bg-amber-50 text-amber-700 ring-amber-200',
    CONFIRMED: 'bg-emerald-50 text-emerald-700 ring-emerald-200',
    CANCELLED: 'bg-slate-100 text-slate-600 ring-slate-200',
    COMPLETED: 'bg-sky-50 text-sky-700 ring-sky-200',
  };
  return <span className={`inline-flex items-center gap-1.5 whitespace-nowrap rounded-full px-3 py-1 text-[11px] font-extrabold tracking-wide ring-1 ring-inset ${variants[status] || variants.PENDING}`}>
    <span className="h-1.5 w-1.5 rounded-full bg-current"/>{status}
  </span>;
}

export function DoctorAvatar({ doctor, size = 'lg' }: { doctor: Partial<Doctor>; size?: 'lg' | 'sm' }) {
  const large = size === 'lg';
  return <div className={`relative grid shrink-0 place-items-center rounded-2xl bg-gradient-to-br from-[#dbf2e8] to-[#c5e7f1] text-[#176c71] ${large ? 'h-[66px] w-[66px]' : 'h-12 w-12'}`}>
    <span className={`${large ? 'text-xl' : 'text-sm'} font-extrabold`}>{initials(doctor.fullName)}</span>
    <span className="absolute -bottom-1 -right-1 grid h-6 w-6 place-items-center rounded-full border-[3px] border-white bg-sea text-white"><Stethoscope size={12} strokeWidth={2.5}/></span>
  </div>;
}

export function MetricCard({ title, value, icon, hint, accent = 'teal' }: { title: string; value: string | number; icon: ReactNode; hint?: string; accent?: 'teal' | 'blue' | 'amber' }) {
  const styles = { teal: 'bg-[#e2f6ed] text-[#138a75]', blue: 'bg-[#e8f1fa] text-[#3778af]', amber: 'bg-[#fff4df] text-[#b67c25]' };
  return <div className="panel flex items-center gap-4 !p-5">
    <div className={`grid h-12 w-12 shrink-0 place-items-center rounded-2xl ${styles[accent]}`}>{icon}</div>
    <div className="min-w-0"><p className="text-xs font-semibold text-muted">{title}</p><p className="mt-0.5 text-2xl font-extrabold text-ink">{value}</p>{hint && <p className="mt-0.5 truncate text-xs text-slate-400">{hint}</p>}</div>
  </div>;
}

export function SectionHeading({ eyebrow, title, description, action }: { eyebrow?: string; title: string; description?: string; action?: ReactNode }) {
  return <div className="mb-5 flex flex-wrap items-end justify-between gap-4">
    <div>{eyebrow && <p className="eyebrow mb-2">{eyebrow}</p>}<h2 className="text-xl font-extrabold text-ink sm:text-2xl">{title}</h2>{description && <p className="muted mt-1.5">{description}</p>}</div>
    {action}
  </div>;
}

export function TrustPills() {
  return <div className="flex flex-wrap gap-3 text-xs font-semibold text-[#446477]">
    <span className="inline-flex items-center gap-1.5"><ShieldCheck size={16} className="text-sea"/> Protected patient access</span>
    <span className="inline-flex items-center gap-1.5"><Check size={16} className="text-sea"/> Book online</span>
    <span className="inline-flex items-center gap-1.5"><HeartPulse size={16} className="text-sea"/> Care that fits you</span>
  </div>;
}
