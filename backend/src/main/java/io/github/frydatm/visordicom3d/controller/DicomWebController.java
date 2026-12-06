package io.github.frydatm.visordicom3d.controller;

import io.github.frydatm.visordicom3d.model.Serie;
import io.github.frydatm.visordicom3d.service.DicomWebSerieService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
public class DicomWebController {

    // Bloque A: el servicio que hace el trabajo (Spring lo pasa en el constructor)
    private final DicomWebSerieService dicomWebSerieService;

    public DicomWebController(DicomWebSerieService dicomWebSerieService) {
        this.dicomWebSerieService = dicomWebSerieService;
    }

    // Bloque B: GET /dicomweb/estudios/{estudio}/series/{serie} → la Serie armada con datos que vienen de la url del navegador
    @GetMapping("/dicomweb/estudios/{estudio}/series/{serie}")
    public Serie serie(@PathVariable String estudio,@PathVariable String serie) throws IOException, InterruptedException {
        return dicomWebSerieService.leerSerie(estudio, serie);
    }
}
