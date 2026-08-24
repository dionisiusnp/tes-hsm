package com.tes.backend.repository;

import com.tes.backend.entity.Transaksi;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransaksiRepository extends JpaRepository<Transaksi, Long> {

    @EntityGraph(attributePaths = {"items", "items.produk", "pembeli"})
    List<Transaksi> findByPembeliId(Long pembeliId);

    @Override
    @EntityGraph(attributePaths = {"items", "items.produk", "pembeli"})
    List<Transaksi> findAll();

    @Override
    @EntityGraph(attributePaths = {"items", "items.produk", "pembeli"})
    Optional<Transaksi> findById(Long id);
}
