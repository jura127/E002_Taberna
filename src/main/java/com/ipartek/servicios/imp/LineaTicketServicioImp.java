package com.ipartek.servicios.imp;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ipartek.modelo.LineaTicket;
import com.ipartek.repositorio.LineaTicketRepositorio;
import com.ipartek.servicios.LineaTicketServicio;

@Service
public class LineaTicketServicioImp implements LineaTicketServicio {

	@Autowired
    private LineaTicketRepositorio lineaTicketRepo;

    @Override
    public List<LineaTicket> obtenerTodos() {
        try {
            return lineaTicketRepo.findAll();
        } catch (Exception e) {
            System.err.println("Error al obtener todas las líneas de ticket: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public LineaTicket obtenerPorId(Integer id) {
        if (id == null) {
            return null;
        }
        try {
            return lineaTicketRepo.findById(id).orElse(null);
        } catch (Exception e) {
            System.err.println("Error al obtener la línea de ticket por id (" + id + "): " + e.getMessage());
            return null;
        }
    }

    @Override
    @Transactional
    public LineaTicket insertar(LineaTicket lineaTicket) {
        if (lineaTicket == null) {
            return null;
        }
        try {
            return lineaTicketRepo.save(lineaTicket);
        } catch (Exception e) {
            System.err.println("Error al insertar la línea de ticket: " + e.getMessage());
            return null;
        }
    }

    @Override
    @Transactional
    public LineaTicket modificar(LineaTicket lineaTicket) {
        if (lineaTicket == null || lineaTicket.getId() == null) {
            return null;
        }
        try {
            if (lineaTicketRepo.existsById(lineaTicket.getId())) {
                return lineaTicketRepo.save(lineaTicket);
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error al modificar la línea de ticket (" + lineaTicket.getId() + "): " + e.getMessage());
            return null;
        }
    }

    @Override
    @Transactional
    public Boolean borrar(Integer id) {
        if (id == null) {
            return false;
        }
        try {
            if (lineaTicketRepo.existsById(id)) {
                lineaTicketRepo.deleteById(id);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error al borrar la línea de ticket (" + id + "): " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<LineaTicket> obtenerPorTicketId(Integer ticketId) {
        if (ticketId == null) {
            return new ArrayList<>();
        }
        try {
            return lineaTicketRepo.findByTicketFK_Id(ticketId);
        } catch (Exception e) {
            System.err.println("Error al obtener líneas del ticket (" + ticketId + "): " + e.getMessage());
            return new ArrayList<>();
        }
    }
}