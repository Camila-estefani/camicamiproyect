import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { HomeComponent } from './home/home';
import { ProductListComponent } from './product-list/product-list';
import { CategoriaListComponent } from './categoria-list/categoria-list';
import { ProveedorListComponent } from './proveedor-list/proveedor-list';
import { ClienteListComponent } from './cliente-list/cliente-list';
import { VentaListComponent } from './venta-list/venta-list';

const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home',        component: HomeComponent },
  { path: 'productos',   component: ProductListComponent },
  { path: 'categorias',  component: CategoriaListComponent },
  { path: 'proveedores', component: ProveedorListComponent },
  { path: 'clientes',    component: ClienteListComponent },
  { path: 'ventas',      component: VentaListComponent },
  { path: '**', redirectTo: 'home' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
