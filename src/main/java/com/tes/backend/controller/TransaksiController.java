package com.tes.backend.controller;

import com.tes.backend.dto.TransaksiRequest;
import com.tes.backend.entity.Transaksi;
import com.tes.backend.service.TransaksiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transaksi")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Transaksi", description = "Order pembeli — wajib login")
public class TransaksiController {

    private final TransaksiService service;

    @GetMapping
    @Operation(summary = "USER: transaksi miliknya sendiri. SUPERADMIN: semua transaksi")
    public List<Transaksi> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ambil transaksi by ID (USER hanya miliknya sendiri)")
    public Transaksi findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @Operation(summary = "Buat transaksi baru (hanya USER; pembeli diambil dari token)")
    public Transaksi create(@Valid @RequestBody TransaksiRequest req) {
        return service.create(req);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update transaksi (USER hanya miliknya sendiri)")
    public Transaksi update(@PathVariable Long id, @Valid @RequestBody TransaksiRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Hapus transaksi (hanya SUPERADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
