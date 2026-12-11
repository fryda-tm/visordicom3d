package io.github.frydatm.visordicom3d.service;

import io.github.frydatm.visordicom3d.model.Corte;
import io.github.frydatm.visordicom3d.model.Estudio;
import io.github.frydatm.visordicom3d.model.Serie;
import io.github.frydatm.visordicom3d.model.SerieResumen;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


@Service
public class DicomWebSerieService {

    // Bloque A: a quién le pido y con qué herramientas, ahor ale estoy pidiendo al servidor local de orthanc
    private static final String SERVIDOR =
            "http://localhost:8042/dicom-web";

    private final HttpClient cliente = HttpClient.newHttpClient();
    private final ObjectMapper mapper = JsonMapper.builder().build();

    // Bloque B: pedir la lista de instancias y armar la Serie
    public Serie leerSerie(String estudio, String serie) throws IOException, InterruptedException {
        String url = SERVIDOR
                + "/studies/" + estudio
                + "/series/" + serie
                + "/instances?includefield=00080060&includefield=00200032";

        JsonNode instancias = mapper.readTree(pedirTexto(url));
        if (instancias.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la serie " + serie);
        }

        List<Corte> cortes = new ArrayList<>();
        for (JsonNode instancia : instancias) {
            cortes.add(leerCorte(instancia));
        }
        cortes.sort(Comparator.comparingDouble(Corte::z));

        JsonNode primera = instancias.get(0);
        return new Serie(
                estudio,
                serie,
                valor(primera, "00080060").asString(),
                cortes.size(),
                cortes);
    }
    // Bloque B2: la metadata de toda la serie (el JSON de Orthanc, tal cual, para Cornerstone)
    public String leerMetadata(String estudio, String serie) throws IOException, InterruptedException {
        String url = SERVIDOR
                + "/studies/" + estudio
                + "/series/" + serie
                + "/metadata";
        return pedirTexto(url);   // si la serie no existe, pedirTexto ya lanza el 404
    }

    // Bloque B3: un frame (los píxeles crudos en su paquete multipart, tal cual, para Cornerstone)
    public HttpResponse<byte[]> leerFrame(String estudio, String serie, String instancia, String frame) throws IOException, InterruptedException {
        String url = SERVIDOR
                + "/studies/" + estudio
                + "/series/" + serie
                + "/instances/" + instancia
                + "/frames/" + frame;
        return pedirBytes(url);   // la respuesta completa: bytes + Content-Type con el boundary
    }
    // B4: Leer los estudios disponibles en el servidor
    public List<Estudio> leerEstudios() throws IOException, InterruptedException {
        String url = SERVIDOR + "/studies";
        JsonNode estudiosJson = mapper.readTree(pedirTexto(url));

        List<Estudio> estudios = new ArrayList<>();
        for (JsonNode estudioJson : estudiosJson) {
            estudios.add(leerEstudio(estudioJson));
        }
        return estudios;   // si Orthanc no tiene estudios, regresa la lista vacía (no es error)
    }
    // B5: las series de un estudio
// B5: las series de un estudio
    public List<SerieResumen> leerSeries(String estudio) throws IOException, InterruptedException {
    String url = SERVIDOR + "/studies/" + estudio + "/series";
    JsonNode seriesJson = mapper.readTree(pedirTexto(url));

    List<SerieResumen> series = new ArrayList<>();
    for (JsonNode serieJson : seriesJson) {
        series.add(leerSerieResumen(serieJson));
    }
    return series;
}

// Bloque C3: de una serie del JSON, un SerieResumen
    private SerieResumen leerSerieResumen(JsonNode serieJson) {
    return new SerieResumen(
            valor(serieJson, "0020000E").asString(),
            valor(serieJson, "0008103E").asString(),
            valor(serieJson, "00080060").asString(),
            valor(serieJson, "00200011").asInt(),
            valor(serieJson, "00201209").asInt()      
    );
}

    // Bloque C2: de un estudio del JSON, un Estudio (solo los datos que elegí)
    private Estudio leerEstudio(JsonNode estudioJson) {
        return new Estudio(
                valor(estudioJson, "0020000D").asString(),                    // StudyInstanceUID
                valor(estudioJson, "00100010").get("Alphabetic").asString(),  // PatientName
                valor(estudioJson, "00080020").asString(),                    // StudyDate
                valor(estudioJson, "00080061").asString(),                    // ModalitiesInStudy
                valor(estudioJson, "00201206").asInt(),                       // NumberOfStudyRelatedSeries
                valor(estudioJson, "00201208").asInt(),                       // NumberOfStudyRelatedInstances
                valor(estudioJson, "00080090").get("Alphabetic").asString()); // ReferringPhysicianName
    }

    // Bloque C: de una instancia del JSON, un Corte
    private Corte leerCorte(JsonNode instancia) {
        return new Corte(
                valor(instancia, "00080018").asString(),            // SOPInstanceUID
                valor(instancia, "00200013").asInt(),               // InstanceNumber
                instancia.get("00200032").get("Value").get(2).asDouble()); // z de ImagePositionPatient
    }
    

    // Bloque D: el primer valor de un tag
    private JsonNode valor(JsonNode nodo, String tag) {
        return nodo.get(tag).get("Value").get(0);
    }

    // Bloque E: hacer el GET y regresar el texto
    private String pedirTexto(String url) throws IOException, InterruptedException {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/dicom+json")
                .build();
        HttpResponse<String> respuesta =
                cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        if (respuesta.statusCode() == 404) {                    // Orthanc no lo encontró → mi backend dice 404
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Orthanc no encontró " + url);
        }
        if (respuesta.statusCode() != 200) {                    // cualquier otra falla de Orthanc → 500
            throw new IOException("Orthanc respondió " + respuesta.statusCode() + " a " + url);
        }
        return respuesta.body();
    }

    // Bloque F: la imagen de un corte (WADO-RS): borrado

    // Bloque G: el GET que trae bytes (mi PruebaBytes hecho método)
    private HttpResponse<byte[]> pedirBytes(String url) throws IOException, InterruptedException {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "multipart/related; type=application/octet-stream; transfer-syntax=*")
                .build();
        HttpResponse<byte[]> respuesta =
                cliente.send(peticion, HttpResponse.BodyHandlers.ofByteArray());
        if (respuesta.statusCode() == 404) {                    // Orthanc no lo encontró → mi backend dice 404
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Orthanc no encontró " + url);
        }
        if (respuesta.statusCode() != 200) {
            throw new IOException("Orthanc respondió " + respuesta.statusCode() + " a " + url);
        }
        return respuesta;
    }
}
