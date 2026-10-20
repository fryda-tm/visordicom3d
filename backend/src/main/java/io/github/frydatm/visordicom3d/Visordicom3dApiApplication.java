package io.github.frydatm.visordicom3d;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // escanea los packages, crea los objetos, arma la tabla de rutas
public class Visordicom3dApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(Visordicom3dApiApplication.class, args);
	}

}
