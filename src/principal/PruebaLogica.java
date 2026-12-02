package principal;

import gestion.DatosPrueba;
import gestion.GestorDeMemoria;
import java.time.LocalDate;
import modelo.*;

/**
 * Prueba por consola (sin ventanas) para comprobar que la lógica de negocio funciona.
 * Ejecútala con clic derecho > Run File y revisa la salida: te sirve de evidencia para el informe.
 */
public class PruebaLogica {
    public static void main(String[] args) {
        GestorDeMemoria s = new GestorDeMemoria();
        DatosPrueba.cargar(s);
        Proyecto p = s.getProyectos().buscar("P001");
        Empleado asesor = s.getEmpleados().buscarPorUsuario("asesor");
        LocalDate hoy = s.hoy();

        System.out.println("== Login incorrecto: " + (s.getEmpleados().autenticar("admin", "xxx") == null ? "ACCESO DENEGADO" : "ERROR"));

        System.out.println("\n== Precios polimórficos");
        mostrarPrecio(p.buscarUnidad("A101"));
        mostrarPrecio(p.buscarUnidad("A701"));
        mostrarPrecio(p.buscarUnidad("A903"));
        mostrarPrecio(p.buscarUnidad("A1001"));

        System.out.println("\n== Venta 1: Jorge (hipotecario) compra A701 + Pack Full Equipado");
        Cliente jorge = s.getClientes().buscarPorDni("20000002");
        UnidadInmobiliaria u1 = p.buscarUnidad("A701");
        PaqueteAdicionales pack = s.getAdicionales().buscarPaquete("Pack Full Equipado");
        String err = s.getVentas().registrarVenta(jorge, u1, null, null, new PaqueteAdicionales[]{pack},
                asesor, 80000, 12, hoy, p.getFechaEntrega());
        System.out.println("Resultado: " + (err == null ? "REGISTRADA" : err));
        Venta v1 = s.getVentas().getUltimaVenta();
        if (v1 != null) {
            System.out.println("Contrato " + v1.getNumeroContrato() + " | Estado: " + v1.getEstado()
                    + " | Unidad: " + u1.getEstado());
            System.out.println("Precio unidad " + Moneda.moneda(v1.getPrecioUnidad())
                    + " | Neto " + Moneda.moneda(v1.getPrecioNeto())
                    + " | IGV " + Moneda.moneda(v1.getIgv())
                    + " | Total " + Moneda.moneda(v1.getTotal())
                    + " | Banco " + Moneda.moneda(v1.getDesembolsoBanco())
                    + " | Cuota mensual " + Moneda.moneda(v1.getCuotaMensual()));
        }

        System.out.println("\n== Venta 2: otro cliente intenta la MISMA unidad");
        Cliente ana = s.getClientes().buscarPorDni("20000001");
        err = s.getVentas().registrarVenta(ana, u1, null, null, null, asesor, 100000, 6, hoy, p.getFechaEntrega());
        System.out.println("Resultado: " + err);

        System.out.println("\n== Venta 3: cliente sin capacidad de pago (Luis, ingreso 4000)");
        err = s.getVentas().registrarVenta(s.getClientes().buscarPorDni("20000004"), p.buscarUnidad("A101"),
                null, null, null, asesor, 60000, 6, hoy, p.getFechaEntrega());
        System.out.println("Resultado: " + err);

        System.out.println("\n== Venta 4: cuota inicial menor al mínimo");
        err = s.getVentas().registrarVenta(jorge, p.buscarUnidad("A102"), null, null, null, asesor, 10000, 12, hoy, p.getFechaEntrega());
        System.out.println("Resultado: " + err);

        System.out.println("\n== Venta 5: Pack Familia (2 estacionamientos) x6 -> se acaba el stock de estacionamientos");
        PaqueteAdicionales familia = s.getAdicionales().buscarPaquete("Pack Familia");
        Cliente ana2 = s.getClientes().buscarPorDni("20000001");
        int i = 0;
        String[] codigos = {"A201", "A202", "A203", "A301", "A302", "A303"};
        for (; i < codigos.length; i++) {
            err = s.getVentas().registrarVenta(ana2, p.buscarUnidad(codigos[i]), null, null,
                    new PaqueteAdicionales[]{familia}, asesor, 330000, 17, hoy, p.getFechaEntrega());
            System.out.println(codigos[i] + " -> " + (err == null ? "REGISTRADA" : err));
        }
        System.out.println("Estacionamientos disponibles: " + s.getAdicionales().buscarAdicional("AD01").getCantidadDisponible());

        System.out.println("\n== Pagos de la venta 1");
        pagar(s, v1, 0, hoy, "Boleta");
        pagar(s, v1, 2, hoy, "Boleta"); // salta la inicial -> debe rechazar
        pagar(s, v1, 1, hoy, "Factura"); // factura sin RUC -> rechaza
        Comprobante c;
        err = s.getVentas().registrarPago(v1, 1, hoy, "Factura", "20512345678", "Inversiones Demo SAC");
        System.out.println("Inicial (Factura): " + (err == null ? "OK" : err));
        c = s.getVentas().getUltimoComprobante();
        if (c != null) System.out.println(c.getTipo() + " " + c.getNumero() + " | subtotal " + c.getSubtotal()
                + " | IGV " + c.getIgv() + " | total " + c.getTotal());
        System.out.println("Estado venta: " + v1.getEstado() + " | Unidad: " + u1.getEstado());

        System.out.println("\n== Avanzo 4 meses sin pagar: morosidad y mora");
        err = s.avanzarDias(125);
        if (err != null) {
        System.out.println("Error: " + err);
        }
        System.out.println("Estado venta: " + v1.getEstado() + " | cuotas vencidas: " + v1.cuotasVencidas(s.hoy())
        + " | mora acumulada: " + Moneda.moneda(v1.moraAcumulada(s.hoy())));

        System.out.println("\n== Separaciones que vencen (15 días) sin firmar");
        Venta vDes = null;
        Venta[] todas = s.getVentas().getTodas();
        for (int k = 0; k < todas.length; k++) {
            if (todas[k].getNumeroContrato() > 1) { vDes = todas[k]; break; }
        }
        if (vDes != null) System.out.println("Contrato " + vDes.getNumeroContrato() + ": " + vDes.getEstado()
                + " | unidad " + vDes.getUnidad().getCodigo() + ": " + vDes.getUnidad().getEstado());
        System.out.println("Estacionamientos disponibles (stock devuelto): " + s.getAdicionales().buscarAdicional("AD01").getCantidadDisponible());

        System.out.println("\n== Entrega sin 100% de avance");
        System.out.println(v1.entregar(p.buscarTorre("A").avancePonderado(), s.hoy()));

        System.out.println("\n== Avance ponderado de la torre A");
        Torre t = p.buscarTorre("A");
        t.registrarAvance(0, 100); t.registrarAvance(1, 100); t.registrarAvance(2, 50);
        System.out.println("Avance ponderado: " + t.avancePonderado() + "%");
    }

    private static void mostrarPrecio(UnidadInmobiliaria u) {
        System.out.println(u + " -> " + Moneda.moneda(u.calcularPrecio()));
    }

    private static void pagar(GestorDeMemoria s, Venta v, int idx, LocalDate hoy, String tipo) {
        String err = s.getVentas().registrarPago(v, idx, hoy, tipo, "", "");
        System.out.println("Pagar línea " + (idx + 1) + " (" + tipo + "): " + (err == null ? "OK" : err));
    }
}
