package com.tes.backend.dto;

import com.tes.backend.enums.MetodePembayaran;
import com.tes.backend.enums.StatusTransaksi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TransaksiRequest {

    @NotNull(message = "Tanggal wajib diisi")
    private LocalDateTime tanggal;

    @NotNull(message = "Status transaksi wajib diisi")
    private StatusTransaksi status;

    @NotNull(message = "Metode pembayaran wajib diisi")
    private MetodePembayaran metodePembayaran;

    @Size(max = 500, message = "Alamat pengiriman maksimal 500 karakter")
    private String alamatPengiriman;

    @Size(max = 100, message = "Nomor resi maksimal 100 karakter")
    private String nomorResi;

    @Size(max = 500, message = "Catatan pembeli maksimal 500 karakter")
    private String catatanPembeli;

    @NotEmpty(message = "Items transaksi wajib diisi")
    @Valid
    private List<ItemRequest> items;

    @Data
    public static class ItemRequest {

        @NotNull(message = "Produk ID wajib diisi")
        @Positive(message = "Produk ID harus lebih dari 0")
        private Long produkId;

        @NotNull(message = "Jumlah wajib diisi")
        @Positive(message = "Jumlah harus lebih dari 0")
        private Integer jumlah;

        @NotNull(message = "Harga wajib diisi")
        @DecimalMin(value = "0.01", message = "Harga harus lebih dari 0")
        @Digits(
                integer = 15,
                fraction = 2,
                message = "Harga maksimal 15 digit dan 2 angka desimal"
        )
        private BigDecimal harga;
    }
}