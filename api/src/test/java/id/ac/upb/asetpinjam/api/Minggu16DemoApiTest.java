package id.ac.upb.asetpinjam.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@Tag("week16")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Minggu16DemoApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void lifecyclePeminjamanHinggaPengembalianBerjalan() throws Exception {
        mvc.perform(post("/api/aset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jenis\":\"RUANG\",\"kode\":\"R-16\",\"nama\":\"Ruang 16\",\"kapasitas\":30}"))
                .andExpect(status().isCreated());

        String response = mvc.perform(post("/api/peminjaman")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"peminjamId\":\"P-16\",\"peminjamNama\":\"Peminjam 16\","
                                + "\"asetKode\":\"R-16\",\"mulai\":\"2026-12-17T09:00:00\","
                                + "\"selesai\":\"2026-12-17T11:00:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DIAJUKAN"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(response).get("id").asText();

        mvc.perform(post("/api/peminjaman/" + id + "/setujui"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISETUJUI"));

        mvc.perform(post("/api/peminjaman/" + id + "/pinjam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));

        mvc.perform(post("/api/peminjaman/" + id + "/terlambat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("TERLAMBAT"));

        mvc.perform(post("/api/peminjaman/" + id + "/kembalikan?hariTerlambat=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.denda").exists());
    }
}
