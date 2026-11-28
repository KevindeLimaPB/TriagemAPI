package org.sistema.triagem.Service;

import lombok.RequiredArgsConstructor;
import org.sistema.triagem.Database.Model.PacienteEntity;
import org.sistema.triagem.Database.Repository.ConsultaRepository;
import org.sistema.triagem.Enums.Status;
import org.sistema.triagem.Exception.NotFoundException;
import org.sistema.triagem.dto.Records.PacienteVinculadoDTO;
import org.sistema.triagem.dto.Records.ResumoMedicoDTO;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class MedicoPainelService {

    private final ConsultaRepository consultaRepository;

    public ResumoMedicoDTO resumo(String matricula) {
        long pacientes = consultaRepository.contarPacientesVinculados(matricula, Status.CANCELADA);
        long agendadas = consultaRepository.contarPorStatus(matricula, Status.EM_AGUARDO);
        long realizadas = consultaRepository.contarPorStatus(matricula, Status.FINALIZADA);

        return new ResumoMedicoDTO(pacientes, agendadas, realizadas);
    }

    public PacienteVinculadoDTO buscarPaciente(String matricula, String cpfPaciente) throws NotFoundException {
        PacienteEntity paciente = consultaRepository
                .buscarPacienteVinculado(matricula, somenteDigitos(cpfPaciente), Status.CANCELADA)
                .orElseThrow(() -> new NotFoundException("Paciente não encontrado entre os seus pacientes."));

        long total = consultaRepository.contarConsultasDoPaciente(matricula, paciente.getId());

        return new PacienteVinculadoDTO(
                paciente.getId(),
                paciente.getUsuario().getNome(),
                paciente.getUsuario().getCpf(),
                total
        );
    }

    private String somenteDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }

}
