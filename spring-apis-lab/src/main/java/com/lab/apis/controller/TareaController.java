package com.lab.apis.controller;

import com.lab.apis.model.Tarea;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/tareas")
public class TareaController {

    private final List<Tarea> tareas = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public TareaController() {
        tareas.add(new Tarea(nextId.getAndIncrement(), "Preparar informe mensual", "Consolidar métricas del mes", "Alta", false));
        tareas.add(new Tarea(nextId.getAndIncrement(), "Revisar correos", "Bandeja de entrada del equipo", "Baja", true));
        tareas.add(new Tarea(nextId.getAndIncrement(), "Actualizar documentación", "Documentar nuevos endpoints", "Media", false));
        tareas.add(new Tarea(nextId.getAndIncrement(), "Reunión con cliente", "Presentar avance del proyecto", "Alta", false));
        tareas.add(new Tarea(nextId.getAndIncrement(), "Corregir bug en login", "Error al validar credenciales", "Alta", true));
    }

    @GetMapping
    public List<Tarea> getAll() {
        return tareas;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tarea> getById(@PathVariable Long id) {
        return tareas.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Tarea> create(@RequestBody Tarea nueva) {
        nueva.setId(nextId.getAndIncrement());
        tareas.add(nueva);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tarea> update(@PathVariable Long id, @RequestBody Tarea actualizada) {
        for (Tarea t : tareas) {
            if (t.getId().equals(id)) {
                t.setTitulo(actualizada.getTitulo());
                t.setDescripcion(actualizada.getDescripcion());
                t.setPrioridad(actualizada.getPrioridad());
                t.setCompletada(actualizada.getCompletada());
                return ResponseEntity.ok(t);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Tarea> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Tarea t : tareas) {
            if (t.getId().equals(id)) {
                if (cambios.containsKey("titulo")) {
                    t.setTitulo((String) cambios.get("titulo"));
                }
                if (cambios.containsKey("descripcion")) {
                    t.setDescripcion((String) cambios.get("descripcion"));
                }
                if (cambios.containsKey("prioridad")) {
                    t.setPrioridad((String) cambios.get("prioridad"));
                }
                if (cambios.containsKey("completada")) {
                    t.setCompletada((Boolean) cambios.get("completada"));
                }
                return ResponseEntity.ok(t);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = tareas.removeIf(t -> t.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
