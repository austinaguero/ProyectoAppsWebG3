package com.Funeraria.Funeraria_G3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Punto de arranque del sistema. Spring Boot levanta el Tomcat embebido y escanea
// todo lo que esté dentro de com.Funeraria.Funeraria_G3 (controladores, servicios, repositorios y configs).
@SpringBootApplication
public class FunerariaG3Application {

	public static void main(String[] args) {
		SpringApplication.run(FunerariaG3Application.class, args);
	}

}
