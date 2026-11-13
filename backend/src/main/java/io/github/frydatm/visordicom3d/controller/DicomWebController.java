package io.github.frydatm.visordicom3d.controller;

import io.github.frydatm.visordicom3d.model.Serie;
import io.github.frydatm.visordicom3d.service.DicomWebSerieService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
public class DicomWebController {

    // Bloque A: el servicio que hace el trabajo (Spring lo pasa en el constructor)
    private final DicomWebSerieService dicomWebSerieService;

    public DicomWebController(DicomWebSerieService dicomWebSerieService) {
        this.dicomWebSerieService = dicomWebSerieService;
    }

    // Bloque B: GET /dicomweb/serie → la Serie armada con datos de Orthanc, en JSON
    @GetMapping("/dicomweb/serie")
    public Serie serie() throws IOException, InterruptedException {
        return dicomWebSerieService.leerSerie();
    }
}