package com.lab.apis.controller;

import com.lab.apis.model.Pedido;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final List<Pedido> pedidos = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public PedidoController() {
        pedidos.add(new Pedido(nextId.getAndIncrement(), "Mario Aguilar", "Laptop Lenovo", 1, 3500.0, "PENDIENTE"));
        pedidos.add(new Pedido(nextId.getAndIncrement(), "Lucía Fernández", "Mouse inalámbrico", 2, 150.0, "ENVIADO"));
        pedidos.add(new Pedido(nextId.getAndIncrement(), "Diego Santos", "Silla ergonómica", 1, 450.0, "ENTREGADO"));
        pedidos.add(new Pedido(nextId.getAndIncrement(), "Valeria Cruz", "Cuaderno profesional", 5, 75.0, "PENDIENTE"));
        pedidos.add(new Pedido(nextId.getAndIncrement(), "Esteban Ramos", "Escritorio de oficina", 1, 850.0, "CANCELADO"));
    }

    @GetMapping
    public List<Pedido> getAll() {
        return pedidos;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> getById(@PathVariable Long id) {
        return pedidos.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Pedido> create(@RequestBody Pedido nuevo) {
        nuevo.setId(nextId.getAndIncrement());
        pedidos.add(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pedido> update(@PathVariable Long id, @RequestBody Pedido actualizado) {
        for (Pedido p : pedidos) {
            if (p.getId().equals(id)) {
                p.setCliente(actualizado.getCliente());
                p.setProducto(actualizado.getProducto());
                p.setCantidad(actualizado.getCantidad());
                p.setTotal(actualizado.getTotal());
                p.setEstado(actualizado.getEstado());
                return ResponseEntity.ok(p);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Pedido> patch(@PathVariable Long id, @RequestBody Map<String, Object> cambios) {
        for (Pedido p : pedidos) {
            if (p.getId().equals(id)) {
                if (cambios.containsKey("cliente")) {
                    p.setCliente((String) cambios.get("cliente"));
                }
                if (cambios.containsKey("producto")) {
                    p.setProducto((String) cambios.get("producto"));
                }
                if (cambios.containsKey("cantidad")) {
                    p.setCantidad(((Number) cambios.get("cantidad")).intValue());
                }
                if (cambios.containsKey("total")) {
                    p.setTotal(((Number) cambios.get("total")).doubleValue());
                }
                if (cambios.containsKey("estado")) {
                    p.setEstado((String) cambios.get("estado"));
                }
                return ResponseEntity.ok(p);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean removed = pedidos.removeIf(p -> p.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
