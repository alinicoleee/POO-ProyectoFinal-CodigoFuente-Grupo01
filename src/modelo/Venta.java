package modelo;

import java.time.LocalDate;

/**
 * Una venta: une cliente + unidad + adicionales, calcula precios, genera el cronograma
 * y controla su propio flujo de estados (RF05, RF06, RF07).
 */
public class Venta {
    public static final String ESTV_SEPARADA = "Separada";
    public static final String ESTV_FIRMADO = "Contrato Firmado";
    public static final String ESTV_MOROSIDAD = "En Morosidad";
    public static final String ESTV_DESISTIDA = "Desistida";
    public static final String ESTV_ENTREGADA = "Entregada";
    public static final int DIAS_SEPARACION = 15;
    public static final double MONTO_SEPARACION = 5000;
    private static final int CUOTAS_PARA_MOROSIDAD = 3;

    private int numeroContrato;
    private Cliente cliente;
    private UnidadInmobiliaria unidad;
    private Cliente[] copropietarios;
    private Adicional[] adicionales;
    private PaqueteAdicionales[] paquetes;
    private final Adicional[][] itemsReservadosPorPaquete;
    private Empleado asesor;
    private double cuotaInicial;
    private int numeroCuotas;
    private LocalDate fechaRegistro;
    private String estado;

    // montos
    private double precioUnidad;
    private double precioAdicionalesSueltos;
    private double precioPaquetes;
    private double descuento;
    private double precioNeto;   // valor de venta (sin IGV)
    private double igv;
    private double total;        // precioNeto + igv
    private double desembolsoBanco;
    private double cuotaMensual;
    private double cuotaFinal;   // la última cuota absorbe el redondeo

    private Cuota[] cronograma = new Cuota[0];
    private CambioEstado[] historial = new CambioEstado[10];
    private int cantidadHistorial = 0;
    private ObservacionGarantia[] observaciones = new ObservacionGarantia[10];
    private int cantidadObservaciones = 0;

    public Venta(int numeroContrato, Cliente cliente, UnidadInmobiliaria unidad, Cliente[] copropietarios,
                 Adicional[] adicionales, PaqueteAdicionales[] paquetes, Empleado asesor,
                 double cuotaInicial, int numeroCuotas, LocalDate fechaRegistro) {
        this.numeroContrato = numeroContrato;
        this.cliente = cliente;
        this.unidad = unidad;
        this.copropietarios = copropietarios;
        this.adicionales = adicionales;
        this.paquetes = paquetes.clone();
        itemsReservadosPorPaquete = new Adicional[paquetes.length][];
        for (int i = 0; i < paquetes.length; i++) itemsReservadosPorPaquete[i] = paquetes[i].getItems().clone();
        this.asesor = asesor;
        this.cuotaInicial = cuotaInicial;
        this.numeroCuotas = numeroCuotas;
        this.fechaRegistro = fechaRegistro;
        calcularMontos();
    }

    /** Cálculo detallado del precio (RF07). Usa polimorfismo: unidad.calcularPrecio() y cliente.calcularDescuento(). */
    private void calcularMontos() {
        precioUnidad = unidad.calcularPrecio();
        precioAdicionalesSueltos = 0;
        for (int i = 0; i < adicionales.length; i++) precioAdicionalesSueltos += adicionales[i].getPrecio();
        precioPaquetes = 0;
        for (int i = 0; i < paquetes.length; i++) precioPaquetes += paquetes[i].getPrecioPromocional();

        double bruto = precioUnidad + precioAdicionalesSueltos + precioPaquetes;
        descuento = cliente.calcularDescuento(precioUnidad, bruto);
        precioNeto = Moneda.redondear(bruto - descuento);
        igv = Moneda.redondear(precioNeto * Comprobante.IGV_EFECTIVO);
        total = Moneda.redondear(precioNeto + igv);
        desembolsoBanco = Moneda.redondear(total * cliente.getPorcentajeBanco());

        double directo = Moneda.redondear(total - desembolsoBanco - cuotaInicial);
        if (numeroCuotas >= 1) {
            cuotaMensual = Moneda.redondear(directo / numeroCuotas);
            cuotaFinal = Moneda.redondear(directo - cuotaMensual * (numeroCuotas - 1));
        }
    }

