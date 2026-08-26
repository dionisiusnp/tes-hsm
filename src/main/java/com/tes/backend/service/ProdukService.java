package com.tes.backend.service;

import com.tes.backend.entity.Produk;
import com.tes.backend.exception.ConflictException;
import com.tes.backend.exception.ResourceNotFoundException;
import com.tes.backend.repository.ProdukRepository;
import com.tes.backend.repository.TransaksiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProdukService {

    private final ProdukRepository repo;
    private final TransaksiRepository TransRepo;

    public List<Produk> findAll() {
        return repo.findAll();
    }

    public Produk findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produk dengan id:"+id+" tidak ditemukan: "));
    }

    public Produk save(Produk produk) {
        return repo.save(produk);
    }

    public Produk update(Long id, Produk data) {
        this.findById(id);
        Produk existing = findById(id);
        existing.setNama(data.getNama());
        existing.setDeskripsi(data.getDeskripsi());
        existing.setHarga(data.getHarga());
        existing.setStok(data.getStok());
        existing.setKategori(data.getKategori());
        existing.setGambarUrl(data.getGambarUrl());
        existing.setBerat(data.getBerat());
        existing.setAktif(data.getAktif());
        return repo.save(existing);
    }

    public void delete(Long id) {
        this.findById(id);

        if (TransRepo.existsByProdukId(id)) {
            throw new ConflictException(
                    "Produk tidak dapat dihapus karena sudah digunakan dalam transaksi"
            );
        }

        repo.deleteById(id);
    }

    public List<Produk> saveAll(List<Produk> produk) {
        return repo.saveAll(produk);
    }
}
