package org.sistema.triagem.Service;

import lombok.RequiredArgsConstructor;
import org.sistema.triagem.Database.Model.ConsultaEntity;
import org.sistema.triagem.Database.Model.PacienteEntity;
import org.sistema.triagem.Database.Repository.ConsultaRepository;
import org.sistema.triagem.Enums.Status;
import org.sistema.triagem.Exception.NotFoundException;
import org.sistema.triagem.dto.Records.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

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

    public List<ConsultaDetalhadaDTO> listarConsultasDoMedico(String matricula, Status status) {
        List<ConsultaEntity> lista = consultaRepository.buscarTodasDoMedicoPorStatus(matricula, status);
        return lista.stream().map(ConsultaDetalhadaDTO::from).toList();
    }

    public PacienteVinculadoDTO buscarPaciente(String matricula, String cpfPaciente) throws NotFoundException {
        String cpfLimpo = somenteDigitos(cpfPaciente);

        PacienteEntity paciente = consultaRepository
                .buscarPacienteVinculado(matricula, cpfLimpo, Status.CANCELADA)
                .orElseThrow(() -> new NotFoundException("Paciente não encontrado entre os seus pacientes."));

        long total = consultaRepository.contarConsultasDoPaciente(matricula, paciente.getId());

        // Pega todas as consultas finalizadas desse paciente com este médico direto pelo ID e pega a primeira da lista ordenada
        List<ConsultaEntity> todasDoPaciente = consultaRepository.findByPacienteUsuarioCpf(cpfLimpo);
        LocalDateTime ultimoAtendimento = todasDoPaciente.stream()
                .filter(c -> c.getStatus() == Status.FINALIZADA && c.getMedico().getFuncionario().getMatricula().equals(matricula))
                .sorted((c1, c2) -> c2.getDia_hora().compareTo(c1.getDia_hora()))
                .map(ConsultaEntity::getDia_hora)
                .findFirst()
                .orElse(null);

        return new PacienteVinculadoDTO(
                paciente.getId(),
                paciente.getUsuario().getNome(),
                paciente.getUsuario().getCpf(),
                total,
                ultimoAtendimento
        );
    }

    @Transactional(readOnly = true)
    public List<ProximaConsultaDTO> proximasConsultas(String matricula) {
        // Começo do dia no fuso do Brasil, para a consulta de hoje continuar aparecendo
        LocalDateTime inicioDoDia = LocalDate.now(ZoneId.of("America/Sao_Paulo")).atStartOfDay();

        return consultaRepository
                .buscarProximas(matricula, Status.EM_AGUARDO, inicioDoDia, PageRequest.of(0, 2))
                .stream()
                .map(ProximaConsultaDTO::from)
                .toList();
    }

    public HistoricoResumoDTO resumoHistorico(String matricula) {
        long total = consultaRepository.contarAtendimentosRealizados(matricula);
        long pacientes = consultaRepository.contarPacientesAtendidos(matricula);

        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        long mesAtual = consultaRepository.contarAtendimentosNoMes(matricula, hoje.getYear(), hoje.getMonthValue());

        return new HistoricoResumoDTO(total, pacientes, mesAtual);
    }

    public List<ConsultaDetalhadaDTO> buscarHistorico(String matricula, String termo) {
        String termoLimpo = termo == null ? "" : termo.trim();
        List<ConsultaEntity> lista = consultaRepository.buscarHistoricoPorTermo(matricula, termoLimpo);
        return lista.stream().map(ConsultaDetalhadaDTO::from).toList();
    }

    private String somenteDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }
}