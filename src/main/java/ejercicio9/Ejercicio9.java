package ejercicio9;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Ejercicio9 {

    public static void ejecutar() {
        try (BusEventos bus = new BusEventos()) {
            bus.suscribir(CategoriaAlerta.CPU, evento ->
                    System.out.println("\nAutoescalado: " + evento.detalle()));
            bus.suscribir(CategoriaAlerta.CPU, evento -> {
                throw new IllegalStateException("El servicio de metricas no responde.");
            });
            bus.suscribir(CategoriaAlerta.CPU, evento ->
                    System.out.println("Notificacion al operador: " + evento.categoria()));
            bus.suscribir(CategoriaAlerta.DISCO, evento ->
                    System.out.println("Failover de almacenamiento: " + evento.detalle()));

            bus.publicar(new EventoSistema(CategoriaAlerta.CPU, 3, "CPU al 90%"));
            bus.publicar(new EventoSistema(CategoriaAlerta.DISCO, 5, "Fallo de disco"));
        }
    }

    enum CategoriaAlerta {
        CPU, MEMORIA, DISCO
    }

    record EventoSistema(CategoriaAlerta categoria, int severidad, String detalle) {
        EventoSistema {
            if (severidad < 1 || severidad > 5) {
                throw new IllegalArgumentException("La severidad debe estar entre 1 y 5.");
            }
        }
    }

    @FunctionalInterface
    interface ObservadorEvento {
        void recibir(EventoSistema evento);
    }

    static class BusEventos implements AutoCloseable {
        private final Map<CategoriaAlerta, List<ObservadorEvento>> suscriptores = new ConcurrentHashMap<>();
        private final ExecutorService ejecutor = Executors.newFixedThreadPool(2);

        void suscribir(CategoriaAlerta categoria, ObservadorEvento observador) {
            suscriptores.computeIfAbsent(categoria, clave -> new CopyOnWriteArrayList<>()).add(observador);
        }

        void desuscribir(CategoriaAlerta categoria, ObservadorEvento observador) {
            List<ObservadorEvento> lista = suscriptores.get(categoria);
            if (lista != null) {
                lista.remove(observador);
            }
        }

        CompletableFuture<Void> publicar(EventoSistema evento) {
            List<ObservadorEvento> destino = suscriptores.getOrDefault(evento.categoria(), List.of());
            List<ObservadorEvento> instantanea = List.copyOf(destino);
            return CompletableFuture.runAsync(() -> {
                for (ObservadorEvento observador : instantanea) {
                    try {
                        observador.recibir(evento);
                    } catch (RuntimeException e) {
                        System.err.println("Error aislado en observador de " + evento.categoria()
                                + ": " + e.getMessage());
                    }
                }
            }, ejecutor);
        }

        @Override
        public void close() {
            ejecutor.shutdown();
            try {
                if (!ejecutor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                    ejecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                ejecutor.shutdownNow();
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Se interrumpio el cierre del bus de eventos.", e);
            }
        }
    }
}