    // ------------------------------------------------------------------
    // Registro y cronograma
    // ------------------------------------------------------------------

    /** Se llama cuando todas las validaciones pasaron: estado Separada + cronograma. */
    public void iniciar(LocalDate fechaEntregaProyecto) {
        estado = ESTV_SEPARADA;
        fechaActualReferencia = fechaRegistro;
        agregarHistorial(null, estado, "Venta registrada y unidad separada");
        generarCronograma(fechaEntregaProyecto);
    }

    private void generarCronograma(LocalDate fechaEntregaProyecto) {
        int extra = desembolsoBanco > 0 ? 1 : 0;
        cronograma = new Cuota[2 + numeroCuotas + extra];
        int k = 0;
        cronograma[k++] = new Cuota(k, Cuota.TIPO_SEPARACION, "Pago de separación",
                MONTO_SEPARACION, fechaRegistro);
        LocalDate limiteFirma = fechaRegistro.plusDays(DIAS_SEPARACION);
        cronograma[k++] = new Cuota(k, Cuota.TIPO_INICIAL, "Cuota inicial (firma de contrato)",
                Moneda.redondear(cuotaInicial - MONTO_SEPARACION), limiteFirma);
        for (int i = 1; i <= numeroCuotas; i++) {
            double monto = (i == numeroCuotas) ? cuotaFinal : cuotaMensual;
            cronograma[k++] = new Cuota(k, Cuota.TIPO_CUOTA, "Cuota " + i + " de " + numeroCuotas,
                    monto, limiteFirma.plusMonths(i));
        }
        if (extra == 1) {
            LocalDate fechaBanco = fechaEntregaProyecto;
            if (fechaBanco.isBefore(limiteFirma.plusMonths(numeroCuotas))) {
                fechaBanco = limiteFirma.plusMonths(numeroCuotas);
            }
            cronograma[k++] = new Cuota(k, Cuota.TIPO_BANCO, "Desembolso del banco", desembolsoBanco, fechaBanco);
        }
    }

    // ------------------------------------------------------------------
    // Estados (RF06)
    // ------------------------------------------------------------------

    public boolean estaBloqueada() {
        return ESTV_ENTREGADA.equals(estado) || ESTV_DESISTIDA.equals(estado);
    }

    private void agregarHistorial(String anterior, String nuevo, String motivo) {
        if (cantidadHistorial == historial.length) {
            CambioEstado[] mayor = new CambioEstado[historial.length * 2];
            for (int i = 0; i < cantidadHistorial; i++) mayor[i] = historial[i];
            historial = mayor;
        }
        historial[cantidadHistorial++] = new CambioEstado(fechaActualReferencia, anterior, nuevo, motivo);
    }

    private LocalDate fechaActualReferencia; // fecha con la que se registra el cambio en curso

    private void cambiarEstado(String nuevo, String motivo, LocalDate fecha) {
        fechaActualReferencia = fecha;
        String anterior = estado;
        estado = nuevo;
        agregarHistorial(anterior, nuevo, motivo);
    }

    /** Revisa vencimientos: desistimiento a los 15 días y morosidad con 3 cuotas vencidas. */
    public void actualizarEstado(LocalDate hoy) {
        if (estaBloqueada()) return;
        if (ESTV_SEPARADA.equals(estado)) {
            if (hoy.isAfter(fechaRegistro.plusDays(DIAS_SEPARACION))) {
                cambiarEstado(ESTV_DESISTIDA,
                        "La separación venció sin firma de contrato", hoy);
                unidad.setEstado(UnidadInmobiliaria.ESTU_DISPONIBLE);
                liberarAdicionales();
            }
        } else {
            int vencidas = cuotasVencidas(hoy);
            if (vencidas >= CUOTAS_PARA_MOROSIDAD && ESTV_FIRMADO.equals(estado)) {
                cambiarEstado(ESTV_MOROSIDAD, vencidas + " cuotas vencidas", hoy);
            } else if (vencidas < CUOTAS_PARA_MOROSIDAD && ESTV_MOROSIDAD.equals(estado)) {
                cambiarEstado(ESTV_FIRMADO, "Regularizó sus cuotas vencidas", hoy);
            }
        }
    }

