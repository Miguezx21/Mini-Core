package com.udla.minicore.controller;

import com.udla.minicore.service.ComisionService;
import com.udla.minicore.service.RangoFechasInvalidoException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/**
 * CONTROLLER (C de MVC).
 *
 * Unica responsabilidad: recibir la peticion HTTP, pedirle el calculo al
 * ComisionService y elegir la VISTA. No tiene SQL ni reglas de negocio.
 */
@Controller
public class ComisionController {

    private final ComisionService comisionService;

    public ComisionController(ComisionService comisionService) {
        this.comisionService = comisionService;
    }

    /** GET / -> lleva directo a la pantalla del mini-core. */
    @GetMapping("/")
    public String inicio() {
        return "redirect:/comisiones";
    }

    /**
     * GET /comisiones?fechaInicio=2026-03-01&fechaFin=2026-03-31
     *
     * El <input type="date"> envia las fechas como texto "yyyy-MM-dd".
     * @DateTimeFormat(iso = DATE) le dice a Spring como convertir ese texto a LocalDate.
     * Los parametros son opcionales: la primera vez solo se muestra el formulario.
     */
    @GetMapping("/comisiones")
    public String comisiones(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Model model) {

        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("reglas", comisionService.listarReglas());

        if (fechaInicio != null && fechaFin != null) {
            try {
                model.addAttribute("reporte", comisionService.calcularComisiones(fechaInicio, fechaFin));
            } catch (RangoFechasInvalidoException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "comisiones";
    }
}
