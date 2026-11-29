package ejercicio3;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ejercicio3 {

    public static void ejecutar() {
        Marcador marcador = new Marcador();
        PantallaJuego pantalla = new PantallaJuego();
        HistorialRecords historial = new HistorialRecords();
        marcador.agregarObservador(pantalla);
        marcador.agregarObservador(historial);

        marcador.sumarPuntos(100, "obstaculo destruido");
        marcador.sumarPuntos(50, "objeto recolectado");
        marcador.finalizarNivel();

        marcador.quitarObservador(historial);
        marcador.sumarPuntos(25, "bonificacion");
        marcador.finalizarNivel();
    }

    interface ObservadorPuntuacion {
        void cambioPuntuacion(int puntos);

        default void nivelFinalizado(int puntos) {
        }
    }

    static class Marcador {
        private final List<ObservadorPuntuacion> observadores = new CopyOnWriteArrayList<>();
        private int puntos;

        void agregarObservador(ObservadorPuntuacion observador) {
            observadores.add(observador);
        }

        void quitarObservador(ObservadorPuntuacion observador) {
            observadores.remove(observador);
        }

        void sumarPuntos(int cantidad, String motivo) {
            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad de puntos debe ser positiva.");
            }
            puntos += cantidad;
            System.out.println("\n+" + cantidad + " puntos (" + motivo + ")");
            observadores.forEach(observador -> observador.cambioPuntuacion(puntos));
        }

        void finalizarNivel() {
            observadores.forEach(observador -> observador.nivelFinalizado(puntos));
        }
    }

    static class PantallaJuego implements ObservadorPuntuacion {
        @Override
        public void cambioPuntuacion(int puntos) {
            System.out.println("Pantalla del juego: puntuacion = " + puntos);
        }
    }

    static class HistorialRecords implements ObservadorPuntuacion {
        @Override
        public void cambioPuntuacion(int puntos) {
            System.out.println("Sistema de records: puntuacion observada = " + puntos);
        }

        @Override
        public void nivelFinalizado(int puntos) {
            System.out.println("Sistema de records: nivel guardado con " + puntos + " puntos.");
        }
    }
}
