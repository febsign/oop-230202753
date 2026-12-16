package id.ac.upb.asetpinjam.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.ac.upb.asetpinjam.api.aset.AsetResponse;
import id.ac.upb.asetpinjam.api.aset.AsetService;
import id.ac.upb.asetpinjam.api.aset.InMemoryAsetRepository;
import id.ac.upb.asetpinjam.api.common.Halaman;
import id.ac.upb.asetpinjam.model.Ruang;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Tes tambahan minggu 13 untuk kelas generik Halaman dan validasi gabungan field. */
@Tag("week13")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class HalamanDanValidasiTambahanTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void namaKosongDanKodeKosongMenghasilkanKesalahanPerField() throws Exception {
        mvc.perform(post("/api/aset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"\",\"nama\":\"\",\"kapasitas\":10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.kesalahan.kode").exists())
                .andExpect(jsonPath("$.kesalahan.nama").exists());
    }

    @Test
    void halamanGenerikMemotongDanMemetakanDataDenganBenar() {
        Halaman<String> hal = Halaman.dari(List.of("A", "B", "C", "D", "E"), 1, 2);
        assertThat(hal.isi()).containsExactly("C", "D");
        assertThat(hal.totalElemen()).isEqualTo(5);
        assertThat(hal.totalHalaman()).isEqualTo(3);

        Halaman<Integer> panjang = hal.petakan(String::length);
        assertThat(panjang.isi()).containsExactly(1, 1);

        InMemoryAsetRepository repo = new InMemoryAsetRepository();
        repo.simpan(new Ruang("R-1", "Ruang 1", 10));
        repo.simpan(new Ruang("R-2", "Ruang 2", 20));
        repo.simpan(new Ruang("R-3", "Ruang 3", 30));

        AsetService service = new AsetService(repo);
        Halaman<AsetResponse> halamanAset = service.daftarBerhalaman(0, 2);
        assertThat(halamanAset.isi()).extracting(AsetResponse::kode).containsExactly("R-1", "R-2");
        assertThat(halamanAset.totalHalaman()).isEqualTo(2);

        assertThatThrownBy(() -> Halaman.dari(List.of("A"), -1, 2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Halaman.dari(List.of("A"), 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

