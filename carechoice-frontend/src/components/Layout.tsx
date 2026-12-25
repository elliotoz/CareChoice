import { useState, type ReactNode } from 'react';
import {
  ArrowLeft,
  CalendarDays,
  ClipboardList,
  HeartPulse,
  LayoutDashboard,
  LogOut,
  Menu,
  ShieldCheck,
  Stethoscope,
  UserPlus,
  UserRound,
  X,
} from 'lucide-react';
import { NavLink, Outlet, Link, useNavigate } from 'react-router-dom';
import { Logo } from './UI';
import { useAuth } from '../contexts/AuthContext';
import { useToast } from '../contexts/ToastContext';
import type { Role } from '../lib/types';

const patientLinks = [
  { to: '/patient', label: 'Overview', icon: LayoutDashboard, end: true },
  { to: '/patient/doctors', label: 'Find a doctor', icon: Stethoscope },
  { to: '/patient/appointments', label: 'My appointments', icon: CalendarDays },
  { to: '/patient/profile', label: 'My Profile', icon: UserRound },
];

const doctorLinks = [
  {
    to: '/doctor',
    label: 'Overview & appointments',
    icon: LayoutDashboard,
    end: true,
  },
];

const adminLinks = [
  { to: '/admin', label: 'Overview', icon: LayoutDashboard, end: true },
  { to: '/admin/appointments', label: 'Appointments', icon: ClipboardList },
  { to: '/admin/doctors', label: 'Doctor management', icon: UserPlus },
];

function dashboardPath(role: Role): string {
  if (role === 'PATIENT') return '/patient';
  if (role === 'DOCTOR') return '/doctor';
  return '/admin';
}

export function MarketingLayout({
  children,
}: {
  children: ReactNode;
}) {
  const { user } = useAuth();

  return (
    <div className="min-h-screen bg-mist">
      <header className="relative z-10 border-b border-slate-100 bg-white/95 backdrop-blur">
        <div className="mx-auto flex h-[76px] max-w-7xl items-center justify-between gap-4 px-5 sm:px-8 lg:px-10">
          <Logo />

          <nav
            className="flex items-center gap-2 sm:gap-4"
            aria-label="Main navigation"
          >
            <Link
              to="/"
              className="hidden px-3 py-2 text-sm font-bold text-[#507080] hover:text-sea sm:block"
            >
              Home
            </Link>

            {user ? (
              <Link
                className="btn-primary"
                to={dashboardPath(user.role)}
              >
                My dashboard
              </Link>
            ) : (
              <>
                <Link
                  className="px-2 py-2 text-sm font-bold text-ink hover:text-sea sm:px-3"
                  to="/login"
                >
                  Sign in
                </Link>

                <Link className="btn-primary" to="/register">
                  Get started
                </Link>
              </>
            )}
          </nav>
        </div>
      </header>

      {children}

      <footer className="border-t border-slate-200 bg-white">
        <div className="mx-auto flex max-w-7xl flex-col gap-3 px-6 py-7 text-xs text-muted sm:flex-row sm:items-center sm:justify-between">
          <span>
            © {new Date().getFullYear()} CareChoice · Healthcare appointment management
          </span>

          <span>
            Times displayed in Europe/Istanbul · University project
          </span>
        </div>
      </footer>
    </div>
  );
}

