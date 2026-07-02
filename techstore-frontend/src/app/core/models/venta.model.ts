export interface DetalleVenta {
  idDetalle?: number;
  idVenta?: number;
  idProducto: number;
  nombreProducto?: string;
  cantidad: number;
  precioUnitario: number;
  descuento?: number;
  subtotal?: number;
}

export interface Venta {
  idVenta?: number;
  nroComprobante: string;
  tipoComprobante?: string;
  fechaVenta?: string;
  idCliente: number;
  nombreCliente?: string;
  subtotal?: number;
  igv?: number;
  total?: number;
  estado?: string;
  observacion?: string;
  detalles?: DetalleVenta[];
  fechaCreacion?: string;
  fechaActualizacion?: string;
  usuarioCreacion?: string;
  usuarioActualizacion?: string;
}
