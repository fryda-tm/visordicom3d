package io.github.frydatm.visordicom3d.service;

import io.github.frydatm.visordicom3d.model.Corte;
import io.github.frydatm.visordicom3d.model.Serie;
import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Tag;
import org.dcm4che3.io.DicomInputStream;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class SerieService {

    // Bloque A: de dónde se leen los archivos (por ahora, fija: la carpeta de prueba)
    private static final File CARPETA =
            new File("/Users/frydam/Developer/datos-prueba/phenix-cou-iv");

    // Bloque B: arma la Serie completa (lo mismo que hacía el main de LectorSerie)
    public Serie leerSerie() throws IOException {
        File[] archivos = CARPETA.listFiles((dir, nombre) -> nombre.endsWith(".dcm")); //¿este texto termina en .dcm?” y responde true o false

        List<Corte> cortes = new ArrayList<>();
        for (File archivo : archivos) {
            cortes.add(leerCorte(archivo));
        }
        cortes.sort(Comparator.comparingInt(Corte::numero));

        Attributes primero = leerDatos(archivos[0]);
        return new Serie(
                primero.getString(Tag.SeriesInstanceUID),
                primero.getString(Tag.Modality),
                cortes.size(),
                cortes);
    }

    // Bloque C: un archivo → un Corte (tu leerCorte del spike)
    private Corte leerCorte(File archivo) throws IOException {
        Attributes datos = leerDatos(archivo);
        return new Corte(
                archivo.getName(),
                datos.getInt(Tag.InstanceNumber, -1),
                datos.getDoubles(Tag.ImagePositionPatient)[2]);
    }

    // Bloque D: abre un archivo DICOM y devuelve sus atributos
    private Attributes leerDatos(File archivo) throws IOException {
        try (DicomInputStream dis = new DicomInputStream(archivo)) {
            dis.readFileMetaInformation();
            return dis.readDataset();
        }
    }
}
