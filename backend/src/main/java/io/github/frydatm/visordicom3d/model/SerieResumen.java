package io.github.frydatm.visordicom3d.model;

public record SerieResumen(
        String seriesInstanceUid,  // (0020,000E) identifica la serie
        String descripcion,        // (0008,103E) p. ej. "COU IV"
        String modalidad,          // (0008,0060) CT, MR...
        int numeroSerie,           // (0020,0011) p. ej. 2277
        int totalCortes            // (0020,1209)
) { }