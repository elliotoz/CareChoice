import { useState, type FormEvent } from 'react';
import {
  ArrowRight,
  Eye,
  EyeOff,
  HeartPulse,
  LockKeyhole,
  Mail,
  ShieldCheck,
} from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import { MarketingLayout } from '../components/Layout';
import { ErrorMessage } from '../components/UI';
import { useAuth } from '../contexts/AuthContext';
import { useToast } from '../contexts/ToastContext';
import type { Role } from '../lib/types';

function dashboardPath(role: Role): string {
  if (role === 'PATIENT') return '/patient';
  if (role === 'DOCTOR') return '/doctor';
  return '/admin';
}

export default function Login() {
  const [role, setRole] = useState<Role>('PATIENT');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  const { signIn, user } = useAuth();
  const { notify } = useToast();
  const navigate = useNavigate();

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError('');
    setBusy(true);

    try {
      await signIn(email.trim(), password, role);
      notify('Welcome back to CareChoice.');
      navigate(dashboardPath(role), { replace: true });
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Unable to sign in.');
    } finally {
      setBusy(false);
    }
  };

  const selectRole = (selectedRole: Role) => {
    setRole(selectedRole);
    setError('');
  };

  const roleLabel =
    role === 'PATIENT'
      ? 'patient'
      : role === 'DOCTOR'
        ? 'doctor'
        : 'administrator';

  return (
    <MarketingLayout>
      <div className="mx-auto grid min-h-[calc(100vh-160px)] max-w-7xl items-center gap-8 px-5 py-12 sm:px-8 lg:grid-cols-2 lg:gap-16 lg:px-10 lg:py-20">
        <div className="hidden rounded-[35px] bg-[#153c4f] p-12 text-white lg:block">
          <span className="grid h-16 w-16 place-items-center rounded-2xl bg-[#287f77]">
            <HeartPulse size={35} />
          </span>

          <p className="eyebrow !text-[#7adac6] mt-12">
            Welcome back
          </p>

          <h1 className="mt-4 text-5xl font-extrabold leading-tight">
            Your care,
            <br />
            <span className="text-[#66d4bc]">
              all in one place.
            </span>
          </h1>

          <p className="mt-5 max-w-sm text-sm leading-8 text-white/65">
            Access your CareChoice workspace to manage healthcare
            appointments and stay connected.
          </p>

          <div className="mt-16 space-y-4 border-t border-white/15 pt-7">
            <p className="flex items-center gap-3 text-sm font-bold">
              <ShieldCheck size={19} className="text-[#78daca]" />
              Protected access to your workspace
            </p>

            <p className="flex items-center gap-3 text-sm font-bold">
              <LockKeyhole size={19} className="text-[#78daca]" />
              Secure server-managed sessions
            </p>
          </div>
        </div>

        <div className="mx-auto w-full max-w-[465px]">
          <p className="eyebrow">CareChoice account</p>

          <h1 className="mt-3 text-3xl font-extrabold text-ink sm:text-4xl">
            Welcome back.
          </h1>

          <p className="muted mt-3">
            Sign in to continue to your workspace.
          </p>

          {user && (
            <div className="mt-5 rounded-xl bg-emerald-50 p-3 text-sm text-sea">
              You're already signed in.{' '}
              <Link
                className="font-bold underline"
                to={dashboardPath(user.role)}
              >
                Go to dashboard
              </Link>
            </div>
          )}

          <div
            className="mt-8 grid grid-cols-3 gap-1 rounded-2xl bg-[#eaf0f1] p-1.5"
            role="group"
            aria-label="Choose account type"
          >
            {(
              [
                ['PATIENT', 'Patient'],
                ['DOCTOR', 'Doctor'],
                ['ADMIN', 'Administrator'],
              ] as const
            ).map(([accountRole, label]) => (
              <button
                key={accountRole}
                type="button"
                onClick={() => selectRole(accountRole)}
                aria-pressed={role === accountRole}
                className={`rounded-xl px-1 py-3 text-xs font-bold transition sm:px-3 sm:text-sm ${
                  role === accountRole
                    ? 'bg-white text-ink shadow-sm'
                    : 'text-muted hover:text-ink'
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          <form onSubmit={submit} className="mt-7 space-y-5">
            <div>
              <label htmlFor="login-email" className="field-label">
                Email address
              </label>

              <div className="relative">
                <Mail
                  className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  size={18}
                />

                <input
                  id="login-email"
                  type="email"
                  autoComplete="email"
                  required
                  className="input-field !pl-11"
                  placeholder="you@example.com"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                />
              </div>
            </div>

            <div>
              <label htmlFor="login-password" className="field-label">
                Password
              </label>

              <div className="relative">
                <LockKeyhole
                  className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  size={18}
                />

                <input
                  id="login-password"
                  type={showPassword ? 'text' : 'password'}
                  autoComplete="current-password"
                  required
                  className="input-field !pl-11 !pr-12"
                  placeholder="Enter your password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                />

                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 rounded-lg p-1.5 text-slate-400 hover:text-ink"
                  aria-label={showPassword ? 'Hide password' : 'Show password'}
                >
                  {showPassword ? (
                    <EyeOff size={19} />
                  ) : (
                    <Eye size={19} />
                  )}
                </button>
              </div>
            </div>

            {error && <ErrorMessage text={error} />}

            <button
              type="submit"
              disabled={busy}
              className="btn-primary w-full !py-3.5"
            >
              {busy ? 'Signing in...' : `Sign in as ${roleLabel}`}
              <ArrowRight size={18} />
            </button>
          </form>

          {role === 'PATIENT' && (
            <p className="mt-7 text-center text-sm text-muted">
              New to CareChoice?{' '}
              <Link
                className="font-extrabold text-sea hover:underline"
                to="/register"
              >
                Create an account
              </Link>
            </p>
          )}

          {role === 'DOCTOR' && (
            <p className="mt-5 rounded-xl bg-[#eaf5f3] p-3 text-center text-xs leading-5 text-[#33746c]">
              Doctor accounts are created by CareChoice administrators.
              Use your registered doctor credentials to sign in.
            </p>
          )}

          {role === 'ADMIN' && (
            <p className="mt-5 rounded-xl bg-[#eaf5f3] p-3 text-center text-xs leading-5 text-[#33746c]">
              Administrator accounts are created by the backend,
              not public registration.
            </p>
          )}
        </div>
      </div>
    </MarketingLayout>
  );
}
