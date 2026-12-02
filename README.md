# Constructora POO

Aplicación de escritorio en Java Swing para gestionar condominios, unidades inmobiliarias, clientes, ventas, pagos y avances de obra.

## Ejecutar el proyecto

1. Extrae el ZIP y abre la carpeta `Constructora_POO` en Apache NetBeans 21 con **File > Open Project**. La carpeta contiene `build.xml` y `nbproject`.
2. Usa JDK 21 y ejecuta **Clean and Build**. Luego presiona **F6** para abrir la pantalla de inicio de sesión.
3. Inicia sesión con una cuenta de demostración. Cada rol abre un menú distinto.

| Rol | Usuario | Clave | Ejemplo de módulo |
| --- | --- | --- | --- |
| Administrador | `admin` | `admin123` | Proyectos y Unidades |
| Asesor inmobiliario | `asesor` | `asesor123` | Ventas y Pagos |
| Ingeniero residente | `ingeniero` | `ing123` | Avance de Obra |

Los datos de demostración se cargan al abrir la aplicación. Los registros nuevos permanecen en memoria durante la ejecución y se reinician al cerrar el programa.

## Conceptos de POO aplicados

| Concepto | Aplicación en el código |
| --- | --- |
| Herencia y clases abstractas | `Persona` es la clase base de `Empleado` y `Cliente`. `UnidadInmobiliaria` define la base de `Flat`, `Duplex` y `Penthouse`. |
| Polimorfismo | Cada tipo de unidad sobrescribe `calcularPrecio()`. El menú consulta `puedeAcceder()` sobre un `Empleado` y Java ejecuta la implementación del rol correspondiente. |
| Interfaces | `Identificable` permite al administrador genérico asignar códigos a los objetos. `Validable` define `validar()` y `Tributable` define las operaciones de cálculo de los comprobantes. |
| Arreglos de objetos | `administrador_generico` guarda clientes y empleados en un arreglo `Identificable[]`. `Proyecto` organiza torres y unidades mediante arreglos. `Venta` guarda su cronograma en un arreglo `Cuota[]`. |

El paquete `modelo` contiene las entidades y sus reglas. El paquete `gestion` administra los arreglos en memoria. En `gui`, `JLoggin` abre `Principal`, y el menú abre el `JFrame` del módulo seleccionado. Los archivos `.form` acompañan a las ventanas en el diseñador de NetBeans.

## Comprobar la lógica

En NetBeans, abre `src/principal/PruebaLogica.java` y selecciona **Run File**. La salida muestra precios de los distintos tipos de unidad, registro de ventas y pagos, rechazos por validación, morosidad, devolución de stock y avance ponderado.
