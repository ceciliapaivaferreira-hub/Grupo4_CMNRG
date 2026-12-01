
package br.com.brilho.portaria.repository;

import br.com.brilho.portaria.model.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    Optional<Aluno> findByMatricula(String matricula);
    List<Aluno> findByTurmaId(Long turmaId);

}
