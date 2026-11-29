package ejercicio4;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ejercicio4 {

    public static void ejecutar() {
        Producto producto = new Producto("Auriculares", 100.0);
        producto.agregarObservador(new NotificadorCorreo("ana@ejemplo.com"));
        producto.agregarObservador(new PanelWeb("Ana"));
        producto.actualizarPrecio(90.0);
        producto.actualizarPrecio(95.0);
        producto.actualizarPrecio(72.0);
    }

    record CambioPrecio(String producto, double precioAnterior, double precioNuevo, double descuentoPorcentaje) {
    }

    interface ObservadorPrecio {
        void precioReducido(CambioPrecio cambio);
    }

    static class Producto {
        private final String nombre;
        private final List<ObservadorPrecio> observadores = new CopyOnWriteArrayList<>();
        private double precio;

        Producto(String nombre, double precioInicial) {
            if (precioInicial < 0) {
                throw new IllegalArgumentException("El precio no puede ser negativo.");
            }
            this.nombre = nombre;
            this.precio = precioInicial;
        }

        void agregarObservador(ObservadorPrecio observador) {
            observadores.add(observador);
        }

        void quitarObservador(ObservadorPrecio observador) {
            observadores.remove(observador);
        }

        synchronized void actualizarPrecio(double nuevoPrecio) {
            if (nuevoPrecio < 0) {
                throw new IllegalArgumentException("El precio no puede ser negativo.");
            }
            double anterior = precio;
            precio = nuevoPrecio;
            if (nuevoPrecio < anterior) {
                double descuento = (anterior - nuevoPrecio) / anterior * 100.0;
                CambioPrecio cambio = new CambioPrecio(nombre, anterior, nuevoPrecio, descuento);
                for (ObservadorPrecio observador : observadores) {
                    observador.precioReducido(cambio);
                }
            } else {
                System.out.printf("%n%s: el precio subio o se mantuvo (%.2f). No se envia alerta.%n",
                        nombre, nuevoPrecio);
            }
        }
    }

    static class NotificadorCorreo implements ObservadorPrecio {
        private final String correo;

        NotificadorCorreo(String correo) {
            this.correo = correo;
        }

        @Override
        public void precioReducido(CambioPrecio cambio) {
            System.out.printf("\nCorreo simulado a %s: %s bajo %.1f%% (%.2f -> %.2f).%n",
                    correo, cambio.producto(), cambio.descuentoPorcentaje(),
                    cambio.precioAnterior(), cambio.precioNuevo());
        }
    }

    static class PanelWeb implements ObservadorPrecio {
        private final String usuario;

        PanelWeb(String usuario) {
            this.usuario = usuario;
        }

        @Override
        public void precioReducido(CambioPrecio cambio) {
            System.out.printf("Panel de %s: oferta de %s, descuento %.1f%%.%n",
                    usuario, cambio.producto(), cambio.descuentoPorcentaje());
        }
    }
}
