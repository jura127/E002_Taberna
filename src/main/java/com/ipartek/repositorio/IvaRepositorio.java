package com.ipartek.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ipartek.modelo.Iva;

@Repository
public interface IvaRepositorio extends JpaRepository<Iva, Integer>{

}
