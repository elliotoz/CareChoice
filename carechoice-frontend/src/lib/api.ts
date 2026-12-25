import type {
  AdminAppointment,
  Appointment,
  Availability,
  AvailabilityPayload,
  BookingPayload,
  Doctor,
  DoctorAppointment,
  DoctorPayload,
  Role,
  StatusResponse,
  TimeSlot,
} from './types';

export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message);
    this.name = 'ApiError';
  }
}

async function request<T>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const method = (options.method || 'GET').toUpperCase();
  const headers = new Headers(options.headers);

  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  if (
    !['GET', 'HEAD', 'OPTIONS'].includes(method) &&
    path !== '/api/auth/register'
  ) {
    const csrfResponse = await fetch('/api/auth/csrf', {
      credentials: 'include',
    });

    if (!csrfResponse.ok) {
      throw new ApiError(
        csrfResponse.status,
        'Cannot establish a secure session. Please refresh.'
      );
    }

    const csrf = (await csrfResponse.json()) as {
      headerName?: string;
      token?: string;
    };

    if (!csrf.headerName || !csrf.token) {
      throw new ApiError(
        0,
        'The server did not provide a security token.'
      );
    }

    headers.set(csrf.headerName, csrf.token);
  }

  let response: Response;

  try {
    response = await fetch(path, {
      ...options,
      method,
      headers,
      credentials: 'include',
    });
  } catch {
    throw new ApiError(
      0,
      'Cannot reach the CareChoice server. Check that Spring Boot is running on port 8080.'
    );
  }

  const raw = await response.text();
  let result: unknown = null;

  if (raw) {
    try {
      result = JSON.parse(raw);
    } catch {
      result = raw;
    }
  }

  if (!response.ok) {
    const data =
      result && typeof result === 'object'
        ? (result as Record<string, unknown>)
        : {};

    const reason = data.message || data.detail || data.error;

    const message =
      typeof reason === 'string' && reason.trim()
        ? reason
        : response.status === 403
          ? 'Access denied. Check your account and session.'
          : response.status === 401
            ? 'Please sign in again.'
            : `Request failed (HTTP ${response.status}).`;

    throw new ApiError(response.status, message);
  }

  return result as T;
}

function toList<T>(value: unknown): T[] {
  if (Array.isArray(value)) {
    return value as T[];
  }

  if (
    value &&
    typeof value === 'object' &&
    Array.isArray((value as { content?: unknown }).content)
  ) {
    return (value as { content: T[] }).content;
  }

  return [];
}

export const api = {
  register: (fullName: string, email: string, password: string) =>
    request<unknown>('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ fullName, email, password }),
    }),

  login: (email: string, password: string, role: Role) => {
    const path =
      role === 'PATIENT'
        ? '/api/auth/login'
        : role === 'DOCTOR'
          ? '/api/auth/doctor/login'
          : '/api/auth/admin/login';

    return request<unknown>(path, {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });
  },

  logout: () =>
    request<unknown>('/api/auth/logout', {
      method: 'POST',
    }),

  me: () =>
    request<{
      id?: string;
      email: string;
      fullName?: string | null;
    }>('/api/auth/me'),

  updatePatientProfile: (fullName: string) =>
    request<{
      id: string;
      email: string;
      fullName: string;
    }>('/api/auth/profile', {
      method: 'PATCH',
      body: JSON.stringify({ fullName }),
    }),

  doctorMe: () =>
    request<{
      id: string;
      email: string;
      fullName: string;
      role: 'DOCTOR';
      authenticated: boolean;
    }>('/api/auth/doctor/me'),

  doctorAppointments: async () =>
    toList<DoctorAppointment>(
      await request<unknown>('/api/doctor/appointments/my')
    ),

  doctors: async () =>
    toList<Doctor>(
      await request<unknown>('/api/doctors')
    ),

  doctor: (doctorId: string) =>
    request<Doctor>(
      `/api/doctors/${encodeURIComponent(doctorId)}`
    ),

  availability: async (doctorId: string) =>
    toList<Availability>(
      await request<unknown>(
        `/api/doctors/${encodeURIComponent(doctorId)}/availability`
      )
    ),

  slots: async (doctorId: string, date: string) =>
    toList<TimeSlot>(
      await request<unknown>(
        `/api/doctors/${encodeURIComponent(doctorId)}/slots?date=${encodeURIComponent(date)}`
      )
    ),

  book: (body: BookingPayload) =>
    request<Appointment>('/api/appointments', {
      method: 'POST',
      body: JSON.stringify(body),
    }),

  myAppointments: async () =>
    toList<Appointment>(
      await request<unknown>('/api/appointments/my')
    ),

  cancelAppointment: (id: string) =>
    request<StatusResponse>(
      `/api/appointments/${encodeURIComponent(id)}/cancel`,
      {
        method: 'POST',
      }
    ),

  adminAppointments: async () =>
    toList<AdminAppointment>(
      await request<unknown>('/api/admin/appointments')
    ),

  confirmAppointment: (id: string) =>
    request<StatusResponse>(
      `/api/admin/appointments/${encodeURIComponent(id)}/confirm`,
      {
        method: 'POST',
      }
    ),

  createDoctor: (body: DoctorPayload) =>
    request<Doctor & { email?: string }>('/api/admin/doctors', {
      method: 'POST',
      body: JSON.stringify(body),
    }),

  createAvailability: (
    doctorId: string,
    body: AvailabilityPayload
  ) =>
    request<Availability>(
      `/api/admin/doctors/${encodeURIComponent(doctorId)}/availability`,
      {
        method: 'POST',
        body: JSON.stringify(body),
      }
    ),
};
