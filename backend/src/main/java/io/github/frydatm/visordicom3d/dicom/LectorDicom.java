package io.github.frydatm.visordicom3d.dicom;
import org.dcm4che3.data.Attributes;
import org.dcm4che3.io.DicomInputStream;
import java.io.File;
import java.util.Arrays;

import org.dcm4che3.data.Tag;

public class LectorDicom {

    public static void main(String[] args) throws Exception {
        File archivo = new File("/Users/frydam/Developer/datos-prueba/phenix-cou-iv/CT000058.dcm");

        try (DicomInputStream dis = new DicomInputStream(archivo)) {
            Attributes meta = dis.readFileMetaInformation(); //lee el grupo 0002, el meta header
            Attributes datos = dis.readDataset();
            System.out.println("TransferSyntax : " + meta.getString(Tag.TransferSyntaxUID));
            System.out.println("Modality       : " + datos.getString(Tag.Modality));
            System.out.println("InstanceNumber : " + datos.getInt(Tag.InstanceNumber, -1));
            System.out.println("StudyInstanceUID  : " + datos.getString(Tag.StudyInstanceUID));
            System.out.println("SeriesInstanceUID : " + datos.getString(Tag.SeriesInstanceUID));
            System.out.println("SOPInstanceUID    : " + datos.getString(Tag.SOPInstanceUID));
            System.out.println("Rows x Columns    : " + datos.getInt(Tag.Rows, -1) + " x " + datos.getInt(Tag.Columns, -1));
            System.out.println("BitsStored        : " + datos.getInt(Tag.BitsStored, -1));
            System.out.println("PixelSpacing      : " + Arrays.toString(datos.getDoubles(Tag.PixelSpacing)));
            System.out.println("ImagePosition     : " + Arrays.toString(datos.getDoubles(Tag.ImagePositionPatient)));

            System.out.println("RescaleSlope      : " + datos.getDouble(Tag.RescaleSlope, 1.0));
            System.out.println("RescaleIntercept  : " + datos.getDouble(Tag.RescaleIntercept, 0.0));
            System.out.println("WindowCenter      : " + Arrays.toString(datos.getDoubles(Tag.WindowCenter)));
            System.out.println("WindowWidth       : " + Arrays.toString(datos.getDoubles(Tag.WindowWidth)));
        }
    }
}

