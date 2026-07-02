import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ClienteService } from '../core/services/cliente';
import { Cliente } from '../core/models/cliente.model';

@Component({
  selector: 'app-cliente-list',
  templateUrl: './cliente-list.html',
  standalone: false,
  styleUrl: './cliente-list.css'
})
export class ClienteListComponent implements OnInit {

  clientes: Cliente[] = [];
  clientesFiltrados: Cliente[] = [];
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

  tiposDocumento = ['DNI', 'RUC', 'CE'];

  constructor(
    private clienteService: ClienteService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.cargar();
  }

  private initForm(): void {
    this.form = this.fb.group({
      tipoDocumento: ['DNI', Validators.required],
      nroDocumento:  ['', [Validators.required, Validators.maxLength(20)]],
      nombre:        ['', [Validators.required, Validators.maxLength(100)]],
      apellido:      ['', Validators.maxLength(100)],
      telefono:      ['', Validators.maxLength(20)],
      email:         ['', [Validators.maxLength(100), Validators.email]],
      direccion:     ['', Validators.maxLength(200)]
    });
  }

  cargar(): void {
    this.cargando = true;
    this.clienteService.listar().subscribe({
      next: (data) => {
        this.clientes = data;
        this.filtrar();
        this.cargando = false;
      },
      error: (err) => {
        this.mostrarAlerta('danger', 'Error al cargar clientes: ' + (err.error?.message || err.message));
        this.cargando = false;
      }
    });
  }

  filtrar(): void {
    const t = this.terminoBusqueda.toLowerCase().trim();
    this.clientesFiltrados = t
      ? this.clientes.filter(c =>
          c.nombre.toLowerCase().includes(t) ||
          (c.apellido || '').toLowerCase().includes(t) ||
          c.nroDocumento.toLowerCase().includes(t) ||
          (c.email || '').toLowerCase().includes(t))
      : [...this.clientes];
  }

  abrirCrear(): void {
    this.modoEdicion = false;
    this.idEditando = undefined;
    this.form.reset({ tipoDocumento: 'DNI' });
    this.mostrarModal = true;
  }

  abrirEditar(c: Cliente): void {
    this.modoEdicion = true;
    this.idEditando = c.idCliente;
    this.form.patchValue(c);
    this.mostrarModal = true;
  }

  cerrarModal(): void {
    this.mostrarModal = false;
    this.form.reset();
  }

  guardar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.guardando = true;
    const datos: Cliente = this.form.value;

    const obs = this.modoEdicion && this.idEditando
      ? this.clienteService.actualizar(this.idEditando, datos)
      : this.clienteService.crear(datos);

    obs.subscribe({
      next: () => {
        this.mostrarAlerta('success', this.modoEdicion ? 'Cliente actualizado' : 'Cliente creado');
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

  confirmarEliminar(c: Cliente): void {
    this.idEliminar = c.idCliente;
    this.nombreEliminar = c.nombre + (c.apellido ? ' ' + c.apellido : '');
    this.mostrarConfirmar = true;
  }

  eliminar(): void {
    if (!this.idEliminar) return;
    this.clienteService.eliminar(this.idEliminar).subscribe({
      next: () => {
        this.mostrarAlerta('success', 'Cliente eliminado');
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
