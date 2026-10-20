package io.github.frydatm.visordicom3d.controller;

import io.github.frydatm.visordicom3d.model.EstadoServidor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
public class HolaController {
    
    @GetMapping("/hola")
    public EstadoServidor hola() {
        return new EstadoServidor("El servidor está respondiendo:)", true);
    }
}
