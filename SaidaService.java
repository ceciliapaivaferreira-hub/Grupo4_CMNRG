
package br.com.brilho.portaria.service;

import br.com.brilho.portaria.model.Mensagem;
import br.com.brilho.portaria.model.Saida;
import br.com.brilho.portaria.model.SituacaoMensagem;
import br.com.brilho.portaria.model.SituacaoSaida;
import br.com.brilho.portaria.repository.MensagemRepository;
import br.com.brilho.portaria.repository.SaidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SaidaService {

    private final SaidaRepository saidaRepository;
    private final MensagemRepository mensagemRepository;

    public SaidaService(
            SaidaRepository saidaRepository,
            MensagemRepository mensagemRepository) {
        this.saidaRepository = saidaRepository;
        this.mensagemRepository = mensagemRepository;
    }

    // Listar alunos que ainda aguardam a saída
    public List<Saida> listarPendentes() {
        return saidaRepository.findBySituacao(
                SituacaoSaida.AGUARDANDO_SAIDA
        );
    }

    // Listar saídas que já foram realizadas
    public List<Saida> listarRealizadas() {
        return saidaRepository.findBySituacaoOrderByDataSaidaDesc(
                SituacaoSaida.REALIZADA
        );
    }


    // Buscar todos os registros de uma solicitação
    public List<Saida> listarPorMensagem(Long mensagemId) {
        return saidaRepository.findByMensagemId(mensagemId);
    }

    // Registrar a saída individual de um aluno
    @Transactional
    public Saida registrarSaida(Long id) {

        Saida saida = saidaRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Registro de saída não encontrado."
                        )
                );

        if (saida.getSituacao() != SituacaoSaida.AGUARDANDO_SAIDA) {
            throw new IllegalStateException(
                    "A saída deste aluno já foi registrada ou cancelada."
            );
        }

        saida.setSituacao(SituacaoSaida.REALIZADA);
        saida.setDataSaida(LocalDateTime.now());

        Saida saidaSalva = saidaRepository.save(saida);

        // Verificar se todos os alunos da solicitação já saíram
        Long mensagemId = saida.getMensagem().getId();

        long totalSaidas = saidaRepository.countByMensagemId(mensagemId);

        long saidasRealizadas =
                saidaRepository.countByMensagemIdAndSituacao(
                        mensagemId,
                        SituacaoSaida.REALIZADA
                );

        if (totalSaidas > 0 && totalSaidas == saidasRealizadas) {

            Mensagem mensagem = mensagemRepository.findById(mensagemId)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Solicitação não encontrada."
                            )
                    );

            mensagem.setSituacao(SituacaoMensagem.CONCLUIDA);
            mensagemRepository.save(mensagem);
        }

        return saidaSalva;
    }
}
