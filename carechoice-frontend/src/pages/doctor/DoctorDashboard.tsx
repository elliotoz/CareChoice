import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  CalendarCheck,
  CalendarClock,
  CalendarDays,
  ClipboardList,
  Clock3,
  RefreshCw,
  Search,
  Stethoscope,
  UserRound,
  Users,
} from 'lucide-react';

import {
  EmptyState,
  ErrorMessage,
  MetricCard,
  SectionHeading,
  Spinner,
  StatusBadge,
} from '../../components/UI';

import { useAuth } from '../../contexts/AuthContext';
import { api } from '../../lib/api';

import type {
  AppointmentStatus,
  DoctorAppointment,
} from '../../lib/types';

import {
  formatDate,
  formatTime,
  isUpcoming,
} from '../../lib/utils';

type Filter = 'ALL' | AppointmentStatus;

const filters: Filter[] = [
  'ALL',
  'PENDING',
  'CONFIRMED',
  'CANCELLED',
  'COMPLETED',
];

export default function DoctorDashboard() {
  const { user } = useAuth();

  const [appointments, setAppointments] = useState<DoctorAppointment[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');
  const [filter, setFilter] = useState<Filter>('ALL');

  const load = useCallback(async () => {
    setError('');

    try {
      const data = await api.doctorAppointments();
      setAppointments(data);
    } catch (e) {
      setError(
        e instanceof Error
          ? e.message
          : 'Unable to retrieve your appointments.'
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void load();
  }, [load]);

  const upcoming = useMemo(
    () =>
      appointments
        .filter(
          (appointment) =>
            ['PENDING', 'CONFIRMED'].includes(appointment.status) &&
            isUpcoming(
              appointment.appointmentDate,
              appointment.startTime
            )
        )
        .sort((a, b) =>
          `${a.appointmentDate}${a.startTime}`.localeCompare(
            `${b.appointmentDate}${b.startTime}`
          )
        ),
    [appointments]
  );

  const pending = appointments.filter(
    (appointment) => appointment.status === 'PENDING'
  ).length;

  const confirmed = appointments.filter(
    (appointment) => appointment.status === 'CONFIRMED'
  ).length;

  const visible = useMemo(
    () =>
      appointments
        .filter((appointment) => {
          const matchesStatus =
            filter === 'ALL' || appointment.status === filter;

          const matchesSearch =
            `${appointment.patientName} ${appointment.patientEmail}`
              .toLowerCase()
              .includes(query.trim().toLowerCase());

          return matchesStatus && matchesSearch;
        })
        .sort((a, b) =>
          `${b.appointmentDate}${b.startTime}`.localeCompare(
            `${a.appointmentDate}${a.startTime}`
          )
        ),
    [appointments, filter, query]
  );

  const doctorName =
    user?.fullName?.trim() ||
    user?.email?.split('@')[0] ||
    'Doctor';

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <p className="eyebrow">Doctor workspace</p>

          <h1 className="page-title mt-2">
            Welcome, {doctorName}.
          </h1>

          <p className="muted mt-2">
            Manage your schedule and review your patient appointments.
          </p>
        </div>

        <button
          type="button"
          onClick={() => void load()}
          className="btn-outline"
          disabled={loading}
        >
          <RefreshCw size={17} />
          Refresh
        </button>
      </div>

      <div className="relative overflow-hidden rounded-[27px] bg-gradient-to-r from-[#143a4c] to-[#206474] px-6 py-8 text-white sm:px-9">
        <div className="relative flex flex-wrap items-center justify-between gap-5">
          <div>
            <p className="text-xs font-extrabold uppercase tracking-[.16em] text-[#8be4d2]">
              Your medical practice
            </p>

            <h2 className="mt-3 text-2xl font-extrabold sm:text-3xl">
              Your patients. Your schedule.
            </h2>

            <p className="mt-3 max-w-xl text-sm leading-7 text-white/70">
              Stay informed about upcoming consultations and
              appointment requests.
            </p>
          </div>

          <div className="grid h-20 w-20 place-items-center rounded-2xl bg-white/10 text-emerald-200">
            <Stethoscope size={42} />
          </div>
        </div>
      </div>

      {error && (
        <ErrorMessage
          text={error}
          onRetry={() => void load()}
        />
      )}

      {loading ? (
        <Spinner text="Loading your appointments..." />
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <MetricCard
              title="Total appointments"
              value={appointments.length}
              icon={<ClipboardList size={22} />}
            />

            <MetricCard
              title="Upcoming visits"
              value={upcoming.length}
              icon={<CalendarClock size={22} />}
              accent="blue"
            />

            <MetricCard
              title="Pending"
              value={pending}
              icon={<Clock3 size={22} />}
              accent="amber"
            />

            <MetricCard
              title="Confirmed"
              value={confirmed}
              icon={<CalendarCheck size={22} />}
            />
          </div>

          <section>
            <SectionHeading
              title="Upcoming appointments"
              description="Your next scheduled patient consultations."
            />

            {upcoming.length > 0 ? (
              <div className="grid gap-4 xl:grid-cols-2">
                {upcoming.slice(0, 4).map((appointment) => (
                  <AppointmentDetails
                    key={appointment.appointmentId}
                    appointment={appointment}
                  />
                ))}
              </div>
            ) : (
              <EmptyState
                icon={<CalendarDays size={28} />}
                title="No upcoming appointments"
                description="Your future patient bookings will appear here."
              />
            )}
          </section>

          <section className="space-y-5">
            <SectionHeading
              title="All appointments"
              description="Review your assigned patients and appointment history."
            />

            <div className="panel space-y-4 !p-4">
              <div className="relative">
                <Search
                  size={18}
                  className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                />

                <input
                  type="search"
                  className="input-field !pl-11"
                  placeholder="Search patient name or email"
                  aria-label="Search patient appointments"
                  value={query}
                  onChange={(event) => setQuery(event.target.value)}
                />
              </div>

              <div
                className="hide-scrollbar flex gap-2 overflow-x-auto"
                role="group"
                aria-label="Filter appointments by status"
              >
                {filters.map((status) => (
                  <button
                    key={status}
                    type="button"
                    aria-pressed={filter === status}
                    onClick={() => setFilter(status)}
                    className={`shrink-0 rounded-xl px-4 py-2.5 text-xs font-bold transition ${
                      filter === status
                        ? 'bg-[#e4f4ee] text-sea'
                        : 'bg-[#f5f7f8] text-muted hover:text-ink'
                    }`}
                  >
                    {status === 'ALL'
                      ? 'All'
                      : status.charAt(0) +
                        status.slice(1).toLowerCase()}
                  </button>
                ))}
              </div>
            </div>

            <p className="text-sm font-bold text-muted">
              Showing {visible.length} of {appointments.length} appointments
            </p>

            {visible.length > 0 ? (
              <div className="grid gap-4 xl:grid-cols-2">
                {visible.map((appointment) => (
                  <AppointmentDetails
                    key={appointment.appointmentId}
                    appointment={appointment}
                  />
                ))}
              </div>
            ) : (
              <EmptyState
                icon={<Users size={28} />}
                title="No matching appointments"
                description={
                  appointments.length > 0
                    ? 'Try changing your search or status filter.'
                    : 'Patient appointments will appear here once they are booked.'
                }
              />
            )}
          </section>
        </>
      )}
    </div>
  );
}

function AppointmentDetails({
  appointment,
}: {
  appointment: DoctorAppointment;
}) {
  return (
    <div className="rounded-2xl border border-slate-100 bg-white p-5">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div className="flex min-w-0 items-center gap-3">
          <span className="grid h-12 w-12 shrink-0 place-items-center rounded-xl bg-[#eaf4f2] text-sea">
            <UserRound size={22} />
          </span>

          <div className="min-w-0">
            <p className="font-extrabold text-ink">
              {appointment.patientName}
            </p>

            <p className="mt-1 break-all text-xs text-muted">
              {appointment.patientEmail}
            </p>
          </div>
        </div>

        <StatusBadge status={appointment.status} />
      </div>

      <div className="mt-5 grid gap-3 border-t border-slate-100 pt-4 sm:grid-cols-2">
        <div className="flex items-center gap-2 text-sm text-muted">
          <CalendarDays size={17} className="shrink-0 text-sea" />
          <span>{formatDate(appointment.appointmentDate)}</span>
        </div>

        <div className="flex items-center gap-2 text-sm text-muted">
          <Clock3 size={17} className="shrink-0 text-sea" />
          <span>
            {formatTime(appointment.startTime)}
            {' – '}
            {formatTime(appointment.endTime)}
          </span>
        </div>
      </div>

      <p className="mt-3 text-xs text-muted">
        Time zone: {appointment.timeZone}
      </p>
    </div>
  );
}
