package ejercicio2;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ejercicio2 {

    public static void ejecutar() {
        MonitorRed monitor = new MonitorRed();
        monitor.agregarObservador(new IndicadorIcono());
        monitor.agregarObservador(new BarraEstado());
        monitor.cambiarEstado(EstadoRed.CONECTADO);
        monitor.cambiarEstado(EstadoRed.INTERMITENTE);
        monitor.cambiarEstado(EstadoRed.DESCONECTADO);
    }

    enum EstadoRed {
        CONECTADO, DESCONECTADO, INTERMITENTE
    }

    interface ObservadorRed {
        void actualizar(EstadoRed estado);
    }

    static class MonitorRed {
        private final List<ObservadorRed> observadores = new CopyOnWriteArrayList<>();
        private EstadoRed estado = EstadoRed.DESCONECTADO;

        void agregarObservador(ObservadorRed observador) {
            observadores.add(observador);
        }

        void quitarObservador(ObservadorRed observador) {
            observadores.remove(observador);
        }

        synchronized void cambiarEstado(EstadoRed nuevoEstado) {
            if (nuevoEstado == estado) {
                return;
            }
            estado = nuevoEstado;
            System.out.println("\nMonitor: estado de red " + estado);
            observadores.forEach(observador -> observador.actualizar(estado));
        }
    }

    static class IndicadorIcono implements ObservadorRed {
        @Override
        public void actualizar(EstadoRed estado) {
            String icono = switch (estado) {
                case CONECTADO -> "[VERDE]";
                case DESCONECTADO -> "[ROJO]";
                case INTERMITENTE -> "[AMARILLO]";
            };
            System.out.println("Icono de la barra: " + icono);
        }
    }

    static class BarraEstado implements ObservadorRed {
        @Override
        public void actualizar(EstadoRed estado) {
            System.out.println("Texto de estado: " + estado.toString().toLowerCase());
        }
    }
}
