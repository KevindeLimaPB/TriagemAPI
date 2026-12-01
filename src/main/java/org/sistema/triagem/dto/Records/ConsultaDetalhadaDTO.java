package org.sistema.triagem.dto.Records;

import org.sistema.triagem.Database.Model.ConsultaEntity;
import org.sistema.triagem.Enums.Status;
import java.time.LocalDateTime;

public record ConsultaDetalhadaDTO(
        Integer id,
        String pacienteNome,
        String pacienteCpf,
        LocalDateTime dataHora,
        Status status,
        String especialidade,
        String planosSaude,
        String motivo
) {
    public static ConsultaDetalhadaDTO from(ConsultaEntity c) {
        return new ConsultaDetalhadaDTO(
                c.getId(),
                c.getPaciente() != null && c.getPaciente().getUsuario() != null ? c.getPaciente().getUsuario().getNome() : "Desconhecido",
                c.getPaciente() != null && c.getPaciente().getUsuario() != null ? c.getPaciente().getUsuario().getCpf() : "",
                c.getDia_hora(),
                c.getStatus(),
                c.getEspecialidade() != null ? c.getEspecialidade().name() : null,
                c.getPlanosSaude() != null ? c.getPlanosSaude().name() : null,
                c.getMotivo()
        );
    }
}