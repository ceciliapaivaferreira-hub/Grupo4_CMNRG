
package br.com.brilho.portaria.controller;

import br.com.brilho.portaria.model.Turma;
import br.com.brilho.portaria.service.TurmaService;
import br.com.brilho.portaria.service.ProfessorService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/turmas")
public class TurmaController {

    private final TurmaService turmaService;
    private final ProfessorService professorService;

    public TurmaController(TurmaService turmaService,
                           ProfessorService professorService) {
        this.turmaService = turmaService;
        this.professorService = professorService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("turmas", turmaService.listarTodos());
        return "turmas/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("turma", new Turma());
        model.addAttribute("professores", professorService.listarTodos());
        return "turmas/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Turma turma,
                         @RequestParam(required = false) Long professorId,
                         RedirectAttributes redirectAttributes) {

        if (professorId != null) {
            var professor = professorService.buscarPorId(professorId);

            if (professor.isEmpty()) {
                redirectAttributes.addFlashAttribute(
                        "erro", "Professor não encontrado."
                );
                return "redirect:/turmas";
            }

            turma.setProfessor(professor.get());
        } else {
            turma.setProfessor(null);
        }

        turmaService.salvar(turma);

        redirectAttributes.addFlashAttribute(
                "mensagem", "Turma salva com sucesso!"
        );

        return "redirect:/turmas";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        return turmaService.buscarPorId(id)
                .map(turma -> {
                    model.addAttribute("turma", turma);
                    model.addAttribute("professores", professorService.listarTodos());
                    return "turmas/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "erro", "Turma não encontrada."
                    );
                    return "redirect:/turmas";
                });
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id,
                          RedirectAttributes redirectAttributes) {

        if (turmaService.buscarPorId(id).isPresent()) {
            turmaService.excluir(id);
            redirectAttributes.addFlashAttribute(
                    "mensagem", "Turma excluída com sucesso!"
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "erro", "Turma não encontrada."
            );
        }

        return "redirect:/turmas";
    }
}
