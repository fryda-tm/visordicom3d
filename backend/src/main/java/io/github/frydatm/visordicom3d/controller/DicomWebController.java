package io.github.frydatm.visordicom3d.controller;

import io.github.frydatm.visordicom3d.model.Estudio;
import io.github.frydatm.visordicom3d.model.Serie;
import io.github.frydatm.visordicom3d.model.SerieResumen;
import io.github.frydatm.visordicom3d.service.DicomWebSerieService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.List;

@RestController
public class DicomWebController {

    // Bloque A: el servicio que hace el trabajo (Spring lo pasa en el constructor)
    private final DicomWebSerieService dicomWebSerieService;

    public DicomWebController(DicomWebSerieService dicomWebSerieService) {
        this.dicomWebSerieService = dicomWebSerieService;
    }
    @GetMapping("/dicomweb/estudios")
    public List<Estudio> estudios() throws IOException, InterruptedException{
        return dicomWebSerieService.leerEstudios();
    }

    @GetMapping("/dicomweb/estudios/{estudio}/series")
    public List<SerieResumen> series(@PathVariable String estudio) throws IOException, InterruptedException {
        return dicomWebSerieService.leerSeries(estudio);
    }
        

    // Bloque B: GET /dicomweb/estudios/{estudio}/series/{serie} → la Serie armada con datos que vienen de la url del navegador
    @GetMapping("/dicomweb/estudios/{estudio}/series/{serie}")
    public Serie serie(@PathVariable String estudio,@PathVariable String serie) throws IOException, InterruptedException {
        return dicomWebSerieService.leerSerie(estudio, serie);
    }

    // Bloque C: GET /dicomweb/estudios/{estudio}/series/{serie}/metadata → el JSON de Orthanc, tal cual
    @GetMapping("/dicomweb/estudios/{estudio}/series/{serie}/metadata")
    public ResponseEntity<String> metadata(@PathVariable String estudio, @PathVariable String serie) throws IOException, InterruptedException {
        String json = dicomWebSerieService.leerMetadata(estudio, serie);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(json); // 200 + "es JSON"
    }
    @GetMapping("/dicomweb/estudios/{estudio}/series/{serie}/instancias/{instancia}/frames/{frame}")
    public ResponseEntity<byte[]> frame(@PathVariable String estudio,@PathVariable String serie,@PathVariable String instancia, @PathVariable String frame) throws IOException, InterruptedException {
        HttpResponse<byte[]> respuesta = dicomWebSerieService.leerFrame(estudio, serie, instancia, frame);
        String tipo = respuesta.headers().firstValue("Content-Type").orElse("application/octet-stream");
        return ResponseEntity.ok().header("Content-Type", tipo).body(respuesta.body());
    }
}
