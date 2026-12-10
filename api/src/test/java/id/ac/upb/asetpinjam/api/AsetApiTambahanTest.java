package id.ac.upb.asetpinjam.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Tes tambahan minggu 12 untuk memastikan pembuatan Laptop, AlatLab, dan penanganan atribut null. */
@Tag("week12")
@SpringBootTest
@AutoConfigureMockMvc
class AsetApiTambahanTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void membuatLaptopDanAlatLabMengembalikan201() throws Exception {
        mvc.perform(post("/api/aset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jenis":"LAPTOP","kode":"L-12A","nama":"ThinkPad","spesifikasi":"i7/16GB","nomorInventaris":"INV-12A"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kode").value("L-12A"))
                .andExpect(jsonPath("$.jenis").value("LAPTOP"))
                .andExpect(jsonPath("$.status").value("TERSEDIA"));

        mvc.perform(post("/api/aset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jenis":"ALAT_LAB","kode":"A-12A","nama":"Osiloskop","laboratorium":"Lab Elektro","tingkatRisiko":"TINGGI"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kode").value("A-12A"))
                .andExpect(jsonPath("$.jenis").value("ALAT_LAB"));

        mvc.perform(get("/api/aset/A-12A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nama").value("Osiloskop"));
    }

    @Test
    void ruangDenganKapasitasNullMengembalikan400() throws Exception {
        mvc.perform(post("/api/aset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jenis":"RUANG","kode":"R-NULL","nama":"Ruang Tanpa Kapasitas"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.pesan").exists());
    }
}

