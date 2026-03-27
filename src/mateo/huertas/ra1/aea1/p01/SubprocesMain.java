package mateo.huertas.ra1.aea1.p01;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

/**
 * Executa una comanda de Windows per escriure text en un arxiu.
 */
public class SubprocesMain {

    public static void main(String[] args) {
        System.out.println("=== Execucio d'un subproces per escriure en un arxiu ===");

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            System.out.print("Introdueix el contingut de text: ");
            String contingut = scanner.nextLine().trim();

            System.out.print("Introdueix la ruta completa del fitxer: ");
            String rutaText = scanner.nextLine().trim();

            if (contingut.isEmpty()) {
                System.err.println("Error: el contingut no pot estar buit.");
                return;
            }

            if (rutaText.isEmpty()) {
                System.err.println("Error: la ruta del fitxer no pot estar buida.");
                return;
            }

            Path rutaFitxer;
            try {
                rutaFitxer = Paths.get(rutaText);
            } catch (InvalidPathException e) {
                System.err.println("Error: la ruta indicada no es valida.");
                return;
            }

            ProcessBuilder pb = new ProcessBuilder(
                    "cmd.exe",
                    "/c",
                    buildCommand(contingut, rutaFitxer.toString()));

            Process proces = pb.start();

            String sortida = readStream(proces.getInputStream());
            String errors = readStream(proces.getErrorStream());

            int codiSortida = proces.waitFor();

            if (!sortida.isBlank()) {
                for (String linia : sortida.split("\\R")) {
                    if (!linia.isBlank()) {
                        System.out.println("[SUBPROCES] " + linia);
                    }
                }
            }

            if (!errors.isBlank()) {
                for (String linia : errors.split("\\R")) {
                    if (!linia.isBlank()) {
                        System.err.println("[ERROR SUBPROCES] " + linia);
                    }
                }
            }

            System.out.println("Subproces finalitzat amb codi: " + codiSortida);

            if (codiSortida == 0 && Files.exists(rutaFitxer)) {
                System.out.println("Fitxer generat correctament a: " + rutaFitxer.toAbsolutePath());
            } else if (codiSortida != 0) {
                System.err.println("Error: la comanda del sistema no s'ha executat correctament.");
            } else {
                System.err.println("Error: el fitxer no s'ha creat.");
            }
        } catch (IOException e) {
            System.err.println("Error executant el subproces: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Execucio interrompuda mentre s'esperava el subproces.");
        }
    }

    private static String buildCommand(String contingut, String rutaFitxer) {
        String contingutEscapat = escapeForCmd(contingut);
        String rutaEscapada = escapeForCmd(rutaFitxer);
        return "@echo off && echo(" + contingutEscapat + ">" + "\"" + rutaEscapada + "\"";
    }

    private static String escapeForCmd(String text) {
        StringBuilder resultat = new StringBuilder();
        for (char caracter : text.toCharArray()) {
            switch (caracter) {
            case '^':
            case '&':
            case '<':
            case '>':
            case '|':
            case '(':
            case ')':
            case '%':
            case '!':
                resultat.append('^');
                resultat.append(caracter);
                break;
            case '"':
                resultat.append("\\\"");
                break;
            default:
                resultat.append(caracter);
                break;
            }
        }
        return resultat.toString();
    }

    private static String readStream(InputStream inputStream) throws IOException {
        StringBuilder contingut = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String linia;
            while ((linia = reader.readLine()) != null) {
                contingut.append(linia).append(System.lineSeparator());
            }
        }
        return contingut.toString();
    }
}
