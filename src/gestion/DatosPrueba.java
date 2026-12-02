package gestion;

import java.time.LocalDate;
import modelo.*;

/** Carga datos de ejemplo al iniciar (así no empiezas con todo vacío). */
public class DatosPrueba {

    public static void cargar(GestorDeMemoria s) {
        // ---- Empleados (usuario / clave) ----
        s.getEmpleados().registrar(new Administrador("10000001", "Carlos", "Mendoza Ruiz", "admin", "admin123"));
        s.getEmpleados().registrar(new AsesorInmobiliario("10000002", "Lucía", "Paredes Soto", "asesor", "asesor123"));
        s.getEmpleados().registrar(new AsesorInmobiliario("10000003", "Diego", "Ramos Vega", "asesor2", "asesor123"));
        s.getEmpleados().registrar(new IngenieroResidente("10000004", "Marta", "Quispe León", "ingeniero", "ing123", "CIP-123456", "P001"));

        // ---- Proyectos y unidades ----
        Proyecto p1 = new Proyecto("P001", "Condominio Los Jardines", "Av. Primavera 1200", "Surco",
                2, 10, LocalDate.now().plusMonths(18));
        s.getProyectos().registrar(p1);
        cargarUnidades(p1);

        Proyecto p2 = new Proyecto("P002", "Residencial Vista Mar", "Av. La Marina 800", "San Miguel",
                1, 8, LocalDate.now().plusMonths(24));
        s.getProyectos().registrar(p2);
        cargarUnidades(p2);

        // ---- Adicionales y paquetes del proyecto P001 ----
        Adicional est = new Adicional("AD01", "Estacionamiento", 25000, "P001", 10);
        Adicional dep = new Adicional("AD02", "Depósito", 8000, "P001", 5);
        Adicional coc = new Adicional("AD03", "Cocina equipada", 12000, "P001", 20);
        Adicional clo = new Adicional("AD04", "Closets", 6000, "P001", 20);
        Adicional por = new Adicional("AD05", "Mejora de pisos a porcelanato", 9000, "P001", 20);
        s.getAdicionales().registrarAdicional(est);
        s.getAdicionales().registrarAdicional(dep);
        s.getAdicionales().registrarAdicional(coc);
        s.getAdicionales().registrarAdicional(clo);
        s.getAdicionales().registrarAdicional(por);
        s.getAdicionales().registrarPaquete(new PaqueteAdicionales("Pack Full Equipado", "P001",
                new Adicional[]{coc, clo, por}, 24000));
        s.getAdicionales().registrarPaquete(new PaqueteAdicionales("Pack Familia", "P001",
                new Adicional[]{est, est, dep}, 55000));

        // ---- Clientes (uno por modalidad + extras) ----
        s.getClientes().registrar(new ClienteContado("20000001", "Ana", "Torres Gil", "Soltero", "", "",
                "987654321", "ana.torres@mail.com", 60000));
        s.getClientes().registrar(new ClienteHipotecario("20000002", "Jorge", "Salas Díaz", "Casado", "20000099",
                "María Rojas", "987654322", "jorge.salas@mail.com", 25000));
        s.getClientes().registrar(new ClienteMivivienda("20000003", "Rosa", "Vargas Pino", "Soltero", "", "",
                "987654323", "rosa.vargas@mail.com", 12000));
        s.getClientes().registrar(new ClienteHipotecario("20000004", "Luis", "Camacho Ríos", "Conviviente", "20000098",
                "Elena Paz", "987654324", "luis.camacho@mail.com", 4000));
    }

    /** Crea 3 unidades por piso: pisos 1-8 Flat, piso 9 Dúplex, piso 10 (o último) Penthouse. */
    private static void cargarUnidades(Proyecto p) {
        for (int t = 0; t < p.getCantidadTorres(); t++) {
            String torre = p.getTorres()[t].getNombre();
            for (int piso = 1; piso <= p.getCantidadPisos(); piso++) {
                for (int n = 1; n <= 3; n++) {
                    String codigo = torre + (piso * 100 + n);
                    String vista = UnidadInmobiliaria.VISTA_INTERIOR;
                    if (n % 2 == 1) {
                        vista = UnidadInmobiliaria.VISTA_EXTERIOR;
                    }
                    double techada = 55 + n * 10;
                    UnidadInmobiliaria u;
                    if (piso == p.getCantidadPisos()) {
                        u = new Penthouse(codigo, torre, piso, techada + 30, 40, 3, vista, 6500);
                    } else if (piso == p.getCantidadPisos() - 1) {
                        u = new Duplex(codigo, torre, piso, techada + 20, 15, 3, vista, 6500);
                    } else {
                        u = new Flat(codigo, torre, piso, techada, 0, 1 + n, vista, 6500);
                    }
                    p.agregarUnidad(u);
                }
            }
        }
    }
}
