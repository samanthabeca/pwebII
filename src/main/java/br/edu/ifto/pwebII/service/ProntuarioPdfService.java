package br.edu.ifto.pwebII.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ProntuarioPdfService {

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
    private static final Color AZUL_PRINCIPAL = new Color(23, 77, 112);

    public byte[] gerar(ProntuarioPaciente prontuario) {
        try (ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            Document documento = new Document(PageSize.A4, 42, 42, 48, 48);
            PdfWriter.getInstance(documento, saida);
            documento.addTitle("Prontuário - " + prontuario.paciente().getNome());
            documento.addAuthor("Simpson Clínica");
            documento.open();

            adicionarCabecalho(documento);
            adicionarIdentificacao(documento, prontuario);
            adicionarHistorico(documento, prontuario);
            adicionarConsultas(documento, prontuario);
            adicionarRodape(documento);
            documento.close();
            return saida.toByteArray();
        } catch (DocumentException e) {
            throw new IllegalStateException("Não foi possível gerar o PDF do prontuário.", e);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Não foi possível preparar o PDF do prontuário.", e);
        }
    }

    private void adicionarCabecalho(Document documento) throws DocumentException {
        Paragraph clinica = new Paragraph("SIMPSON CLÍNICA", fonte(18, Font.BOLD, AZUL_PRINCIPAL));
        clinica.setSpacingAfter(3);
        documento.add(clinica);

        Paragraph titulo = new Paragraph("Prontuário do paciente", fonte(14, Font.BOLD, Color.DARK_GRAY));
        titulo.setSpacingAfter(2);
        documento.add(titulo);

        Paragraph emissao = new Paragraph("Documento gerado em " + DATA_HORA.format(LocalDateTime.now()),
                fonte(8, Font.NORMAL, Color.GRAY));
        emissao.setSpacingAfter(18);
        documento.add(emissao);
    }

    private void adicionarIdentificacao(Document documento, ProntuarioPaciente prontuario) throws DocumentException {
        PdfPTable tabela = new PdfPTable(new float[]{1, 2});
        tabela.setWidthPercentage(100);
        tabela.setSpacingAfter(20);
        adicionarCelula(tabela, "Paciente", true);
        adicionarCelula(tabela, prontuario.paciente().getNome(), false);
        adicionarCelula(tabela, "CPF", true);
        adicionarCelula(tabela, formatarCpf(prontuario.paciente().getCpf()), false);
        adicionarCelula(tabela, "E-mail", true);
        adicionarCelula(tabela, prontuario.paciente().getEmail(), false);
        documento.add(tabela);
    }

    private void adicionarHistorico(Document documento, ProntuarioPaciente prontuario) throws DocumentException {
        Paragraph secao = new Paragraph("Histórico clínico", fonte(13, Font.BOLD, AZUL_PRINCIPAL));
        secao.setSpacingAfter(8);
        documento.add(secao);

        if (prontuario.registros().isEmpty()) {
            Paragraph vazio = new Paragraph("Ainda não há registros clínicos disponíveis no prontuário.",
                    fonte(10, Font.ITALIC, Color.DARK_GRAY));
            vazio.setSpacingAfter(16);
            documento.add(vazio);
        } else {
            for (var registro : prontuario.registros()) {
                String especialidade = registro.getMedico().getEspecialidade() == null
                        ? "Especialidade não informada"
                        : registro.getMedico().getEspecialidade().getNome();
                String linha = DATA_HORA.format(registro.getRegistradoEm()) + "  |  "
                        + registro.getMedico().getNome() + " — " + especialidade;

                Paragraph cabecalhoRegistro = new Paragraph(linha, fonte(10, Font.BOLD, Color.DARK_GRAY));
                cabecalhoRegistro.setSpacingBefore(8);
                cabecalhoRegistro.setSpacingAfter(4);
                documento.add(cabecalhoRegistro);

                Paragraph conteudo = new Paragraph(registro.getConteudo(), fonte(10, Font.NORMAL, Color.BLACK));
                conteudo.setLeading(15);
                conteudo.setSpacingAfter(10);
                documento.add(conteudo);
            }
        }
    }

    private void adicionarConsultas(Document documento, ProntuarioPaciente prontuario) throws DocumentException {
        Paragraph secao = new Paragraph("Histórico de consultas", fonte(13, Font.BOLD, AZUL_PRINCIPAL));
        secao.setSpacingBefore(16);
        secao.setSpacingAfter(8);
        documento.add(secao);

        if (prontuario.consultas().isEmpty()) {
            documento.add(new Paragraph("Nenhuma consulta foi encontrada.", fonte(10, Font.ITALIC, Color.DARK_GRAY)));
            return;
        }

        for (var consulta : prontuario.consultas()) {
            String especialidade = consulta.getMedico().getEspecialidade() == null
                    ? "Especialidade não informada"
                    : consulta.getMedico().getEspecialidade().getNome();
            String linha = DATA_HORA.format(consulta.getData()) + "  |  "
                    + consulta.getMedico().getNome() + " — " + especialidade + " — "
                    + consulta.getStatus().getDescricao();
            Paragraph item = new Paragraph(linha, fonte(9, Font.NORMAL, Color.DARK_GRAY));
            item.setSpacingAfter(5);
            documento.add(item);
        }
    }

    private void adicionarRodape(Document documento) throws DocumentException {
        Paragraph aviso = new Paragraph(
                "Este documento contém informações pessoais de saúde e deve ser mantido em sigilo.",
                fonte(8, Font.ITALIC, Color.GRAY));
        aviso.setSpacingBefore(18);
        aviso.setAlignment(Element.ALIGN_CENTER);
        documento.add(aviso);
    }

    private void adicionarCelula(PdfPTable tabela, String texto, boolean rotulo) {
        PdfPCell celula = new PdfPCell(new Phrase(texto == null ? "Não informado" : texto,
                fonte(9, rotulo ? Font.BOLD : Font.NORMAL, rotulo ? AZUL_PRINCIPAL : Color.DARK_GRAY)));
        celula.setBorderColor(new Color(220, 227, 232));
        celula.setBackgroundColor(rotulo ? new Color(241, 247, 250) : Color.WHITE);
        celula.setPadding(7);
        tabela.addCell(celula);
    }

    private Font fonte(float tamanho, int estilo, Color cor) {
        return new Font(Font.HELVETICA, tamanho, estilo, cor);
    }

    private String formatarCpf(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}")) {
            return cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9)
                + "-" + cpf.substring(9);
    }
}
