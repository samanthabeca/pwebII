package br.edu.ifto.pwebII.service;

import br.edu.ifto.pwebII.model.dto.RegistroProntuarioForm;
import br.edu.ifto.pwebII.model.entity.Consulta;
import br.edu.ifto.pwebII.model.entity.Paciente;
import br.edu.ifto.pwebII.model.entity.RegistroProntuario;
import br.edu.ifto.pwebII.model.entity.StatusConsulta;
import br.edu.ifto.pwebII.model.jdbc.repository.ConsultaRepository;
import br.edu.ifto.pwebII.model.jdbc.repository.PacienteRepository;
import br.edu.ifto.pwebII.model.jdbc.repository.RegistroProntuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ProntuarioService {

    private final ConsultaRepository consultaRep;
    private final PacienteRepository pacienteRep;
    private final RegistroProntuarioRepository registroProntuarioRep;

    public ProntuarioService(ConsultaRepository consultaRep, PacienteRepository pacienteRep,
                             RegistroProntuarioRepository registroProntuarioRep) {
        this.consultaRep = consultaRep;
        this.pacienteRep = pacienteRep;
        this.registroProntuarioRep = registroProntuarioRep;
    }

    @Transactional
    public void registrar(Long consultaId, RegistroProntuarioForm form, Authentication autenticacao) {
        Consulta consulta = consultaRep.findByIdComBloqueio(consultaId)
                .orElseThrow(() -> new RegraAgendaException("A consulta informada não existe mais."));

        if (consulta.getStatus() != StatusConsulta.EM_ATENDIMENTO) {
            throw new RegraAgendaException("O prontuário só pode receber registros enquanto a consulta está em atendimento.");
        }
        if (!medicoResponsavel(consulta, autenticacao)) {
            throw new RegraAgendaException("Apenas o médico responsável pode registrar informações no prontuário.");
        }

        RegistroProntuario registro = new RegistroProntuario();
        registro.setConsulta(consulta);
        registro.setPaciente(consulta.getPaciente());
        registro.setMedico(consulta.getMedico());
        registro.setConteudo(form.getConteudo().trim());
        registro.setRegistradoEm(LocalDateTime.now());
        registroProntuarioRep.save(registro);
    }

    /**
     * Localiza o prontuário pelo usuário autenticado, e não por um identificador recebido na URL.
     * Assim, um paciente nunca consegue consultar o histórico de outra pessoa alterando a requisição.
     */
    @Transactional(readOnly = true)
    public ProntuarioPaciente buscarDoPacienteAutenticado(Authentication autenticacao) {
        if (autenticacao == null || !autenticacao.isAuthenticated()
                || autenticacao.getAuthorities().stream()
                .noneMatch(authority -> authority.getAuthority().equals("ROLE_PACIENTE"))) {
            throw new AccessDeniedException("Apenas pacientes podem acessar o prontuário pessoal.");
        }

        Paciente paciente = pacienteRep.findByEmailIgnoreCase(autenticacao.getName())
                .orElseThrow(() -> new AccessDeniedException(
                        "Não foi possível identificar o paciente vinculado à conta autenticada."));

        return new ProntuarioPaciente(
                paciente,
                registroProntuarioRep.findHistoricoCompletoByPacienteIdOrderByRegistradoEmAsc(paciente.getId()),
                consultaRep.findHistoricoCompletoByPacienteId(paciente.getId()));
    }

    private boolean medicoResponsavel(Consulta consulta, Authentication autenticacao) {
        return autenticacao != null && autenticacao.isAuthenticated()
                && autenticacao.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_MEDICO"))
                && consulta.getMedico() != null
                && consulta.getMedico().getEmail().equalsIgnoreCase(autenticacao.getName());
    }
}
