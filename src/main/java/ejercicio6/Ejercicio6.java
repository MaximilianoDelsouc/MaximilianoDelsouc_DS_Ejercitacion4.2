package ejercicio6;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ejercicio6 {

    public static void ejecutar() {
        MercadoDivisas mercado = new MercadoDivisas();
        PanelTendencia tendencia = new PanelTendencia();
        PanelConversion conversion = new PanelConversion();
        AlarmaLimite alarma = new AlarmaLimite(1100.0);
        mercado.suscribir(Divisa.USD, tendencia);
        mercado.suscribir(Divisa.USD, conversion);
        mercado.suscribir(Divisa.EUR, conversion);
        mercado.suscribir(Divisa.USD, alarma);
        mercado.actualizarCotizacion(Divisa.USD, 1050.0);
        mercado.actualizarCotizacion(Divisa.EUR, 1150.0);
        mercado.actualizarCotizacion(Divisa.USD, 1120.0);
    }

    enum Divisa {
        USD, EUR
    }

    record Cotizacion(Divisa divisa, double valorAnterior, double valorActual, double variacionPorcentual) {
    }

    interface ObservadorCotizacion {
        void actualizar(Cotizacion cotizacion);
    }

    static class MercadoDivisas {
        private final java.util.Map<Divisa, ListaCotizacion> listas = new java.util.EnumMap<>(Divisa.class);

        MercadoDivisas() {
            for (Divisa divisa : Divisa.values()) {
                listas.put(divisa, new ListaCotizacion(divisa == Divisa.USD ? 1000.0 : 1100.0));
            }
        }

        void suscribir(Divisa divisa, ObservadorCotizacion observador) {
            listas.get(divisa).agregar(observador);
        }

        void desuscribir(Divisa divisa, ObservadorCotizacion observador) {
            listas.get(divisa).quitar(observador);
        }

        void actualizarCotizacion(Divisa divisa, double nuevoValor) {
            listas.get(divisa).actualizar(divisa, nuevoValor);
        }
    }

    static class ListaCotizacion {
        private final List<ObservadorCotizacion> observadores = new CopyOnWriteArrayList<>();
        private double valorAnterior;

        ListaCotizacion(double valorInicial) {
            valorAnterior = valorInicial;
        }

        void agregar(ObservadorCotizacion observador) {
            observadores.add(observador);
        }

        void quitar(ObservadorCotizacion observador) {
            observadores.remove(observador);
        }

        synchronized void actualizar(Divisa divisa, double nuevoValor) {
            if (nuevoValor <= 0) {
                throw new IllegalArgumentException("La cotizacion debe ser mayor que cero.");
            }
            double anterior = valorAnterior;
            double variacion = anterior == 0 ? 0 : (nuevoValor - anterior) / anterior * 100.0;
            valorAnterior = nuevoValor;
            Cotizacion cotizacion = new Cotizacion(divisa, anterior, nuevoValor, variacion);
            for (ObservadorCotizacion observador : observadores) {
                observador.actualizar(cotizacion);
            }
        }
    }

    static class PanelTendencia implements ObservadorCotizacion {
        @Override
        public void actualizar(Cotizacion cotizacion) {
            System.out.printf("\nGrafico %s: %.2f (variacion %.2f%%).%n",
                    cotizacion.divisa(), cotizacion.valorActual(), cotizacion.variacionPorcentual());
        }
    }

    static class PanelConversion implements ObservadorCotizacion {
        @Override
        public void actualizar(Cotizacion cotizacion) {
            System.out.printf("Tabla de conversion: 1 %s = %.2f unidades locales.%n",
                    cotizacion.divisa(), cotizacion.valorActual());
        }
    }

    static class AlarmaLimite implements ObservadorCotizacion {
        private final double limite;

        AlarmaLimite(double limite) {
            this.limite = limite;
        }

        @Override
        public void actualizar(Cotizacion cotizacion) {
            if (cotizacion.valorActual() >= limite) {
                System.out.printf("Alarma: %s alcanzo el limite de %.2f.%n",
                        cotizacion.divisa(), limite);
            }
        }
    }
}