    private void liberarAdicionales() {
        for (int i = 0; i < adicionales.length; i++) adicionales[i].liberar();
        for (int i = 0; i < paquetes.length; i++) {
            Adicional[] items = itemsReservadosPorPaquete[i];
            for (int j = 0; j < items.length; j++) items[j].liberar();
        }
    }

    /** Registra el pago de una línea del cronograma. Devuelve un mensaje de error o null si todo salió bien. */
    public String registrarPago(int indice, LocalDate hoy) {
        actualizarEstado(hoy);
        if (estaBloqueada())
            return "La venta está en estado " + estado + " y ya no puede modificarse.";
        if (indice < 0 || indice >= cronograma.length) return "La cuota seleccionada no existe.";
        Cuota c = cronograma[indice];
        if (c.isPagada()) return "Esa cuota ya fue pagada.";
        for (int j = 0; j < indice; j++) {
            if (!cronograma[j].isPagada()) {
                return "Primero debe pagarse: " + cronograma[j].getConcepto() + ".";
            }
        }
        String tipo = c.getTipo();
        if (Cuota.TIPO_SEPARACION.equals(tipo) || Cuota.TIPO_INICIAL.equals(tipo)) {
            if (!ESTV_SEPARADA.equals(estado)) return "El contrato ya fue firmado.";
        } else {
            if (ESTV_SEPARADA.equals(estado))
                return "Primero debe pagarse la cuota inicial y firmarse el contrato.";
        }

        double mora = c.calcularMora(hoy);
        c.marcarPagada(hoy, mora);

        if (Cuota.TIPO_INICIAL.equals(tipo)) {
            cambiarEstado(ESTV_FIRMADO, "Pago de cuota inicial: contrato firmado", hoy);
            unidad.setEstado(UnidadInmobiliaria.ESTU_VENDIDA);
        }
        actualizarEstado(hoy);
        return null;
    }

    /** Entrega de la unidad (RF06): torre al 100% y sin saldo pendiente. */
    public String entregar(double avanceTorre, LocalDate hoy) {
        actualizarEstado(hoy);
        if (estaBloqueada()) return "La venta está en estado " + estado + " y ya no puede modificarse.";
        if (ESTV_SEPARADA.equals(estado)) return "El contrato aún no ha sido firmado.";
        if (avanceTorre < 100)
            return "La Torre " + unidad.getTorre() + " solo tiene " + avanceTorre + "% de avance. Debe estar al 100%.";
        if (getSaldoPendiente() > 0.009)
            return "La venta tiene un saldo pendiente de " + Moneda.moneda(getSaldoPendiente()) + ".";
        cambiarEstado(ESTV_ENTREGADA, "Entrega de la unidad al cliente", hoy);
        unidad.setEstado(UnidadInmobiliaria.ESTU_ENTREGADA);
        return null;
    }

    // ------------------------------------------------------------------
    // Postventa (las observaciones se registran DESPUÉS de la entrega)
    // ------------------------------------------------------------------

    public String agregarObservacion(String descripcion, LocalDate hoy) {
        if (!ESTV_ENTREGADA.equals(estado))
            return "Solo se registran observaciones de garantía en ventas entregadas.";
        if (Texto.vacio(descripcion)) return "La descripción de la observación es obligatoria.";
        if (cantidadObservaciones == observaciones.length) {
            ObservacionGarantia[] mayor = new ObservacionGarantia[observaciones.length * 2];
            for (int i = 0; i < cantidadObservaciones; i++) mayor[i] = observaciones[i];
            observaciones = mayor;
        }
        observaciones[cantidadObservaciones++] = new ObservacionGarantia(descripcion, hoy);
        return null;
    }

    public String cerrarObservacion(int indice, LocalDate hoy) {
        if (indice < 0 || indice >= cantidadObservaciones) return "La observación no existe.";
        if (observaciones[indice].isCerrada()) return "La observación ya está cerrada.";
        observaciones[indice].cerrar(hoy);
        return null;
    }

