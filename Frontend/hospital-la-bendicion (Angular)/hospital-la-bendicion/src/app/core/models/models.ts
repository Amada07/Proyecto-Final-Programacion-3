// Auth models
export interface LoginRequest {
  usuario: string;
  contraseña: string;
}

export interface RegistroRequest {
  usuario: string;
  nombre: string;
  apellido: string;
  contraseña: string;
  rol: number;
}

export interface AuthResponse {
  token: string;
  id: number;
}

// Paciente models
export interface PacienteRequest {
  numeroIdentificacion: string;
  nombre: string;
  apellido: string;
  fechaNacimiento: string;
  direccion: string;
  telefono: string;
  email: string;
  idRecepcionista: number;
  idSeguro: number;
  contraseña: string;
  rol: number;
}

export interface Paciente {
  idPaciente: number;
  numeroIdentificacion: string;
  nombre: string;
  apellido: string;
  fechaNacimiento: string;
  direccion: string;
  telefono: string;
  email: string;
  idSeguro: number;
  fechaRegistro: string;
  idRecepcionista: number;
  idUsuario: number;
}

// Cita models
export interface Cita {
  id: number;
  fechaHora: string;
  especialidad: string;
  medicoAsignado: string;
  estado: string;
  pacienteId: number;
  slotId: string;
}

export interface CitasResponse {
  citasFuturas: Cita[];
  citasPasadas: Cita[];
}

export interface SolicitarCitaRequest {
  pacienteId: number;
  medicoId: number;
  especialidadId: number;
  fecha: string;
  hora: string;
  observaciones: string;
}

export interface ReprogramarCitaRequest {
  nuevoSlotId: string;
  nuevaFechaHora: string;
}

// Medico & Especialidad
export interface Especialidad {
  idEspecialidad: number;
  nombre: string;
  descripcion: string;
}

export interface Medico {
  idMedico: number;
  nombre: string;
  apellido: string;
  idEspecialidad: number;
  disponible: boolean;
  telefono: string;
  email: string;
}
