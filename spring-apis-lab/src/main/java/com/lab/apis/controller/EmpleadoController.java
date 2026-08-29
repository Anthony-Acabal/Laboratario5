package com.lab.apis.controller;

import com.lab.apis.model.Empleado;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {

    private final List<Empleado> empleados = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public EmpleadoController() {
        empleados.add(new Empleado(nextId.getAndIncrement(), "Jorge Morales", "Desarrollador Backend", 8500.0, "Tecnología"));
        empleados.add(new Empleado(nextId.getAndIncrement(), "Andrea Castillo", "Analista de Recursos Humanos", 6500.0, "Recursos Humanos"));
        empleados.add(new Empleado(nextId.getAndIncrement(), "Roberto Díaz", "Contador", 7200.0, "Finanzas"));
        empleados.add(new Empleado(nextId.getAndIncrement(), "Patricia Gómez", "Diseñadora UX/UI", 7000.0, "Tecnología"));
        empleados.add(new Empleado(nextId.getAndIncrement(), "Fernando Herrera", "Gerente de Ventas", 9800.0, "Ventas"));
    }

    @GetMapping
    public List<Empleado> getAll() {
        return empleados;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Empleado> getById(@PathVariable Long id) {
        return empleados.stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Empleado> create(@RequestBody Empleado nuevo) {
        nuevo.setId(nextId.getAndIncrement());
        empleados.add(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Empleado> update(@PathVariable Long id, @RequestBody Empleado actualizado) {
        for (Empleado e : empleados) {
            if (e.getId().equals(id)) {
                e.setNombre(actualizado.getNombre());
                e.setPuesto(actualizado.getPuesto());
                e.setSalario(actualizado.getSalario());
                e.setDepartamento(actualizado.getDepartamento());
                return ResponseEntity.ok(e);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Empleado> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Empleado e : empleados) {
            if (e.getId().equals(id)) {
                if (cambios.containsKey("nombre")) {
                    e.setNombre((String) cambios.get("nombre"));
                }
                if (cambios.containsKey("puesto")) {
                    e.setPuesto((String) cambios.get("puesto"));
                }
                if (cambios.containsKey("salario")) {
                    e.setSalario(((Number) cambios.get("salario")).doubleValue());
                }
                if (cambios.containsKey("departamento")) {
                    e.setDepartamento((String) cambios.get("departamento"));
                }
                return ResponseEntity.ok(e);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = empleados.removeIf(e -> e.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
