import { Component, OnInit } from '@angular/core';
import { ProductoService } from '../core/services/producto';
import { CategoriaService } from '../core/services/categoria';
import { ProveedorService } from '../core/services/proveedor';
import { ClienteService } from '../core/services/cliente';
import { VentaService } from '../core/services/venta';

@Component({
  selector: 'app-home',
  templateUrl: './home.html',
  standalone: false,
  styleUrl: './home.css'
})
export class HomeComponent implements OnInit {
  totalProductos = 0;
  totalCategorias = 0;
  totalProveedores = 0;
  totalClientes = 0;
  totalVentas = 0;
  cargando = true;

  constructor(
    private productoService: ProductoService,
    private categoriaService: CategoriaService,
    private proveedorService: ProveedorService,
    private clienteService: ClienteService,
    private ventaService: VentaService
  ) {}

  ngOnInit(): void {
    this.productoService.listar().subscribe({
      next: (data) => { this.totalProductos = data.length; this.cargando = false; },
      error: () => { this.cargando = false; }
    });
    this.categoriaService.listar().subscribe({
      next: (data) => { this.totalCategorias = data.length; },
      error: () => {}
    });
    this.proveedorService.listar().subscribe({
      next: (data) => { this.totalProveedores = data.length; },
      error: () => {}
    });
    this.clienteService.listar().subscribe({
      next: (data) => { this.totalClientes = data.length; },
      error: () => {}
    });
    this.ventaService.listar().subscribe({
      next: (data) => { this.totalVentas = data.length; },
      error: () => {}
    });
  }
}
