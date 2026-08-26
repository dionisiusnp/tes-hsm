package com.tes.backend.repository;

import com.tes.backend.entity.Transaksi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransaksiRepository extends JpaRepository<Transaksi, Long> {

    List<Transaksi> findByPembeliId(Long userId);

    boolean existsByNomorResi(String nomorResi);

    boolean existsByNomorResiAndIdNot(String nomorResi, Long id);

    @Query("""
    SELECT COUNT(t) > 0
    FROM Transaksi t
    JOIN t.items item
    WHERE item.produk.id = :produkId
    """)
    boolean existsByProdukId(@Param("produkId") Long produkId);
}
