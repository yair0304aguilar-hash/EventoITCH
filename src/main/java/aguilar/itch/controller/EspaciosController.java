package aguilar.itch.controller;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.Espacio;
import aguilar.itch.service.IEspacioService;

@Controller
@RequestMapping("/espacio")
public class EspaciosController {

	@Autowired
	private IEspacioService espacioService;

	@Value("${app.upload.dir}")
	private String uploadDir;

	@GetMapping("/listaEspacio")
	public String mostrarTablaEspacios(Model model) {
		List<Espacio> listaE = espacioService.buscarTodos();
		model.addAttribute("listaEspacios", listaE);
		return "espacios/listaEspacio";
	}

	@GetMapping("/nuevoEspacio")
	public String mostrarRegistro(Model model) {
		Espacio espacio = new Espacio();
		espacio.setEstado(1);
		espacio.setEsAlAireLibre(false);
		model.addAttribute("espacio", espacio);
		return "espacios/nuevoEspacio";
	}

	@PostMapping("/guardar")
	public String guardarEspacio(Espacio espacio, @RequestParam("archivoImagen") MultipartFile multiPart,
			RedirectAttributes attributes) {
		String ruta = uploadDir + "/Espacios/";

		if (!multiPart.isEmpty()) {
			if (espacio.getId() != null) {
				Espacio espacioExistente = espacioService.buscarPorId(espacio.getId());
				if (espacioExistente != null && espacioExistente.getFotoLugar() != null
						&& !espacioExistente.getFotoLugar().equals("no-image.png")) {

					File archivoAnterior = new File(ruta + espacioExistente.getFotoLugar());
					if (archivoAnterior.exists()) {
						archivoAnterior.delete();
						System.out.println(
								"Imagen anterior eliminada (Actualización): " + espacioExistente.getFotoLugar());
					}
				}
			}

			File directorio = new File(ruta);
			if (!directorio.exists()) {
				directorio.mkdirs();
			}

			String nombreImagen = multiPart.getOriginalFilename().replace(" ", "-");

			try {
				File imageFile = new File(ruta + nombreImagen);
				multiPart.transferTo(imageFile);
				espacio.setFotoLugar(nombreImagen);
			} catch (IOException e) {
				System.out.println("Error al guardar la imagen: " + e.getMessage());
			}
		} else {
			if (espacio.getFotoLugar() == null || espacio.getFotoLugar().trim().isEmpty()) {
				espacio.setFotoLugar("no-image.png");
			}
		}

		espacioService.guardar(espacio);
		attributes.addFlashAttribute("msg", "Registro del espacio guardado correctamente.");
		return "redirect:/espacio/listaEspacio";
	}

	@GetMapping("/editar/{id}")
	public String editarE(@PathVariable("id") Integer idEspacio, Model model) {
		Espacio espacio = espacioService.buscarPorId(idEspacio);
		model.addAttribute("espacio", espacio);
		return "espacios/nuevoEspacio";
	}

	@GetMapping("/detalle/{idEspacio}")
	public String verDetalleEspacio(@PathVariable("idEspacio") Integer idEsp, Model model) {
		Espacio espacio = espacioService.buscarPorId(idEsp);
		model.addAttribute("espacio", espacio);
		return "espacios/detalleEspacio";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer idEspacio, RedirectAttributes attributes) {
		try {
			Espacio espacio = espacioService.buscarPorId(idEspacio);
			if (espacio != null && espacio.getFotoLugar() != null && !espacio.getFotoLugar().equals("no-image.png")) {
				String ruta = uploadDir + "/Espacios/";
				File archivoFisico = new File(ruta + espacio.getFotoLugar());

				if (archivoFisico.exists()) {
					archivoFisico.delete();
					System.out.println("Imagen eliminada (Borrado de Espacio): " + espacio.getFotoLugar());
				}
			}

			espacioService.eliminar(idEspacio);
			attributes.addFlashAttribute("msg", "El espacio y su imagen fueron eliminados correctamente.");

		} catch (DataIntegrityViolationException e) {
			attributes.addFlashAttribute("msgError",
					"Error: No se puede eliminar el espacio porque tiene eventos asignados.");
		}
		return "redirect:/espacio/listaEspacio";
	}

	@GetMapping("/buscar")
	public String buscarEspacio(@RequestParam(name = "query", required = false) String query, Model model) {
		List<Espacio> espaciosEncontrados;
		if (query != null && !query.trim().isEmpty()) {
			espaciosEncontrados = espacioService.buscarPorNombre(query);
		} else {
			espaciosEncontrados = espacioService.buscarTodos();
		}
		model.addAttribute("listaEspacios", espaciosEncontrados);
		return "espacios/listaEspacio";
	}
}