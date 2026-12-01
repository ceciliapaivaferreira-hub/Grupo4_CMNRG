
package br.com.brilho.portaria.service;

import br.com.brilho.portaria.model.Portaria;
import br.com.brilho.portaria.repository.PortariaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PortariaService {

    private final PortariaRepository portariaRepository;

    public PortariaService(PortariaRepository portariaRepository) {
        this.portariaRepository = portariaRepository;
    }

    public Portaria salvar(Portaria portaria) {
        return portariaRepository.save(portaria);
    }

    public List<Portaria> listarTodos() {
        return portariaRepository.findAll();
    }

    public Optional<Portaria> buscarPorId(Long id) {
        return portariaRepository.findById(id);
    }

    public void excluir(Long id) {
        portariaRepository.deleteById(id);
    }
}
