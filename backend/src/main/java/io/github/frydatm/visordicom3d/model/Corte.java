package io.github.frydatm.visordicom3d.model;

/**
 * Un corte (una imagen) de la serie: lo mínimo para listarlo y ordenarlo.
 * En el modelo de dominio del INR esta clase se llamaba Imagen.
 */
public record Corte(
        String nombre,   // nombre del archivo, p. ej. CT000001.dcm
        int numero,      // InstanceNumber (0020,0013)
        double z         // tercera coordenada de ImagePositionPatient (0020,0032), en mm
) { }
