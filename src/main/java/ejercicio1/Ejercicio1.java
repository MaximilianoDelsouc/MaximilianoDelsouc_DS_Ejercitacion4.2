package ejercicio1;

import java.util.ArrayList;
import java.util.List;

public class Ejercicio1 {

    public static void ejecutar() {
        Boton boton = new Boton();
        boton.agregarObservador(evento -> System.out.println("Ventana principal: " + evento));
        boton.agregarObservador(evento -> System.out.println("Contador de clics: clic registrado."));
        boton.hacerClic();
    }

    @FunctionalInterface
    interface ObservadorClic {
        void alHacerClic(String evento);
    }

    static class Boton {
        private final List<ObservadorClic> observadores = new ArrayList<>();

        void agregarObservador(ObservadorClic observador) {
            observadores.add(observador);
        }

        void quitarObservador(ObservadorClic observador) {
            observadores.remove(observador);
        }

        void hacerClic() {            
            System.out.println("\nBoton pulsado.");
            for (ObservadorClic observador : List.copyOf(observadores)) {
                observador.alHacerClic("Se produjo un clic en el boton.");
            }
        }
    }
}
