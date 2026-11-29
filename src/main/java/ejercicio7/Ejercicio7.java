package ejercicio7;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ejercicio7 {

    public static void ejecutar() {
        Plataforma plataforma = new Plataforma();
        Usuario ana = new Usuario("Ana");
        Usuario luis = new Usuario("Luis");
        plataforma.suscribir("cocina", ana);
        plataforma.suscribir("viajes", ana);
        plataforma.suscribir("cocina", luis);
        plataforma.publicar(new Video("cocina", "Pasta casera", "00:12:30"));
        plataforma.desuscribir("cocina", luis);
        plataforma.publicar(new Video("cocina", "Pan artesanal", "00:18:05"));
    }

    record Video(String canalId, String titulo, String duracion) {
    }

    interface ObservadorVideo {
        void nuevoVideo(Video video);
    }

    static class Plataforma {
        private final Map<String, CopyOnWriteArrayList<ObservadorVideo>> suscriptores = new ConcurrentHashMap<>();

        void suscribir(String canalId, ObservadorVideo observador) {
            suscriptores.computeIfAbsent(canalId, id -> new CopyOnWriteArrayList<>()).addIfAbsent(observador);
        }

        void desuscribir(String canalId, ObservadorVideo observador) {
            CopyOnWriteArrayList<ObservadorVideo> lista = suscriptores.get(canalId);
            if (lista != null) {
                lista.remove(observador);
            }
        }

        void publicar(Video video) {
            System.out.println("\nCanal " + video.canalId() + " publico: " + video.titulo());
            CopyOnWriteArrayList<ObservadorVideo> lista = suscriptores.get(video.canalId());
            if (lista != null) {
                lista.forEach(observador -> observador.nuevoVideo(video));
            }
        }
    }

    static class Usuario implements ObservadorVideo {
        private final String nombre;

        Usuario(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public void nuevoVideo(Video video) {
            System.out.printf("Aviso emergente para %s: \"%s\" (%s).%n",
                    nombre, video.titulo(), video.duracion());
        }
    }
}
