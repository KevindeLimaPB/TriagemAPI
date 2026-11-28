package org.sistema.triagem.Controller;

import lombok.RequiredArgsConstructor;
import org.sistema.triagem.Database.Model.FuncionarioEntity;
import org.sistema.triagem.Exception.NotFoundException;
import org.sistema.triagem.Service.MedicoPainelService;
import org.sistema.triagem.dto.Records.PacienteVinculadoDTO;
import org.sistema.triagem.dto.Records.ProximaConsultaDTO;
import org.sistema.triagem.dto.Records.ResumoMedicoDTO;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/med/painel")
@RequiredArgsConstructor
public class MedicoPainelController {

    private final MedicoPainelService medicoPainelService;

    @GetMapping("/resumo")
    public ResumoMedicoDTO resumo(Authentication authentication) {
        return medicoPainelService.resumo(matriculaLogada(authentication));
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


    private String matriculaLogada(Authentication authentication) {
        if (authentication.getPrincipal() instanceof FuncionarioEntity funcionario) {
            return funcionario.getMatricula();
        }
        return authentication.getName();
    }
}