package com.jbl.api.bangla.qr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class T24RestApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(T24RestApiApplication.class, args);
	}

}
