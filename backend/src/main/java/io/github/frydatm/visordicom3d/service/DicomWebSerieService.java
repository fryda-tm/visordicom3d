package io.github.frydatm.visordicom3d.service;

import io.github.frydatm.visordicom3d.model.Corte;
import io.github.frydatm.visordicom3d.model.Serie;
import org.springframework.stereotype.Service;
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
    private static final String STUDY_UID =
            "2.16.840.1.113669.632.20.1211.10000098591";
    private static final String SERIES_UID =
            "1.2.840.113704.1.111.5692.1127829280.6";

    private final HttpClient cliente = HttpClient.newHttpClient();
    private final ObjectMapper mapper = JsonMapper.builder().build();

    // Bloque B: pedir la lista de instancias y armar la Serie
    public Serie leerSerie() throws IOException, InterruptedException {
        String url = SERVIDOR
                + "/studies/" + STUDY_UID
                + "/series/" + SERIES_UID
                + "/instances?includefield=00080060&includefield=00200032";

        JsonNode instancias = mapper.readTree(pedirTexto(url));

        List<Corte> cortes = new ArrayList<>();
        for (JsonNode instancia : instancias) {
            cortes.add(leerCorte(instancia));
        }
        cortes.sort(Comparator.comparingInt(Corte::numero));

        JsonNode primera = instancias.get(0);
        return new Serie(
                STUDY_UID,
                SERIES_UID,
                valor(primera, "00080060").asString(),
                cortes.size(),
                cortes);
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
        return respuesta.body();
    }

    // Bloque F: la imagen de un corte (WADO-RS)
    public byte[] leerCortePng(int numero) throws IOException, InterruptedException {
        String uid = buscarUid(numero);
        if (uid == null) {
            return null;                                   // ese número no está en la serie
        }
        String url = SERVIDOR + "/studies/" + STUDY_UID + "/series/" + SERIES_UID
                + "/instances/" + uid + "/rendered";
        return pedirBytes(url);
    }

    private String buscarUid(int numero) throws IOException, InterruptedException {
        for (Corte corte : leerSerie().cortes()) {        // reutilizo lo de A5.2.2
            if (corte.numero() == numero) {
                return corte.nombre();                     // aquí guardé el SOPInstanceUID
            }
        }
        return null;
    }

    // Bloque G: el GET que trae bytes (mi PruebaBytes hecho método)
    private byte[] pedirBytes(String url) throws IOException, InterruptedException {
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "image/png")
                .build();
        HttpResponse<byte[]> respuesta =
                cliente.send(peticion, HttpResponse.BodyHandlers.ofByteArray());
        if (respuesta.statusCode() != 200) {
            throw new IOException("Orthanc respondió " + respuesta.statusCode() + " a " + url);
        }
        return respuesta.body();
    }
}
