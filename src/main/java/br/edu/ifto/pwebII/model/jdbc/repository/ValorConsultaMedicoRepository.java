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

    boolean existsByMedico_Id(Long medicoId);
}
