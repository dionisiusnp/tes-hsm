package com.tes.backend.dto;

import com.tes.backend.enums.MetodePembayaran;
import com.tes.backend.enums.StatusTransaksi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TransaksiRequest {

    private LocalDateTime tanggal;

     private StatusTransaksi status;

    @NotNull(message = "metodePembayaran wajib diisi")
    private MetodePembayaran metodePembayaran;

    private String alamatPengiriman;
    private String nomorResi;
    private String catatanPembeli;

    @NotEmpty(message = "items minimal berisi 1 produk")
    private List<@Valid ItemRequest> items;

    @Data
    public static class ItemRequest {

        @NotNull(message = "produkId wajib diisi")
        private Long produkId;

        @NotNull(message = "jumlah wajib diisi")
        @Min(value = 1, message = "jumlah minimal 1")
        private Integer jumlah;

        @DecimalMin(value = "0.0", message = "harga tidak boleh negatif")
        private BigDecimal harga;
    }
}
