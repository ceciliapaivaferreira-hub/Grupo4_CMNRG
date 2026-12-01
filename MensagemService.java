
package br.com.brilho.portaria.service;

import br.com.brilho.portaria.model.Mensagem;
import br.com.brilho.portaria.model.Saida;
import br.com.brilho.portaria.model.SituacaoMensagem;
import br.com.brilho.portaria.model.SituacaoSaida;
import br.com.brilho.portaria.model.TipoMensagem;
import br.com.brilho.portaria.repository.MensagemRepository;
import br.com.brilho.portaria.repository.SaidaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MensagemService {

    private final MensagemRepository mensagemRepository;
    private final SaidaRepository saidaRepository;

    public MensagemService(
            MensagemRepository mensagemRepository,
            SaidaRepository saidaRepository) {

        this.mensagemRepository = mensagemRepository;
        this.saidaRepository = saidaRepository;
    }

    // Criar uma nova solicitação.
    @Transactional
    public Mensagem criar(Mensagem mensagem) {

        if (mensagem.getTipo() == null) {
            throw new IllegalArgumentException(
                    "Selecione o tipo de solicitação.");
        }

        if (mensagem.getAlunos() == null || mensagem.getAlunos().isEmpty()) {
            throw new IllegalArgumentException(
                    "Selecione pelo menos um aluno.");
        }

        if (mensagem.getDataSolicitacao() == null) {
            mensagem.setDataSolicitacao(LocalDateTime.now());
        }

        // SAÍDA ANTECIPADA: precisa da aprovação do professor.
        if (mensagem.getTipo() == TipoMensagem.SAIDA_ANTECIPADA_TURMA) {

            if (mensagem.getProfessor() == null) {
                throw new IllegalArgumentException(
                        "Informe o professor responsável.");
            }

            mensagem.setSituacao(
                    SituacaoMensagem.AGUARDANDO_PROFESSOR);

            return mensagemRepository.save(mensagem);
        }

        // LIBERAÇÃO EXTRAORDINÁRIA: vai diretamente para a portaria.
        if (mensagem.getTipo() == TipoMensagem.LIBERACAO_EXTRAORDINARIA) {

            mensagem.setProfessor(null);

            mensagem.setSituacao(
                    SituacaoMensagem.LIBERADA_SECRETARIA);

            Mensagem mensagemSalva = mensagemRepository.save(mensagem);

            criarRegistrosDeSaida(mensagemSalva);

            return mensagemSalva;
        }

        throw new IllegalArgumentException(
                "Tipo de solicitação inválido.");
    }

    // Listar todas as solicitações.
    public List<Mensagem> listarTodas() {
        return mensagemRepository.findAll();
    }

    // Buscar solicitação pelo ID.
    public Optional<Mensagem> buscarPorId(Long id) {
        return mensagemRepository.findById(id);
    }

    // Filtrar solicitações pela situação.
    public List<Mensagem> listarPorSituacao(SituacaoMensagem situacao) {
        return mensagemRepository.findBySituacao(situacao);
    }

    // Aprovação do professor.
    @Transactional
    public Mensagem aprovar(Long id, String resposta) {

        Mensagem mensagem = buscarObrigatoria(id);

        verificarSituacao(
                mensagem,
                SituacaoMensagem.AGUARDANDO_PROFESSOR);

        mensagem.setSituacao(
                SituacaoMensagem.APROVADA_PROFESSOR);

        mensagem.setRespostaProfessor(resposta);
        mensagem.setDataResposta(LocalDateTime.now());

        return mensagemRepository.save(mensagem);
    }

    // Recusa do professor.
    @Transactional
    public Mensagem recusar(Long id, String resposta) {

        Mensagem mensagem = buscarObrigatoria(id);

        verificarSituacao(
                mensagem,
                SituacaoMensagem.AGUARDANDO_PROFESSOR);

        mensagem.setSituacao(SituacaoMensagem.RECUSADA);
        mensagem.setRespostaProfessor(resposta);
        mensagem.setDataResposta(LocalDateTime.now());

        return mensagemRepository.save(mensagem);
    }

    // Liberação da secretaria após aprovação do professor.
    @Transactional
    public Mensagem liberar(Long id) {

        Mensagem mensagem = buscarObrigatoria(id);

        verificarSituacao(
                mensagem,
                SituacaoMensagem.APROVADA_PROFESSOR);

        if (mensagem.getAlunos() == null || mensagem.getAlunos().isEmpty()) {
            throw new IllegalStateException(
                    "A solicitação não possui alunos cadastrados.");
        }

        mensagem.setSituacao(
                SituacaoMensagem.LIBERADA_SECRETARIA);

        criarRegistrosDeSaida(mensagem);

        return mensagemRepository.save(mensagem);
    }

    // Criar um registro individual para cada aluno.
    private void criarRegistrosDeSaida(Mensagem mensagem) {

        if (mensagem.getId() != null
                && !saidaRepository.findByMensagemId(mensagem.getId()).isEmpty()) {

            throw new IllegalStateException(
                    "Os registros de saída desta solicitação já foram criados.");
        }

        for (var aluno : mensagem.getAlunos()) {

            Saida saida = new Saida();

            saida.setMensagem(mensagem);
            saida.setAluno(aluno);
            saida.setSituacao(SituacaoSaida.AGUARDANDO_SAIDA);

            saidaRepository.save(saida);
        }
    }

    // Concluir uma solicitação.
    @Transactional
    public Mensagem concluir(Long id) {

        Mensagem mensagem = buscarObrigatoria(id);

        verificarSituacao(
                mensagem,
                SituacaoMensagem.LIBERADA_SECRETARIA);

        mensagem.setSituacao(SituacaoMensagem.CONCLUIDA);

        return mensagemRepository.save(mensagem);
    }

    // Excluir uma solicitação.
    public void excluir(Long id) {
        mensagemRepository.deleteById(id);
    }

    // Buscar solicitação obrigatoriamente existente.
    private Mensagem buscarObrigatoria(Long id) {

        return mensagemRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Solicitação não encontrada: " + id));
    }

    // Verificar se a solicitação está na situação correta.
    private void verificarSituacao(
            Mensagem mensagem,
            SituacaoMensagem situacaoEsperada) {

        if (mensagem.getSituacao() != situacaoEsperada) {
            throw new IllegalStateException(
                    "Esta operação não pode ser realizada nesta situação.");
        }
    }
}
