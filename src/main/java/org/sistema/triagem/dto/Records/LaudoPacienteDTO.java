package org.sistema.triagem.dto.Records;

import org.sistema.triagem.Database.Model.ConsultaEntity;
import java.time.LocalDateTime;

public record LaudoPacienteDTO(
        Integer id,
        String medicoNome,
        String medicoCrm,
        String especialidade,
        LocalDateTime dataHora,
        String motivo,
        String laudoOuPrescricao
) {
    public static LaudoPacienteDTO from(ConsultaEntity c) {
        String nomeMedico = c.getMedico() != null && c.getMedico().getFuncionario() != null && c.getMedico().getFuncionario().getUsuario() != null
                ? c.getMedico().getFuncionario().getUsuario().getNome() : "Médico";
        String crm = c.getMedico() != null ? c.getMedico().getCrm() : "";
        String esp = c.getEspecialidade() != null ? c.getEspecialidade().name() : "Clínica Geral";

        return new LaudoPacienteDTO(
                c.getId(),
                nomeMedico,
                crm,
                esp,
                c.getDia_hora(),
                c.getMotivo(),
                c.getLaudo() != null ? c.getLaudo() : "Nenhum laudo detalhado registrado pelo médico."
        );
    }
}