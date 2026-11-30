package br.edu.ifto.pwebII.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Histórico dos valores de consulta praticados por um médico. */
/**
 * Histórico dos valores de consulta praticados por um médico.
 * A data final, quando informada, também faz parte da vigência.
 */
@Entity
@Table(name = "tb_valor_consulta_medico", uniqueConstraints = {
        @UniqueConstraint(name = "uk_valor_consulta_medico_inicio", columnNames = {"id_medico", "inicio_vigencia"})
})
public class ValorConsultaMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotNull(message = "Selecione um médico.")
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_medico", nullable = false)
    private Medico medico;

    @NotNull(message = "O valor da consulta é obrigatório.")
    @Digits(integer = 10, fraction = 2, message = "O valor da consulta deve ter no máximo duas casas decimais.")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @NotNull(message = "A data de início da vigência é obrigatória.")
    @Column(name = "inicio_vigencia", nullable = false)
    private LocalDate inicioVigencia;

    @Column(name = "fim_vigencia")
    private LocalDate fimVigencia;

    @AssertTrue(message = "A data de encerramento não pode ser anterior à data de início da vigência.")
    public boolean isPeriodoVigenciaValido() {
        return fimVigencia == null || inicioVigencia == null || !fimVigencia.isBefore(inicioVigencia);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDate getInicioVigencia() {
        return inicioVigencia;
    }

    public void setInicioVigencia(LocalDate inicioVigencia) {
        this.inicioVigencia = inicioVigencia;
    }

    public LocalDate getFimVigencia() {
        return fimVigencia;
    }

    public void setFimVigencia(LocalDate fimVigencia) {
        this.fimVigencia = fimVigencia;
    }
}
