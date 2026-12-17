package com.udla.minicore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicacion.
 * @SpringBootApplication activa el escaneo de componentes: Spring encuentra solo
 * los @Controller, @Service y @Repository de los paquetes hijos y los conecta.
 */
@SpringBootApplication
public class MinicoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(MinicoreApplication.class, args);
    }
}
