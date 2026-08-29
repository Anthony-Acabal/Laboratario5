package com.lab.apis.controller;

import com.lab.apis.model.Cliente;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final List<Cliente> clientes = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public ClienteController() {
        clientes.add(new Cliente(nextId.getAndIncrement(), "Mario", "Aguilar", "mario.aguilar@correo.com", "5511-2233"));
        clientes.add(new Cliente(nextId.getAndIncrement(), "Lucía", "Fernández", "lucia.fernandez@correo.com", "5522-3344"));
        clientes.add(new Cliente(nextId.getAndIncrement(), "Diego", "Santos", "diego.santos@correo.com", "5533-4455"));
        clientes.add(new Cliente(nextId.getAndIncrement(), "Valeria", "Cruz", "valeria.cruz@correo.com", "5544-5566"));
        clientes.add(new Cliente(nextId.getAndIncrement(), "Esteban", "Ramos", "esteban.ramos@correo.com", "5555-6677"));
    }

    @GetMapping
    public List<Cliente> getAll() {
        return clientes;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> getById(@PathVariable Long id) {
        return clientes.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Cliente> create(@RequestBody Cliente nuevo) {
        nuevo.setId(nextId.getAndIncrement());
        clientes.add(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> update(@PathVariable Long id, @RequestBody Cliente actualizado) {
        for (Cliente c : clientes) {
            if (c.getId().equals(id)) {
                c.setNombre(actualizado.getNombre());
                c.setApellido(actualizado.getApellido());
                c.setCorreo(actualizado.getCorreo());
                c.setTelefono(actualizado.getTelefono());
                return ResponseEntity.ok(c);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Cliente> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Cliente c : clientes) {
            if (c.getId().equals(id)) {
                if (cambios.containsKey("nombre")) {
                    c.setNombre((String) cambios.get("nombre"));
                }
                if (cambios.containsKey("apellido")) {
                    c.setApellido((String) cambios.get("apellido"));
                }
                if (cambios.containsKey("correo")) {
                    c.setCorreo((String) cambios.get("correo"));
                }
                if (cambios.containsKey("telefono")) {
                    c.setTelefono((String) cambios.get("telefono"));
                }
                return ResponseEntity.ok(c);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = clientes.removeIf(c -> c.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
