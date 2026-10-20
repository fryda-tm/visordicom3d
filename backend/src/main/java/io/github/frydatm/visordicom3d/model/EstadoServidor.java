package io.github.frydatm.visordicom3d.model;

public class EstadoServidor{

    private String mensaje;
    private boolean activo;

    public EstadoServidor (String mensaje, boolean activo) {
        this.mensaje=mensaje;
        this.activo=activo;
    }
    public String getMensaje(){ 
        return mensaje;
    }
    public boolean isActivo() {
        return activo;
    }
}