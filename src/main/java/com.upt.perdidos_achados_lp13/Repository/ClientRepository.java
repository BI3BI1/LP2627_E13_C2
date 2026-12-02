package com.upt.perdidos_achados_lp13.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.perdidos_achados_lp13.Entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
