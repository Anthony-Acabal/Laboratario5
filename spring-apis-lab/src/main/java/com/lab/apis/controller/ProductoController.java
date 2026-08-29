package com.lab.apis.controller;

import com.lab.apis.model.Producto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final List<Producto> productos = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public ProductoController() {
        productos.add(new Producto(nextId.getAndIncrement(), "Laptop Lenovo", 3500.0, "Electrónica"));
        productos.add(new Producto(nextId.getAndIncrement(), "Mouse inalámbrico", 75.0, "Electrónica"));
        productos.add(new Producto(nextId.getAndIncrement(), "Escritorio de oficina", 850.0, "Muebles"));
        productos.add(new Producto(nextId.getAndIncrement(), "Silla ergonómica", 450.0, "Muebles"));
        productos.add(new Producto(nextId.getAndIncrement(), "Cuaderno profesional", 15.0, "Papelería"));
    }

    @GetMapping
    public List<Producto> getAll() {
        return productos;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> getById(@PathVariable Long id) {
        return productos.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Producto> create(@RequestBody Producto nuevo) {
        nuevo.setId(nextId.getAndIncrement());
        productos.add(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> update(@PathVariable Long id, @RequestBody Producto actualizado) {
        for (Producto p : productos) {
            if (p.getId().equals(id)) {
                p.setNombre(actualizado.getNombre());
                p.setPrecio(actualizado.getPrecio());
                p.setCategoria(actualizado.getCategoria());
                return ResponseEntity.ok(p);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Producto> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Producto p : productos) {
            if (p.getId().equals(id)) {
                if (cambios.containsKey("nombre")) {
                    p.setNombre((String) cambios.get("nombre"));
                }
                if (cambios.containsKey("precio")) {
                    p.setPrecio(((Number) cambios.get("precio")).doubleValue());
                }
                if (cambios.containsKey("categoria")) {
                    p.setCategoria((String) cambios.get("categoria"));
                }
                return ResponseEntity.ok(p);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = productos.removeIf(p -> p.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
