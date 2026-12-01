
package br.com.brilho.portaria.controller;

import br.com.brilho.portaria.model.Aluno;
import br.com.brilho.portaria.model.Mensagem;
import br.com.brilho.portaria.model.TipoMensagem;
import br.com.brilho.portaria.model.Turma;
import br.com.brilho.portaria.service.MensagemService;
import br.com.brilho.portaria.service.AlunoService;
import br.com.brilho.portaria.service.ProfessorService;
import br.com.brilho.portaria.service.TurmaService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/mensagens")
public class MensagemController {

    private final MensagemService mensagemService;
    private final AlunoService alunoService;
    private final ProfessorService professorService;
    private final TurmaService turmaService;

    public MensagemController(
            MensagemService mensagemService,
            AlunoService alunoService,
            ProfessorService professorService,
            TurmaService turmaService) {

        this.mensagemService = mensagemService;
        this.alunoService = alunoService;
        this.professorService = professorService;
        this.turmaService = turmaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("mensagens", mensagemService.listarTodas());
        return "mensagens/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("mensagem", new Mensagem());
        model.addAttribute("professores", professorService.listarTodos());
        model.addAttribute("turmas", turmaService.listarTodos());
        return "mensagens/formulario";
    }

    // Busca somente os alunos da turma escolhida.
    @GetMapping("/turma/{turmaId}/alunos")
    @ResponseBody
    public List<Map<String, Object>> listarAlunosDaTurma(
            @PathVariable Long turmaId) {

        return alunoService.listarPorTurma(turmaId)
                .stream()
                .map(aluno -> Map.<String, Object>of(
                        "id", aluno.getId(),
                        "nome", aluno.getNome(),
                        "matricula", aluno.getMatricula()
                ))
                .toList();
    }

    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute Mensagem mensagem,
            @RequestParam Long turmaId,
            @RequestParam(required = false) Boolean turmaInteira,
            @RequestParam(required = false) List<Long> alunosIds,
            @RequestParam(required = false) Long professorId,
            RedirectAttributes redirectAttributes) {

        var turmaEncontrada = turmaService.buscarPorId(turmaId);

        if (turmaEncontrada.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "erro", "Selecione uma turma válida.");
            return "redirect:/mensagens/nova";
        }

        Turma turma = turmaEncontrada.get();
        mensagem.setTurma(turma);
        mensagem.getAlunos().clear();

        List<Aluno> alunosDaTurma = alunoService.listarPorTurma(turmaId);

        if (Boolean.TRUE.equals(turmaInteira)) {

            if (alunosDaTurma.isEmpty()) {
                redirectAttributes.addFlashAttribute(
                        "erro", "Esta turma não possui alunos cadastrados.");
                return "redirect:/mensagens/nova";
            }

            mensagem.getAlunos().addAll(alunosDaTurma);

        } else {

            if (alunosIds == null || alunosIds.isEmpty()) {
                redirectAttributes.addFlashAttribute(
                        "erro", "Selecione pelo menos um aluno.");
                return "redirect:/mensagens/nova";
            }

            for (Long alunoId : alunosIds) {
                Aluno aluno = alunosDaTurma.stream()
                        .filter(a -> a.getId().equals(alunoId))
                        .findFirst()
                        .orElse(null);

                if (aluno == null) {
                    redirectAttributes.addFlashAttribute(
                            "erro", "Um dos alunos selecionados não pertence à turma informada.");
                    return "redirect:/mensagens/nova";
                }

                mensagem.getAlunos().add(aluno);
            }
        }

        if (mensagem.getTipo() == TipoMensagem.SAIDA_ANTECIPADA_TURMA) {

            if (professorId == null) {
                redirectAttributes.addFlashAttribute(
                        "erro", "Selecione o professor responsável.");
                return "redirect:/mensagens/nova";
            }

            var professor = professorService.buscarPorId(professorId);

            if (professor.isEmpty()) {
                redirectAttributes.addFlashAttribute(
                        "erro", "Professor não encontrado.");
                return "redirect:/mensagens/nova";
            }

            mensagem.setProfessor(professor.get());

        } else if (mensagem.getTipo() == TipoMensagem.LIBERACAO_EXTRAORDINARIA) {

            mensagem.setProfessor(null);

        } else {
            redirectAttributes.addFlashAttribute(
                    "erro", "Selecione um tipo de saída válido.");
            return "redirect:/mensagens/nova";
        }

        mensagemService.criar(mensagem);

        redirectAttributes.addFlashAttribute(
                "mensagem", "Solicitação criada com sucesso!");

        return "redirect:/mensagens";
    }

    @GetMapping("/detalhes/{id}")
    public String detalhes(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        return mensagemService.buscarPorId(id)
                .map(mensagem -> {
                    model.addAttribute("mensagem", mensagem);
                    return "mensagens/detalhes";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "erro", "Solicitação não encontrada.");
                    return "redirect:/mensagens";
                });
    }
}
