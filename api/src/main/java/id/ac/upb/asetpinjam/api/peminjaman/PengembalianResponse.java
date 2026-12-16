package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.StatusPeminjaman;

public record PengembalianResponse(String id, StatusPeminjaman status, long denda) {
}
