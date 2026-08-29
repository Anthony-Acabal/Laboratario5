package com.lab.apis.controller;

import com.lab.apis.model.Curso;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final List<Curso> cursos = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public CursoController() {
        cursos.add(new Curso(nextId.getAndIncrement(), "Programación II", "Fundamentos de POO en Java", 4, "Presencial"));
        cursos.add(new Curso(nextId.getAndIncrement(), "Base de Datos I", "Modelado y SQL", 4, "Presencial"));
        cursos.add(new Curso(nextId.getAndIncrement(), "Redes de Computadoras", "Fundamentos de redes", 3, "Virtual"));
        cursos.add(new Curso(nextId.getAndIncrement(), "Ingeniería de Software", "Ciclo de vida del software", 4, "Híbrida"));
        cursos.add(new Curso(nextId.getAndIncrement(), "Matemática Discreta", "Lógica y estructuras discretas", 3, "Virtual"));
    }

    @GetMapping
    public List<Curso> getAll() {
        return cursos;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Curso> getById(@PathVariable Long id) {
        return cursos.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Curso> create(@RequestBody Curso nuevo) {
        nuevo.setId(nextId.getAndIncrement());
        cursos.add(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Curso> update(@PathVariable Long id, @RequestBody Curso actualizado) {
        for (Curso c : cursos) {
            if (c.getId().equals(id)) {
                c.setNombre(actualizado.getNombre());
                c.setDescripcion(actualizado.getDescripcion());
                c.setCreditos(actualizado.getCreditos());
                c.setModalidad(actualizado.getModalidad());
                return ResponseEntity.ok(c);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Curso> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Curso c : cursos) {
            if (c.getId().equals(id)) {
                if (cambios.containsKey("nombre")) {
                    c.setNombre((String) cambios.get("nombre"));
                }
                if (cambios.containsKey("descripcion")) {
                    c.setDescripcion((String) cambios.get("descripcion"));
                }
                if (cambios.containsKey("creditos")) {
                    c.setCreditos(((Number) cambios.get("creditos")).intValue());
                }
                if (cambios.containsKey("modalidad")) {
                    c.setModalidad((String) cambios.get("modalidad"));
                }
                return ResponseEntity.ok(c);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = cursos.removeIf(c -> c.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
