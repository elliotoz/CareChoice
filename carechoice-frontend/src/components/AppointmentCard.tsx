import { CalendarDays, Clock3, Stethoscope, UserRound } from 'lucide-react';
import type { ReactNode } from 'react';
import type { AdminAppointment, Appointment } from '../lib/types';
import { formatDate, formatTime } from '../lib/utils';
import { StatusBadge } from './UI';

export function AppointmentCard({ appointment, action, admin = false }: {
  appointment: Appointment | AdminAppointment;
  action?: ReactNode;
  admin?: boolean;
}) {
  const withAdmin = appointment as AdminAppointment;
  return <div className="rounded-2xl border border-slate-100 bg-white p-4 transition hover:border-emerald-100 sm:p-5">
    <div className="flex flex-wrap items-start justify-between gap-3"><div className="flex min-w-0 items-start gap-3"><span className="grid h-11 w-11 shrink-0 place-items-center rounded-xl bg-[#eaf4f2] text-sea"><Stethoscope size={20}/></span><div className="min-w-0"><p className="font-extrabold text-ink">{appointment.doctorName || 'Doctor appointment'}</p><p className="mt-0.5 text-xs text-muted">{appointment.specialty || 'Medical consultation'}</p></div></div><StatusBadge status={appointment.status}/></div>
    <div className="mt-4 flex flex-wrap gap-x-5 gap-y-2 text-xs font-medium text-[#5e7785]"><span className="inline-flex items-center gap-1.5"><CalendarDays size={15} className="text-sea"/>{formatDate(appointment.appointmentDate)}</span><span className="inline-flex items-center gap-1.5"><Clock3 size={15} className="text-sea"/>{formatTime(appointment.startTime)} – {formatTime(appointment.endTime)}</span>{admin && <span className="inline-flex min-w-0 items-center gap-1.5"><UserRound size={15} className="shrink-0 text-sea"/><span className="break-all">{withAdmin.patientEmail}</span></span>}</div>
    {action && <div className="mt-4 border-t border-slate-100 pt-4">{action}</div>}
  </div>;
}
