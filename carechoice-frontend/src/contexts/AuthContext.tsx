import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react';

import { api } from '../lib/api';
import type { Role, SessionUser } from '../lib/types';

type AuthContextType = {
  user: SessionUser | null;
  loading: boolean;
  signIn: (email: string, password: string, role: Role) => Promise<void>;
  signOut: () => Promise<void>;
  refresh: () => Promise<void>;
};

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<SessionUser | null>(null);
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    try {
      const patient = await api.me();

      setUser({
        email: patient.email,
        role: 'PATIENT',
        fullName: patient.fullName ?? null,
      });

      return;
    } catch {
    }

    try {
      const doctor = await api.doctorMe();

      setUser({
        email: doctor.email,
        role: 'DOCTOR',
        fullName: doctor.fullName,
      });

      return;
    } catch {
    }

    try {
      await api.adminAppointments();

      setUser({
        email: 'Administrator',
        role: 'ADMIN',
      });

      return;
    } catch {
      setUser(null);
    }
  }, []);

  useEffect(() => {
    let active = true;

    (async () => {
      try {
        await refresh();
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    })();

    return () => {
      active = false;
    };
  }, [refresh]);

  const signIn = async (
    email: string,
    password: string,
    role: Role
  ) => {
    await api.login(email, password, role);

    if (role === 'PATIENT') {
      const patient = await api.me();

      setUser({
        email: patient.email,
        role: 'PATIENT',
        fullName: patient.fullName ?? null,
      });

      return;
    }

    if (role === 'DOCTOR') {
      const doctor = await api.doctorMe();

      setUser({
        email: doctor.email,
        role: 'DOCTOR',
        fullName: doctor.fullName,
      });

      return;
    }

    await api.adminAppointments();

    setUser({
      email,
      role: 'ADMIN',
    });
  };

  const signOut = async () => {
    await api.logout();
    setUser(null);
  };

  const value = useMemo(
    () => ({
      user,
      loading,
      signIn,
      signOut,
      refresh,
    }),
    [user, loading, refresh]
  );

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }

  return context;
}
