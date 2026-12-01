package br.edu.ifto.pwebII.controller;

import br.edu.ifto.pwebII.service.ProntuarioPaciente;
import br.edu.ifto.pwebII.service.ProntuarioPdfService;
import br.edu.ifto.pwebII.service.ProntuarioService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/prontuario")
public class ProntuarioPacienteController {

    private final ProntuarioService prontuarioService;
    private final ProntuarioPdfService prontuarioPdfService;

    public ProntuarioPacienteController(ProntuarioService prontuarioService,
                                        ProntuarioPdfService prontuarioPdfService) {
        this.prontuarioService = prontuarioService;
        this.prontuarioPdfService = prontuarioPdfService;
    }

    @GetMapping
    public ModelAndView visualizar(Authentication autenticacao, ModelMap model) {
        ProntuarioPaciente prontuario = prontuarioService.buscarDoPacienteAutenticado(autenticacao);
        model.addAttribute("prontuario", prontuario);
        return new ModelAndView("prontuario/meu-prontuario", model);
    }

    @GetMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> baixarPdf(Authentication autenticacao) {
        ProntuarioPaciente prontuario = prontuarioService.buscarDoPacienteAutenticado(autenticacao);
        String nomeArquivo = "prontuario-" + prontuario.paciente().getId() + ".pdf";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(nomeArquivo, StandardCharsets.UTF_8)
                        .build().toString())
                .body(prontuarioPdfService.gerar(prontuario));
    }
}
