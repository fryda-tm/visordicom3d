package io.github.frydatm.visordicom3d.model;

public record Estudio(
        String studyInstanceUid,   // (0020,000D) identifica el estudio
        String nombrePaciente,     // (0010,0010)
        String fechaEstudio,       // (0008,0020) AAAAMMDD
        String modalidades,        // (0008,0061) CT, MR...
        int totalSeries,           // (0020,1206)
        int totalCortes,           // (0020,1208)
        String medicoSolicitante   // (0008,0090)
) { }
