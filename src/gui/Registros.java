package gui;

import gestion.GestorDeMemoria;
import gestion.administrador_adicionales;
import gestion.administrador_clientes;
import gestion.administrador_ventas;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.*;

final class Registros {

    private interface CargaTabla {

        void cargar(Tabla tabla);
    }

    private interface AccionBoton {

        void ejecutar();
    }

    private interface GuardarFormulario {

        void guardar(String[] datos);
    }

    private final JFrame ventana;
    private final GestorDeMemoria sistema;

    Registros(JFrame ventana, GestorDeMemoria sistema, String modulo, JTabbedPane tabs) {
        this.ventana = ventana;
        this.sistema = sistema;
        sistema.getVentas().actualizarEstados(sistema.hoy());
        switch (modulo) {
            case "PROYECTOS":
                proyectos(tabs);
                break;
            case "ADICIONALES":
                adicionales(tabs);
                break;
            case "CLIENTES":
                clientes(tabs);
                break;
            case "VENTAS":
            case "PAGOS":
            case "ESTADO_CUENTA":
            case "ENTREGA":
                ventas(tabs, modulo);
                break;
            case "AVANCE":
                avance(tabs);
                break;
            case "VISTA_TORRES":
                inventario(tabs);
                break;
            case "REPORTES":
                reportes(tabs);
                break;
            default:
                throw new IllegalArgumentException("Módulo desconocido.");
        }
    }

    private final class Tabla extends JPanel {

        private final JTable tabla;
        private final DefaultTableModel modelo;
        private final JPanel botones;
        private final CargaTabla cargar;

        Tabla(JTabbedPane tabs, String titulo, String columnas, CargaTabla cargar) {
            super(new BorderLayout());
            this.cargar = cargar;
            modelo = new DefaultTableModel(columnas.split("\\|"), 0) {
                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }
            };
            int indice = tabs.indexOfTab(titulo);
            if (indice >= 0) {
                JPanel panel = (JPanel) tabs.getComponentAt(indice);
                BorderLayout layout = (BorderLayout) panel.getLayout();
                JScrollPane scroll = (JScrollPane) layout.getLayoutComponent(BorderLayout.CENTER);
                tabla = (JTable) scroll.getViewport().getView();
                botones = (JPanel) layout.getLayoutComponent(BorderLayout.SOUTH);
            } else {
                tabla = new JTable();
                botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
                add(new JScrollPane(tabla), BorderLayout.CENTER);
                add(botones, BorderLayout.SOUTH);
                tabs.addTab(titulo, this);
                indice = tabs.indexOfComponent(this);
            }
            tabla.setModel(modelo);
            tabla.setAutoCreateRowSorter(true);
            tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            Component pestana = tabs.getComponentAt(indice);
            tabs.addChangeListener(new ChangeListener() {
                @Override
                public void stateChanged(ChangeEvent e) {
                    if (tabs.getSelectedComponent() == pestana) {
                        recargar();
                    }
                }
            });
            accion("Actualizar", new AccionBoton() {
                @Override
                public void ejecutar() {
                    recargar();
                }
            });
            recargar();
        }

        void recargar() {
            sistema.getVentas().actualizarEstados(sistema.hoy());
            modelo.setRowCount(0);
            cargar.cargar(this);
        }

        void fila(Object... valores) {
            modelo.addRow(valores);
        }