    // ------------------------------------------------------------------
    // Consultas para estado de cuenta y reportes
    // ------------------------------------------------------------------

    public double getTotalPagado() {
        double suma = 0;
        for (int i = 0; i < cronograma.length; i++) {
            if (cronograma[i].isPagada()) suma += cronograma[i].getMonto();
        }
        return Moneda.redondear(suma);
    }

    public double getSaldoPendiente() {
        return Moneda.redondear(total - getTotalPagado());
    }

    public int cuotasVencidas(LocalDate hoy) {
        int n = 0;
        for (int i = 0; i < cronograma.length; i++) {
            if (Cuota.TIPO_CUOTA.equals(cronograma[i].getTipo()) && cronograma[i].estaVencida(hoy)) n++;
        }
        return n;
    }

    /** Monto adeudado de cuotas vencidas (sin mora). */
    public double montoVencido(LocalDate hoy) {
        double suma = 0;
        for (int i = 0; i < cronograma.length; i++) {
            if (cronograma[i].estaVencida(hoy)) suma += cronograma[i].getMonto();
        }
        return Moneda.redondear(suma);
    }

    public double moraAcumulada(LocalDate hoy) {
        double suma = 0;
        for (int i = 0; i < cronograma.length; i++) {
            if (cronograma[i].estaVencida(hoy)) suma += cronograma[i].calcularMora(hoy);
        }
        return Moneda.redondear(suma);
    }

    public long maxDiasAtraso(LocalDate hoy) {
        long max = 0;
        for (int i = 0; i < cronograma.length; i++) {
            if (cronograma[i].diasAtraso(hoy) > max) max = cronograma[i].diasAtraso(hoy);
        }
        return max;
    }

    /** Parte del precio bruto que corresponde a la unidad, a adicionales y a paquetes (para reportes de ingresos). */
    public double getProporcionUnidad() { return precioUnidad / bruto(); }
    public double getProporcionAdicionales() { return precioAdicionalesSueltos / bruto(); }
    public double getProporcionPaquetes() { return precioPaquetes / bruto(); }

    private double bruto() { return precioUnidad + precioAdicionalesSueltos + precioPaquetes; }

    // ----- getters -----
    public int getNumeroContrato() { return numeroContrato; }
    public Cliente getCliente() { return cliente; }
    public UnidadInmobiliaria getUnidad() { return unidad; }
    public Cliente[] getCopropietarios() { return copropietarios; }
    public Adicional[] getAdicionales() { return adicionales; }
    public PaqueteAdicionales[] getPaquetes() { return paquetes; }
    public Empleado getAsesor() { return asesor; }
    public double getCuotaInicial() { return cuotaInicial; }
    public int getNumeroCuotas() { return numeroCuotas; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public String getEstado() { return estado; }
    public double getPrecioUnidad() { return precioUnidad; }
    public double getPrecioAdicionalesSueltos() { return precioAdicionalesSueltos; }
    public double getPrecioPaquetes() { return precioPaquetes; }
    public double getDescuento() { return descuento; }
    public double getPrecioNeto() { return precioNeto; }
    public double getIgv() { return igv; }
    public double getTotal() { return total; }
    public double getDesembolsoBanco() { return desembolsoBanco; }
    public double getCuotaMensual() { return cuotaMensual; }
    public Cuota[] getCronograma() { return cronograma; }

    public CambioEstado[] getHistorial() {
        CambioEstado[] copia = new CambioEstado[cantidadHistorial];
        for (int i = 0; i < cantidadHistorial; i++) copia[i] = historial[i];
        return copia;
    }

    public ObservacionGarantia[] getObservaciones() {
        ObservacionGarantia[] copia = new ObservacionGarantia[cantidadObservaciones];
        for (int i = 0; i < cantidadObservaciones; i++) copia[i] = observaciones[i];
        return copia;
    }

    @Override
    public String toString() {
        return "Contrato " + numeroContrato + " - " + cliente.getNombreCompleto() + " - " + unidad.getCodigo();
    }
}
