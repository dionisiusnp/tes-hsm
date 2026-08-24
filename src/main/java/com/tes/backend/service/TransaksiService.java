package com.tes.backend.service;

import com.tes.backend.dto.TransaksiRequest;
import com.tes.backend.entity.Produk;
import com.tes.backend.entity.Transaksi;
import com.tes.backend.entity.TransaksiItem;
import com.tes.backend.entity.User;
import com.tes.backend.enums.StatusTransaksi;
import com.tes.backend.exception.ResourceNotFoundException;
import com.tes.backend.repository.ProdukRepository;
import com.tes.backend.repository.TransaksiRepository;
import com.tes.backend.repository.UserRepository;
import com.tes.backend.security.SecurityUtils;
import com.tes.backend.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TransaksiService {

    private final TransaksiRepository transaksiRepo;
    private final ProdukRepository produkRepo;
    private final UserRepository userRepo;

   @Transactional(readOnly = true)
    public List<Transaksi> findAll() {
        UserPrincipal current = SecurityUtils.currentUser();
        return current.isSuperadmin()
                ? transaksiRepo.findAll()
                : transaksiRepo.findByPembeliId(current.getId());
    }

    @Transactional(readOnly = true)
    public Transaksi findById(Long id) {
        Transaksi transaksi = transaksiRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaksi tidak ditemukan: " + id));
        assertBolehAkses(transaksi);
        return transaksi;
    }

    @Transactional
    public Transaksi create(TransaksiRequest req) {
        UserPrincipal current = SecurityUtils.currentUser();
        User pembeli = userRepo.findById(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan: " + current.getId()));

        Transaksi transaksi = new Transaksi();
        transaksi.setPembeli(pembeli);
        mapFields(transaksi, req);
        return transaksiRepo.save(transaksi);
    }

    @Transactional
    public Transaksi update(Long id, TransaksiRequest req) {
        Transaksi transaksi = transaksiRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaksi tidak ditemukan: " + id));
        assertBolehAkses(transaksi);

        if (transaksi.getItems() != null) {
            transaksi.getItems().clear();
        }
        mapFields(transaksi, req);
        return transaksiRepo.save(transaksi);
    }

    @Transactional
    public void delete(Long id) {
        Transaksi transaksi = transaksiRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaksi tidak ditemukan: " + id));
        transaksiRepo.delete(transaksi);
    }

    private void assertBolehAkses(Transaksi transaksi) {
        UserPrincipal current = SecurityUtils.currentUser();
        if (current.isSuperadmin()) {
            return;
        }
        Long pemilikId = transaksi.getPembeli() != null ? transaksi.getPembeli().getId() : null;
        if (!Objects.equals(pemilikId, current.getId())) {
            throw new AccessDeniedException("Transaksi ini bukan milik kamu");
        }
    }

    private void mapFields(Transaksi transaksi, TransaksiRequest req) {
        transaksi.setTanggal(req.getTanggal() != null ? req.getTanggal() : LocalDateTime.now());
        transaksi.setStatus(req.getStatus() != null ? req.getStatus() : StatusTransaksi.MENUNGGU_PEMBAYARAN);
        transaksi.setMetodePembayaran(req.getMetodePembayaran());
        transaksi.setAlamatPengiriman(req.getAlamatPengiriman());
        transaksi.setNomorResi(req.getNomorResi());
        transaksi.setCatatanPembeli(req.getCatatanPembeli());

        List<TransaksiItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (TransaksiRequest.ItemRequest itemReq : req.getItems()) {
            Produk produk = produkRepo.findById(itemReq.getProdukId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produk tidak ditemukan: " + itemReq.getProdukId()));

            BigDecimal harga = itemReq.getHarga() != null ? itemReq.getHarga() : produk.getHarga();

            TransaksiItem item = new TransaksiItem();
            item.setTransaksi(transaksi);
            item.setProduk(produk);
            item.setJumlah(itemReq.getJumlah());
            item.setHarga(harga);

            total = total.add(harga.multiply(BigDecimal.valueOf(itemReq.getJumlah())));
            items.add(item);
        }

        transaksi.setTotal(total);
        if (transaksi.getItems() == null) {
            transaksi.setItems(items);
        } else {
            transaksi.getItems().addAll(items);
        }
    }
}
