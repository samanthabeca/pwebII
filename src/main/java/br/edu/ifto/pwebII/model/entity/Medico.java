package br.edu.ifto.pwebII.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_medico")
public class Medico extends PessoaFisica {

    @NotBlank(message = "O CRM é obrigatório.")
    @Pattern(regexp = "\\d{4,6}/[A-Z]{2}", message = "Informe o CRM no formato 1234/UF.")
    @Column(nullable = false, length = 9)
    private String crm;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_especialidade", nullable = false)
    @NotNull(message = "Selecione uma especialidade.")
    private Especialidade especialidade;

    // Um médico possui várias consultas
    @OneToMany(mappedBy = "medico")
    private List<Consulta> consultas = new ArrayList<>();

    @OneToMany(mappedBy = "medico")
    private List<Agenda> agendas = new ArrayList<>();

    // Sem remoção em cascata: o histórico de valores impede a exclusão do médico vinculado.
    @OneToMany(mappedBy = "medico")
    private List<ValorConsultaMedico> valoresConsulta = new ArrayList<>();

    public String getCrm() {
        return crm;
    }

    public void setCrm(String crm) {
        this.crm = crm;
    }

    public Especialidade getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(Especialidade especialidade) {
        this.especialidade = especialidade;
    }

    public List<Consulta> getConsultas() {
        return consultas;
    }

    public void setConsultas(List<Consulta> consultas) {
        this.consultas = consultas;
    }

    public List<Agenda> getAgendas() {
        return agendas;
    }

    public void setAgendas(List<Agenda> agendas) {
        this.agendas = agendas;
    }

    public List<ValorConsultaMedico> getValoresConsulta() {
        return valoresConsulta;
    }

    public void setValoresConsulta(List<ValorConsultaMedico> valoresConsulta) {
        this.valoresConsulta = valoresConsulta;
    }
}
