package org.sistema.triagem.dto.Records;

import java.time.LocalDateTime;

public record AtendimentoDTO(
        Integer consultaId,
        Integer pacienteId,
        String pacienteNome,
        String pacienteCpf,
        LocalDateTime dataHora,
        String especialidade,
        String planosSaude,
        String motivo,
        String status,
        String laudoTexto,
        boolean laudoFinalizado
) {}

