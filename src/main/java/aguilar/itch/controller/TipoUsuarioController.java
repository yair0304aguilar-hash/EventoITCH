package aguilar.itch.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import aguilar.itch.model.TipoUsuario;
import aguilar.itch.service.ITipoUsuarioService;

@Controller
@RequestMapping("/tipoUsuario")
public class TipoUsuarioController {

	@Autowired
	private ITipoUsuarioService tipoUsuarioService;

	@GetMapping("/listaTipoUsuario")
	public String mostrarLista(Model model) {
		model.addAttribute("listaTipos", tipoUsuarioService.buscarTodos());
		return "tipoUsuario/listaTipoUsuario";
	}

	@GetMapping("/nuevoTipoUsuario")
	public String mostrarFormulario(Model model) {
		model.addAttribute("tipoUsuario", new TipoUsuario());
		return "tipoUsuario/nuevoTipoUsuario";
	}

	@PostMapping("/guardar")
	public String guardar(TipoUsuario tipoUsuario, RedirectAttributes attributes) {
		String resultado = tipoUsuarioService.guardar(tipoUsuario);
		if (resultado.startsWith("ERROR:")) {
			attributes.addFlashAttribute("msgError", resultado.replace("ERROR: ", ""));
		} else {
			attributes.addFlashAttribute("msg", resultado.replace("OK: ", ""));
		}
		return "redirect:/tipoUsuario/listaTipoUsuario";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable("id") Integer id, Model model) {
		model.addAttribute("tipoUsuario", tipoUsuarioService.buscarPorId(id));
		return "tipoUsuario/nuevoTipoUsuario";
	}

	@GetMapping("/eliminar")
	public String eliminar(@RequestParam("id") Integer id, RedirectAttributes attributes) {
		tipoUsuarioService.eliminarLogico(id);
		attributes.addFlashAttribute("msg", "Tipo de usuario desactivado correctamente.");
		return "redirect:/tipoUsuario/listaTipoUsuario";
	}
}