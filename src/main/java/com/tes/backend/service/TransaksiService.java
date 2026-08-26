package com.tes.backend.service;

import com.tes.backend.dto.TransaksiRequest;
import com.tes.backend.entity.*;
import com.tes.backend.enums.Role;
import com.tes.backend.exception.BadRequestException;
import com.tes.backend.exception.ConflictException;
import com.tes.backend.exception.ResourceNotFoundException;
import com.tes.backend.repository.ProdukRepository;
import com.tes.backend.repository.TransaksiRepository;
import com.tes.backend.repository.TransaksiStatusHistoryRepository;
import com.tes.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tes.backend.enums.StatusTransaksi;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransaksiService {

    private final TransaksiRepository transaksiRepo;
    private final ProdukRepository produkRepo;
    private final UserRepository userRepo;
    private final TransaksiStatusHistoryRepository statusHistoryRepo;

    @Transactional(readOnly = true)
    public List<Transaksi> findAll(Authentication authentication) {

        User currentUser = getCurrentUser(authentication);

        if (currentUser.getRole() == Role.SUPERADMIN) {
            return transaksiRepo.findAll();
        }

        return transaksiRepo.findByPembeliId(currentUser.getId());
    }

    @Transactional(readOnly = true)
    public Transaksi findById(Long id, Authentication authentication) {

        User currentUser = getCurrentUser(authentication);

        Transaksi transaksi = transaksiRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transaksi dengan id:" + id + " tidak ditemukan")
                );

        if (currentUser.getRole() == Role.SUPERADMIN) {
            return transaksi;
        }

        if (!transaksi.getPembeli().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException(
                    "Anda tidak memiliki akses ke transaksi ini"
            );
        }

        return transaksi;
    }

    @Transactional
    public Transaksi create(TransaksiRequest req, Authentication auth) {
        User currentUser = getCurrentUser(auth);

        if (currentUser.getRole() != Role.USER) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Hanya USER yang dapat membuat transaksi"
            );
        }

        if (transaksiRepo.existsByNomorResi(req.getNomorResi())) {
            throw new ConflictException("Nomor resi sudah digunakan");
        }

        StatusTransaksi statusBaru = req.getStatus();
        StatusTransaksi statusAwal = StatusTransaksi.MENUNGGU_PEMBAYARAN;

        if (statusBaru != null
                && statusBaru != statusAwal) {

            throw new BadRequestException(
                    "Status awal transaksi harus "
                            + statusAwal
            );
        }

        Transaksi transaksi = new Transaksi();
        transaksi.setPembeli(currentUser);
        mapFields(transaksi, req);

        Transaksi savedTransaksi = transaksiRepo.save(transaksi);

        saveStatusHistory(
                savedTransaksi,
                statusAwal,
                statusAwal,
                auth
        );

        return savedTransaksi;
    }

    @Transactional
    public Transaksi update(Long id, TransaksiRequest req, Authentication auth) {
        Transaksi transaksi = findById(id,auth);
        transaksi.getItems().clear();

        if (req.getNomorResi() != null
                && !req.getNomorResi().isBlank()
                && transaksiRepo.existsByNomorResiAndIdNot(
                req.getNomorResi(),
                id
        )) {
            throw new ConflictException("Nomor resi sudah digunakan");
        }

        StatusTransaksi statusBaru = req.getStatus();
        StatusTransaksi statusLama = transaksi.getStatus();

        if (statusBaru != null && !statusBaru.equals(statusLama)) {
            if (!isValidTransition(statusLama, statusBaru)) {
                throw new BadRequestException(
                        "Perubahan status dari "
                                + statusLama
                                + " ke "
                                + statusBaru
                                + " tidak diperbolehkan"
                );
            }

            User currentUser = getCurrentUser(auth);

            if (!isAllowedRoleTransition(
                    currentUser.getRole(),
                    statusLama,
                    statusBaru
            )) {
                throw new AccessDeniedException(
                        "Role "
                                + currentUser.getRole()
                                + " tidak memiliki akses "
                                + "untuk mengubah status dari "
                                + statusLama
                                + " ke "
                                + statusBaru
                );
            }
        }

        mapFields(transaksi, req);

        if (statusBaru != null && !statusBaru.equals(statusLama)) {
            saveStatusHistory(
                    transaksi,
                    statusLama,
                    statusBaru,
                    auth
            );
        }

        return transaksiRepo.save(transaksi);
    }

    @Transactional
    public void delete(Long id, Authentication auth) {
        this.findById(id,auth);
        transaksiRepo.deleteById(id);
    }

    @Transactional
    public Transaksi updateStatus(
            Long id,
            StatusTransaksi statusBaru,
            Authentication authentication
    ) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser.getRole() != Role.USER
                && currentUser.getRole() != Role.SUPERADMIN) {
            throw new AccessDeniedException(
                    "Anda tidak memiliki akses untuk mengubah status transaksi"
            );
        }

        if (statusBaru == null) {
            throw new BadRequestException(
                    "Status baru tidak boleh kosong"
            );
        }

        Transaksi transaksi = transaksiRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Transaksi dengan id:" + id + " tidak ditemukan"
                        )
                );

        if (currentUser.getRole() == Role.USER
                && !transaksi.getPembeli().getId().equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "Anda tidak memiliki akses ke transaksi ini"
            );
        }

        StatusTransaksi statusLama = transaksi.getStatus();

        if (statusLama == statusBaru) {
            throw new BadRequestException(
                    "Status transaksi sudah "
                            + statusBaru
            );
        }

        if (!isValidTransition(statusLama, statusBaru)) {
            throw new BadRequestException(
                    "Perubahan status dari "
                            + statusLama
                            + " ke "
                            + statusBaru
                            + " tidak diperbolehkan"
            );
        }

        if (!isAllowedRoleTransition(
                currentUser.getRole(),
                statusLama,
                statusBaru
        )) {
            throw new AccessDeniedException(
                    "Role "
                            + currentUser.getRole()
                            + " tidak memiliki akses "
                            + "untuk mengubah status dari "
                            + statusLama
                            + " ke "
                            + statusBaru
            );
        }

        transaksi.setStatus(statusBaru);

        saveStatusHistory(
                transaksi,
                statusLama,
                statusBaru,
                authentication
        );

        return transaksiRepo.save(transaksi);
    }

    private void mapFields(Transaksi transaksi, TransaksiRequest req) {
        transaksi.setTanggal(req.getTanggal());
        transaksi.setStatus(req.getStatus());
        transaksi.setMetodePembayaran(req.getMetodePembayaran());
        transaksi.setAlamatPengiriman(req.getAlamatPengiriman());
        transaksi.setNomorResi(req.getNomorResi());
        transaksi.setCatatanPembeli(req.getCatatanPembeli());

        List<TransaksiItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (TransaksiRequest.ItemRequest itemReq : req.getItems()) {
            Produk produk = produkRepo.findById(itemReq.getProdukId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produk dengan id:"+ itemReq.getProdukId()+" tidak ditemukan"));

            TransaksiItem item = new TransaksiItem();
            item.setTransaksi(transaksi);
            item.setProduk(produk);
            item.setJumlah(itemReq.getJumlah());
            BigDecimal hargaProduk = produk.getHarga();
            item.setHarga(hargaProduk);

            total = total.add(hargaProduk.multiply(BigDecimal.valueOf(itemReq.getJumlah())));
            items.add(item);
        }

        transaksi.setTotal(total);
        if (transaksi.getItems() == null) {
            transaksi.setItems(items);
        } else {
            transaksi.getItems().addAll(items);
        }
    }

    private User getCurrentUser(Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "User belum login"
            );
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof Jwt jwt)) {
            throw new RuntimeException("JWT tidak valid");
        }

        String userId = jwt.getSubject();

        return userRepo.findById(Long.valueOf(userId))
                .orElseThrow(() ->
                        new RuntimeException(
                                "User dengan id:" + userId + " tidak ditemukan"
                        )
                );
    }

    private boolean isValidTransition(
            StatusTransaksi from,
            StatusTransaksi to
    ) {
        return switch (from) {

            case MENUNGGU_PEMBAYARAN ->
                    to == StatusTransaksi.DIBAYAR
                            || to == StatusTransaksi.DIBATALKAN;

            case DIBAYAR ->
                    to == StatusTransaksi.DIPROSES
                            || to == StatusTransaksi.DIBATALKAN;

            case DIPROSES ->
                    to == StatusTransaksi.DIKIRIM;

            case DIKIRIM ->
                    to == StatusTransaksi.SELESAI;

            case SELESAI, DIBATALKAN ->
                    false;
        };
    }

    private void saveStatusHistory(
            Transaksi transaksi,
            StatusTransaksi statusLama,
            StatusTransaksi statusBaru,
            Authentication authentication
    ) {

        User currentUser =
                getCurrentUser(authentication);

        TransaksiStatusHistory history =
                new TransaksiStatusHistory();

        history.setTransaksi(transaksi);
        history.setStatusSebelumnya(statusLama);
        history.setStatusBaru(statusBaru);
        history.setTanggalPerubahan(
                LocalDateTime.now()
        );
        history.setDiubahOleh(currentUser);

        statusHistoryRepo.save(history);
    }

    private boolean isAllowedRoleTransition(
            Role role,
            StatusTransaksi from,
            StatusTransaksi to
    ) {

        if (role == Role.SUPERADMIN) {
            return true;
        }

        if (role == Role.USER) {
            return (from == StatusTransaksi.MENUNGGU_PEMBAYARAN
                    && (to == StatusTransaksi.DIBAYAR
                    || to == StatusTransaksi.DIBATALKAN))

                    || (from == StatusTransaksi.DIKIRIM
                    && to == StatusTransaksi.SELESAI);
        }

        return false;
    }
}
