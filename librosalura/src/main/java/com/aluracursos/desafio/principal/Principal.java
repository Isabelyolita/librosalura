package com.aluracursos.desafio.principal;

import com.aluracursos.desafio.model.Datos;
import com.aluracursos.desafio.model.DatosAutor;
import com.aluracursos.desafio.model.DatosLibros;
import com.aluracursos.desafio.service.ConsumoAPI;
import com.aluracursos.desafio.service.ConvierteDatos;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class Principal {

    private static final String URL_BASE = "https://gutendex.com/books/";
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConvierteDatos conversor = new ConvierteDatos();
    private final Scanner teclado = new Scanner(System.in);
    private List<DatosLibros> libros = new ArrayList<>();

    public void muestraElMenu() {
        var json = consumoAPI.obtenerDatos(URL_BASE);
        var datos = conversor.obtenerDatos(json, Datos.class);
        libros = datos.resultados();

        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n========= MENÚ =========");
            System.out.println("1 - Buscar libro por título");
            System.out.println("2 - Listar libros registrados");
            System.out.println("3 - Listar autores registrados");
            System.out.println("4 - Listar autores vivos en un determinado año");
            System.out.println("5 - Listar libros por idioma");
            System.out.println("0 - Salir");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(teclado.nextLine());

                switch (opcion) {
                    case 1 -> buscarLibroPorTitulo();
                    case 2 -> listarLibros();
                    case 3 -> listarAutores();
                    case 4 -> autoresVivosEnAño();
                    case 5 -> librosPorIdioma();
                    case 0 -> System.out.println("Saliendo...");
                    default -> System.out.println("Opción inválida");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor, ingrese un número válido.");
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.print("Ingrese el título del libro: ");
        var tituloLibro = teclado.nextLine();
        var json = consumoAPI.obtenerDatos(URL_BASE + "?search=" + tituloLibro.replace(" ", "+"));
        var datosBusqueda = conversor.obtenerDatos(json, Datos.class);
        Optional<DatosLibros> libroBuscado = datosBusqueda.resultados().stream()
                .filter(l -> l.titulo().toUpperCase().contains(tituloLibro.toUpperCase()))
                .findFirst();
        if (libroBuscado.isPresent()) {
            System.out.println("Libro Encontrado:");
            System.out.println(libroBuscado.get());
        } else {
            System.out.println("Libro no encontrado");
        }
    }

    private void listarLibros() {
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
        } else {
            libros.forEach(System.out::println);
        }
    }

    private void listarAutores() {
        var autores = libros.stream()
                .flatMap(l -> l.autores().stream())
                .distinct()
                .collect(Collectors.toList());

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
        } else {
            autores.forEach(System.out::println);
        }
    }

    private void autoresVivosEnAño() {
        System.out.print("Ingrese el año: ");
        int año = Integer.parseInt(teclado.nextLine());

        List<DatosAutor> autoresFiltrados = libros.stream()
                .flatMap(l -> l.autores().stream())
                .filter(a -> a.añoNacimiento() <= año && (a.añoMuerte() == 0 || a.añoMuerte() >= año))
                .distinct()
                .collect(Collectors.toList());

        if (autoresFiltrados.isEmpty()) {
            System.out.println("No se encontraron autores vivos en ese año.");
        } else {
            autoresFiltrados.forEach(System.out::println);
        }
    }

    private void librosPorIdioma() {
        System.out.print("Ingrese el idioma (ej: en, es, fr): ");
        String idioma = teclado.nextLine().toLowerCase();
        List<DatosLibros> librosFiltrados = libros.stream()
                .filter(l -> l.idiomas().contains(idioma))
                .collect(Collectors.toList());

        if (librosFiltrados.isEmpty()) {
            System.out.println("No se encontraron libros en ese idioma.");
        } else {
            librosFiltrados.forEach(System.out::println);
        }
    }
}