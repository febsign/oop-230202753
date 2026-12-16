package id.ac.upb.asetpinjam.api.peminjaman;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record PeminjamanRequest(
        @NotBlank(message = "id peminjam wajib diisi")
        @JsonAlias({"peminjam_id", "peminjamId", "idPeminjam"})
        String peminjamId,
        @JsonAlias({"peminjam_nama", "peminjamNama", "namaPeminjam", "nama"})
        String peminjamNama,
        @NotBlank(message = "kode aset wajib diisi")
        @JsonAlias({"aset_kode", "asetKode", "kodeAset"})
        String asetKode,
        @NotNull(message = "waktu mulai wajib diisi") LocalDateTime mulai,
        @NotNull(message = "waktu selesai wajib diisi") LocalDateTime selesai) {
}
