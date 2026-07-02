import { NgModule, provideBrowserGlobalErrorListeners } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';

import { AppRoutingModule } from './app-routing-module';
import { App } from './app';
import { ProductListComponent } from './product-list/product-list';
import { HeaderComponent } from './header/header';
import { FooterComponent } from './footer/footer';
import { CategoriaListComponent } from './categoria-list/categoria-list';
import { HomeComponent } from './home/home';
import { ProveedorListComponent } from './proveedor-list/proveedor-list';
import { ClienteListComponent } from './cliente-list/cliente-list';
import { VentaListComponent } from './venta-list/venta-list';

@NgModule({
  declarations: [
    App,
    ProductListComponent,
    HeaderComponent,
    FooterComponent,
    CategoriaListComponent,
    HomeComponent,
    ProveedorListComponent,
    ClienteListComponent,
    VentaListComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    FormsModule,
    ReactiveFormsModule,
    HttpClientModule
  ],
  providers: [provideBrowserGlobalErrorListeners()],
  bootstrap: [App],
})
export class AppModule {}
