package org.sistema.triagem.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sistema.triagem.Database.Model.FuncionarioEntity;
import org.sistema.triagem.Enums.Status;
import org.sistema.triagem.Exception.NotFoundException;
import org.sistema.triagem.Service.AtendimentoService;
import org.sistema.triagem.Service.MedicoPainelService;
import org.sistema.triagem.dto.Records.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/med/painel")
@RequiredArgsConstructor
public class MedicoPainelController {

    private final MedicoPainelService medicoPainelService;
    private final AtendimentoService atendimentoService;

    @GetMapping("/resumo")
    public ResumoMedicoDTO resumo(Authentication authentication) {
        return medicoPainelService.resumo(matriculaLogada(authentication));
    }

    @GetMapping("/consultas")
    public List<ConsultaDetalhadaDTO> listarConsultas(
            @RequestParam(required = false) Status status,
            Authentication authentication) {
        return medicoPainelService.listarConsultasDoMedico(matriculaLogada(authentication), status);
    }

    @GetMapping("/pacientes/{cpf}")
    public PacienteVinculadoDTO buscarPaciente(@PathVariable String cpf,
                                               Authentication authentication) throws NotFoundException {
        return medicoPainelService.buscarPaciente(matriculaLogada(authentication), cpf);
    }

    @GetMapping("/proximas")
    public List<ProximaConsultaDTO> proximas(Authentication authentication) {
        return medicoPainelService.proximasConsultas(matriculaLogada(authentication));
    }

    @GetMapping("/consultas/{id}")
    public AtendimentoDTO atendimento(@PathVariable Integer id,
                                      Authentication authentication) throws NotFoundException {
        return atendimentoService.buscar(id, matriculaLogada(authentication));
    }

    @PutMapping("/consultas/{id}/laudo")
    public AtendimentoDTO salvarLaudo(@PathVariable Integer id,
                                      @RequestBody @Valid SalvarLaudoDTO dto,
                                      Authentication authentication) throws NotFoundException {
        return atendimentoService.salvarLaudo(id, matriculaLogada(authentication), dto);
    }

    private String matriculaLogada(Authentication authentication) {
        if (authentication == null) {
            return "";
        }
        if (authentication.getPrincipal() instanceof FuncionarioEntity funcionario) {
            return funcionario.getMatricula();
        }
        return authentication.getName();
    }

    @GetMapping("/historico/resumo")
    public HistoricoResumoDTO resumoHistorico(Authentication authentication) {
        return medicoPainelService.resumoHistorico(matriculaLogada(authentication));
    }

    @GetMapping("/historico")
    public List<ConsultaDetalhadaDTO> buscarHistorico(
            @RequestParam(required = false, defaultValue = "") String termo,
            Authentication authentication) {
        return medicoPainelService.buscarHistorico(matriculaLogada(authentication), termo);
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, Object>> tratarRegraDeNegocio(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("response", e.getMessage(), "status", 400));
    }
}