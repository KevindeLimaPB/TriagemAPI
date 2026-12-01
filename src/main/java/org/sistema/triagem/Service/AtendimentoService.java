package org.sistema.triagem.Service;

import lombok.RequiredArgsConstructor;
import org.sistema.triagem.Database.Model.ConsultaEntity;
import org.sistema.triagem.Database.Model.PacienteEntity;
import org.sistema.triagem.Database.Repository.ConsultaRepository;
import org.sistema.triagem.Enums.Status;
import org.sistema.triagem.Exception.NotFoundException;
import org.sistema.triagem.dto.Records.AtendimentoDTO;
import org.sistema.triagem.dto.Records.SalvarLaudoDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class AtendimentoService {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    private final ConsultaRepository consultaRepository;

    @Transactional(readOnly = true)
    public AtendimentoDTO buscar(Integer consultaId, String matricula) throws NotFoundException {
        return montar(consultaDoMedico(consultaId, matricula));
    }

    @Transactional
    public AtendimentoDTO salvarLaudo(Integer consultaId, String matricula, SalvarLaudoDTO dto)
            throws NotFoundException {

        ConsultaEntity consulta = consultaDoMedico(consultaId, matricula);

        if (consulta.getStatus() == Status.CANCELADA) {
            throw new IllegalStateException("Esta consulta foi cancelada.");
        }
        if (consulta.getStatus() == Status.FINALIZADA) {
            throw new IllegalStateException("Este atendimento já foi finalizado.");
        }

        String texto = dto.texto().trim();
        if (dto.finalizar() && texto.isEmpty()) {
            throw new IllegalArgumentException("Escreva o laudo antes de finalizar o atendimento.");
        }

        consulta.setLaudo(texto);
        if (dto.finalizar()) {
            consulta.setLaudoFinalizadoEm(LocalDateTime.now(FUSO));
            consulta.setStatus(Status.FINALIZADA);
        }

        return montar(consultaRepository.save(consulta));
    }

    private ConsultaEntity consultaDoMedico(Integer id, String matricula) throws NotFoundException {
        return consultaRepository.buscarDoMedico(id, matricula)
                .orElseThrow(() -> new NotFoundException("Consulta não encontrada para este médico."));
    }

    private AtendimentoDTO montar(ConsultaEntity c) {
        PacienteEntity p = c.getPaciente();
        return new AtendimentoDTO(
                c.getId(),
                p.getId(),
                p.getUsuario().getNome(),
                p.getUsuario().getCpf(),
                c.getDia_hora(),
                c.getEspecialidade() != null ? c.getEspecialidade().name() : null,
                c.getPlanosSaude() != null ? c.getPlanosSaude().name() : null,
                c.getMotivo(),
                c.getStatus() != null ? c.getStatus().name() : null,
                c.getLaudo() != null ? c.getLaudo() : "",
                c.getStatus() == Status.FINALIZADA
        );
    }
}