package com.lab.apis.controller;

import com.lab.apis.model.Pelicula;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/peliculas")
public class PeliculaController {

    private final List<Pelicula> peliculas = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public PeliculaController() {
        peliculas.add(new Pelicula(nextId.getAndIncrement(), "El Padrino", "Francis Ford Coppola", "Drama", 1972));
        peliculas.add(new Pelicula(nextId.getAndIncrement(), "Inception", "Christopher Nolan", "Ciencia ficción", 2010));
        peliculas.add(new Pelicula(nextId.getAndIncrement(), "Coco", "Lee Unkrich", "Animación", 2017));
        peliculas.add(new Pelicula(nextId.getAndIncrement(), "Parásitos", "Bong Joon-ho", "Thriller", 2019));
        peliculas.add(new Pelicula(nextId.getAndIncrement(), "El Caballero de la Noche", "Christopher Nolan", "Acción", 2008));
    }

    @GetMapping
    public List<Pelicula> getAll() {
        return peliculas;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pelicula> getById(@PathVariable Long id) {
        return peliculas.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Pelicula> create(@RequestBody Pelicula nueva) {
        nueva.setId(nextId.getAndIncrement());
        peliculas.add(nueva);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pelicula> update(@PathVariable Long id, @RequestBody Pelicula actualizada) {
        for (Pelicula p : peliculas) {
            if (p.getId().equals(id)) {
                p.setTitulo(actualizada.getTitulo());
                p.setDirector(actualizada.getDirector());
                p.setGenero(actualizada.getGenero());
                p.setAnio(actualizada.getAnio());
                return ResponseEntity.ok(p);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Pelicula> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Pelicula p : peliculas) {
            if (p.getId().equals(id)) {
                if (cambios.containsKey("titulo")) {
                    p.setTitulo((String) cambios.get("titulo"));
                }
                if (cambios.containsKey("director")) {
                    p.setDirector((String) cambios.get("director"));
                }
                if (cambios.containsKey("genero")) {
                    p.setGenero((String) cambios.get("genero"));
                }
                if (cambios.containsKey("anio")) {
                    p.setAnio(((Number) cambios.get("anio")).intValue());
                }
                return ResponseEntity.ok(p);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = peliculas.removeIf(p -> p.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
