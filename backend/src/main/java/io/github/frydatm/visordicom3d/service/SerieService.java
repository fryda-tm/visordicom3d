package io.github.frydatm.visordicom3d.service;

import io.github.frydatm.visordicom3d.model.Corte;
import io.github.frydatm.visordicom3d.model.Serie;
import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Tag;
import org.dcm4che3.io.DicomInputStream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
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
                primero.getString(Tag.StudyInstanceUID),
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

    // Bloque E: el corte n → los bytes de su PNG
    public byte[] leerCortePng(int numero) throws IOException {
        File archivo = buscarArchivo(numero);
        BufferedImage imagen = leerImagen(archivo);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ImageIO.write(imagen, "png", salida);
        return salida.toByteArray();
    }

    // Bloque F: busca qué archivo tiene ese número; si ninguno, responde 404
    private File buscarArchivo(int numero) throws IOException {
        for (Corte corte : leerSerie().cortes()) {
            if (corte.numero() == numero) {
                return new File(CARPETA, corte.nombre());
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el corte " + numero);
    }

    // Bloque G: dcm4che lee los píxeles y aplica el rescale y la ventana del archivo
    private BufferedImage leerImagen(File archivo) throws IOException {
        ImageReader lector = ImageIO.getImageReadersByFormatName("DICOM").next();
        try (ImageInputStream entrada = ImageIO.createImageInputStream(archivo)) {
            lector.setInput(entrada);
            return lector.read(0);
        } finally {
            lector.dispose();
        }
    }
}
