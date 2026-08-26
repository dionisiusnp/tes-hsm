package com.tes.backend.repository;

import com.tes.backend.entity.TransaksiStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransaksiStatusHistoryRepository
        extends JpaRepository<TransaksiStatusHistory, Long> {

    List<TransaksiStatusHistory> findByTransaksiIdOrderByTanggalPerubahanAsc(
            Long transaksiId
    );
}