package aguilar.itch.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

public class UtileriaArchivos {

	public static String guardarImagen(MultipartFile multiPart, String rutaDestino) {
		if (multiPart == null || multiPart.isEmpty()) {
			return null;
		}
		try {
			Path directorio = Paths.get(rutaDestino).toAbsolutePath().normalize();
			if (!Files.exists(directorio)) {
				Files.createDirectories(directorio);
			}

			String nombreOriginal = multiPart.getOriginalFilename();
			String extension = "";
			if (nombreOriginal != null && nombreOriginal.contains(".")) {
				extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
			}

			String nombreFinal = UUID.randomUUID().toString() + extension;
			Path rutaArchivo = directorio.resolve(nombreFinal);
			Files.copy(multiPart.getInputStream(), rutaArchivo, StandardCopyOption.REPLACE_EXISTING);

			return nombreFinal;
		} catch (IOException e) {
			System.err.println("Error al guardar imagen: " + e.getMessage());
			return null;
		}
	}
}