export function DashboardLayout() {
  const [open, setOpen] = useState(false);
  const [signingOut, setSigningOut] = useState(false);

  const { user, signOut } = useAuth();
  const { notify } = useToast();
  const navigate = useNavigate();

  const admin = user?.role === 'ADMIN';
  const doctor = user?.role === 'DOCTOR';

  const links = admin
    ? adminLinks
    : doctor
      ? doctorLinks
      : patientLinks;

  const displayName = admin
    ? 'Administrator'
    : user?.fullName?.trim() || user?.email || 'Patient';

  const avatarInitial = admin
    ? 'A'
    : displayName.charAt(0).toUpperCase();

  const workspaceTitle = admin
    ? 'Administrator workspace'
    : doctor
      ? 'Doctor workspace'
      : 'Patient workspace';

  const exit = async () => {
    setSigningOut(true);

    try {
      await signOut();
      navigate('/login', { replace: true });
    } catch (error) {
      notify(
        error instanceof Error
          ? error.message
          : 'Could not sign out.',
        'error'
      );
    } finally {
      setSigningOut(false);
    }
  };

  const sidebar = (
    <div className="flex h-full flex-col bg-[#15384b] text-white">
      <div className="flex h-[88px] items-center justify-between px-6">
        <Logo light />

        <button
          type="button"
          aria-label="Close menu"
          className="p-2 lg:hidden"
          onClick={() => setOpen(false)}
        >
          <X size={22} />
        </button>
      </div>

      <div className="mx-5 mb-7 rounded-2xl bg-white/[.07] p-3.5">
        <div className="flex items-center gap-3">
          <div className="grid h-11 w-11 shrink-0 place-items-center rounded-xl bg-[#35bfa6] font-extrabold text-[#093e3b]">
            {admin ? (
              <ShieldCheck size={23} />
            ) : doctor ? (
              <Stethoscope size={23} />
            ) : (
              <HeartPulse size={22} />
            )}
          </div>

          <div className="min-w-0">
            <p className="text-xs text-white/60">
              Signed in as
            </p>

            <p className="truncate text-sm font-bold" title={displayName}>
              {displayName}
            </p>

            {doctor && (
              <p className="mt-0.5 text-xs text-emerald-200">
                Doctor account
              </p>
            )}
          </div>
        </div>
      </div>

      <p className="px-7 text-[10px] font-extrabold uppercase tracking-[.2em] text-white/45">
        Workspace
      </p>

      <nav
        className="mt-3 space-y-1 px-4"
        aria-label="Dashboard navigation"
      >
        {links.map(({ to, label, icon: Icon, end }) => (
          <NavLink
            key={to}
            to={to}
            end={end}
            onClick={() => setOpen(false)}
            className={({ isActive }) =>
              `nav-item ${
                isActive
                  ? 'bg-[#2d6170] text-white'
                  : 'text-white/70 hover:bg-white/10 hover:text-white'
              }`
            }
          >
            <Icon size={19} />
            {label}
          </NavLink>
        ))}
      </nav>

      <div className="mt-auto space-y-4 p-5">
        <div className="rounded-2xl bg-[#23566a] p-4">
          <div className="mb-2 text-[#7ee0cf]">
            {doctor ? (
              <Stethoscope size={23} />
            ) : (
              <HeartPulse size={23} />
            )}
          </div>

          <p className="text-sm font-extrabold">
            {doctor
              ? 'Your patients. Your schedule.'
              : 'Your health, your choice.'}
          </p>

          <p className="mt-1 text-xs leading-5 text-white/65">
            {doctor
              ? 'Review your assigned appointments and patient consultations.'
              : 'Simple healthcare scheduling, all in one place.'}
          </p>
        </div>

        <button
          type="button"
          disabled={signingOut}
          onClick={exit}
          className="nav-item w-full text-white/75 hover:bg-white/10"
        >
          <LogOut size={19} />
          {signingOut ? 'Signing out...' : 'Sign out'}
        </button>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen bg-mist lg:flex">
      {open && (
        <button
          type="button"
          onClick={() => setOpen(false)}
          className="fixed inset-0 z-40 bg-ink/60 lg:hidden"
          aria-label="Close navigation overlay"
        />
      )}

      <aside
        className={`fixed inset-y-0 left-0 z-50 w-[275px] transform transition-transform duration-200 lg:sticky lg:top-0 lg:h-screen lg:translate-x-0 ${
          open ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        {sidebar}
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 flex h-[70px] items-center justify-between border-b border-slate-100 bg-white/95 px-5 backdrop-blur sm:px-8 lg:h-[80px] lg:px-10">
          <div className="flex items-center gap-3">
            <button
              type="button"
              className="rounded-lg p-2 text-ink hover:bg-slate-100 lg:hidden"
              aria-label="Open navigation menu"
              onClick={() => setOpen(true)}
            >
              <Menu size={24} />
            </button>

            <span className="hidden text-sm font-semibold text-muted sm:block">
              {workspaceTitle}
            </span>
          </div>

          <div className="flex items-center gap-3">
            <div className="hidden text-right sm:block">
              <p className="text-sm font-bold text-ink">
                {admin ? 'CareChoice Admin' : displayName}
              </p>

              <p className="max-w-[220px] truncate text-xs text-muted">
                {user?.email}
              </p>
            </div>

            <div className="grid h-10 w-10 place-items-center rounded-xl bg-[#e4f5ee] text-sea">
              <span className="text-sm font-extrabold">
                {avatarInitial}
              </span>
            </div>
          </div>
        </header>

        <main className="mx-auto w-full max-w-[1500px] flex-1 px-4 py-6 sm:px-8 sm:py-9 lg:px-10">
          <Outlet />
        </main>

        <footer className="flex flex-wrap items-center justify-between gap-2 border-t border-slate-200 px-5 py-4 text-[11px] text-muted sm:px-8 lg:px-10">
          <span>CareChoice · Healthcare made simpler</span>

          <Link
            to="/"
            className="inline-flex items-center gap-1 hover:text-sea"
          >
            <ArrowLeft size={12} />
            Back to website
          </Link>
        </footer>
      </div>
    </div>
  );
}
