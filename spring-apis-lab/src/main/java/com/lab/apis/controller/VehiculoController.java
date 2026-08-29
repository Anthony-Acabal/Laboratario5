package com.lab.apis.controller;

import com.lab.apis.model.Vehiculo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    private final List<Vehiculo> vehiculos = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public VehiculoController() {
        vehiculos.add(new Vehiculo(nextId.getAndIncrement(), "Toyota", "Corolla", 2022, 95000.0));
        vehiculos.add(new Vehiculo(nextId.getAndIncrement(), "Honda", "Civic", 2021, 105000.0));
        vehiculos.add(new Vehiculo(nextId.getAndIncrement(), "Mazda", "CX-5", 2023, 165000.0));
        vehiculos.add(new Vehiculo(nextId.getAndIncrement(), "Chevrolet", "Onix", 2020, 78000.0));
        vehiculos.add(new Vehiculo(nextId.getAndIncrement(), "Ford", "Ranger", 2022, 210000.0));
    }

    @GetMapping
    public List<Vehiculo> getAll() {
        return vehiculos;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehiculo> getById(@PathVariable Long id) {
        return vehiculos.stream()
                .filter(v -> v.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Vehiculo> create(@RequestBody Vehiculo nuevo) {
        nuevo.setId(nextId.getAndIncrement());
        vehiculos.add(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vehiculo> update(@PathVariable Long id, @RequestBody Vehiculo actualizado) {
        for (Vehiculo v : vehiculos) {
            if (v.getId().equals(id)) {
                v.setMarca(actualizado.getMarca());
                v.setModelo(actualizado.getModelo());
                v.setAnio(actualizado.getAnio());
                v.setPrecio(actualizado.getPrecio());
                return ResponseEntity.ok(v);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Vehiculo> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Vehiculo v : vehiculos) {
            if (v.getId().equals(id)) {
                if (cambios.containsKey("marca")) {
                    v.setMarca((String) cambios.get("marca"));
                }
                if (cambios.containsKey("modelo")) {
                    v.setModelo((String) cambios.get("modelo"));
                }
                if (cambios.containsKey("anio")) {
                    v.setAnio(((Number) cambios.get("anio")).intValue());
                }
                if (cambios.containsKey("precio")) {
                    v.setPrecio(((Number) cambios.get("precio")).doubleValue());
                }
                return ResponseEntity.ok(v);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = vehiculos.removeIf(v -> v.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
