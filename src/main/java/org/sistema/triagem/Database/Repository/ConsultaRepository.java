package org.sistema.triagem.Database.Repository;

import org.sistema.triagem.Database.Model.ConsultaEntity;
import org.sistema.triagem.Database.Model.MedicoEntity;
import org.sistema.triagem.Database.Model.PacienteEntity;
import org.sistema.triagem.Enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ConsultaRepository extends JpaRepository<ConsultaEntity, Integer> {
    @Query("SELECT COUNT(c) > 0 FROM ConsultaEntity c " +
            "WHERE c.medico = :medico AND c.dia_hora = :diaHora AND c.status <> :cancelada")
    boolean existeConflito(@Param("medico") MedicoEntity medico,
                           @Param("diaHora") LocalDateTime diaHora,
                           @Param("cancelada") Status cancelada);

    @Query("SELECT c FROM ConsultaEntity c " +
            "WHERE REPLACE(REPLACE(c.paciente.usuario.cpf, '.', ''), '-', '') = :cpf")
    List<ConsultaEntity> findByPacienteUsuarioCpf(@Param("cpf") String cpf);

    @Query("SELECT COUNT(DISTINCT c.paciente.id) FROM ConsultaEntity c " +
            "WHERE c.medico.funcionario.matricula = :matricula AND c.status <> :cancelada")
    long contarPacientesVinculados(@Param("matricula") String matricula,
                                   @Param("cancelada") Status cancelada);

    @Query("SELECT COUNT(c) FROM ConsultaEntity c " +
            "WHERE c.medico.funcionario.matricula = :matricula AND c.status = :status")
    long contarPorStatus(@Param("matricula") String matricula,
                         @Param("status") Status status);

    @Query("SELECT DISTINCT c.paciente FROM ConsultaEntity c " +
            "WHERE c.medico.funcionario.matricula = :matricula AND c.status <> :cancelada " +
            "AND REPLACE(REPLACE(c.paciente.usuario.cpf, '.', ''), '-', '') = :cpfPaciente")
    Optional<PacienteEntity> buscarPacienteVinculado(@Param("matricula") String matricula,
                                                     @Param("cpfPaciente") String cpfPaciente,
                                                     @Param("cancelada") Status cancelada);

    @Query("SELECT COUNT(c) FROM ConsultaEntity c " +
            "WHERE c.medico.funcionario.matricula = :matricula AND c.paciente.id = :pacienteId")
    long contarConsultasDoPaciente(@Param("matricula") String matricula,
                                   @Param("pacienteId") Integer pacienteId);

    @Query("SELECT c FROM ConsultaEntity c " +
            "WHERE c.medico.funcionario.matricula = :matricula " +
            "AND c.status = :status AND c.dia_hora >= :aPartirDe " +
            "ORDER BY c.dia_hora ASC, c.id ASC")
    List<ConsultaEntity> buscarProximas(@Param("matricula") String matricula,
                                        @Param("status") Status status,
                                        @Param("aPartirDe") LocalDateTime aPartirDe,
                                        Pageable pageable);

    @Query("SELECT c FROM ConsultaEntity c JOIN c.medico m JOIN m.funcionario f WHERE c.id = :id AND f.matricula = :matricula")
    Optional<ConsultaEntity> buscarDoMedico(@Param("id") Integer id, @Param("matricula") String matricula);

    @Query("SELECT c FROM ConsultaEntity c JOIN c.medico m JOIN m.funcionario f JOIN c.paciente p JOIN p.usuario u " +
            "WHERE f.matricula = :matricula AND u.cpf = :cpf AND c.status = 'FINALIZADA' " +
            "ORDER BY c.dia_hora DESC")
    List<ConsultaEntity>buscarUltimoAtendimento(@Param("matricula") String matricula, @Param("cpf") String cpf, Pageable pageable);

    @Query("SELECT c FROM ConsultaEntity c JOIN c.medico m JOIN m.funcionario f " +
            "WHERE f.matricula = :matricula " +
            "AND (:status IS NULL OR c.status = :status) " +
            "ORDER BY c.dia_hora DESC")
    List<ConsultaEntity> buscarTodasDoMedicoPorStatus(@Param("matricula") String matricula,
                                                      @Param("status") Status status);

    // Conta o total de atendimentos finalizados do médico
    @Query("SELECT COUNT(c) FROM ConsultaEntity c JOIN c.medico m JOIN m.funcionario f " +
            "WHERE f.matricula = :matricula AND c.status = 'FINALIZADA'")
    long contarAtendimentosRealizados(@Param("matricula") String matricula);

    // Conta pacientes distintos atendidos
    @Query("SELECT COUNT(DISTINCT c.paciente.id) FROM ConsultaEntity c JOIN c.medico m JOIN m.funcionario f " +
            "WHERE f.matricula = :matricula AND c.status = 'FINALIZADA'")
    long contarPacientesAtendidos(@Param("matricula") String matricula);

    // Conta atendimentos finalizados no mês e ano atuais
    @Query("SELECT COUNT(c) FROM ConsultaEntity c JOIN c.medico m JOIN m.funcionario f " +
            "WHERE f.matricula = :matricula AND c.status = 'FINALIZADA' " +
            "AND YEAR(c.dia_hora) = :ano AND MONTH(c.dia_hora) = :mes")
    long contarAtendimentosNoMes(@Param("matricula") String matricula, @Param("ano") int ano, @Param("mes") int mes);

    // Busca histórico por nome do paciente ou CPF
    @Query("SELECT c FROM ConsultaEntity c JOIN c.medico m JOIN m.funcionario f JOIN c.paciente p JOIN p.usuario u " +
            "WHERE f.matricula = :matricula AND c.status = 'FINALIZADA' " +
            "AND (LOWER(u.nome) LIKE LOWER(CONCAT('%', :termo, '%')) " +
            "     OR REPLACE(REPLACE(REPLACE(u.cpf, '.', ''), '-', ''), ' ', '') LIKE LOWER(CONCAT('%', REPLACE(REPLACE(REPLACE(:termo, '.', ''), '-', ''), ' ', ''), '%'))) " +
            "ORDER BY c.dia_hora DESC")
    List<ConsultaEntity> buscarHistoricoPorTermo(@Param("matricula") String matricula, @Param("termo") String termo);

    @Query("SELECT c FROM ConsultaEntity c JOIN c.paciente p JOIN p.usuario u " +
            "WHERE REPLACE(REPLACE(REPLACE(u.cpf, '.', ''), '-', ''), ' ', '') = REPLACE(REPLACE(REPLACE(:cpf, '.', ''), '-', ''), ' ', '') " +
            "AND c.status = 'FINALIZADA' " +
            "ORDER BY c.dia_hora DESC")
    List<ConsultaEntity> buscarConsultasFinalizadasPorCpfPaciente(@Param("cpf") String cpf);

    @Query("SELECT c FROM ConsultaEntity c WHERE c.status = 'FINALIZADA' ORDER BY c.dia_hora DESC")
    List<ConsultaEntity> buscarTodasFinalizadasParaTeste();
}
