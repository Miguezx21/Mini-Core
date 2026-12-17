package com.udla.minicore;

import com.udla.minicore.model.Regla;
import com.udla.minicore.model.Vendedor;
import com.udla.minicore.model.Venta;
import com.udla.minicore.repository.ReglaRepository;
import com.udla.minicore.repository.VendedorRepository;
import com.udla.minicore.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de punta a punta del MVC: peticion HTTP -> Controller -> Service ->
 * Repository (H2 en memoria) -> Vista Thymeleaf renderizada.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ComisionIntegracionTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private VendedorRepository vendedores;
    @Autowired
    private VentaRepository ventas;
    @Autowired
    private ReglaRepository reglas;

    @BeforeEach
    void datos() {
        ventas.deleteAll();
        vendedores.deleteAll();
        reglas.deleteAll();
        reglas.saveAll(List.of(new Regla("Plata", new BigDecimal("1000"), new BigDecimal("5"))));
        Vendedor ana = vendedores.save(new Vendedor("Ana Torres"));
        ventas.saveAll(List.of(
                new Venta(LocalDate.of(2026, 1, 10), new BigDecimal("700"), ana),
                new Venta(LocalDate.of(2026, 1, 31), new BigDecimal("500"), ana),   // ultimo dia: SI entra
                new Venta(LocalDate.of(2026, 2, 1), new BigDecimal("9999"), ana))); // fuera del rango
    }

    @Test
    void laRaizRedirigeAlMiniCore() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/comisiones"));
    }

    @Test
    void sinFechasSoloMuestraElFormulario() throws Exception {
        mvc.perform(get("/comisiones"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Calcular comisiones")))
                .andExpect(content().string(not(containsString("Ventas dentro del rango"))));
    }

    @Test
    void filtraPorFechasYCalculaLaComision() throws Exception {
        mvc.perform(get("/comisiones").param("fechaInicio", "2026-01-01").param("fechaFin", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("$1,200.00")))  // 700 + 500, sin la de febrero
                .andExpect(content().string(containsString("$60.00")))     // 5 % de 1200
                .andExpect(content().string(not(containsString("9,999"))));
    }

    @Test
    void muestraErrorSiElRangoEstaInvertido() throws Exception {
        mvc.perform(get("/comisiones").param("fechaInicio", "2026-02-01").param("fechaFin", "2026-01-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("no puede ser posterior")));
    }
}
