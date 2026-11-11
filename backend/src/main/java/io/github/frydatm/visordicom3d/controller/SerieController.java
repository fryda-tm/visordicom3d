package io.github.frydatm.visordicom3d.controller;

import io.github.frydatm.visordicom3d.model.Serie;
import io.github.frydatm.visordicom3d.service.SerieService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.io.IOException;
@CrossOrigin(origins = "http://localhost:5500") // permite que la página del 5500 lea mis respuestas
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

    // Bloque C: GET /serie/cortes/180/imagen → el corte 180 como imagen PNG
    @GetMapping(value = "/serie/cortes/{numero}/imagen", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] imagenCorte(@PathVariable int numero) throws IOException {
        return serieService.leerCortePng(numero);
    }
}
