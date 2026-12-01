
package br.com.brilho.portaria.service;

import br.com.brilho.portaria.model.Secretaria;
import br.com.brilho.portaria.repository.SecretariaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SecretariaService {

    private final SecretariaRepository secretariaRepository;

    public SecretariaService(SecretariaRepository secretariaRepository) {
        this.secretariaRepository = secretariaRepository;
    }

    public Secretaria salvar(Secretaria secretaria) {
        return secretariaRepository.save(secretaria);
    }

    public List<Secretaria> listarTodos() {
        return secretariaRepository.findAll();
    }

    public Optional<Secretaria> buscarPorId(Long id) {
        return secretariaRepository.findById(id);
    }

    public void excluir(Long id) {
        secretariaRepository.deleteById(id);
    }
}
