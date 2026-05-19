import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CitasService } from '../../../core/services/citas.service';

@Component({
  selector: 'app-reprogramar-cita',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './reprogramar-cita.component.html',
  styleUrl: './reprogramar-cita.component.css'
})
export class ReprogramarCitaComponent implements OnInit {
  citaId = 0;
  loading = false;
  error = '';
  success = '';

  nuevaFecha = '';
  nuevaHora = '';
  nuevoSlotId = '';
  minFecha = '';

  constructor(
    private citasService: CitasService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit() {
    this.citaId = Number(this.route.snapshot.paramMap.get('id'));
    const hoy = new Date();
    hoy.setDate(hoy.getDate() + 1);
    this.minFecha = hoy.toISOString().split('T')[0];
  }

  onSubmit() {
    if (!this.nuevaFecha || !this.nuevaHora) {
      this.error = 'Por favor selecciona la nueva fecha y hora.';
      return;
    }

    this.loading = true;
    this.error = '';

    const nuevaFechaHora = `${this.nuevaFecha}T${this.nuevaHora}:00`;
    this.nuevoSlotId = `SLOT-${this.nuevaFecha}-${this.nuevaHora}`;

    this.citasService.reprogramarCita(this.citaId, {
      nuevoSlotId: this.nuevoSlotId,
      nuevaFechaHora
    }).subscribe({
      next: () => {
        this.loading = false;
        this.success = '¡Cita reprogramada exitosamente!';
        setTimeout(() => this.router.navigate(['/dashboard/mis-citas']), 2000);
      },
      error: (err) => {
        this.loading = false;
        this.error = err.error?.message || 'No se pudo reprogramar la cita. Intenta de nuevo.';
      }
    });
  }
}
