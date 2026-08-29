package com.lab.apis.controller;

import com.lab.apis.model.Libro;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final List<Libro> libros = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public LibroController() {
        libros.add(new Libro(nextId.getAndIncrement(), "Cien años de soledad", "Gabriel García Márquez", "Realismo mágico", 150.0));
        libros.add(new Libro(nextId.getAndIncrement(), "1984", "George Orwell", "Distopía", 120.0));
        libros.add(new Libro(nextId.getAndIncrement(), "El Principito", "Antoine de Saint-Exupéry", "Fábula", 90.0));
        libros.add(new Libro(nextId.getAndIncrement(), "Don Quijote de la Mancha", "Miguel de Cervantes", "Novela clásica", 200.0));
        libros.add(new Libro(nextId.getAndIncrement(), "Crónica de una muerte anunciada", "Gabriel García Márquez", "Novela", 110.0));
    }

    @GetMapping
    public List<Libro> getAll() {
        return libros;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Libro> getById(@PathVariable Long id) {
        return libros.stream()
                .filter(l -> l.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Libro> create(@RequestBody Libro nuevo) {
        nuevo.setId(nextId.getAndIncrement());
        libros.add(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Libro> update(@PathVariable Long id, @RequestBody Libro actualizado) {
        for (Libro l : libros) {
            if (l.getId().equals(id)) {
                l.setTitulo(actualizado.getTitulo());
                l.setAutor(actualizado.getAutor());
                l.setGenero(actualizado.getGenero());
                l.setPrecio(actualizado.getPrecio());
                return ResponseEntity.ok(l);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Libro> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Libro l : libros) {
            if (l.getId().equals(id)) {
                if (cambios.containsKey("titulo")) {
                    l.setTitulo((String) cambios.get("titulo"));
                }
                if (cambios.containsKey("autor")) {
                    l.setAutor((String) cambios.get("autor"));
                }
                if (cambios.containsKey("genero")) {
                    l.setGenero((String) cambios.get("genero"));
                }
                if (cambios.containsKey("precio")) {
                    l.setPrecio(((Number) cambios.get("precio")).doubleValue());
                }
                return ResponseEntity.ok(l);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = libros.removeIf(l -> l.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
