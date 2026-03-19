package com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.repository;

import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.MovementEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JpaMovementRepository extends JpaRepository<MovementEntity, Long> {

    boolean existsByCodeOperation(String codeOperation);

    @Query("SELECT m FROM MovementEntity m WHERE m.cuenta.numeroCuenta = :numeroCuenta AND m.fecha BETWEEN :start AND :end")
    List<MovementEntity> findByCuentaAndFechaBetween(
            @Param("numeroCuenta") String numeroCuenta,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT m FROM MovementEntity m WHERE m.cuenta.clienteId = :clienteId AND m.fecha BETWEEN :start AND :end ORDER BY m.fecha DESC")
    Page<MovementEntity> findReportByClienteId(
            @Param("clienteId") Long clienteId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable);
}
