package br.edu.ifto.pwebII.model.jdbc.repository;

import br.edu.ifto.pwebII.model.entity.Medico;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select medico from Medico medico where medico.id = :id")
    Optional<Medico> findByIdComBloqueio(@Param("id") Long id);

    Optional<Medico> findByCpf(String cpf);

    Optional<Medico> findByEmailIgnoreCase(String email);

    List<Medico> findAllByOrderByNomeAsc();
}
