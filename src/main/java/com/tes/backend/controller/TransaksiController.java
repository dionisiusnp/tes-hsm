package com.tes.backend.controller;

import com.tes.backend.dto.TransaksiRequest;
import com.tes.backend.dto.UpdateStatusTransaksiRequest;
import com.tes.backend.entity.Transaksi;
import com.tes.backend.service.TransaksiService;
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
@RequestMapping("/api/transaksi")
@RequiredArgsConstructor
public class TransaksiController {

    private final TransaksiService service;

    @Operation(summary = "Ambil semua transaksi")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Berhasil mengambil semua transaksi"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    public List<Transaksi> findAll(
            Authentication auth
    ) {
        return service.findAll(auth);
    }

    @Operation(summary = "Ambil transaksi by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transaksi ditemukan"),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Tidak memiliki akses ke transaksi", content = @Content),
            @ApiResponse(responseCode = "404", description = "Transaksi tidak ditemukan", content = @Content)
    })
    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public Transaksi findById(@PathVariable Long id, Authentication auth) {
        return service.findById(id, auth);
    }

    @Operation(summary = "Buat transaksi baru")
    @CommonApiResponses
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transaksi berhasil dibuat"),
            @ApiResponse(responseCode = "409", description = "Nomor resi sudah digunakan", content = @Content)
    })
    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    public Transaksi create(@Valid @RequestBody TransaksiRequest req, Authentication auth) {
        return service.create(req, auth);
    }

    @Operation(summary = "Update transaksi")
    @CommonApiResponses
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transaksi berhasil diperbarui"),
            @ApiResponse(responseCode = "404", description = "Transaksi tidak ditemukan", content = @Content),
            @ApiResponse(responseCode = "409", description = "Nomor resi sudah digunakan", content = @Content)
    })
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public Transaksi update(@PathVariable Long id, @Valid @RequestBody TransaksiRequest req, Authentication auth) {
        return service.update(id, req, auth);
    }

    @Operation(summary = "Hapus transaksi")
    @CommonApiResponses
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Transaksi berhasil dihapus"),
            @ApiResponse(responseCode = "404", description = "Transaksi tidak ditemukan", content = @Content)
    })
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        service.delete(id,  auth);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Update status transaksi")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Status transaksi berhasil diperbarui"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Perubahan status tidak diperbolehkan",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Tidak memiliki akses",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Transaksi tidak ditemukan",
                    content = @Content
            )
    })
    @PatchMapping("/{id}/status")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Transaksi> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusTransaksiRequest request,
            Authentication auth
    ) {
        Transaksi transaksi = service.updateStatus(
                id,
                request.getStatus(),
                auth
        );

        return ResponseEntity.ok(transaksi);
    }
}
