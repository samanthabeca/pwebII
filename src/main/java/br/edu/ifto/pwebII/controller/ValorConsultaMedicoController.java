package br.edu.ifto.pwebII.controller;

import br.edu.ifto.pwebII.model.dto.CadastroValorConsultaForm;
import br.edu.ifto.pwebII.model.entity.Medico;
import br.edu.ifto.pwebII.model.entity.ValorConsultaMedico;
import br.edu.ifto.pwebII.service.RegraValorConsultaException;
import br.edu.ifto.pwebII.service.ValorConsultaMedicoService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("valor-consulta")
public class ValorConsultaMedicoController {

    private final ValorConsultaMedicoService valorConsultaMedicoService;

    public ValorConsultaMedicoController(ValorConsultaMedicoService valorConsultaMedicoService) {
        this.valorConsultaMedicoService = valorConsultaMedicoService;
    }

    @GetMapping
    public String form(@RequestParam(required = false) Long medicoId,
                       @ModelAttribute("cadastroValorConsulta") CadastroValorConsultaForm cadastroValorConsulta,
                       ModelMap model) {
        if (cadastroValorConsulta.getMedicoId() == null) {
            cadastroValorConsulta.setMedicoId(medicoId);
        }
        carregarDados(cadastroValorConsulta, model);
        return "valor-consulta/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("cadastroValorConsulta") CadastroValorConsultaForm cadastroValorConsulta,
                       BindingResult resultado, ModelMap model, RedirectAttributes redirectAttributes) {
        if (!resultado.hasErrors()) {
            try {
                valorConsultaMedicoService.cadastrarNovaVigencia(cadastroValorConsulta.getMedicoId(),
                        cadastroValorConsulta.getValor(), cadastroValorConsulta.getInicioVigencia(), autenticacao());
                redirectAttributes.addFlashAttribute("mensagemSucesso",
                        "Nova vigência de preço cadastrada com sucesso.");
                return "redirect:/valor-consulta?medicoId=" + cadastroValorConsulta.getMedicoId();
            } catch (RegraValorConsultaException ex) {
                resultado.reject("valor-consulta.regra", ex.getMessage());
            }
        }

        carregarDados(cadastroValorConsulta, model);
        return "valor-consulta/form";
    }

    private void carregarDados(CadastroValorConsultaForm cadastroValorConsulta, ModelMap model) {
        Authentication autenticacao = autenticacao();
        List<Medico> medicos = valorConsultaMedicoService.medicosPermitidos(autenticacao);
        boolean medicoRestrito = valorConsultaMedicoService.medicoEstaRestritoAPropriosValores(autenticacao);

        if (medicoRestrito && !medicos.isEmpty()) {
            cadastroValorConsulta.setMedicoId(medicos.getFirst().getId());
        } else if (cadastroValorConsulta.getMedicoId() == null && !medicos.isEmpty()) {
            cadastroValorConsulta.setMedicoId(medicos.getFirst().getId());
        }

        List<ValorConsultaMedico> historico = List.of();
        if (cadastroValorConsulta.getMedicoId() != null) {
            try {
                historico = valorConsultaMedicoService.listarHistorico(cadastroValorConsulta.getMedicoId(), autenticacao);
            } catch (RegraValorConsultaException ex) {
                model.addAttribute("mensagemErro", ex.getMessage());
            }
        }

        LocalDate hoje = LocalDate.now();
        ValorConsultaMedico valorAtual = historico.stream()
                .filter(valor -> !valor.getInicioVigencia().isAfter(hoje))
                .filter(valor -> valor.getFimVigencia() == null || !valor.getFimVigencia().isBefore(hoje))
                .findFirst()
                .orElse(null);
        List<ValorConsultaMedico> vigenciasFuturas = historico.stream()
                .filter(valor -> valor.getInicioVigencia().isAfter(hoje))
                .toList();
        Medico medicoSelecionado = medicos.stream()
                .filter(medico -> medico.getId().equals(cadastroValorConsulta.getMedicoId()))
                .findFirst()
                .orElse(null);

        model.addAttribute("medicos", medicos);
        model.addAttribute("medicoRestrito", medicoRestrito);
        model.addAttribute("medicoAutenticado", medicoRestrito && !medicos.isEmpty() ? medicos.getFirst() : null);
        model.addAttribute("medicoSelecionado", medicoSelecionado);
        model.addAttribute("historico", historico);
        model.addAttribute("valorAtual", valorAtual);
        model.addAttribute("vigenciasFuturas", vigenciasFuturas);
    }

    private Authentication autenticacao() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
