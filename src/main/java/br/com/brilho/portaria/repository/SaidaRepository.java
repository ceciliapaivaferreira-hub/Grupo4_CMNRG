
package br.com.brilho.portaria.repository;

import br.com.brilho.portaria.model.Saida;
import br.com.brilho.portaria.model.SituacaoSaida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SaidaRepository extends JpaRepository<Saida, Long> {

    List<Saida> findBySituacao(SituacaoSaida situacao);

    List<Saida> findByMensagemId(Long mensagemId);

    List<Saida> findBySituacaoOrderByDataSaidaDesc(
            SituacaoSaida situacao
    );

    long countByMensagemId(Long mensagemId);

    long countByMensagemIdAndSituacao(
            Long mensagemId,
            SituacaoSaida situacao
    );
}
