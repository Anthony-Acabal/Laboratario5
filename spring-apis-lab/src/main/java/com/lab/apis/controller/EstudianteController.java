package com.lab.apis.controller;

import com.lab.apis.model.Estudiante;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/estudiantes")
public class EstudianteController {

    private final List<Estudiante> estudiantes = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public EstudianteController() {
        estudiantes.add(new Estudiante(nextId.getAndIncrement(), "Ana", "García", "Ingeniería en Sistemas", 20));
        estudiantes.add(new Estudiante(nextId.getAndIncrement(), "Luis", "Pérez", "Ingeniería Civil", 22));
        estudiantes.add(new Estudiante(nextId.getAndIncrement(), "María", "López", "Medicina", 21));
        estudiantes.add(new Estudiante(nextId.getAndIncrement(), "Carlos", "Ramírez", "Arquitectura", 23));
        estudiantes.add(new Estudiante(nextId.getAndIncrement(), "Sofía", "Martínez", "Administración de Empresas", 19));
    }

    @GetMapping
    public List<Estudiante> getAll() {
        return estudiantes;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Estudiante> getById(@PathVariable Long id) {
        return estudiantes.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Estudiante> create(@RequestBody Estudiante nuevo) {
        nuevo.setId(nextId.getAndIncrement());
        estudiantes.add(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Estudiante> update(@PathVariable Long id, @RequestBody Estudiante actualizado) {
        for (Estudiante e : estudiantes) {
            if (e.getId().equals(id)) {
                e.setNombre(actualizado.getNombre());
                e.setApellido(actualizado.getApellido());
                e.setCarrera(actualizado.getCarrera());
                e.setEdad(actualizado.getEdad());
                return ResponseEntity.ok(e);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Estudiante> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Estudiante e : estudiantes) {
            if (e.getId().equals(id)) {
                if (cambios.containsKey("nombre")) {
                    e.setNombre((String) cambios.get("nombre"));
                }
                if (cambios.containsKey("apellido")) {
                    e.setApellido((String) cambios.get("apellido"));
                }
                if (cambios.containsKey("carrera")) {
                    e.setCarrera((String) cambios.get("carrera"));
                }
                if (cambios.containsKey("edad")) {
                    e.setEdad(((Number) cambios.get("edad")).intValue());
                }
                return ResponseEntity.ok(e);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = estudiantes.removeIf(e -> e.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
