package br.edu.ifto.pwebII.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dados necessários para cadastrar uma nova vigência de preço. */
public class CadastroValorConsultaForm {

    @NotNull(message = "Selecione um médico.")
    private Long medicoId;

    @NotNull(message = "Informe o valor da consulta.")
    @DecimalMin(value = "0.01", message = "O valor da consulta deve ser maior que zero.")
    @Digits(integer = 10, fraction = 2, message = "O valor da consulta deve ter no máximo duas casas decimais.")
    private BigDecimal valor;

    @NotNull(message = "Informe a data de início da vigência.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate inicioVigencia;

    public Long getMedicoId() {
        return medicoId;
    }

    public void setMedicoId(Long medicoId) {
        this.medicoId = medicoId;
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
}
