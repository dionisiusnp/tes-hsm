package com.tes.backend.dto;

import com.tes.backend.enums.StatusTransaksi;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusTransaksiRequest {

    @NotNull(message = "Status wajib diisi")
    private StatusTransaksi status;
}