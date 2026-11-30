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
import org.springframework.format.annotation.DateTimeFormat;

import java.util.LinkedHashMap;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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

    @GetMapping("/list")
    public String listar(@RequestParam(required = false) Long medicoId,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                         LocalDate inicioPeriodo,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                         LocalDate fimPeriodo,
                         ModelMap model) {
        Authentication autenticacao = autenticacao();
        List<Medico> medicosPermitidos = valorConsultaMedicoService.medicosPermitidos(autenticacao);
        boolean medicoRestrito = valorConsultaMedicoService.medicoEstaRestritoAPropriosValores(autenticacao);

        if (medicoRestrito && !medicosPermitidos.isEmpty()) {
            medicoId = medicosPermitidos.getFirst().getId();
        }

        Long medicoIdFiltrado = medicoId;
        List<Medico> medicosDaListagem = medicoIdFiltrado == null ? medicosPermitidos : medicosPermitidos.stream()
                .filter(medico -> medico.getId().equals(medicoIdFiltrado))
                .toList();
        Map<Medico, ValorConsultaMedico> precosVigentes = precosVigentes(medicosDaListagem, autenticacao);

        List<ValorConsultaMedico> historico = List.of();
        if (inicioPeriodo != null && fimPeriodo != null && fimPeriodo.isBefore(inicioPeriodo)) {
            model.addAttribute("mensagemErro", "A data final do filtro não pode ser anterior à data inicial.");
        } else {
            try {
                historico = valorConsultaMedicoService.pesquisarHistorico(medicoId, inicioPeriodo, fimPeriodo,
                        autenticacao);
            } catch (RegraValorConsultaException ex) {
                model.addAttribute("mensagemErro", ex.getMessage());
            }
        }

        model.addAttribute("medicos", medicosPermitidos);
        model.addAttribute("medicoRestrito", medicoRestrito);
        model.addAttribute("precosVigentes", precosVigentes);
        model.addAttribute("historico", historico);
        model.addAttribute("medicoIdFiltro", medicoId);
        model.addAttribute("inicioPeriodoFiltro", inicioPeriodo);
        model.addAttribute("fimPeriodoFiltro", fimPeriodo);
        return "valor-consulta/list";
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

    private Map<Medico, ValorConsultaMedico> precosVigentes(List<Medico> medicos, Authentication autenticacao) {
        LocalDate hoje = LocalDate.now();
        Map<Medico, ValorConsultaMedico> precos = new LinkedHashMap<>();
        for (Medico medico : medicos) {
            ValorConsultaMedico valorVigente = valorConsultaMedicoService.listarHistorico(medico.getId(), autenticacao)
                    .stream()
                    .filter(valor -> !valor.getInicioVigencia().isAfter(hoje))
                    .filter(valor -> valor.getFimVigencia() == null || !valor.getFimVigencia().isBefore(hoje))
                    .findFirst()
                    .orElse(null);
            precos.put(medico, valorVigente);
        }
        return precos;
    }
}
