
package br.com.brilho.portaria.controller;

import br.com.brilho.portaria.model.SituacaoMensagem;
import br.com.brilho.portaria.service.MensagemService;
import br.com.brilho.portaria.service.SaidaService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class FluxoController {

    private final MensagemService mensagemService;
    private final SaidaService saidaService;

    public FluxoController(
            MensagemService mensagemService,
            SaidaService saidaService) {
        this.mensagemService = mensagemService;
        this.saidaService = saidaService;
    }

    // PROFESSOR: visualizar solicitações pendentes
    @GetMapping("/professor/solicitacoes")
    public String solicitacoesProfessor(Model model) {
        model.addAttribute("mensagens",
                mensagemService.listarPorSituacao(
                        SituacaoMensagem.AGUARDANDO_PROFESSOR));

        return "professor/solicitacoes";
    }

    // PROFESSOR: aprovar solicitação
    @PostMapping("/professor/aprovar/{id}")
    public String aprovar(
            @PathVariable Long id,
            @RequestParam String resposta,
            RedirectAttributes redirectAttributes) {

        try {
            mensagemService.aprovar(id, resposta);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Solicitação aprovada com sucesso!");

        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/professor/solicitacoes";
    }

    // PROFESSOR: recusar solicitação
    @PostMapping("/professor/recusar/{id}")
    public String recusar(
            @PathVariable Long id,
            @RequestParam String resposta,
            RedirectAttributes redirectAttributes) {

        try {
            mensagemService.recusar(id, resposta);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Solicitação recusada.");

        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/professor/solicitacoes";
    }

    // SECRETARIA: visualizar solicitações aprovadas
    @GetMapping("/secretaria/solicitacoes")
    public String solicitacoesSecretaria(Model model) {
        model.addAttribute("mensagens",
                mensagemService.listarPorSituacao(
                        SituacaoMensagem.APROVADA_PROFESSOR));

        return "secretaria/solicitacoes";
    }

    // SECRETARIA: liberar saída
    @PostMapping("/secretaria/liberar/{id}")
    public String liberar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            mensagemService.liberar(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Saída liberada com sucesso!");

        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/secretaria/solicitacoes";
    }

    // PORTARIA: visualizar alunos que aguardam saída
    @GetMapping("/portaria/saidas")
    public String saidasPortaria(Model model) {

        model.addAttribute("saidas", saidaService.listarPendentes());

        return "portaria/saidas";
    }

    // PORTARIA: consultar histórico de saídas
    @GetMapping("/portaria/historico")
    public String historicoSaidas(Model model) {

        model.addAttribute(
                "saidas",
                saidaService.listarRealizadas()
        );

        return "portaria/historico";
    }


    // PORTARIA: registrar saída individual
    @PostMapping("/portaria/registrar-saida/{id}")
    public String registrarSaida(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            saidaService.registrarSaida(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Saída do aluno registrada com sucesso!");

        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/portaria/saidas";
    }
}
