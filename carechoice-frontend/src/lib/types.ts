export type Role = 'PATIENT' | 'DOCTOR' | 'ADMIN';

export type AppointmentStatus =
  | 'PENDING'
  | 'CONFIRMED'
  | 'CANCELLED'
  | 'COMPLETED';

export interface SessionUser {
  email: string;
  role: Role;
  fullName?: string | null;
}

export interface Doctor {
  doctorId: string;
  fullName: string;
  specialty: string;
  consultationMinutes: number;
  active?: boolean;
}

export interface Availability {
  availabilityId?: string;
  doctorId?: string;
  dayOfWeek: number;
  startTime: string;
  endTime: string;
  active?: boolean;
}

export interface TimeSlot {
  doctorId: string;
  date: string;
  startTime: string;
  endTime: string;
  timeZone?: string;
}

export interface Appointment {
  appointmentId: string;
  patientId?: string;
  doctorId: string;
  doctorName?: string;
  specialty?: string;
  appointmentDate: string;
  startTime: string;
  endTime: string;
  status: AppointmentStatus;
  timeZone?: string;
}

export interface DoctorAppointment {
  appointmentId: string;
  patientId: string;
  patientName: string;
  patientEmail: string;
  doctorId: string;
  appointmentDate: string;
  startTime: string;
  endTime: string;
  status: AppointmentStatus;
  timeZone: string;
}

export interface AdminAppointment extends Appointment {
  patientId: string;
  patientEmail: string;
  doctorName: string;
  specialty: string;
}

export interface BookingPayload {
  doctorId: string;
  appointmentDate: string;
  startTime: string;
}

export interface DoctorPayload {
  email: string;
  password: string;
  fullName: string;
  specialty: string;
  consultationMinutes: number;
}

export interface AvailabilityPayload {
  dayOfWeek: number;
  startTime: string;
  endTime: string;
}

export interface StatusResponse {
  appointmentId: string;
  status: AppointmentStatus;
  message: string;
}
