package ejercicio5;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ejercicio5 {

    public static void ejecutar() {
        SensorLuz sensor = new SensorLuz();
        sensor.agregarObservador(new Persianas());
        sensor.agregarObservador(new LucesInteriores());
        sensor.reportarLuminosidad(850);
        sensor.reportarLuminosidad(300);
    }

    interface ObservadorLuz {
        void cambioLuminosidad(int intensidad);
    }

    static class SensorLuz {
        private final List<ObservadorLuz> observadores = new CopyOnWriteArrayList<>();

        void agregarObservador(ObservadorLuz observador) {
            observadores.add(observador);
        }

        void quitarObservador(ObservadorLuz observador) {
            observadores.remove(observador);
        }

        void reportarLuminosidad(int intensidad) {
            if (intensidad < 0 || intensidad > 1000) {
                throw new IllegalArgumentException("La intensidad debe estar entre 0 y 1000 lux.");
            }
            System.out.println("\nSensor exterior: " + intensidad + " lux.");
            observadores.forEach(observador -> observador.cambioLuminosidad(intensidad));
        }
    }

    static class Persianas implements ObservadorLuz {
        @Override
        public void cambioLuminosidad(int intensidad) {
            System.out.println(intensidad >= 700
                    ? "Persianas: cerrando para reducir el sol."
                    : "Persianas: abriendo para dejar entrar luz.");
        }
    }

    static class LucesInteriores implements ObservadorLuz {
        @Override
        public void cambioLuminosidad(int intensidad) {
            System.out.println(intensidad >= 700
                    ? "Luces: atenuando la iluminacion interior."
                    : "Luces: aumentando la iluminacion interior.");
        }
    }
}
