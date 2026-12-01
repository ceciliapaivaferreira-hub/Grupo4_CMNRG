
package br.com.brilho.portaria.controller;

import br.com.brilho.portaria.model.Professor;
import br.com.brilho.portaria.service.ProfessorService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/professores")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("professores", professorService.listarTodos());
        return "professores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("professor", new Professor());
        return "professores/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Professor professor,
                         RedirectAttributes redirectAttributes) {

        professorService.salvar(professor);

        redirectAttributes.addFlashAttribute(
                "mensagem", "Professor salvo com sucesso!"
        );

        return "redirect:/professores";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        return professorService.buscarPorId(id)
                .map(professor -> {
                    model.addAttribute("professor", professor);
                    return "professores/formulario";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "erro", "Professor não encontrado."
                    );
                    return "redirect:/professores";
                });
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id,
                          RedirectAttributes redirectAttributes) {

        if (professorService.buscarPorId(id).isPresent()) {
            professorService.excluir(id);
            redirectAttributes.addFlashAttribute(
                    "mensagem", "Professor excluído com sucesso!"
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "erro", "Professor não encontrado."
            );
        }

        return "redirect:/professores";
    }
}
