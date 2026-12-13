package aguilar.itch;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class EventoItchApplication implements WebMvcConfigurer {

	@Value("${app.upload.dir}")
	private String uploadDir;

	public static void main(String[] args) {
		SpringApplication.run(EventoItchApplication.class, args);
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/img-espacios/**").addResourceLocations("file:" + uploadDir + "/Espacios/");
		registry.addResourceHandler("/usuarios-img/**").addResourceLocations("file:" + uploadDir + "/usuarios/");
	}
}