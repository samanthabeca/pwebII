package br.edu.ifto.pwebII.controller;

import br.edu.ifto.pwebII.model.dto.RecuperacaoSenhaForm;
import br.edu.ifto.pwebII.service.CredencialAcessoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecuperacaoSenhaController {

    private final CredencialAcessoService credencialAcessoService;

    public RecuperacaoSenhaController(CredencialAcessoService credencialAcessoService) {
        this.credencialAcessoService = credencialAcessoService;
    }

    @GetMapping("/recuperar-senha")
    public String form(@ModelAttribute("recuperacaoSenha") RecuperacaoSenhaForm recuperacaoSenha) {
        return "senha/recuperar-form";
    }

    @PostMapping("/recuperar-senha")
    public String solicitar(@Valid @ModelAttribute("recuperacaoSenha") RecuperacaoSenhaForm recuperacaoSenha,
                            BindingResult resultado, RedirectAttributes redirectAttributes) {
        if (resultado.hasErrors()) {
            return "senha/recuperar-form";
        }

        credencialAcessoService.solicitarRedefinicaoSenha(recuperacaoSenha.getEmail());
        redirectAttributes.addFlashAttribute("mensagemSucesso",
                "Se houver uma conta ativa associada a este e-mail, enviaremos um link para redefinir sua senha.");
        return "redirect:/login";
    }
}
