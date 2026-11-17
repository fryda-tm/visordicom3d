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

    // Bloque B: GET /dicomweb/serie → la Serie armada con datos de Orthanc, en JSON
    @GetMapping("/dicomweb/serie")
    public Serie serie() throws IOException, InterruptedException {
        return dicomWebSerieService.leerSerie();
    }

    // Bloque C: GET /dicomweb/serie/cortes/200/imagen → el corte 200, traído de Orthanc, como PNG
    @GetMapping("/dicomweb/serie/cortes/{numero}/imagen")
    public ResponseEntity<byte[]> imagen(@PathVariable int numero)
            throws IOException, InterruptedException {
        byte[] png = dicomWebSerieService.leerCortePng(numero);
        if (png == null) {
            return ResponseEntity.notFound().build();                          // 404
        }
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png); // 200 + "es un PNG"
    }
}
