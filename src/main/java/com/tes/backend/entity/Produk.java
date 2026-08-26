package com.tes.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "produk")
@Getter
@Setter
public class Produk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nama produk wajib diisi")
    @Column(nullable = false)
    private String nama;

    @Column(columnDefinition = "TEXT")
    private String deskripsi;

    @NotNull(message = "Harga wajib diisi")
    @Positive(message = "Harga harus lebih besar dari 0")
    @Column(nullable = false)
    private BigDecimal harga;

    @NotNull(message = "Stok wajib diisi")
    @Positive(message = "Stok harus lebih besar dari 0")
    @Column(nullable = false)
    private Integer stok;

    private String kategori;

    private String gambarUrl;

    @NotNull(message = "Berat wajib diisi")
    @Positive(message = "Berat harus lebih besar dari 0")
    private Double berat;

    @NotNull(message = "Status aktif wajib diisi")
    @Column(nullable = false)
    private Boolean aktif = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}