package gestion;

import java.time.LocalDate;
import modelo.*;

/**
 * Arreglo de ventas y de comprobantes. Aquí están las validaciones de la venta (RF05)
 * y el registro de pagos con emisión de comprobantes (RF06 y RF07).
 */
public class administrador_ventas {
    private static final double MAX_RATIO_CUOTA_INGRESO = 0.30;
    private static final int MIN_CUOTAS = 1;
    private static final int MAX_CUOTAS = 24;

    private Venta[] ventas = new Venta[50];
    private int cantidad = 0;
    private int siguienteContrato = 1;

    private Comprobante[] comprobantes = new Comprobante[100];
    private int cantComprobantes = 0;
    private int siguienteCorrelativo = 1;

    private Venta ultimaVenta;
    private Comprobante ultimoComprobante;

    /**
     * Registra una venta. Devuelve null si se registró, o el mensaje exacto del rechazo.
     * Orden de validaciones: (a) unidad disponible, (b) cuota inicial, (c) cuota mensual <= 30% ingreso,
     * (d) stock de adicionales.
     */
    public String registrarVenta(Cliente cliente, UnidadInmobiliaria unidad, Cliente[] copropietarios,
                                 Adicional[] adicionales, PaqueteAdicionales[] paquetes, Empleado asesor,
                                 double cuotaInicial, int numeroCuotas, LocalDate hoy, LocalDate fechaEntregaProyecto) {
        ultimaVenta = null;
        if (cliente == null) return "Debe seleccionar un cliente.";
        if (unidad == null) return "Debe seleccionar una unidad.";
        if (copropietarios == null) copropietarios = new Cliente[0];
        if (adicionales == null) adicionales = new Adicional[0];
        if (paquetes == null) paquetes = new PaqueteAdicionales[0];
        if (numeroCuotas < MIN_CUOTAS || numeroCuotas > MAX_CUOTAS)
            return "El número de cuotas debe estar entre " + MIN_CUOTAS + " y " + MAX_CUOTAS + ".";
        for (int i = 0; i < copropietarios.length; i++) {
            if (copropietarios[i].getDni().equals(cliente.getDni()))
                return "El cliente titular no puede ser también copropietario.";
        }

        // (a) la unidad debe estar Disponible
        if (!UnidadInmobiliaria.ESTU_DISPONIBLE.equals(unidad.getEstado())) {
            String que = "separado por otro cliente";
            if (UnidadInmobiliaria.ESTU_VENDIDA.equals(unidad.getEstado())) que = "vendido";
            if (UnidadInmobiliaria.ESTU_ENTREGADA.equals(unidad.getEstado())) que = "entregado";
            return "El departamento " + unidad.getCodigo() + " de la Torre " + unidad.getTorre() + " ya fue " + que + ".";
        }

        Venta v = new Venta(siguienteContrato, cliente, unidad, copropietarios, adicionales, paquetes,
                asesor, cuotaInicial, numeroCuotas, hoy);

        // (b) cuota inicial según modalidad
        double minimo = cliente.cuotaInicialMinima(v.getTotal());
        if (cuotaInicial < minimo)
            return "La cuota inicial (" + Moneda.moneda(cuotaInicial) + ") es menor al mínimo requerido ("
                    + Moneda.moneda(minimo) + ") para la modalidad " + cliente.getModalidad() + ".";
        if (cuotaInicial < Venta.MONTO_SEPARACION)
            return "La cuota inicial no puede ser menor al monto de separación (" + Moneda.moneda(Venta.MONTO_SEPARACION) + ").";
        if (cuotaInicial > v.getTotal() - v.getDesembolsoBanco())
            return "La cuota inicial excede lo que debe pagar el cliente directamente ("
                    + Moneda.moneda(v.getTotal() - v.getDesembolsoBanco()) + ").";

        // (c) cuota mensual <= 30% del ingreso familiar
        double tope = cliente.getIngresoFamiliar() * MAX_RATIO_CUOTA_INGRESO;
        if (v.getCuotaMensual() > tope)
            return "La cuota mensual (" + Moneda.moneda(v.getCuotaMensual()) + ") supera el 30% del ingreso mensual familiar ("
                    + Moneda.moneda(tope) + ").";

        LocalDate ultimaCuota = hoy.plusDays(Venta.DIAS_SEPARACION).plusMonths(numeroCuotas);
        if (ultimaCuota.isAfter(fechaEntregaProyecto))
            return "La última cuota directa debe vencer antes de la entrega estimada o en esa misma fecha.";

        // (d) stock de adicionales
        String errStock = reservarStock(unidad, adicionales, paquetes);
        if (errStock != null) return errStock;

        // Todo correcto: se confirma la venta
        v.iniciar(fechaEntregaProyecto);
        unidad.setEstado(UnidadInmobiliaria.ESTU_SEPARADA);
        if (cantidad == ventas.length) {
            Venta[] mayor = new Venta[ventas.length * 2];
            for (int i = 0; i < cantidad; i++) mayor[i] = ventas[i];
            ventas = mayor;
        }
        ventas[cantidad++] = v;
        siguienteContrato++;
        ultimaVenta = v;
        return null;
    }

