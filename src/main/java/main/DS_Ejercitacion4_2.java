package main;

import ejercicio1.Ejercicio1;
import ejercicio2.Ejercicio2;
import ejercicio3.Ejercicio3;
import ejercicio4.Ejercicio4;
import ejercicio5.Ejercicio5;
import ejercicio6.Ejercicio6;
import ejercicio7.Ejercicio7;
import ejercicio8.Ejercicio8;
import ejercicio9.Ejercicio9;
import ejercicio10.Ejercicio10;
import java.util.Scanner;

public class DS_Ejercitacion4_2 {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean salir = false;
            while (!salir) {
                mostrarMenu();
                System.out.print("Selecciona una opcion: ");
                String entrada = scanner.nextLine().trim();

                try {
                    int opcion = Integer.parseInt(entrada);
                    switch (opcion) {
                        case 0 -> salir = true;
                        case 1 -> Ejercicio1.ejecutar();
                        case 2 -> Ejercicio2.ejecutar();
                        case 3 -> Ejercicio3.ejecutar();
                        case 4 -> Ejercicio4.ejecutar();
                        case 5 -> Ejercicio5.ejecutar();
                        case 6 -> Ejercicio6.ejecutar();
                        case 7 -> Ejercicio7.ejecutar();
                        case 8 -> Ejercicio8.ejecutar();
                        case 9 -> Ejercicio9.ejecutar();
                        case 10 -> Ejercicio10.ejecutar();
                        default -> System.out.println("Opcion no valida.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Ingresa un numero del menu.");
                }

                if (!salir) {
                    System.out.println("\nPresiona Enter para volver al menu.");
                    scanner.nextLine();
                }
            }
        }
        System.out.println("Programa finalizado.");
    }

    private static void mostrarMenu() {
        System.out.println("""
                
                ===== Menú =====
                1. Notificador de clic en boton
                2. Estado de conexion de red
                3. Marcador de puntuacion
                4. Alertas de precio
                5. Automatizacion de persianas y luces
                6. Panel financiero de divisas
                7. Suscripciones a canales de video
                8. Inventario desacoplado con Observer
                9. Bus asincrono de alertas de servidores
                10. Auditoria de cambios de riesgo
                0. Salir
                """);
    }
}