        String dato(int columna) {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                throw new IllegalArgumentException("Selecciona un registro de la tabla.");
            }
            return tabla.getValueAt(fila, columna).toString();
        }

        void accion(String nombre, AccionBoton accion) {
            JButton boton = new JButton(nombre);
            boton.setIcon(iconoPara(nombre));
            boton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    try {
                        accion.ejecutar();
                    } catch (NumberFormatException ex) {
                        mensaje("Revisa los campos numéricos.", true);
                    } catch (DateTimeParseException ex) {
                        mensaje("Usa el formato AAAA-MM-DD para las fechas.", true);
                    } catch (IllegalArgumentException ex) {
                        mensaje(ex.getMessage(), true);
                    }
                }
            });
            botones.add(boton);
        }

        void guardar(String error) {
            if (error != null) {
                throw new IllegalArgumentException(error);
            }
            recargar();
            mensaje("Registro guardado.", false);
        }

        boolean confirmarEliminacion() {
            return JOptionPane.showConfirmDialog(ventana, "¿Eliminar el registro seleccionado?",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
        }
    }

    private Icon iconoPara(String nombre) {
        String archivo = "";
        if (nombre.equals("Registrar")) {
            archivo = "informacion.png";
        }
        if (nombre.equals("Modificar")) {
            archivo = "modificar.png";
        }
        if (nombre.equals("Eliminar")) {
            archivo = "eliminar.png";
        }
        if (nombre.equals("Actualizar")) {
            archivo = "actualizar.png";
        }
        if (archivo.equals("")) {
            return null;
        }
        return new ImageIcon(getClass().getResource("/imagenes/" + archivo));
    }

    private void mensaje(String texto, boolean error) {
        JOptionPane.showMessageDialog(ventana, texto, error ? "Revisa el registro" : ventana.getTitle(),
                error ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    private void formulario(String titulo, String etiquetas, GuardarFormulario guardar, Object... iniciales) {
        String[] nombres = etiquetas.split("\\|");
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 5));
        JTextField[] campos = new JTextField[nombres.length];
        for (int i = 0; i < nombres.length; i++) {
            campos[i] = new JTextField(i < iniciales.length ? String.valueOf(iniciales[i]) : "", 22);
            JLabel etiqueta = new JLabel(nombres[i]);
            etiqueta.setLabelFor(campos[i]);
            panel.add(etiqueta);
            panel.add(campos[i]);
        }
        while (JOptionPane.showConfirmDialog(ventana, panel, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String[] datos = new String[campos.length];
            for (int i = 0; i < datos.length; i++) {
                datos[i] = campos[i].getText().trim();
            }
            try {
                guardar.guardar(datos);
                return;
            } catch (NumberFormatException ex) {
                mensaje("Revisa los campos numéricos.", true);
            } catch (DateTimeParseException ex) {
                mensaje("Usa el formato AAAA-MM-DD para las fechas.", true);
            } catch (IllegalArgumentException ex) {
                mensaje(ex.getMessage(), true);
            }
        }
    }

    private static int entero(String texto) {
        return Integer.parseInt(texto);
    }

    private static double decimal(String texto) {
        double valor = Double.parseDouble(texto.replace(',', '.'));
        if (!Double.isFinite(valor)) {
            throw new NumberFormatException();
        }
        return valor;
    }

    private Proyecto proyecto(String codigo) {
        Proyecto p = sistema.getProyectos().buscar(codigo);
        if (p == null) {
            throw new IllegalArgumentException("No existe el proyecto " + codigo + ".");
        }
        return p;
    }

    private void proyectos(JTabbedPane tabs) {
        Tabla proyectos = new Tabla(tabs, "Proyectos", "Código|Condominio|Dirección|Distrito|Torres|Pisos|Entrega",
                new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                for (Proyecto p : sistema.getProyectos().getTodos()) {
                    t.fila(p.getCodigo(), p.getNombre(), p.getDireccion(), p.getDistrito(),
                            p.getCantidadTorres(), p.getCantidadPisos(), p.getFechaEntrega());
                }
            }
        });
        String campos = "Condominio|Dirección|Distrito|Cantidad de torres|Pisos por torre|Entrega (AAAA-MM-DD)";
        proyectos.accion("Registrar", new AccionBoton() {
            @Override
            public void ejecutar() {
                formulario("Registrar proyecto", "Código|" + campos,
                        new GuardarFormulario() {
                    @Override
                    public void guardar(String[] d) {
                        proyectos.guardar(sistema.getProyectos().registrar(new Proyecto(d[0], d[1], d[2],
                                d[3], entero(d[4]), entero(d[5]), LocalDate.parse(d[6]))));
                    }
                });
            }
        });
        proyectos.accion("Modificar", new AccionBoton() {
            @Override
            public void ejecutar() {
                Proyecto p = proyecto(proyectos.dato(0));
                formulario("Modificar " + p.getCodigo(), campos, new GuardarFormulario() {
                    @Override
                    public void guardar(String[] d) {
                        proyectos.guardar(p.actualizar(
                                d[0], d[1], d[2], entero(d[3]), entero(d[4]), LocalDate.parse(d[5])));
                    }
                },
                        p.getNombre(), p.getDireccion(), p.getDistrito(), p.getCantidadTorres(),
                        p.getCantidadPisos(), p.getFechaEntrega());
            }
        });
        proyectos.accion("Eliminar", new AccionBoton() {
            @Override
            public void ejecutar() {
                String codigo = proyectos.dato(0);
                for (Venta v : sistema.getVentas().getTodas()) {
                    if (codigo.equals(v.getUnidad().getCodigoProyecto())) {
                        throw new IllegalArgumentException("El proyecto ya tiene contratos registrados.");
                    }
                }
                for (Empleado e : sistema.getEmpleados().getTodos()) {
                    if (e instanceof IngenieroResidente
                            && codigo.equals(((IngenieroResidente) e).getCodigoProyecto())) {
                        throw new IllegalArgumentException("Reasigna al ingeniero del proyecto antes de eliminarlo.");
                    }
                }
                if (sistema.getAdicionales().getAdicionalesDeProyecto(codigo).length > 0) {
                    throw new IllegalArgumentException("El proyecto tiene adicionales registrados.");
                }
                if (proyectos.confirmarEliminacion()) {
                    proyectos.guardar(sistema.getProyectos().eliminar(codigo));
                }
            }
        });

        Tabla unidades = tablaUnidades(tabs);
        String datos = "Código de unidad|Tipo (Flat, Dúplex, Penthouse)|Torre (A, B, ...)|Piso|Área techada (m²)"
                + "|Área libre (m²)|Dormitorios|Vista (Exterior o Interior)|Precio por m² (S/)";
        unidades.accion("Registrar", new AccionBoton() {
            @Override
            public void ejecutar() {
                formulario("Registrar unidad", "Código de proyecto|" + datos, new GuardarFormulario() {
                    @Override
                    public void guardar(String[] d) {
                        Proyecto p = proyecto(d[0]);
                        unidades.guardar(p.agregarUnidad(crearUnidad(d, 1)));
                    }
                });
            }
        });
        unidades.accion("Modificar", new AccionBoton() {
            @Override
            public void ejecutar() {
                Proyecto p = proyecto(unidades.dato(0));
                UnidadInmobiliaria u = p.buscarUnidad(unidades.dato(3));
                formulario("Modificar unidad", datos, new GuardarFormulario() {
                    @Override
                    public void guardar(String[] d) {
                        unidades.guardar(p.modificarUnidad(u.getCodigo(), crearUnidad(d, 0)));
                    }
                },
                        u.getCodigo(), u.getTipo(), u.getTorre(), u.getPiso(), u.getAreaTechada(),
                        u.getAreaLibre(), u.getDormitorios(), u.getVista(), u.getPrecioM2());
            }
        });
        unidades.accion("Eliminar", new AccionBoton() {
            @Override
            public void ejecutar() {
                Proyecto p = proyecto(unidades.dato(0));
                String codigo = unidades.dato(3);
                if (unidades.confirmarEliminacion()) {
                    unidades.guardar(p.eliminarUnidad(codigo));
                }
            }
        });
    }

    private UnidadInmobiliaria crearUnidad(String[] d, int i) {
        String codigo = d[i], torre = d[i + 2].toUpperCase(java.util.Locale.ROOT), vista = d[i + 7];
        int piso = entero(d[i + 3]), dormitorios = entero(d[i + 6]);
        double techada = decimal(d[i + 4]), libre = decimal(d[i + 5]), precio = decimal(d[i + 8]);
        switch (d[i + 1]) {
            case "Flat":

                return new Flat(codigo, torre, piso, techada, libre, dormitorios, vista, precio);
            case "Dúplex":
            case "Duplex":
                return new Duplex(codigo, torre, piso, techada, libre, dormitorios, vista, precio);
            case "Penthouse":
                return new Penthouse(codigo, torre, piso, techada, libre, dormitorios, vista, precio);
            default:
                throw new IllegalArgumentException("Indica Flat, Dúplex o Penthouse.");
        }
    }

    private Tabla tablaUnidades(JTabbedPane tabs) {
        Tabla unidades = new Tabla(tabs, "Unidades por torre y piso", "Proyecto|Torre|Piso|Código|Tipo|Vista|Precio (S/)|Estado", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                for (Proyecto p : sistema.getProyectos().getTodos()) {
                    UnidadInmobiliaria[] unidadesProyecto = p.getUnidades();
                    ordenarUnidades(unidadesProyecto);
                    for (UnidadInmobiliaria u : unidadesProyecto) {
                        t.fila(p.getCodigo(), u.getTorre(), u.getPiso(), u.getCodigo(), u.getTipo(), u.getVista(),
                                u.calcularPrecio(), u.getEstado());
                    }
                }
            }
        });
        unidades.tabla.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccion,
                    boolean foco, int fila, int columna) {
                Component celda = super.getTableCellRendererComponent(tabla, valor, seleccion, foco, fila, columna);
                if (!seleccion) {
                    String estado = String.valueOf(valor);
                    Color fondo = new Color(232, 222, 246);
                    if (UnidadInmobiliaria.ESTU_DISPONIBLE.equals(estado)) {
                        fondo = new Color(210, 242, 221);
                    } else if (UnidadInmobiliaria.ESTU_SEPARADA.equals(estado)) {
                        fondo = new Color(255, 237, 182);
                    } else if (UnidadInmobiliaria.ESTU_VENDIDA.equals(estado)) {
                        fondo = new Color(218, 232, 255);
                    }
                    celda.setBackground(fondo);
                }
                return celda;
            }
        });
        return unidades;
    }

    private void ordenarUnidades(UnidadInmobiliaria[] unidades) {
        for (int i = 1; i < unidades.length; i++) {
            UnidadInmobiliaria unidad = unidades[i];
            int j = i - 1;
            while (j >= 0 && compararUnidades(unidades[j], unidad) > 0) {
                unidades[j + 1] = unidades[j];
                j--;
            }
            unidades[j + 1] = unidad;
        }
    }

    private int compararUnidades(UnidadInmobiliaria primera, UnidadInmobiliaria segunda) {
        int orden = primera.getTorre().compareTo(segunda.getTorre());
        if (orden != 0) {
            return orden;
        }
        if (primera.getPiso() != segunda.getPiso()) {
            return primera.getPiso() - segunda.getPiso();
        }
        return primera.getCodigo().compareTo(segunda.getCodigo());
    }

    private void clientes(JTabbedPane tabs) {
        Tabla t = new Tabla(tabs, "Clientes", "DNI|Nombres|Apellidos|Estado civil|Teléfono|Correo|Ingreso (S/)|Modalidad", new CargaTabla() {
            @Override
            public void cargar(Tabla tabla) {
                for (Cliente c : sistema.getClientes().getTodos()) {
                    tabla.fila(c.getDni(), c.getNombres(), c.getApellidos(), c.getEstadoCivil(), c.getTelefono(),
                            c.getCorreo(), c.getIngresoFamiliar(), c.getModalidad());
                }
            }
        });
        String campos = "DNI|Nombres|Apellidos|Estado civil|DNI del cónyuge|Nombre del cónyuge|Teléfono|Correo"
                + "|Ingreso mensual familiar (S/)|Modalidad (Contado / Hipotecario / Mivivienda)";
        t.accion("Registrar", new AccionBoton() {
            @Override
            public void ejecutar() {
                formulario("Registrar cliente", campos,
                        new GuardarFormulario() {
                    @Override
                    public void guardar(String[] d) {
                        t.guardar(sistema.getClientes().registrar(crearCliente(d)));
                    }
                },
                        "", "", "", "Soltero", "", "", "", "", "", ClienteContado.MODAL_CONTADO);
            }
        });
        t.accion("Modificar", new AccionBoton() {
            @Override
            public void ejecutar() {
                Cliente c = sistema.getClientes().buscarPorDni(t.dato(0));
                formulario("Modificar cliente", campos, new GuardarFormulario() {
                    @Override
                    public void guardar(String[] d) {
                        if (sistema.getVentas().clienteTieneVentas(c.getDni()) && !d[0].equals(c.getDni())) {
                            throw new IllegalArgumentException("El DNI está asociado a un contrato.");
                        }
                        t.guardar(sistema.getClientes().modificar(c.getDni(), crearCliente(d)));
                    }
                }, c.getDni(), c.getNombres(), c.getApellidos(), c.getEstadoCivil(), c.getConyugeDni(),
                        c.getConyugeNombres(), c.getTelefono(), c.getCorreo(), c.getIngresoFamiliar(), c.getModalidad());
            }
        });
        t.accion("Eliminar", new AccionBoton() {
            @Override
            public void ejecutar() {
                String dni = t.dato(0);
                if (sistema.getVentas().clienteTieneVentas(dni)) {
                    throw new IllegalArgumentException("El cliente figura en un contrato.");
                }
                if (t.confirmarEliminacion()) {
                    t.guardar(sistema.getClientes().eliminar(dni));
                }
            }
        });
    }

    private Cliente crearCliente(String[] d) {
        double ingreso = decimal(d[8]);
        switch (d[9]) {
            case ClienteContado.MODAL_CONTADO:

                return new ClienteContado(d[0], d[1], d[2], d[3], d[4], d[5], d[6], d[7], ingreso);
            case ClienteHipotecario.MODAL_HIPOTECARIO:
            case "Hipotecario":
                return new ClienteHipotecario(d[0], d[1], d[2], d[3], d[4], d[5], d[6], d[7], ingreso);
            case ClienteMivivienda.MODAL_MIVIVIENDA:
            case "Mivivienda":
                return new ClienteMivivienda(d[0], d[1], d[2], d[3], d[4], d[5], d[6], d[7], ingreso);
            default:
                throw new IllegalArgumentException("Selecciona una modalidad de compra válida.");
        }
    }

    private String[] separarCodigos(String texto) {
        if (texto.trim().isEmpty()) {
            return new String[0];
        }
        return texto.split(",", -1);
    }

    private Cliente[] buscarClientes(String texto) {
        String[] codigos = separarCodigos(texto);
        Cliente[] resultado = new Cliente[codigos.length];
        for (int i = 0; i < codigos.length; i++) {
            String codigo = codigos[i].trim();
            resultado[i] = sistema.getClientes().buscarPorDni(codigo);
            if (resultado[i] == null) {
                throw new IllegalArgumentException("No existe el registro «" + codigo + "».");
            }
        }
        return resultado;
    }

    private Adicional[] buscarAdicionales(String texto) {
        String[] codigos = separarCodigos(texto);
        Adicional[] resultado = new Adicional[codigos.length];
        for (int i = 0; i < codigos.length; i++) {
            String codigo = codigos[i].trim();
            resultado[i] = sistema.getAdicionales().buscarAdicional(codigo);
            if (resultado[i] == null) {
                throw new IllegalArgumentException("No existe el registro «" + codigo + "».");
            }
        }
        return resultado;
    }

    private PaqueteAdicionales[] buscarPaquetes(String texto) {
        String[] codigos = separarCodigos(texto);
        PaqueteAdicionales[] resultado = new PaqueteAdicionales[codigos.length];
        for (int i = 0; i < codigos.length; i++) {
            String codigo = codigos[i].trim();
            resultado[i] = sistema.getAdicionales().buscarPaquete(codigo);
            if (resultado[i] == null) {
                throw new IllegalArgumentException("No existe el registro «" + codigo + "».");
            }
        }
        return resultado;
    }

    private void adicionales(JTabbedPane tabs) {
        administrador_adicionales gestor = sistema.getAdicionales();
        Tabla a = new Tabla(tabs, "Adicionales", "Código|Nombre|Proyecto|Precio (S/)|Stock", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                for (Adicional item : gestor.getAdicionales()) {
                    t.fila(item.getCodigo(), item.getNombre(), item.getCodigoProyecto(), item.getPrecio(), item.getCantidadDisponible());
                }
            }
        });
        String campos = "Nombre|Código de proyecto|Precio (S/)|Unidades disponibles";
        a.accion("Registrar", new AccionBoton() {
            @Override
            public void ejecutar() {
                formulario("Registrar adicional", "Código|" + campos, d
                        -> a.guardar(gestor.registrarAdicional(new Adicional(d[0], d[1], decimal(d[3]),
                                proyecto(d[2]).getCodigo(), entero(d[4])))));
            }
        });
        a.accion("Modificar", new AccionBoton() {
            @Override
            public void ejecutar() {
                Adicional item = gestor.buscarAdicional(a.dato(0));
                formulario("Modificar adicional", "Nombre|Precio (S/)|Unidades disponibles", d
                        -> a.guardar(gestor.modificarAdicional(item.getCodigo(), d[0], decimal(d[1]),
                                item.getCodigoProyecto(), entero(d[2]))),
                        item.getNombre(), item.getPrecio(), item.getCantidadDisponible());
            }
        });
        a.accion("Eliminar", new AccionBoton() {
            @Override
            public void ejecutar() {
                String codigo = a.dato(0);
                if (a.confirmarEliminacion()) {
                    a.guardar(gestor.eliminarAdicional(codigo));
                }
            }
        });
        Tabla paquetes = new Tabla(tabs, "Paquetes", "Nombre|Proyecto|Códigos de adicionales|Precio promocional (S/)", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                for (PaqueteAdicionales p : gestor.getPaquetes()) {
                    String codigos = "";
                    for (Adicional item : p.getItems()) {
                        if (!codigos.isEmpty()) {
                            codigos += ", ";
                        }
                        codigos += item.getCodigo();
                    }
                    t.fila(p.getNombre(), p.getCodigoProyecto(), codigos, p.getPrecioPromocional());
                }
            }
        });
        String detalle = "Códigos de adicionales separados por coma|Precio promocional (S/)";
        paquetes.accion("Registrar", new AccionBoton() {
            @Override
            public void ejecutar() {
                formulario("Registrar paquete", "Nombre|Código de proyecto|" + detalle, d
                        -> paquetes.guardar(gestor.registrarPaquete(new PaqueteAdicionales(d[0], proyecto(d[1]).getCodigo(),
                                buscarAdicionales(d[2]), decimal(d[3])))));
            }
        });
        paquetes.accion("Modificar", new AccionBoton() {
            @Override
            public void ejecutar() {
                String nombre = paquetes.dato(0);
                formulario("Modificar paquete", detalle, new GuardarFormulario() {
                    @Override
                    public void guardar(String[] d) {
                        paquetes.guardar(gestor.modificarPaquete(nombre,
                                buscarAdicionales(d[0]), decimal(d[1])));
                    }
                },
                        paquetes.dato(2), paquetes.dato(3));
            }
        });
        paquetes.accion("Eliminar", new AccionBoton() {
            @Override
            public void ejecutar() {
                String nombre = paquetes.dato(0);
                if (paquetes.confirmarEliminacion()) {
                    paquetes.guardar(gestor.eliminarPaquete(nombre));
                }
            }
        });
    }

    private void ventas(JTabbedPane tabs, String modulo) {
        administrador_ventas gestor = sistema.getVentas();
        Tabla t = new Tabla(tabs, "Contratos", "Contrato|Cliente|Proyecto|Unidad|Estado|Total (S/)|Pagado (S/)|Saldo (S/)", new CargaTabla() {
            @Override
            public void cargar(Tabla tabla) {
                for (Venta v : gestor.getTodas()) {
                    if ("ENTREGA".equals(modulo) && !proyectoAsignado(v.getUnidad().getCodigoProyecto())) {
                        continue;
                    }
                    tabla.fila(v.getNumeroContrato(), v.getCliente(), v.getUnidad().getCodigoProyecto(), v.getUnidad().getCodigo(),
                            v.getEstado(), v.getTotal(), v.getTotalPagado(), v.getSaldoPendiente());
                }
            }
        });
        t.accion("Cronograma y estado de cuenta", new AccionBoton() {
            @Override
            public void ejecutar() {
                detalleVenta(gestor.buscarPorContrato(entero(t.dato(0))));
            }
        });
        if ("VENTAS".equals(modulo)) {
            t.accion("Nueva separación", new AccionBoton() {
                @Override
                public void ejecutar() {
                    formulario("Separar departamento", "DNI titular|Código de proyecto|Código de unidad"
                            + "|DNI de copropietarios (opcional, separados por coma)|Códigos de adicionales (opcional, separados por coma)"
                            + "|Nombres de paquetes (opcional, separados por coma)|Cuota inicial (S/)|Número de cuotas (1 a 24)", new GuardarFormulario() {
                        @Override
                        public void guardar(String[] d) {
                            Proyecto p = proyecto(d[1]);
                            administrador_clientes clientes = sistema.getClientes();
                            gestor.actualizarEstados(sistema.hoy());
                            String error = gestor.registrarVenta(clientes.buscarPorDni(d[0]), p.buscarUnidad(d[2]),
                                    buscarClientes(d[3]),
                                    buscarAdicionales(d[4]),
                                    buscarPaquetes(d[5]),
                                    sistema.getUsuarioActual(), decimal(d[6]), entero(d[7]), sistema.hoy(), p.getFechaEntrega());
                            t.guardar(error);
                            detalleVenta(gestor.getUltimaVenta());
                        }
                    });
                }
            });
        }
        if ("PAGOS".equals(modulo)) {
            t.accion("Registrar pago", new AccionBoton() {
                @Override
                public void ejecutar() {
                    Venta v = gestor.buscarPorContrato(entero(t.dato(0)));
                    Cuota[] cuotas = v.getCronograma();
                    Cuota cuota = (Cuota) JOptionPane.showInputDialog(ventana, "Selecciona la cuota del cronograma", "Registrar pago",
                            JOptionPane.PLAIN_MESSAGE, null, cuotas, cuotas.length == 0 ? null : cuotas[0]);
                    if (cuota == null) {
                        return;
                    }
                    int posicion = 0;
                    while (posicion < cuotas.length && cuotas[posicion] != cuota) {
                        posicion++;
                    }
                    if (posicion == cuotas.length) {
                        return;
                    }
                    int indice = posicion;
                    String tipo = (String) JOptionPane.showInputDialog(ventana, "Tipo de comprobante", "Registrar pago",
                            JOptionPane.PLAIN_MESSAGE, null, new String[]{"Boleta", "Factura"}, "Boleta");
                    if ("Factura".equals(tipo)) {
                        formulario("Datos de facturación", "RUC|Razón social", new GuardarFormulario() {
                            @Override
                            public void guardar(String[] d) {
                                registrarPago(t, v, indice, tipo, d[0], d[1]);
                            }
                        });
                    }
                    if ("Boleta".equals(tipo)) {
                        registrarPago(t, v, indice, tipo, "", "");
                    }
                }
            });
            new Tabla(tabs, "Comprobantes", "Número|Fecha|Contrato|Concepto|Subtotal (S/)|IGV (S/)|Mora (S/)|Total (S/)", new CargaTabla() {
                @Override
                public void cargar(Tabla tabla) {
                    for (Comprobante c : gestor.getComprobantes()) {
                        tabla.fila(c.getNumero(), c.getFecha(), c.getNumeroContrato(), c.getConcepto(), c.getSubtotal(),
                                c.getIgv(), c.getMora(), c.getTotal());
                    }
                }
            });
        }
        if ("ENTREGA".equals(modulo)) {
            t.accion("Registrar entrega", new AccionBoton() {
                @Override
                public void ejecutar() {
                    Venta v = gestor.buscarPorContrato(entero(t.dato(0)));
                    Torre torre = proyecto(v.getUnidad().getCodigoProyecto()).buscarTorre(v.getUnidad().getTorre());
                    t.guardar(v.entregar(torre.avancePonderado(), sistema.hoy()));
                }
            });
            t.accion("Registrar observación", new AccionBoton() {
                @Override
                public void ejecutar() {
                    Venta v = gestor.buscarPorContrato(entero(t.dato(0)));
                    formulario("Registrar observación de garantía", "Descripción",
                            new GuardarFormulario() {
                        @Override
                        public void guardar(String[] d) {
                            t.guardar(v.agregarObservacion(d[0], sistema.hoy()));
                        }
                    });
                }
            });
            t.accion("Cerrar observación", new AccionBoton() {
                @Override
                public void ejecutar() {
                    Venta v = gestor.buscarPorContrato(entero(t.dato(0)));
                    formulario("Cerrar observación de garantía", "Número de observación (ver estado de cuenta)",
                            new GuardarFormulario() {
                        @Override
                        public void guardar(String[] d) {
                            t.guardar(v.cerrarObservacion(entero(d[0]) - 1, sistema.hoy()));
                        }
                    });
                }
            });
        }
    }

    private void registrarPago(Tabla tabla, Venta v, int indice, String tipo, String ruc, String razon) {
        administrador_ventas gestor = sistema.getVentas();
        tabla.guardar(gestor.registrarPago(v, indice, sistema.hoy(), tipo, ruc, razon));
        Comprobante c = gestor.getUltimoComprobante();
        mensaje(c.getTipo() + " " + c.getNumero() + "\n" + c.getConcepto() + "\nSubtotal " + Moneda.moneda(c.getSubtotal())
                + "\nIGV " + Moneda.moneda(c.getIgv()) + "\nIntereses " + Moneda.moneda(c.getMora()) + "\nTotal " + Moneda.moneda(c.getTotal()), false);
    }

    private void detalleVenta(Venta v) {
        JTabbedPane detalle = new JTabbedPane();
        new Tabla(detalle, "Cronograma", "N.º|Concepto|Vencimiento|Capital (S/)|Mora (S/)|Pago", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                LocalDate hoy = sistema.hoy();
                for (Cuota c : v.getCronograma()) {
                    t.fila(c.getNumero(), c.getConcepto(), c.getFechaVencimiento(), c.getMonto(),
                            c.isPagada() ? c.getMoraPagada() : c.calcularMora(hoy),
                            c.isPagada() ? c.getFechaPago() : c.estaVencida(hoy) ? "Vencida" : "Pendiente");
                }
            }
        });
        new Tabla(detalle, "Historial", "Fecha|Anterior|Nuevo|Motivo", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                for (CambioEstado c : v.getHistorial()) {
                    t.fila(c.getFecha(), c.getEstadoAnterior(), c.getEstadoNuevo(), c.getMotivo());
                }
            }
        });
        new Tabla(detalle, "Garantía", "N.º|Observación|Registro|Cierre", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                int numero = 1;
                for (ObservacionGarantia o : v.getObservaciones()) {
                    t.fila(numero++, o.getDescripcion(), o.getFechaRegistro(), o.isCerrada() ? o.getFechaCierre() : "Pendiente");
                }
            }
        });
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("<html>Unidad " + Moneda.moneda(v.getPrecioUnidad()) + " · Adicionales " + Moneda.moneda(v.getPrecioAdicionalesSueltos())
                + " · Paquetes " + Moneda.moneda(v.getPrecioPaquetes()) + " · Descuento o bono " + Moneda.moneda(v.getDescuento())
                + "<br>IGV " + Moneda.moneda(v.getIgv()) + " · Total " + Moneda.moneda(v.getTotal())
                + " · Pagado " + Moneda.moneda(v.getTotalPagado()) + " · Saldo " + Moneda.moneda(v.getSaldoPendiente())
                + " · Mora " + Moneda.moneda(v.moraAcumulada(sistema.hoy())) + "</html>"), BorderLayout.NORTH);
        panel.add(detalle);
        panel.setPreferredSize(new Dimension(840, 410));
        JOptionPane.showMessageDialog(ventana, panel, "Contrato " + v.getNumeroContrato(), JOptionPane.PLAIN_MESSAGE);
    }

    private boolean proyectoAsignado(String codigo) {
        Empleado empleado = sistema.getUsuarioActual();
        return empleado instanceof IngenieroResidente
                && codigo.equals(((IngenieroResidente) empleado).getCodigoProyecto());
    }

    private void avance(JTabbedPane tabs) {
        Tabla t = new Tabla(tabs, "Avance de obra", "Proyecto|Torre|N.º de partida|Partida|Peso (%)|Avance (%)|Avance torre (%)", new CargaTabla() {
            @Override
            public void cargar(Tabla tabla) {
                for (Proyecto p : sistema.getProyectos().getTodos()) {
                    if (!proyectoAsignado(p.getCodigo())) {
                        continue;
                    }
                    for (Torre torre : p.getTorres()) {
                        Partida[] partidas = torre.getPartidas();
                        for (int i = 0; i < partidas.length; i++) {
                            tabla.fila(p.getCodigo(), torre.getNombre(), i + 1, partidas[i].getNombre(), 100 * partidas[i].getPeso(),
                                    partidas[i].getAvance(), torre.avancePonderado());
                        }
                    }
                }
            }
        });
        t.accion("Registrar avance", new AccionBoton() {
            @Override
            public void ejecutar() {
                Torre torre = proyecto(t.dato(0)).buscarTorre(t.dato(1));
                int indice = entero(t.dato(2)) - 1;
                formulario("Actualizar " + t.dato(3), "Avance de la partida (%)",
                        new GuardarFormulario() {
                    @Override
                    public void guardar(String[] d) {
                        t.guardar(torre.registrarAvance(indice, decimal(d[0]),
                                (IngenieroResidente) sistema.getUsuarioActual(), sistema.hoy()));
                    }
                }, t.dato(5));
            }
        });
    }

    private void inventario(JTabbedPane tabs) {
        tablaUnidades(tabs);
        new Tabla(tabs, "Inventario por torre", "Proyecto|Torre|Disponibles|Separadas|Vendidas|Entregadas|% vendido", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                int disponibles = 0, separadas = 0, vendidas = 0, entregadas = 0;
                for (Proyecto p : sistema.getProyectos().getTodos()) {
                    for (Torre torre : p.getTorres()) {
                        String n = torre.getNombre();
                        int d = p.contarPorEstado(n, UnidadInmobiliaria.ESTU_DISPONIBLE), s = p.contarPorEstado(n, UnidadInmobiliaria.ESTU_SEPARADA);
                        int v = p.contarPorEstado(n, UnidadInmobiliaria.ESTU_VENDIDA), e = p.contarPorEstado(n, UnidadInmobiliaria.ESTU_ENTREGADA);
                        t.fila(p.getCodigo(), n, d, s, v, e, porcentaje(v + e, d + s + v + e));
                        disponibles += d;
                        separadas += s;
                        vendidas += v;
                        entregadas += e;
                    }
                }
                t.fila("TOTAL", "", disponibles, separadas, vendidas, entregadas,
                        porcentaje(vendidas + entregadas, disponibles + separadas + vendidas + entregadas));
            }
        });
    }

    private double porcentaje(int parte, int total) {
        return total == 0 ? 0 : Moneda.redondear(100.0 * parte / total);
    }

    private void reportes(JTabbedPane tabs) {
        inventario(tabs);
        new Tabla(tabs, "Productividad", "Empleado|Rol|Proyecto|Ventas cerradas|Monto vendido (S/)|Avance (%)", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                int total = 0;
                double montoTotal = 0;
                for (Empleado e : sistema.getEmpleados().getTodos()) {
                    if (e instanceof IngenieroResidente) {
                        IngenieroResidente ing = (IngenieroResidente) e;
                        Proyecto p = sistema.getProyectos().buscar(ing.getCodigoProyecto());
                        if (p != null) {
                            t.fila(e.getNombreCompleto(), e.getRol(), p.getCodigo(), "", "", p.avanceGeneral());
                        }
                    }
                    if (e instanceof AsesorInmobiliario) {
                        int cantidad = 0;
                        double monto = 0;
                        for (Venta v : sistema.getVentas().getTodas()) {
                            if (!e.getDni().equals(v.getAsesor().getDni()) || Venta.ESTV_SEPARADA.equals(v.getEstado())
                                    || Venta.ESTV_DESISTIDA.equals(v.getEstado())) {
                                continue;
                            }
                            cantidad++;
                            monto += v.getTotal();
                        }
                        t.fila(e.getNombreCompleto(), e.getRol(), "", cantidad, Moneda.redondear(monto), "");
                        total += cantidad;
                        montoTotal += monto;
                    }
                }
                t.fila("TOTAL", "", "", total, Moneda.redondear(montoTotal), "");
            }
        });
        new Tabla(tabs, "Cartera morosa", "Contrato|Cliente|Cuotas vencidas|Capital vencido (S/)|Mora (S/)|Días de atraso", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                int cantidad = 0;
                double capital = 0, mora = 0;
                LocalDate hoy = sistema.hoy();
                for (Venta v : sistema.getVentas().getTodas()) {
                    int vencidas = v.cuotasVencidas(hoy);
                    if (v.estaBloqueada() || vencidas == 0) {
                        continue;
                    }
                    t.fila(v.getNumeroContrato(), v.getCliente(), vencidas, v.montoVencido(hoy),
                            v.moraAcumulada(hoy), v.maxDiasAtraso(hoy));
                    cantidad += vencidas;
                    capital += v.montoVencido(hoy);
                    mora += v.moraAcumulada(hoy);
                }
                t.fila("TOTAL", "", cantidad, Moneda.redondear(capital), Moneda.redondear(mora), "");
            }
        });
        new Tabla(tabs, "Avances registrados", "Proyecto|Torre|DNI|Ingeniero|Partida|Avance (%)|Fecha", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                for (Proyecto p : sistema.getProyectos().getTodos()) {
                    for (Torre torre : p.getTorres()) {
                        for (RegistroAvance r : torre.getHistorialAvance()) {
                            t.fila(p.getCodigo(), torre.getNombre(), r.getDni(), r.getIngeniero(),
                                    r.getPartida(), r.getPorcentaje(), r.getFecha());
                        }
                    }
                }
            }
        });
        LocalDate[] rango = {LocalDate.MIN, LocalDate.MAX};
        Tabla ingresos = new Tabla(tabs, "Ingresos", "Proyecto|Unidades (S/)|Adicionales (S/)|Paquetes (S/)|Mora (S/)|Total (S/)", new CargaTabla() {
            @Override
            public void cargar(Tabla t) {
                double[] total = new double[5];
                for (Proyecto p : sistema.getProyectos().getTodos()) {
                    double[] suma = new double[5];
                    for (Comprobante c : sistema.getVentas().getComprobantes()) {
                        if (!p.getCodigo().equals(c.getCodigoProyecto()) || c.getFecha().isBefore(rango[0])
                                || c.getFecha().isAfter(rango[1])) {
                            continue;
                        }
                        Venta v = sistema.getVentas().buscarPorContrato(c.getNumeroContrato());
                        double unidad = Moneda.redondear(c.getMontoCapital() * v.getProporcionUnidad());
                        double adicionales = Moneda.redondear(c.getMontoCapital() * v.getProporcionAdicionales());
                        suma[0] += unidad;
                        suma[1] += adicionales;
                        suma[2] += Moneda.redondear(c.getMontoCapital() - unidad - adicionales);
                        suma[3] += c.getMora();
                        suma[4] += c.getTotal();
                    }
                    t.fila(p.getCodigo(), Moneda.redondear(suma[0]), Moneda.redondear(suma[1]), Moneda.redondear(suma[2]), Moneda.redondear(suma[3]), Moneda.redondear(suma[4]));
                    for (int i = 0; i < total.length; i++) {
                        total[i] += suma[i];
                    }
                }
                t.fila("TOTAL", Moneda.redondear(total[0]), Moneda.redondear(total[1]), Moneda.redondear(total[2]), Moneda.redondear(total[3]), Moneda.redondear(total[4]));
            }
        });
        ingresos.accion("Filtrar por fechas", new AccionBoton() {
            @Override
            public void ejecutar() {
                formulario("Rango de ingresos", "Desde (AAAA-MM-DD)|Hasta (AAAA-MM-DD)", new GuardarFormulario() {
                    @Override
                    public void guardar(String[] d) {
                        LocalDate desde = LocalDate.parse(d[0]), hasta = LocalDate.parse(d[1]);
                        if (desde.isAfter(hasta)) {
                            throw new IllegalArgumentException("La fecha inicial debe ser anterior o igual a la final.");
                        }
                        rango[0] = desde;
                        rango[1] = hasta;
                        ingresos.recargar();
                    }
                }, sistema.hoy().withDayOfMonth(1), sistema.hoy());
            }
        });
        ingresos.accion("Quitar filtro", new AccionBoton() {
            @Override
            public void ejecutar() {
                rango[0] = LocalDate.MIN;
                rango[1] = LocalDate.MAX;
                ingresos.recargar();
            }
        });
    }
}
