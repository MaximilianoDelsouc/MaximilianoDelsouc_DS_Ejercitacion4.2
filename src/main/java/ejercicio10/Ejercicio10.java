package ejercicio10;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ejercicio10 {

    public static void ejecutar() {
        CuentaCorporativa cuenta = new CuentaCorporativa("AC-2048", NivelRiesgo.MEDIO);
        cuenta.agregarObservador(new ObservadorRiesgo("Prevencion AML") {
            @Override
            public void procesar(CambioRiesgo cambio) {
                System.out.println("AML: analisis actualizado para " + cambio.cuentaId());
            }
        });
        cuenta.agregarObservador(new ObservadorRiesgo("Analisis legal") {
            @Override
            public void procesar(CambioRiesgo cambio) {
                System.out.println("Legal: revision iniciada para " + cambio.cuentaId());
            }
        });
        cuenta.agregarObservador(new ObservadorRiesgo("Organismo regulador") {
            @Override
            public void procesar(CambioRiesgo cambio) {
                throw new IllegalStateException("Servicio regulatorio temporalmente no disponible.");
            }
        });

        cuenta.cambiarNivelRiesgo(NivelRiesgo.ALTO);
        System.out.println("\nRegistro de auditoria inmutable:");
        cuenta.obtenerAuditoria().forEach(System.out::println);
    }

    enum NivelRiesgo {
        BAJO, MEDIO, ALTO, CRITICO
    }

    record CambioRiesgo(String cuentaId, NivelRiesgo anterior, NivelRiesgo actual, Instant fecha) {
    }

    record RegistroAuditoria(String observador, boolean exitoso, Instant fecha, String detalle) {
    }

    abstract static class ObservadorRiesgo {
        private final String nombre;

        ObservadorRiesgo(String nombre) {
            this.nombre = nombre;
        }

        String nombre() {
            return nombre;
        }

        abstract void procesar(CambioRiesgo cambio);
    }

    static class CuentaCorporativa {
        private final String cuentaId;
        private final List<ObservadorRiesgo> observadores = new CopyOnWriteArrayList<>();
        private final List<RegistroAuditoria> auditoria = new java.util.ArrayList<>();
        private NivelRiesgo nivel;

        CuentaCorporativa(String cuentaId, NivelRiesgo nivelInicial) {
            this.cuentaId = cuentaId;
            this.nivel = nivelInicial;
        }

        void agregarObservador(ObservadorRiesgo observador) {
            observadores.add(observador);
        }

        void quitarObservador(ObservadorRiesgo observador) {
            observadores.remove(observador);
        }

        synchronized void cambiarNivelRiesgo(NivelRiesgo nuevoNivel) {
            NivelRiesgo anterior = nivel;
            if (nuevoNivel == anterior) {
                return;
            }
            nivel = nuevoNivel;
            CambioRiesgo cambio = new CambioRiesgo(cuentaId, anterior, nuevoNivel, Instant.now());
            System.out.printf("\nCuenta %s: riesgo %s -> %s.%n", cuentaId, anterior, nuevoNivel);

            for (ObservadorRiesgo observador : observadores) {
                try {
                    observador.procesar(cambio);
                    auditoria.add(new RegistroAuditoria(observador.nombre(), true,
                            Instant.now(), "Notificacion procesada."));
                } catch (RuntimeException e) {
                    auditoria.add(new RegistroAuditoria(observador.nombre(), false,
                            Instant.now(), e.getMessage()));
                    System.err.printf("Fallo aislado en %s: %s%n", observador.nombre(), e.getMessage());
                }
            }
        }

        synchronized List<RegistroAuditoria> obtenerAuditoria() {
            return List.copyOf(auditoria);
        }
    }
}
