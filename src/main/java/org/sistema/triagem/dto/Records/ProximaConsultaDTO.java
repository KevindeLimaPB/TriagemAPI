package org.sistema.triagem.dto.Records;

import org.sistema.triagem.Database.Model.ConsultaEntity;

import java.time.LocalDateTime;

public record ProximaConsultaDTO(
        Integer id,
        Integer pacienteId,
        String pacienteNome,
        LocalDateTime dataHora,
        String especialidade,
        String planosSaude
) {
    public static ProximaConsultaDTO from(ConsultaEntity c) {
        return new ProximaConsultaDTO(
                c.getId(),
                c.getPaciente().getId(),
                c.getPaciente().getUsuario().getNome(),
                c.getDia_hora(),
                c.getEspecialidade() != null ? c.getEspecialidade().name() : null,
                c.getPlanosSaude() != null ? c.getPlanosSaude().name() : null
        );
    }
}