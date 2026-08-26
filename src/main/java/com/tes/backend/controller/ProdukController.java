package com.tes.backend.controller;

import com.tes.backend.entity.Produk;
import com.tes.backend.service.ProdukService;
import com.tes.backend.swagger.CommonApiResponses;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produk")
@RequiredArgsConstructor
public class ProdukController {

    private final ProdukService service;

    @Operation(summary = "Ambil semua produk")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Berhasil mengambil semua produk"),
            @ApiResponse(responseCode = "404", description = "Produk tidak ditemukan", content = @Content)
    })
    @GetMapping
    public List<Produk> findAll() {
        return service.findAll();
    }

    @Operation(summary = "Ambil produk by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produk ditemukan"),
            @ApiResponse(responseCode = "404", description = "Produk tidak ditemukan", content = @Content)
    })
    @GetMapping("/{id}")
    public Produk findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(summary = "Tambah produk baru")
    @CommonApiResponses
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produk berhasil dibuat"),
    })
    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    public Produk create(@Valid @RequestBody Produk produk) {
        return service.save(produk);
    }

    @Operation(summary = "Update produk")
    @CommonApiResponses
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produk berhasil diperbarui"),
            @ApiResponse(responseCode = "404", description = "Produk tidak ditemukan", content = @Content)
    })
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public Produk update(@PathVariable Long id, @Valid @RequestBody Produk produk) {
        return service.update(id, produk);
    }

    @Operation(summary = "Hapus produk")
    @CommonApiResponses
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produk berhasil dihapus"),
            @ApiResponse(responseCode = "404", description = "Produk tidak ditemukan", content = @Content),
            @ApiResponse(responseCode = "409", description = "Produk tidak dapat dihapus karena sudah digunakan dalam transaksi", content = @Content)
    })
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Tambah beberapa produk sekaligus")
    @CommonApiResponses
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produk berhasil dibuat"),
    })
    @PostMapping("/bulk")
    @SecurityRequirement(name = "bearerAuth")
    public List<Produk> createBulk(@Valid @RequestBody List<@Valid Produk> produk) {
        return service.saveAll(produk);
    }
}
