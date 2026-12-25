import { useState, type FormEvent } from 'react';
import {
  ArrowRight,
  CheckCircle2,
  Eye,
  EyeOff,
  LockKeyhole,
  Mail,
  ShieldCheck,
  UserRound,
  UserRoundPlus
} from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';

import { MarketingLayout } from '../components/Layout';
import { ErrorMessage } from '../components/UI';
import { api } from '../lib/api';
import { useToast } from '../contexts/ToastContext';

export default function Register() {
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [show, setShow] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  const { notify } = useToast();
  const navigate = useNavigate();

  const MIN_PASSWORD_LENGTH = 6;
  const MAX_PASSWORD_LENGTH = 64;
  const MAX_PASSWORD_BYTES = 72;
  const MAX_NAME_LENGTH = 120;

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError('');

    const trimmedName = fullName.trim();

    if (!trimmedName) {
      setError('Full name is required.');
      return;
    }

    if (trimmedName.length > MAX_NAME_LENGTH) {
      setError('Full name must not exceed 120 characters.');
      return;
    }

    if (
      password.length < MIN_PASSWORD_LENGTH ||
      password.length > MAX_PASSWORD_LENGTH
    ) {
      setError('Password must be between 6 and 64 characters.');
      return;
    }

    if (new TextEncoder().encode(password).length > MAX_PASSWORD_BYTES) {
      setError('Password must not exceed 72 UTF-8 bytes.');
      return;
    }

    if (password !== confirm) {
      setError('Passwords do not match.');
      return;
    }

    setBusy(true);

    try {
      await api.register(trimmedName, email.trim(), password);
      notify('Account created. Please sign in.');
      navigate('/login');
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Registration failed.');
    } finally {
      setBusy(false);
    }
  };

  return (
    <MarketingLayout>
      <div className="mx-auto grid min-h-[calc(100vh-160px)] max-w-7xl items-center gap-10 px-5 py-12 sm:px-8 lg:grid-cols-2 lg:gap-20 lg:px-10 lg:py-20">
        <div className="mx-auto w-full max-w-[480px]">
          <p className="eyebrow">Join CareChoice</p>

          <h1 className="mt-3 text-3xl font-extrabold text-ink sm:text-4xl">
            Your care starts here.
          </h1>

          <p className="muted mt-3">
            Create your patient account to browse doctors
            and book appointments.
          </p>

          <form onSubmit={submit} className="mt-8 space-y-5">
            <div>
              <label htmlFor="register-full-name" className="field-label">
                Full name
              </label>

              <div className="relative">
                <UserRound
                  className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  size={18}
                />

                <input
                  id="register-full-name"
                  required
                  type="text"
                  autoComplete="name"
                  maxLength={MAX_NAME_LENGTH}
                  className="input-field !pl-11"
                  placeholder="Your full name"
                  value={fullName}
                  onChange={e => setFullName(e.target.value)}
                />
              </div>
            </div>

            <div>
              <label htmlFor="register-email" className="field-label">
                Email address
              </label>

              <div className="relative">
                <Mail
                  className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  size={18}
                />

                <input
                  id="register-email"
                  required
                  type="email"
                  autoComplete="email"
                  className="input-field !pl-11"
                  placeholder="you@example.com"
                  value={email}
                  onChange={e => setEmail(e.target.value)}
                />
              </div>
            </div>

            <div>
              <label htmlFor="register-password" className="field-label">
                Create password
              </label>

              <div className="relative">
                <LockKeyhole
                  className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
                  size={18}
                />

                <input
                  id="register-password"
                  required
                  minLength={MIN_PASSWORD_LENGTH}
                  maxLength={MAX_PASSWORD_LENGTH}
                  type={show ? 'text' : 'password'}
                  autoComplete="new-password"
                  className="input-field !pl-11 !pr-12"
                  placeholder="6–64 characters"
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                />

                <button
                  type="button"
                  aria-label={show ? 'Hide password' : 'Show password'}
                  onClick={() => setShow(!show)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 rounded-lg p-1.5 text-slate-400"
                >
                  {show ? <EyeOff size={19} /> : <Eye size={19} />}
                </button>
              </div>

              <p className="mt-2 text-xs text-slate-500">
                Use 6–64 characters, up to 72 UTF-8 bytes.
              </p>
            </div>

            <div>
              <label htmlFor="register-confirm" className="field-label">
                Confirm password
              </label>

              <input
                id="register-confirm"
                required
                minLength={MIN_PASSWORD_LENGTH}
                maxLength={MAX_PASSWORD_LENGTH}
                type="password"
                autoComplete="new-password"
                className="input-field"
                placeholder="Re-enter your password"
                value={confirm}
                onChange={e => setConfirm(e.target.value)}
              />
            </div>

            {error && <ErrorMessage text={error} />}

            <button
              disabled={busy}
              type="submit"
              className="btn-primary w-full !py-3.5"
            >
              {busy ? 'Creating account...' : 'Create patient account'}
              <ArrowRight size={18} />
            </button>
          </form>

          <p className="mt-7 text-center text-sm text-muted">
            Already registered?{' '}
            <Link
              to="/login"
              className="font-extrabold text-sea hover:underline"
            >
              Sign in
            </Link>
          </p>
        </div>

        <div className="hidden rounded-[36px] bg-[#e6f5ee] p-10 lg:block">
          <div className="grid h-16 w-16 place-items-center rounded-2xl bg-white text-sea shadow-sm">
            <UserRoundPlus size={32} />
          </div>

          <h2 className="mt-9 max-w-md text-4xl font-extrabold leading-tight text-ink">
            A simpler way to look after your health.
          </h2>

          <p className="muted mt-4 max-w-[420px]">
            With your CareChoice patient account, you can
            manage your healthcare appointments in a few taps.
          </p>

          <div className="mt-10 space-y-3">
            {[
              'See doctors and available time slots',
              'Book appointments online',
              'Track confirmations and visit history',
              'Cancel appointments before they start'
            ].map(item => (
              <div
                key={item}
                className="flex items-center gap-3 rounded-2xl bg-white/80 px-4 py-3 text-sm font-bold text-[#345a60]"
              >
                <CheckCircle2 size={20} className="text-sea" />
                {item}
              </div>
            ))}
          </div>

          <div className="mt-9 flex items-center gap-2 text-xs text-[#4c8276]">
            <ShieldCheck size={18} />
            Your account uses protected server-side sessions.
          </div>
        </div>
      </div>
    </MarketingLayout>
  );
}
