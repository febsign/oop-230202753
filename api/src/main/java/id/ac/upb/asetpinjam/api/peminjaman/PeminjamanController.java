package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST controller untuk siklus ajukan, setujui, pinjam, dan kembalikan peminjaman. */
@RestController
@RequestMapping("/api/peminjaman")
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PeminjamanResponse> ajukan(@Valid @RequestBody PeminjamanRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(permintaan));
    }

    @GetMapping
    public List<PeminjamanResponse> semua() {
        return service.semua();
    }

    @GetMapping("/{id}")
    public PeminjamanResponse cari(@PathVariable String id) {
        return service.cari(id);
    }

    @PostMapping({"/{id}/setujui", "/{id}/approve"})
    public PeminjamanResponse setujui(@PathVariable String id) {
        return service.setujui(id);
    }

    @PostMapping({"/{id}/pinjam", "/{id}/serah-terima"})
    public PeminjamanResponse pinjam(@PathVariable String id) {
        return service.pinjam(id);
    }

    @PostMapping({"/{id}/terlambat", "/{id}/late"})
    public PeminjamanResponse terlambat(@PathVariable String id) {
        return service.terlambat(id);
    }

    @PostMapping({"/{id}/kembalikan", "/{id}/pengembalian", "/{id}/dikembalikan"})
    public PengembalianResponse kembalikan(
            @PathVariable String id,
            @RequestParam(required = false) Integer hariTerlambat) {
        return service.kembalikan(id, hariTerlambat);
    }

    @PutMapping({"/{id}/kembalikan", "/{id}/pengembalian", "/{id}/dikembalikan"})
    public PengembalianResponse kembalikanPut(
            @PathVariable String id,
            @RequestParam(required = false) Integer hariTerlambat) {
        return service.kembalikan(id, hariTerlambat);
    }
}
