package org.sistema.triagem.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sistema.triagem.Database.Model.ConsultaEntity;
import org.sistema.triagem.Database.Model.PacienteEntity;
import org.sistema.triagem.Database.Repository.ConsultaRepository;
import org.sistema.triagem.Database.Repository.PacienteRepository;
import org.sistema.triagem.Service.PacienteService;
import org.sistema.triagem.dto.PacienteDTO;
import org.sistema.triagem.dto.Records.LaudoPacienteDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/pac")
public class PacienteController {

    private final PacienteService pacienteService;
    private final PacienteRepository pacienteRepository;
    private final ConsultaRepository consultaRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PacienteEntity save(@RequestBody @Valid PacienteDTO pacienteDTO) throws Exception {
        return pacienteService.save(pacienteDTO);
    }

    @GetMapping("/buscar-por-cpf/{cpf}")
    public ResponseEntity<Integer> buscarIdPorCpf(@PathVariable String cpf) {
        return pacienteRepository.findByUsuarioCpf(cpf)
                .map(paciente -> ResponseEntity.ok(paciente.getId()))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/laudos")
    public List<LaudoPacienteDTO> listarLaudosPaciente(Authentication authentication) {
        String cpf = matriculaLogada(authentication); // Ou o método que extrai o CPF/Username do token do paciente
        List<ConsultaEntity> lista = consultaRepository.buscarConsultasFinalizadasPorCpfPaciente(cpf);
        return lista.stream().map(LaudoPacienteDTO::from).toList();
    }

    private String matriculaLogada(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new RuntimeException("Usuário não autenticado.");
        }
        return authentication.getName().replaceAll("\\D", "");
    }
}
