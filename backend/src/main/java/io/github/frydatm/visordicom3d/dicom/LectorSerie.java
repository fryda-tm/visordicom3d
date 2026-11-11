package io.github.frydatm.visordicom3d.dicom;

import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Tag;
import org.dcm4che3.io.DicomInputStream;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LectorSerie {

    record Corte(String nombre, int numero, double z) { }

    public static void main(String[] args) throws Exception {
        File carpeta = new File("/Users/frydam/Developer/datos-prueba/phenix-cou-iv");
        File[] archivos = carpeta.listFiles();

        List<Corte> cortes = new ArrayList<>();
        for (File archivo : archivos) {
            cortes.add(leerCorte(archivo));
        }

        cortes.sort(Comparator.comparingInt(Corte::numero));

        System.out.println("Cortes leídos: " + cortes.size());
        for (Corte corte : cortes) {
            System.out.println(corte.nombre() + "  instancia=" + corte.numero() + "  z=" + corte.z());
        }
    }

    private static Corte leerCorte(File archivo) throws Exception {
        try (DicomInputStream dis = new DicomInputStream(archivo)) {
            dis.readFileMetaInformation();
            Attributes datos = dis.readDataset();

            return new Corte(
                    archivo.getName(),
                    datos.getInt(Tag.InstanceNumber, -1),
                    datos.getDoubles(Tag.ImagePositionPatient)[2]);
        }
    }
}