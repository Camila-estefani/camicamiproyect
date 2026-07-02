import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ProductoService } from '../core/services/producto';
import { CategoriaService } from '../core/services/categoria';
import { Producto } from '../core/models/producto.model';
import { Categoria } from '../core/models/categoria.model';

@Component({
  selector: 'app-product-list',
  templateUrl: './product-list.html',
  standalone: false,
  styleUrl: './product-list.css'
})
export class ProductListComponent implements OnInit {

  productos: Producto[] = [];
  categorias: Categoria[] = [];
  productosFiltrados: Producto[] = [];
  cargando = false;
  terminoBusqueda = '';

  // Modal CRUD
  mostrarModal = false;
  modoEdicion = false;
  guardando = false;
  form!: FormGroup;
  idEditando?: number;

  // Modal confirmación eliminar
  mostrarConfirmar = false;
  idEliminar?: number;
  nombreEliminar = '';

  // Modal importar CSV
  mostrarImportar = false;
  archivoCSV?: File;
  importando = false;
  resultadoImport: string[] = [];

  // Alertas
  alerta: { tipo: string; mensaje: string } | null = null;

  constructor(
    private productoService: ProductoService,
    private categoriaService: CategoriaService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.cargarCategorias();
    this.cargarProductos();
  }

  private initForm(): void {
    this.form = this.fb.group({
      codigo:      ['', [Validators.required, Validators.maxLength(50)]],
      nombre:      ['', [Validators.required, Validators.maxLength(150)]],
      descripcion: ['', Validators.maxLength(500)],
      precio:      [null, [Validators.required, Validators.min(0.01)]],
      stock:       [null, [Validators.required, Validators.min(0)]],
      idCategoria: [null, Validators.required]
    });
  }

  cargarProductos(): void {
    this.cargando = true;
    this.productoService.listar().subscribe({
      next: (data) => {
        this.productos = data;
        this.filtrar();
        this.cargando = false;
      },
      error: (err) => {
        this.mostrarAlerta('danger', 'Error al cargar productos: ' + (err.error?.message || err.message));
        this.cargando = false;
      }
    });
  }

  cargarCategorias(): void {
    this.categoriaService.listar().subscribe({
      next: (data) => { this.categorias = data; },
      error: () => {}
    });
  }

  filtrar(): void {
    const t = this.terminoBusqueda.toLowerCase().trim();
    if (!t) {
      this.productosFiltrados = [...this.productos];
    } else {
      this.productosFiltrados = this.productos.filter(p =>
        p.nombre.toLowerCase().includes(t) ||
        p.codigo.toLowerCase().includes(t) ||
        (p.nombreCategoria || '').toLowerCase().includes(t)
      );
    }
  }

  // ── CRUD ──────────────────────────────────────

  abrirCrear(): void {
    this.modoEdicion = false;
    this.idEditando = undefined;
    this.form.reset();
    this.mostrarModal = true;
  }

  abrirEditar(p: Producto): void {
    this.modoEdicion = true;
    this.idEditando = p.idProducto;
    this.form.patchValue({
      codigo:      p.codigo,
      nombre:      p.nombre,
      descripcion: p.descripcion,
      precio:      p.precio,
      stock:       p.stock,
      idCategoria: p.idCategoria
    });
    this.mostrarModal = true;
  }

  cerrarModal(): void {
    this.mostrarModal = false;
    this.form.reset();
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.guardando = true;
    const datos: Producto = this.form.value;

    if (this.modoEdicion && this.idEditando) {
      this.productoService.actualizar(this.idEditando, datos).subscribe({
        next: () => {
          this.mostrarAlerta('success', 'Producto actualizado correctamente');
          this.cerrarModal();
          this.cargarProductos();
          this.guardando = false;
        },
        error: (err) => {
          this.mostrarAlerta('danger', err.error?.message || 'Error al actualizar');
          this.guardando = false;
        }
      });
    } else {
      this.productoService.crear(datos).subscribe({
        next: () => {
          this.mostrarAlerta('success', 'Producto creado correctamente');
          this.cerrarModal();
          this.cargarProductos();
          this.guardando = false;
        },
        error: (err) => {
          this.mostrarAlerta('danger', err.error?.message || 'Error al crear');
          this.guardando = false;
        }
      });
    }
  }

  confirmarEliminar(p: Producto): void {
    this.idEliminar = p.idProducto;
    this.nombreEliminar = p.nombre;
    this.mostrarConfirmar = true;
  }

  eliminar(): void {
    if (!this.idEliminar) return;
    this.productoService.eliminar(this.idEliminar).subscribe({
      next: () => {
        this.mostrarAlerta('success', 'Producto eliminado correctamente');
        this.mostrarConfirmar = false;
        this.cargarProductos();
      },
      error: (err) => {
        this.mostrarAlerta('danger', err.error?.message || 'Error al eliminar');
        this.mostrarConfirmar = false;
      }
    });
  }

  // ── Importar CSV ──────────────────────────────

  abrirImportar(): void {
    this.archivoCSV = undefined;
    this.resultadoImport = [];
    this.mostrarImportar = true;
  }

  onArchivoSeleccionado(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.archivoCSV = input.files[0];
    }
  }

  importarCSV(): void {
    if (!this.archivoCSV) return;
    this.importando = true;
    this.productoService.importarCSV(this.archivoCSV).subscribe({
      next: (res) => {
        this.resultadoImport = res.errores || [];
        this.mostrarAlerta('success', res.mensaje);
        this.importando = false;
        this.cargarProductos();
      },
      error: (err) => {
        this.mostrarAlerta('danger', 'Error en importación');
        this.importando = false;
      }
    });
  }

  // ── Exportar ──────────────────────────────────

  exportarExcel(): void { this.productoService.exportarExcel(); }
  exportarPDF(): void   { this.productoService.exportarPDF(); }

  // ── Helpers ───────────────────────────────────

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
