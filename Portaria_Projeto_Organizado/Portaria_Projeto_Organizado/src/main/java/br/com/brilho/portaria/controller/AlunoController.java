
package br.com.brilho.portaria.controller;

import br.com.brilho.portaria.model.Aluno;
import br.com.brilho.portaria.service.AlunoService;
import br.com.brilho.portaria.service.TurmaService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/alunos")
public class AlunoController {

    private final AlunoService alunoService;
    private final TurmaService turmaService;

    public AlunoController(
            AlunoService alunoService,
            TurmaService turmaService) {

        this.alunoService = alunoService;
        this.turmaService = turmaService;
    }

    // Listar alunos
    @GetMapping
    public String listar(Model model) {

        model.addAttribute("alunos", alunoService.listarTodos());

        return "alunos/lista";
    }

    // Abrir formulário de cadastro
    @GetMapping("/novo")
    public String novo(Model model) {

        model.addAttribute("aluno", new Aluno());
        model.addAttribute("turmas", turmaService.listarTodos());

        return "alunos/formulario";
    }

    // Salvar aluno
    @PostMapping("/salvar")
    public String salvar(
            @ModelAttribute Aluno aluno,
            @RequestParam(required = false) Long turmaId,
            RedirectAttributes redirectAttributes) {

        if (turmaId != null) {
            turmaService.buscarPorId(turmaId)
                    .ifPresent(aluno::setTurma);
        } else {
            aluno.setTurma(null);
        }

        alunoService.salvar(aluno);

        redirectAttributes.addFlashAttribute(
                "mensagem", "Aluno salvo com sucesso!"
        );

        return "redirect:/alunos";
    }

    // Abrir formulário de edição
    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        return alunoService.buscarPorId(id)
                .map(aluno -> {
                    model.addAttribute("aluno", aluno);
                    model.addAttribute("turmas", turmaService.listarTodos());

                    return "alunos/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "erro", "Aluno não encontrado."
                    );

                    return "redirect:/alunos";
                });
    }

    // Excluir aluno
    @PostMapping("/excluir/{id}")
    public String excluir(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (alunoService.buscarPorId(id).isPresent()) {
            alunoService.excluir(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Aluno excluído com sucesso!"
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "erro", "Aluno não encontrado."
            );
        }

        return "redirect:/alunos";
    }
}
