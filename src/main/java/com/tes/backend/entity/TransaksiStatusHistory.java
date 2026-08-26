package com.tes.backend.entity;

import com.tes.backend.enums.StatusTransaksi;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "transaksi_status_history")
@Getter
@Setter
@NoArgsConstructor
public class TransaksiStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaksi_id", nullable = false)
    private Transaksi transaksi;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_sebelumnya", nullable = false)
    private StatusTransaksi statusSebelumnya;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_baru", nullable = false)
    private StatusTransaksi statusBaru;

    @Column(name = "tanggal_perubahan", nullable = false)
    private LocalDateTime tanggalPerubahan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diubah_oleh")
    private User diubahOleh;
}