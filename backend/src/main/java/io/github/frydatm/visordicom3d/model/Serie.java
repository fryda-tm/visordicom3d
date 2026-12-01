package io.github.frydatm.visordicom3d.model;

import java.util.List;

/** un record es un contenedor de datos que no cambian
 * y Java genera solo el constructor y los métodos de acceso.
 * Una serie DICOM: sus datos generales y la lista de sus cortes, ya ordenados.
 * Composición: los cortes no existen fuera de su serie. 
 */
public record Serie(
        String studyInstanceUid,
        String seriesInstanceUid,  // (0020,000E) identifica la serie
        String modalidad,          // (0008,0060) CT, MR...
        int totalCortes,
        List<Corte> cortes
) { }
