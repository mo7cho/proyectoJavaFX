package com.duoc.tallermecanico.repository;

import com.duoc.tallermecanico.dao.RepuestoDaoException;
import com.duoc.tallermecanico.model.Repuesto;

import java.util.List;

public interface RepuestoRepository {
    List<Repuesto> obtenerRepuestos() throws RepuestoDaoException;
    Repuesto obtenerRepuestoPorId(Long id) throws RepuestoDaoException;
    void crearRepuesto(Repuesto repuesto) throws RepuestoDaoException;
    void actualizarRepuesto(Long id, Repuesto repuesto) throws RepuestoDaoException;
    void eliminarRepuestoPorId(Long id) throws RepuestoDaoException;
}