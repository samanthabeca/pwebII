package br.edu.ifto.pwebII.service;

import br.edu.ifto.pwebII.model.entity.Medico;
import br.edu.ifto.pwebII.model.entity.ValorConsultaMedico;
import br.edu.ifto.pwebII.model.jdbc.repository.MedicoRepository;
import br.edu.ifto.pwebII.model.jdbc.repository.ValorConsultaMedicoRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class ValorConsultaMedicoService {

    private final MedicoRepository medicoRep;
    private final ValorConsultaMedicoRepository valorConsultaMedicoRep;

    public ValorConsultaMedicoService(MedicoRepository medicoRep,
                                      ValorConsultaMedicoRepository valorConsultaMedicoRep) {
        this.medicoRep = medicoRep;
        this.valorConsultaMedicoRep = valorConsultaMedicoRep;
    }

    /**
     * Registra a primeira vigência ou uma nova vigência posterior à última cadastrada.
     * A vigência final é inclusiva; por isso, a anterior termina no dia anterior ao novo início.
     */
    @Transactional
    public ValorConsultaMedico cadastrarNovaVigencia(Long medicoId, BigDecimal valor,
                                                      LocalDate inicioVigencia,
                                                      Authentication autenticacao) {
        validarDadosObrigatorios(medicoId, valor, inicioVigencia);
        BigDecimal valorNormalizado = normalizarValor(valor);

        // O bloqueio do médico serializa inclusões concorrentes para o mesmo histórico.
        Medico medico = medicoRep.findByIdComBloqueio(medicoId)
                .orElseThrow(() -> new RegraValorConsultaException("O médico selecionado não existe."));
        validarPermissaoParaMedico(medico, autenticacao);

        List<ValorConsultaMedico> historico = valorConsultaMedicoRep
                .findAllByMedico_IdOrderByInicioVigenciaAsc(medicoId);
        validarHistoricoSemSobreposicoes(historico);

        if (!historico.isEmpty()) {
            ValorConsultaMedico ultimaVigencia = historico.getLast();
            if (!inicioVigencia.isAfter(ultimaVigencia.getInicioVigencia())) {
                throw new RegraValorConsultaException(
                        "A nova vigência deve iniciar após a data inicial da última vigência cadastrada.");
            }

            ultimaVigencia.setFimVigencia(inicioVigencia.minusDays(1));
            valorConsultaMedicoRep.save(ultimaVigencia);
        }

        ValorConsultaMedico novaVigencia = new ValorConsultaMedico();
        novaVigencia.setMedico(medico);
        novaVigencia.setValor(valorNormalizado);
        novaVigencia.setInicioVigencia(inicioVigencia);
        return valorConsultaMedicoRep.save(novaVigencia);
    }

    /**
     * Retorna somente o histórico que o usuário autenticado pode consultar.
     * Administradores e secretárias têm alcance global; médicos visualizam
     * exclusivamente os próprios valores.
     */
    public List<ValorConsultaMedico> listarHistorico(Long medicoId, Authentication autenticacao) {
        if (medicoId == null) {
            throw new RegraValorConsultaException("O médico selecionado é obrigatório.");
        }

        Medico medico = medicoRep.findById(medicoId)
                .orElseThrow(() -> new RegraValorConsultaException("O médico selecionado não existe."));
        validarPermissaoParaMedico(medico, autenticacao);
        return valorConsultaMedicoRep.findAllByMedico_IdOrderByInicioVigenciaAsc(medicoId);
    }

    /** Médicos veem apenas a própria opção; a equipe pode selecionar qualquer médico. */
    public List<Medico> medicosPermitidos(Authentication autenticacao) {
        if (podeGerenciarValoresDeQualquerMedico(autenticacao)) {
            return medicoRep.findAllByOrderByNomeAsc();
        }
        return List.of(medicoAutenticado(autenticacao));
    }

    public boolean medicoEstaRestritoAPropriosValores(Authentication autenticacao) {
        return possuiPerfil(autenticacao, "ROLE_MEDICO")
                && !podeGerenciarValoresDeQualquerMedico(autenticacao);
    }

    /**
     * Pesquisa o histórico autorizado, incluindo vigências que apenas se
     * sobrepõem parcialmente ao intervalo pesquisado.
     */
    public List<ValorConsultaMedico> pesquisarHistorico(Long medicoId, LocalDate inicioPeriodo,
                                                         LocalDate fimPeriodo, Authentication autenticacao) {
        if (inicioPeriodo != null && fimPeriodo != null && fimPeriodo.isBefore(inicioPeriodo)) {
            throw new RegraValorConsultaException("A data final do filtro não pode ser anterior à data inicial.");
        }

        Long medicoIdAutorizado = medicoId;
        if (medicoIdAutorizado != null) {
            Medico medico = medicoRep.findById(medicoIdAutorizado)
                    .orElseThrow(() -> new RegraValorConsultaException("O médico selecionado não existe."));
            validarPermissaoParaMedico(medico, autenticacao);
        } else if (medicoEstaRestritoAPropriosValores(autenticacao)) {
            medicoIdAutorizado = medicoAutenticado(autenticacao).getId();
        } else if (!podeGerenciarValoresDeQualquerMedico(autenticacao)) {
            medicoAutenticado(autenticacao);
        }

        return valorConsultaMedicoRep.findComIntersecaoDePeriodo(medicoIdAutorizado, inicioPeriodo, fimPeriodo);
    }

    /** Obtém o preço aplicável na data de referência, com encerramento inclusivo. */
    public BigDecimal buscarPrecoAplicavel(Medico medico, LocalDate dataReferencia) {
        if (medico == null || medico.getId() == null || dataReferencia == null) {
            throw new RegraValorConsultaException("Médico e data de referência são obrigatórios para consultar o preço.");
        }

        List<ValorConsultaMedico> vigenciasAplicaveis = valorConsultaMedicoRep
                .findVigenciasAplicaveis(medico.getId(), dataReferencia);
        if (vigenciasAplicaveis.isEmpty()) {
            throw new RegraValorConsultaException(
                    "Não existe preço de consulta cadastrado para este médico na data informada.");
        }
        if (vigenciasAplicaveis.size() > 1) {
            throw new RegraValorConsultaException(
                    "Existem períodos de preços sobrepostos para este médico na data informada.");
        }
        return vigenciasAplicaveis.getFirst().getValor();
    }

    public BigDecimal buscarPrecoVigenteHoje(Medico medico) {
        return buscarPrecoAplicavel(medico, LocalDate.now());
    }

    private void validarDadosObrigatorios(Long medicoId, BigDecimal valor, LocalDate inicioVigencia) {
        if (medicoId == null || valor == null || inicioVigencia == null) {
            throw new RegraValorConsultaException("Médico, valor e data de início da vigência são obrigatórios.");
        }
        if (valor.signum() <= 0) {
            throw new RegraValorConsultaException("O valor da consulta deve ser maior que zero.");
        }
    }

    private BigDecimal normalizarValor(BigDecimal valor) {
        try {
            return valor.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new RegraValorConsultaException("O valor da consulta deve ter no máximo duas casas decimais.");
        }
    }

    private void validarHistoricoSemSobreposicoes(List<ValorConsultaMedico> historico) {
        for (int indice = 0; indice < historico.size() - 1; indice++) {
            ValorConsultaMedico vigencia = historico.get(indice);
            ValorConsultaMedico proximaVigencia = historico.get(indice + 1);
            if (vigencia.getFimVigencia() == null
                    || !vigencia.getFimVigencia().isBefore(proximaVigencia.getInicioVigencia())) {
                throw new RegraValorConsultaException("O histórico de valores possui períodos sobrepostos.");
            }
        }
    }

    private void validarPermissaoParaMedico(Medico medico, Authentication autenticacao) {
        if (podeGerenciarValoresDeQualquerMedico(autenticacao)) {
            return;
        }

        Medico medicoAutenticado = medicoAutenticado(autenticacao);
        if (!medicoAutenticado.getId().equals(medico.getId())) {
            throw new RegraValorConsultaException("O médico só pode gerenciar os próprios valores de consulta.");
        }
    }

    private Medico medicoAutenticado(Authentication autenticacao) {
        if (!possuiPerfil(autenticacao, "ROLE_MEDICO")) {
            throw new RegraValorConsultaException("Você não tem permissão para gerenciar valores de consulta.");
        }

        return medicoRep.findByEmailIgnoreCase(autenticacao.getName())
                .orElseThrow(() -> new RegraValorConsultaException(
                        "Não foi possível identificar o médico autenticado."));
    }

    private boolean podeGerenciarValoresDeQualquerMedico(Authentication autenticacao) {
        return possuiPerfil(autenticacao, "ROLE_ADMIN") || possuiPerfil(autenticacao, "ROLE_SECRETARIA");
    }

    private boolean possuiPerfil(Authentication autenticacao, String perfil) {
        return autenticacao != null && autenticacao.isAuthenticated()
                && autenticacao.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(perfil));
    }
}
