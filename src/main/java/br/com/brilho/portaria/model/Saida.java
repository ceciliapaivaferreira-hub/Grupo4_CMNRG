
package br.com.brilho.portaria.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "saidas",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"mensagem_id", "aluno_id"}
                )
        }
)
public class Saida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mensagem_id")
    private Mensagem mensagem;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id")
    private Aluno aluno;

    @Enumerated(EnumType.STRING)
    private SituacaoSaida situacao;

    private LocalDateTime dataSaida;

    @ManyToOne
    @JoinColumn(name = "portaria_id")
    private Portaria responsavel;

    public Saida() {
        this.situacao = SituacaoSaida.AGUARDANDO_SAIDA;
    }

    public Long getId() {
        return id;
    }

    public Mensagem getMensagem() {
        return mensagem;
    }

    public void setMensagem(Mensagem mensagem) {
        this.mensagem = mensagem;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        this.aluno = aluno;
    }

    public SituacaoSaida getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoSaida situacao) {
        this.situacao = situacao;
    }

    public LocalDateTime getDataSaida() {
        return dataSaida;
    }

    public void setDataSaida(LocalDateTime dataSaida) {
        this.dataSaida = dataSaida;
    }

    public Portaria getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(Portaria responsavel) {
        this.responsavel = responsavel;
    }
}
