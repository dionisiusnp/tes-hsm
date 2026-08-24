package com.tes.backend.controller;

import com.tes.backend.entity.Produk;
import com.tes.backend.service.ProdukService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produk")
@RequiredArgsConstructor
@Tag(name = "Produk", description = "Katalog produk — baca publik, tulis hanya SUPERADMIN")
public class ProdukController {

    private final ProdukService service;

    @GetMapping
    @Operation(summary = "Ambil semua produk (publik)")
    public List<Produk> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ambil produk by ID (publik)")
    public Produk findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Tambah produk baru (hanya SUPERADMIN)")
    public Produk create(@RequestBody Produk produk) {
        return service.save(produk);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update produk (hanya SUPERADMIN)")
    public Produk update(@PathVariable Long id, @RequestBody Produk produk) {
        return service.update(id, produk);
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Hapus produk (hanya SUPERADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
