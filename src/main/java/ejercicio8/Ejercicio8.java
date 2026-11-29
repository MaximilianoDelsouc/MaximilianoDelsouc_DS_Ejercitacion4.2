package ejercicio8;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ejercicio8 {

    public static void ejecutar() {
        InventarioProducto producto = new InventarioProducto("Teclado", 12);
        producto.agregarObservador(new ModuloFacturacion());
        producto.agregarObservador(new ModuloEstadisticas());
        producto.modificarStock(-3);
        producto.modificarStock(5);
    }

    record CambioStock(String producto, int stockAnterior, int stockActual) {
    }

    interface ObservadorInventario {
        void stockActualizado(CambioStock cambio);
    }

    static class InventarioProducto {
        private final String nombre;
        private final List<ObservadorInventario> observadores = new CopyOnWriteArrayList<>();
        private int stock;

        InventarioProducto(String nombre, int stockInicial) {
            if (stockInicial < 0) {
                throw new IllegalArgumentException("El stock inicial no puede ser negativo.");
            }
            this.nombre = nombre;
            this.stock = stockInicial;
        }

        void agregarObservador(ObservadorInventario observador) {
            observadores.add(observador);
        }

        void quitarObservador(ObservadorInventario observador) {
            observadores.remove(observador);
        }

        synchronized void modificarStock(int cantidad) {
            int nuevoStock = stock + cantidad;
            if (nuevoStock < 0) {
                throw new IllegalArgumentException("No hay stock suficiente.");
            }
            int anterior = stock;
            stock = nuevoStock;
            CambioStock cambio = new CambioStock(nombre, anterior, stock);
            System.out.printf("%nInventario: %s, stock %d -> %d.%n", nombre, anterior, stock);
            for (ObservadorInventario observador : observadores) {
                observador.stockActualizado(cambio);
            }
        }
    }

    static class ModuloFacturacion implements ObservadorInventario {
        @Override
        public void stockActualizado(CambioStock cambio) {
            if (cambio.stockActual() < cambio.stockAnterior()) {
                System.out.printf("Facturacion: registrar venta de %d unidad(es) de %s.%n",
                        cambio.stockAnterior() - cambio.stockActual(), cambio.producto());
            } else {
                System.out.println("Facturacion: reposicion detectada para " + cambio.producto() + ".");
            }
        }
    }

    static class ModuloEstadisticas implements ObservadorInventario {
        @Override
        public void stockActualizado(CambioStock cambio) {
            System.out.printf("Estadisticas: stock de %s ahora es %d.%n",
                    cambio.producto(), cambio.stockActual());
        }
    }
}
