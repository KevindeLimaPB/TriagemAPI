package org.sistema.triagem.dto.Records;

import java.time.LocalDateTime;

public record PacienteVinculadoDTO(
        Integer id,
        String nome,
        String cpf,
        long totalConsultas,
        LocalDateTime ultimoAtendimento
) {}