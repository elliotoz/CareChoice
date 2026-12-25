import { useEffect, useState, type FormEvent } from 'react';
import { Mail, Save, ShieldCheck, UserRound } from 'lucide-react';
import { useAuth } from '../../contexts/AuthContext';
import { useToast } from '../../contexts/ToastContext';
import { api } from '../../lib/api';

export default function PatientProfile() {
  const { user, refresh } = useAuth();
  const { notify } = useToast();

  const [fullName, setFullName] = useState('');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    setFullName(user?.fullName ?? '');
  }, [user?.fullName]);

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    const name = fullName.trim();

    if (!name) {
      setError('Please enter your full name.');
      return;
    }

    if (name.length > 120) {
      setError('Full name must not exceed 120 characters.');
      return;
    }

    setSaving(true);
    setError('');

    try {
      await api.updatePatientProfile(name);
      await refresh();
      notify('Your profile was updated successfully.', 'success');
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Could not update your profile.'
      );
    } finally {
      setSaving(false);
    }
  };

  const missingName = !user?.fullName?.trim();

  return (
    <div className="mx-auto max-w-4xl space-y-7">
      <div>
        <p className="eyebrow">Account settings</p>
        <h1 className="page-title mt-2">My Profile</h1>
        <p className="muted mt-2">
          Manage your personal information and keep your
          CareChoice account up to date.
        </p>
      </div>

      {missingName && (
        <div className="rounded-2xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900 sm:p-5">
          Your account does not have a saved full name.
          Please enter your name below so your doctor can
          identify you on appointment records.
        </div>
      )}

      <div className="overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-sm">
        <div className="bg-gradient-to-r from-[#15384b] to-[#246274] px-5 py-7 text-white sm:px-8">
          <div className="flex items-center gap-4">
            <div className="grid h-16 w-16 shrink-0 place-items-center rounded-2xl bg-white/15">
              <UserRound size={30} />
            </div>

            <div className="min-w-0">
              <h2 className="break-words text-xl font-bold">
                {user?.fullName?.trim() || 'Complete your profile'}
              </h2>
              <p className="mt-1 break-all text-sm text-white/75">
                {user?.email}
              </p>
            </div>
          </div>
        </div>

        <form
          onSubmit={handleSubmit}
          className="space-y-6 p-5 sm:p-8"
        >
          <div>
            <label
              htmlFor="patient-full-name"
              className="mb-2 block text-sm font-bold text-ink"
            >
              Full name
            </label>

            <div className="relative">
              <UserRound
                size={19}
                className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
              />

              <input
                id="patient-full-name"
                type="text"
                autoComplete="name"
                required
                maxLength={120}
                value={fullName}
                onChange={(event) => {
                  setFullName(event.target.value);
                  setError('');
                }}
                placeholder="Enter your full name"
                className="w-full rounded-xl border border-slate-200 bg-white py-3 pl-12 pr-4 text-sm text-ink outline-none transition focus:border-emerald-500 focus:ring-2 focus:ring-emerald-500/15"
              />
            </div>

            <p className="mt-2 text-xs text-muted">
              This name will appear on your appointment records.
            </p>
          </div>

          <div>
            <label className="mb-2 block text-sm font-bold text-ink">
              Email address
            </label>

            <div className="flex min-h-12 items-center gap-3 rounded-xl border border-slate-200 bg-slate-50 px-4">
              <Mail size={19} className="shrink-0 text-slate-400" />

              <span className="min-w-0 break-all text-sm text-slate-600">
                {user?.email}
              </span>
            </div>

            <p className="mt-2 text-xs text-muted">
              Your email address cannot be changed here.
            </p>
          </div>

          {error && (
            <div
              role="alert"
              className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
            >
              {error}
            </div>
          )}

          <div className="flex flex-col gap-4 border-t border-slate-100 pt-6 sm:flex-row sm:items-center sm:justify-between">
            <div className="flex items-center gap-2 text-xs text-muted">
              <ShieldCheck size={18} className="text-sea" />
              <span>Your account information is protected.</span>
            </div>

            <button
              type="submit"
              disabled={
                saving ||
                !fullName.trim() ||
                fullName.trim() === (user?.fullName ?? '').trim()
              }
              className="btn-primary justify-center disabled:cursor-not-allowed disabled:opacity-50"
            >
              <Save size={18} />
              {saving ? 'Saving...' : 'Save changes'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
