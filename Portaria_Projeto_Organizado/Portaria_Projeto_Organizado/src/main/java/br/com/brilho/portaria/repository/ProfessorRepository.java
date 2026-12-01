
package br.com.brilho.portaria.repository;

import br.com.brilho.portaria.model.Professor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfessorRepository extends JpaRepository<Professor, Long> {

}
