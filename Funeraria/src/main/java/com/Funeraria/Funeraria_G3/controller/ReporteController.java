package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.service.PagoService;
import com.Funeraria.Funeraria_G3.service.ReporteService;
import java.time.LocalDate;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

// Menú «Reportes»: reporte de morosidad (HU-13 criterio 2) y reportes gerenciales (HU-19)
@Controller
@RequiredArgsConstructor
@RequestMapping("/reporte")
public class ReporteController {

    private final PagoService pagoService;
    private final ReporteService reporteService;
    private final MessageSource messageSource;

    // El reporte abre filtrado por los días de la alerta (mora mayor a 10 días)
    @GetMapping("/listado")
    public String listado(Model model) {
        return cargar(pagoService.getDiasAlerta(), model);
    }

    // Consulta SQL de los contratos con cuotas en mora de más de «dias» días (0 trae toda la mora)
    @PostMapping("/consultaSQL")
    public String consultaSQL(@RequestParam(defaultValue = "0") Integer dias, Model model) {
        return cargar(dias == null || dias < 0 ? 0 : dias, model);
    }

    // Lo usan el GET y la consulta: arma el reporte de morosidad con los días que se pidan
    private String cargar(int dias, Model model) {
        var morosos = pagoService.getMorosos(dias);
        model.addAttribute("morosos", morosos);
        model.addAttribute("totalMorosos", morosos.size());
        model.addAttribute("dias", dias);
        // Con «hoy» se calculan los días de atraso y con la tasa el recargo de las cuotas vencidas
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("tasaRecargo", pagoService.getTasaRecargo());
        return "reporte/listado";
    }

    // HU-19: reportes gerenciales; abre con el rango del mes en curso
    @GetMapping("/gerencial")
    public String gerencial(Model model) {
        LocalDate hoy = LocalDate.now();
        model.addAttribute("desde", hoy.withDayOfMonth(1));
        model.addAttribute("hasta", hoy);
        model.addAttribute("tipos", ReporteService.TIPOS);
        return "reporte/gerencial";
    }

    // HU-19 criterio 1: genera el reporte del tipo escogido (ingresos, financiamientos en mora, ocupación de
    // cementerios o planes activos) para el rango de fechas, con sus totales. Criterio 2: si no hay registros
    // que coincidan, la vista indica que no hay información para los criterios elegidos.
    @PostMapping("/consultaSQLGerencial")
    public String consultaSQLGerencial(@RequestParam(defaultValue = "") String tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Model model) {
        model.addAttribute("tipos", ReporteService.TIPOS);
        model.addAttribute("tipo", tipo);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        if (!ReporteService.TIPOS.contains(tipo) || desde == null || hasta == null) {
            // Falta el tipo de reporte o alguna de las fechas
            model.addAttribute("error", messageSource.getMessage("gerencial.error01", null, Locale.getDefault()));
            return "reporte/gerencial";
        }
        if (desde.isAfter(hasta)) {
            // El rango de fechas está invertido
            model.addAttribute("error", messageSource.getMessage("gerencial.error02", null, Locale.getDefault()));
            return "reporte/gerencial";
        }
        boolean hayDatos;
        switch (tipo) {
            case "ingresos" -> {
                var facturas = reporteService.getFacturas(desde, hasta);
                var pagos = reporteService.getPagos(desde, hasta);
                var totalVentas = reporteService.getTotalFacturas(facturas);
                var totalCuotas = reporteService.getTotalPagos(pagos);
                model.addAttribute("facturas", facturas);
                model.addAttribute("pagos", pagos);
                model.addAttribute("totalVentas", totalVentas);
                model.addAttribute("totalCuotas", totalCuotas);
                model.addAttribute("totalIngresos", totalVentas.add(totalCuotas));
                hayDatos = !facturas.isEmpty() || !pagos.isEmpty();
            }
            case "mora" -> {
                var contratos = reporteService.getContratosEnMora(desde, hasta);
                model.addAttribute("contratos", contratos);
                model.addAttribute("totalVencido", reporteService.getMontoVencido(contratos, desde, hasta));
                model.addAttribute("totalSaldo", reporteService.getTotalSaldo(contratos));
                model.addAttribute("hoy", LocalDate.now());
                hayDatos = !contratos.isEmpty();
            }
            case "ocupacion" -> {
                var sepelios = reporteService.getSepelios(desde, hasta);
                model.addAttribute("sepelios", sepelios);
                model.addAttribute("cementerios", reporteService.getCementerios());
                model.addAttribute("unidades", reporteService.getUnidades());
                hayDatos = !sepelios.isEmpty();
            }
            default -> {
                var contratos = reporteService.getPlanesActivos(desde, hasta);
                model.addAttribute("contratos", contratos);
                model.addAttribute("planes", reporteService.getPlanes());
                model.addAttribute("totalContratado", reporteService.getTotalContratado(contratos));
                model.addAttribute("totalSaldo", reporteService.getTotalSaldo(contratos));
                hayDatos = !contratos.isEmpty();
            }
        }
        model.addAttribute("hayDatos", hayDatos);
        return "reporte/gerencial";
    }
}
