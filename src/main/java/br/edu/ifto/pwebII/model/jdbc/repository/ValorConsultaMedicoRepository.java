package br.edu.ifto.pwebII.model.jdbc.repository;

import br.edu.ifto.pwebII.model.entity.ValorConsultaMedico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ValorConsultaMedicoRepository extends JpaRepository<ValorConsultaMedico, Long> {

    Optional<ValorConsultaMedico> findByMedico_IdAndInicioVigencia(Long medicoId, LocalDate inicioVigencia);

    List<ValorConsultaMedico> findAllByMedico_IdOrderByInicioVigenciaAsc(Long medicoId);

    boolean existsByMedico_Id(Long medicoId);
}
