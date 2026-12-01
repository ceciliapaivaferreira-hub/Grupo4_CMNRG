
package br.com.brilho.portaria.repository;

import br.com.brilho.portaria.model.Mensagem;
import br.com.brilho.portaria.model.SituacaoMensagem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {

    List<Mensagem> findBySituacao(SituacaoMensagem situacao);

}
