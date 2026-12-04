package com.duoc.tallermecanico.dao;

import com.duoc.tallermecanico.model.Repuesto;

import java.util.List;

public interface RepuestoDao {
    List<Repuesto> obtenerRepuestos() throws RepuestoDaoException;
    Repuesto obtenerRepuestoPorId(Long id) throws RepuestoDaoException;
    void crearRepuesto(Repuesto repuesto) throws RepuestoDaoException;
    void actualizarRepuesto(Long id, Repuesto repuesto) throws RepuestoDaoException;
    void eliminarRepuestoPorId(Long id) throws RepuestoDaoException;
}