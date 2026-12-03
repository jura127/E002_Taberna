package com.ipartek.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ipartek.modelo.LineaTicket;
import java.util.List;


@Repository
public interface LineaTicketRepositorio extends JpaRepository<LineaTicket, Integer>{

	List<LineaTicket> findByTicketFK_Id(Integer ticketId);
	boolean existsByProductoFK_Id(Integer productoId);
}
