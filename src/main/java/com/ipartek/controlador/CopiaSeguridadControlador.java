package com.ipartek.controlador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ipartek.servicios.CopiaSeguridadServicio;



@Controller
@RequestMapping("/copia-seguridad")
public class CopiaSeguridadControlador {

	@Autowired
	private CopiaSeguridadServicio copiaSeguridadServ;
	
	@GetMapping
	public String verCopiaSeguridad(Model model) {
		model.addAttribute("seccion", "Copia de seguridad");
		return "copia-seguridad";
	}
	
	@PostMapping("/crear")
	public ResponseEntity<Resource> crearCopia(RedirectAttributes flash) {
		try {
			ResponseEntity<Resource> respuesta = copiaSeguridadServ.generarZipBackup();
			return respuesta;
		} catch (Exception e) {
			return ResponseEntity.internalServerError().build();
		}		
	}
	
	@PostMapping("/restaurar")
	public String restaurarCopia(@RequestParam("ficheroZip") MultipartFile ficheroZip, RedirectAttributes flash) {
		if (ficheroZip.isEmpty()) {
			flash.addFlashAttribute("f_mensaje", "Por favor, selecciona un archivo ZIP valido.");
			return "redirect:/copia-seguridad";
		}
		
		boolean exito = copiaSeguridadServ.restaurarZipBackup(ficheroZip);
		if (exito) {
			flash.addFlashAttribute("f_mensaje", "Copia de seguridad restaurada con exito.");
		} else {
			flash.addFlashAttribute("f_mensaje", "Error al restaurar la copia de seguridad.");
		}
		return "redirect:/copia-seguridad";
	}
}
