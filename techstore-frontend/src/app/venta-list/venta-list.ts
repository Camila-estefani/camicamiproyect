import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { VentaService } from '../core/services/venta';
import { ClienteService } from '../core/services/cliente';
import { ProductoService } from '../core/services/producto';
import { Venta, DetalleVenta } from '../core/models/venta.model';
import { Cliente } from '../core/models/cliente.model';
import { Producto } from '../core/models/producto.model';

@Component({
  selector: 'app-venta-list',
  templateUrl: './venta-list.html',
  standalone: false,
  styleUrl: './venta-list.css'
})
export class VentaListComponent implements OnInit {

  ventas: Venta[] = [];
  ventasFiltradas: Venta[] = [];
  cargando = false;
  terminoBusqueda = '';

  // Modal nueva venta
  mostrarModal = false;
  guardando = false;
  form!: FormGroup;
  clientes: Cliente[] = [];
  productos: Producto[] = [];
  detalles: DetalleVenta[] = [];
  productoSelId: number | null = null;
  cantidadDetalle = 1;
  precioDetalle = 0;

  // Modal detalle
  mostrarDetalle = false;
  ventaDetalle?: Venta;

  // Modal confirmar anular
  mostrarConfirmar = false;
  idAnular?: number;
  nroAnular = '';

  alerta: { tipo: string; mensaje: string } | null = null;

  tiposComprobante = ['BOLETA', 'FACTURA'];
  estados = ['PENDIENTE', 'PAGADO', 'ANULADO'];

  constructor(
    private ventaService: VentaService,
    private clienteService: ClienteService,
    private productoService: ProductoService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.cargar();
    this.cargarClientes();
    this.cargarProductos();
  }

  private initForm(): void {
    this.form = this.fb.group({
      nroComprobante:  ['', [Validators.required, Validators.maxLength(20)]],
      tipoComprobante: ['BOLETA', Validators.required],
      idCliente:       [null, Validators.required],
      estado:          ['PENDIENTE'],
      observacion:     ['', Validators.maxLength(300)]
    });
  }

  cargar(): void {
    this.cargando = true;
    this.ventaService.listar().subscribe({
      next: (data) => {
        this.ventas = data;
        this.filtrar();
        this.cargando = false;
      },
      error: (err) => {
        this.mostrarAlerta('danger', 'Error al cargar ventas: ' + (err.error?.message || err.message));
        this.cargando = false;
      }
    });
  }

  cargarClientes(): void {
    this.clienteService.listar().subscribe({
      next: (data) => { this.clientes = data; },
      error: () => {}
    });
  }

  cargarProductos(): void {
    this.productoService.listar().subscribe({
      next: (data) => { this.productos = data; },
      error: () => {}
    });
  }

  filtrar(): void {
    const t = this.terminoBusqueda.toLowerCase().trim();
    this.ventasFiltradas = t
      ? this.ventas.filter(v =>
          v.nroComprobante.toLowerCase().includes(t) ||
          (v.nombreCliente || '').toLowerCase().includes(t) ||
          (v.estado || '').toLowerCase().includes(t))
      : [...this.ventas];
  }

  // ── Nueva Venta ──────────────────────────────

  abrirCrear(): void {
    this.form.reset({ tipoComprobante: 'BOLETA', estado: 'PENDIENTE' });
    this.detalles = [];
    this.productoSelId = null;
    this.cantidadDetalle = 1;
    this.precioDetalle = 0;
    this.mostrarModal = true;
  }

  onProductoChange(): void {
    const prod = this.productos.find(p => p.idProducto === Number(this.productoSelId));
    this.precioDetalle = prod ? prod.precio : 0;
  }

  agregarDetalle(): void {
    if (!this.productoSelId || this.cantidadDetalle < 1 || this.precioDetalle <= 0) return;
    const prod = this.productos.find(p => p.idProducto === Number(this.productoSelId));
    if (!prod) return;

    const existe = this.detalles.findIndex(d => d.idProducto === Number(this.productoSelId));
    if (existe >= 0) {
      this.detalles[existe].cantidad += this.cantidadDetalle;
      this.detalles[existe].subtotal = this.detalles[existe].cantidad * this.detalles[existe].precioUnitario;
    } else {
      this.detalles.push({
        idProducto: Number(this.productoSelId),
        nombreProducto: prod.nombre,
        cantidad: this.cantidadDetalle,
        precioUnitario: this.precioDetalle,
        descuento: 0,
        subtotal: this.cantidadDetalle * this.precioDetalle
      });
    }
    this.productoSelId = null;
    this.cantidadDetalle = 1;
    this.precioDetalle = 0;
  }

  quitarDetalle(index: number): void {
    this.detalles.splice(index, 1);
  }

  get subtotalVenta(): number {
    return this.detalles.reduce((s, d) => s + (d.subtotal || 0), 0);
  }

  get igvVenta(): number {
    return Math.round(this.subtotalVenta * 0.18 * 100) / 100;
  }

  get totalVenta(): number {
    return Math.round((this.subtotalVenta + this.igvVenta) * 100) / 100;
  }

  cerrarModal(): void {
    this.mostrarModal = false;
    this.form.reset();
    this.detalles = [];
  }

  guardar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    if (this.detalles.length === 0) {
      this.mostrarAlerta('danger', 'Debes agregar al menos un producto');
      return;
    }
    this.guardando = true;
    const venta: Venta = {
      ...this.form.value,
      detalles: this.detalles
    };
    this.ventaService.crear(venta).subscribe({
      next: () => {
        this.mostrarAlerta('success', 'Venta registrada correctamente');
        this.cerrarModal();
        this.cargar();
        this.guardando = false;
      },
      error: (err) => {
        this.mostrarAlerta('danger', err.error?.message || 'Error al guardar la venta');
        this.guardando = false;
      }
    });
  }

  // ── Ver Detalle ──────────────────────────────

  verDetalle(v: Venta): void {
    this.ventaService.buscarPorId(v.idVenta!).subscribe({
      next: (data) => {
        this.ventaDetalle = data;
        this.mostrarDetalle = true;
      },
      error: () => { this.mostrarAlerta('danger', 'Error al cargar el detalle'); }
    });
  }

  // ── Anular ───────────────────────────────────

  confirmarAnular(v: Venta): void {
    this.idAnular = v.idVenta;
    this.nroAnular = v.nroComprobante;
    this.mostrarConfirmar = true;
  }

  anular(): void {
    if (!this.idAnular) return;
    this.ventaService.anular(this.idAnular).subscribe({
      next: () => {
        this.mostrarAlerta('success', 'Venta anulada');
        this.mostrarConfirmar = false;
        this.cargar();
      },
      error: (err) => {
        this.mostrarAlerta('danger', err.error?.message || 'Error al anular');
        this.mostrarConfirmar = false;
      }
    });
  }

  // ── Helpers ──────────────────────────────────

  mostrarAlerta(tipo: string, mensaje: string): void {
    this.alerta = { tipo, mensaje };
    setTimeout(() => { this.alerta = null; }, 4000);
  }

  get f() { return this.form.controls; }

  badgeEstado(estado?: string): string {
    if (estado === 'PAGADO') return 'badge-success';
    if (estado === 'ANULADO') return 'badge-danger';
    return 'badge-warning';
  }

  formatFecha(fecha?: string): string {
    if (!fecha) return '-';
    return new Date(fecha).toLocaleDateString('es-PE', {
      day: '2-digit', month: '2-digit', year: 'numeric',
      hour: '2-digit', minute: '2-digit'
    });
  }
}
