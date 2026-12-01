package br.edu.ifto.pwebII.service;

import br.edu.ifto.pwebII.model.entity.Consulta;
import br.edu.ifto.pwebII.model.entity.Paciente;
import br.edu.ifto.pwebII.model.entity.RegistroProntuario;

import java.util.List;

/**
 * Dados do prontuário que podem ser apresentados exclusivamente ao próprio paciente.
 */
public record ProntuarioPaciente(Paciente paciente,
                                 List<RegistroProntuario> registros,
                                 List<Consulta> consultas) {
}
