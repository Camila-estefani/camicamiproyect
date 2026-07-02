import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CategoriaService } from '../core/services/categoria';
import { Categoria } from '../core/models/categoria.model';

@Component({
  selector: 'app-categoria-list',
  templateUrl: './categoria-list.html',
  standalone: false,
  styleUrl: './categoria-list.css'
})
export class CategoriaListComponent implements OnInit {

  categorias: Categoria[] = [];
  cargando = false;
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
    private categoriaService: CategoriaService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      nombre:      ['', [Validators.required, Validators.maxLength(100)]],
      descripcion: ['', Validators.maxLength(255)]
    });
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.categoriaService.listarTodas().subscribe({
      next: (data) => { this.categorias = data; this.cargando = false; },
      error: (err) => {
        this.mostrarAlerta('danger', 'Error al cargar categorías');
        this.cargando = false;
      }
    });
  }

  abrirCrear(): void {
    this.modoEdicion = false;
    this.idEditando = undefined;
    this.form.reset();
    this.mostrarModal = true;
  }

  abrirEditar(c: Categoria): void {
    this.modoEdicion = true;
    this.idEditando = c.idCategoria;
    this.form.patchValue({ nombre: c.nombre, descripcion: c.descripcion });
    this.mostrarModal = true;
  }

  cerrarModal(): void {
    this.mostrarModal = false;
    this.form.reset();
  }

  guardar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.guardando = true;
    const datos: Categoria = this.form.value;

    if (this.modoEdicion && this.idEditando) {
      this.categoriaService.actualizar(this.idEditando, datos).subscribe({
        next: () => { this.mostrarAlerta('success', 'Categoría actualizada'); this.cerrarModal(); this.cargar(); this.guardando = false; },
        error: (err) => { this.mostrarAlerta('danger', err.error?.message || 'Error al actualizar'); this.guardando = false; }
      });
    } else {
      this.categoriaService.crear(datos).subscribe({
        next: () => { this.mostrarAlerta('success', 'Categoría creada'); this.cerrarModal(); this.cargar(); this.guardando = false; },
        error: (err) => { this.mostrarAlerta('danger', err.error?.message || 'Error al crear'); this.guardando = false; }
      });
    }
  }

  confirmarEliminar(c: Categoria): void {
    this.idEliminar = c.idCategoria;
    this.nombreEliminar = c.nombre;
    this.mostrarConfirmar = true;
  }

  eliminar(): void {
    if (!this.idEliminar) return;
    this.categoriaService.eliminar(this.idEliminar).subscribe({
      next: () => { this.mostrarAlerta('success', 'Categoría eliminada'); this.mostrarConfirmar = false; this.cargar(); },
      error: (err) => { this.mostrarAlerta('danger', err.error?.message || 'Error al eliminar'); this.mostrarConfirmar = false; }
    });
  }

  mostrarAlerta(tipo: string, mensaje: string): void {
    this.alerta = { tipo, mensaje };
    setTimeout(() => { this.alerta = null; }, 4000);
  }

  get f() { return this.form.controls; }

  formatFecha(fecha?: string): string {
    if (!fecha) return '-';
    return new Date(fecha).toLocaleDateString('es-PE', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' });
  }
}
