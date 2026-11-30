package br.edu.ifto.pwebII.model.jdbc.repository;

import br.edu.ifto.pwebII.model.entity.ValorConsultaMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ValorConsultaMedicoRepository extends JpaRepository<ValorConsultaMedico, Long> {

    Optional<ValorConsultaMedico> findByMedico_IdAndInicioVigencia(Long medicoId, LocalDate inicioVigencia);

    List<ValorConsultaMedico> findAllByMedico_IdOrderByInicioVigenciaAsc(Long medicoId);

    @Query("""
            select valorConsulta
            from ValorConsultaMedico valorConsulta
            where valorConsulta.medico.id = :medicoId
              and valorConsulta.inicioVigencia <= :dataReferencia
              and (valorConsulta.fimVigencia is null or valorConsulta.fimVigencia >= :dataReferencia)
            order by valorConsulta.inicioVigencia asc
            """)
    List<ValorConsultaMedico> findVigenciasAplicaveis(@Param("medicoId") Long medicoId,
                                                       @Param("dataReferencia") LocalDate dataReferencia);

    /** Retorna vigências que se sobrepõem, ainda que parcialmente, ao período pesquisado. */
    @Query("""
            select valorConsulta
            from ValorConsultaMedico valorConsulta
            join fetch valorConsulta.medico medico
            where (:medicoId is null or medico.id = :medicoId)
              and (:inicioPeriodo is null
                   or valorConsulta.fimVigencia is null
                   or valorConsulta.fimVigencia >= :inicioPeriodo)
              and (:fimPeriodo is null or valorConsulta.inicioVigencia <= :fimPeriodo)
            order by medico.nome asc, valorConsulta.inicioVigencia asc
            """)
    List<ValorConsultaMedico> findComIntersecaoDePeriodo(@Param("medicoId") Long medicoId,
                                                          @Param("inicioPeriodo") LocalDate inicioPeriodo,
                                                          @Param("fimPeriodo") LocalDate fimPeriodo);

    boolean existsByMedico_Id(Long medicoId);
}
