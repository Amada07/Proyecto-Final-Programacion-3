import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CitasService } from '../../../core/services/citas.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-solicitar-cita',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './solicitar-cita.component.html',
  styleUrl: './solicitar-cita.component.css'
})
export class SolicitarCitaComponent implements OnInit {
  loading = false;
  error = '';
  success = '';

  especialidades = [
    { id: 1, nombre: 'Medicina General' },
    { id: 2, nombre: 'Cardiología' },
    { id: 3, nombre: 'Pediatría' },
    { id: 4, nombre: 'Ginecología' },
    { id: 5, nombre: 'Ortopedia' },
    { id: 6, nombre: 'Neurología' },
    { id: 7, nombre: 'Dermatología' }
  ];

  medicos = [
    { id: 1, nombre: 'Carlos Pérez', especialidadId: 1 },
    { id: 2, nombre: 'Ana Rodríguez', especialidadId: 2 },
    { id: 3, nombre: 'Luis Martínez', especialidadId: 3 }
  ];

  medicosFiltrados: any[] = [];

  // Form
  especialidadId = 0;
  medicoId = 0;
  fecha = '';
  hora = '';
  observaciones = '';
  minFecha = '';

  constructor(
    private citasService: CitasService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit() {
    const hoy = new Date();
    hoy.setDate(hoy.getDate() + 1);
    this.minFecha = hoy.toISOString().split('T')[0];
    this.medicosFiltrados = this.medicos;
  }

  onEspecialidadChange() {
    this.medicoId = 0;
    if (this.especialidadId) {
      this.medicosFiltrados = this.medicos.filter(m => m.especialidadId === Number(this.especialidadId));
    } else {
      this.medicosFiltrados = this.medicos;
    }
  }

  onSubmit() {
    if (!this.especialidadId || !this.medicoId || !this.fecha || !this.hora) {
      this.error = 'Por favor completa todos los campos requeridos.';
      return;
    }

    this.loading = true;
    this.error = '';

    const pacienteId = this.authService.getUserId() || 1;
    const fechaHora = `${this.fecha}T${this.hora}:00`;

    this.citasService.solicitarCita({
      pacienteId,
      medicoId: Number(this.medicoId),
      especialidadId: Number(this.especialidadId),
      fecha: this.fecha,
      hora: this.hora,
      observaciones: this.observaciones
    }).subscribe({
      next: () => {
        this.loading = false;
        this.success = '¡Cita solicitada exitosamente! Te contactaremos para confirmar.';
        setTimeout(() => this.router.navigate(['/dashboard/mis-citas']), 2500);
      },
      error: (err) => {
        this.loading = false;
        this.error = err.error?.message || 'No se pudo solicitar la cita. Intenta de nuevo.';
      }
    });
  }
}
