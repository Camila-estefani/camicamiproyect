import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ProveedorService } from '../core/services/proveedor';
import { Proveedor } from '../core/models/proveedor.model';

@Component({
  selector: 'app-proveedor-list',
  templateUrl: './proveedor-list.html',
  standalone: false,
  styleUrl: './proveedor-list.css'
})
export class ProveedorListComponent implements OnInit {

  proveedores: Proveedor[] = [];
  proveedoresFiltrados: Proveedor[] = [];
  cargando = false;
  terminoBusqueda = '';

  mostrarModal = false;
  modoEdicion = false;
  guardando = false;
  form!: FormGroup;
  idEditando?: number;

  mostrarConfirmar = false;
  idEliminar?: number;
  nombreEliminar = '';

  alerta: { tipo: string; mensaje: string } | null = null;

  constructor(
    private proveedorService: ProveedorService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.cargar();
  }

  private initForm(): void {
    this.form = this.fb.group({
      ruc:        ['', [Validators.required, Validators.maxLength(20)]],
      razonSocial:['', [Validators.required, Validators.maxLength(150)]],
      telefono:   ['', Validators.maxLength(20)],
      email:      ['', [Validators.maxLength(100), Validators.email]],
      direccion:  ['', Validators.maxLength(200)]
    });
  }

  cargar(): void {
    this.cargando = true;
    this.proveedorService.listar().subscribe({
      next: (data) => {
        this.proveedores = data;
        this.filtrar();
        this.cargando = false;
      },
      error: (err) => {
        this.mostrarAlerta('danger', 'Error al cargar proveedores: ' + (err.error?.message || err.message));
        this.cargando = false;
      }
    });
  }

  filtrar(): void {
    const t = this.terminoBusqueda.toLowerCase().trim();
    this.proveedoresFiltrados = t
      ? this.proveedores.filter(p =>
          p.razonSocial.toLowerCase().includes(t) ||
          p.ruc.toLowerCase().includes(t) ||
          (p.email || '').toLowerCase().includes(t))
      : [...this.proveedores];
  }

  abrirCrear(): void {
    this.modoEdicion = false;
    this.idEditando = undefined;
    this.form.reset();
    this.mostrarModal = true;
  }

  abrirEditar(p: Proveedor): void {
    this.modoEdicion = true;
    this.idEditando = p.idProveedor;
    this.form.patchValue(p);
    this.mostrarModal = true;
  }

  cerrarModal(): void {
    this.mostrarModal = false;
    this.form.reset();
  }

  guardar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.guardando = true;
    const datos: Proveedor = this.form.value;

    const obs = this.modoEdicion && this.idEditando
      ? this.proveedorService.actualizar(this.idEditando, datos)
      : this.proveedorService.crear(datos);

    obs.subscribe({
      next: () => {
        this.mostrarAlerta('success', this.modoEdicion ? 'Proveedor actualizado' : 'Proveedor creado');
        this.cerrarModal();
        this.cargar();
        this.guardando = false;
      },
      error: (err) => {
        this.mostrarAlerta('danger', err.error?.message || 'Error al guardar');
        this.guardando = false;
      }
    });
  }

  confirmarEliminar(p: Proveedor): void {
    this.idEliminar = p.idProveedor;
    this.nombreEliminar = p.razonSocial;
    this.mostrarConfirmar = true;
  }

  eliminar(): void {
    if (!this.idEliminar) return;
    this.proveedorService.eliminar(this.idEliminar).subscribe({
      next: () => {
        this.mostrarAlerta('success', 'Proveedor eliminado');
        this.mostrarConfirmar = false;
        this.cargar();
      },
      error: (err) => {
        this.mostrarAlerta('danger', err.error?.message || 'Error al eliminar');
        this.mostrarConfirmar = false;
      }
    });
  }

  mostrarAlerta(tipo: string, mensaje: string): void {
    this.alerta = { tipo, mensaje };
    setTimeout(() => { this.alerta = null; }, 4000);
  }

  get f() { return this.form.controls; }

  formatFecha(fecha?: string): string {
    if (!fecha) return '-';
    return new Date(fecha).toLocaleDateString('es-PE', {
      day: '2-digit', month: '2-digit', year: 'numeric',
      hour: '2-digit', minute: '2-digit'
    });
  }
}
