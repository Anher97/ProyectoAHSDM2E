package com.anher97.proyectoahsdm2e.controller;

import com.anher97.proyectoahsdm2e.service.UsuarioServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios/validar")
public class ValidacionUsuarioController {

    @Autowired
    private UsuarioServiceImpl usuarioService;

    @GetMapping("/apodo")
    public ResponseEntity<String> validarApodo(@RequestParam String apodo) {
        boolean existe = usuarioService.existePorApodo(apodo);
        if (existe) {
            return ResponseEntity.badRequest().body("⚠️ Apodo ya está en uso");
        }
        return ResponseEntity.ok("✅ Apodo válido");
    }

    @GetMapping("/email")
    public ResponseEntity<String> validarEmail(@RequestParam String email) {
        boolean existe = usuarioService.existePorEmail(email);
        if (existe) {
            return ResponseEntity.badRequest().body("⚠️ Email ya está en uso");
        }
        return ResponseEntity.ok("✅ Email válido");
    }
}