    /** Descuenta stock; si algo falta, devuelve lo ya descontado (rollback) y da el mensaje. */
    private String reservarStock(UnidadInmobiliaria unidad, Adicional[] adicionales, PaqueteAdicionales[] paquetes) {
        int capacidad = adicionales.length;
        for (int i = 0; i < paquetes.length; i++) {
            if (!unidad.getCodigoProyecto().equals(paquetes[i].getCodigoProyecto()))
                return "El paquete " + paquetes[i].getNombre() + " no pertenece al proyecto de la unidad.";
            capacidad = capacidad + paquetes[i].getItems().length;
        }
        
        Adicional[] reservados = new Adicional[capacidad];
        int n = 0;
        for (int i = 0; i < adicionales.length; i++) {
            if (!adicionales[i].getCodigoProyecto().equals(unidad.getCodigoProyecto())) {
                devolver(reservados, n);
                return "El adicional " + adicionales[i].getNombre() + " no pertenece al proyecto de la unidad.";
            }
            if (!adicionales[i].reservar()) {
                devolver(reservados, n);
                return "No hay disponibilidad de " + adicionales[i].getNombre() + " en este proyecto.";
            }
            reservados[n++] = adicionales[i];
        }
        for (int i = 0; i < paquetes.length; i++) {
            Adicional[] items = paquetes[i].getItems();
            for (int j = 0; j < items.length; j++) {
                if (!items[j].reservar()) {
                    devolver(reservados, n);
                    return "No hay disponibilidad de " + items[j].getNombre() + " para el paquete " + paquetes[i].getNombre() + ".";
                }
                reservados[n++] = items[j];
            }
        }
        return null;
    }

    private void devolver(Adicional[] reservados, int n) {
        for (int i = 0; i < n; i++) reservados[i].liberar();
    }
    
    private boolean soloDigitos(String texto) {
    for (int i = 0; i < texto.length(); i++) {
        char c = texto.charAt(i);
        if (c < '0' || c > '9') return false;
    }
    return true;
    }
    /**
     * Registra el pago de una línea del cronograma y emite el comprobante.
     * tipoComprobante: "Boleta" o "Factura". Para factura se exige RUC (11 dígitos) y razón social.
     */
    public String registrarPago(Venta v, int indiceCuota, LocalDate hoy, String tipoComprobante,
                                String ruc, String razonSocial) {
        ultimoComprobante = null;
        if (v == null) return "Debe seleccionar una venta.";
        boolean factura = "Factura".equals(tipoComprobante);
        if (factura) {
            if (Texto.vacio(ruc) || ruc.length() != 11 || !soloDigitos(ruc)) 
                return "Para emitir Factura, el RUC debe tener 11 dígitos.";
            if (Texto.vacio(razonSocial)) 
                return "Para emitir Factura, la razón social es obligatoria.";
        }
        String err = v.registrarPago(indiceCuota, hoy);
        if (err != null) return err;

        Cuota c = v.getCronograma()[indiceCuota];
        String concepto = c.getConcepto() + " - Contrato " + v.getNumeroContrato() + " - Unidad " + v.getUnidad().getCodigo();
        Cliente cl = v.getCliente();
        Comprobante comp;
        if (factura) {
            comp = new Factura(siguienteCorrelativo, hoy, v.getNumeroContrato(), v.getUnidad().getCodigoProyecto(),
                    cl.getDni(), cl.getNombreCompleto(), concepto, c.getMonto(), c.getMoraPagada(), ruc, razonSocial);
        } else {
            comp = new Boleta(siguienteCorrelativo, hoy, v.getNumeroContrato(), v.getUnidad().getCodigoProyecto(),
                    cl.getDni(), cl.getNombreCompleto(), concepto, c.getMonto(), c.getMoraPagada());
        }
        siguienteCorrelativo++;
        if (cantComprobantes == comprobantes.length) {
            Comprobante[] mayor = new Comprobante[comprobantes.length * 2];
            for (int i = 0; i < cantComprobantes; i++) mayor[i] = comprobantes[i];
            comprobantes = mayor;
        }
        comprobantes[cantComprobantes++] = comp;
        ultimoComprobante = comp;
        return null;
    }

    /** Revisa todas las ventas (desistimiento / morosidad) según la fecha de hoy. */
    public void actualizarEstados(LocalDate hoy) {
        for (int i = 0; i < cantidad; i++) ventas[i].actualizarEstado(hoy);
    }

    public Venta buscarPorContrato(int numero) {
        for (int i = 0; i < cantidad; i++) {
            if (ventas[i].getNumeroContrato() == numero) return ventas[i];
        }
        return null;
    }

    public boolean clienteTieneVentas(String dni) {
        for (int i = 0; i < cantidad; i++) {
            if (ventas[i].getCliente().getDni().equals(dni)) return true;
        }
        return false;
    }

    public Venta[] getVentasDeCliente(String dni) {
        int n = 0;
        for (int i = 0; i < cantidad; i++) {
            if (ventas[i].getCliente().getDni().equals(dni)) n++;
        }
        Venta[] res = new Venta[n];
        int k = 0;
        for (int i = 0; i < cantidad; i++) {
            if (ventas[i].getCliente().getDni().equals(dni)) res[k++] = ventas[i];
        }
        return res;
    }

    public Venta[] getTodas() {
        Venta[] copia = new Venta[cantidad];
        for (int i = 0; i < cantidad; i++) copia[i] = ventas[i];
        return copia;
    }

    public Comprobante[] getComprobantes() {
        Comprobante[] copia = new Comprobante[cantComprobantes];
        for (int i = 0; i < cantComprobantes; i++) copia[i] = comprobantes[i];
        return copia;
    }

    public int getSiguienteContrato() { return siguienteContrato; }
    public Venta getUltimaVenta() { return ultimaVenta; }
    public Comprobante getUltimoComprobante() { return ultimoComprobante; }
}
