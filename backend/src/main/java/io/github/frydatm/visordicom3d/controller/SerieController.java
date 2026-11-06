package io.github.frydatm.visordicom3d.controller;

import io.github.frydatm.visordicom3d.model.Serie;
import io.github.frydatm.visordicom3d.service.SerieService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController //esta clase atiende peticiones web, lo que devuelvan sus métodos conviértelo a JSON
public class SerieController {

    // Bloque A: el servicio que hace el trabajo (Spring lo pasa en el constructor)
    private final SerieService serieService;

    public SerieController(SerieService serieService) {
        this.serieService = serieService;
    }

    // Bloque B: GET /serie → la Serie con sus cortes ordenados, en JSON
    @GetMapping("/serie") //cuando llegue una petición GET a la ruta /serie, ejecuta el método de abajo
    public Serie serie() throws IOException {
        return serieService.leerSerie();
    }
}
