package com.duoc.tallermecanico.repository;

import com.duoc.tallermecanico.dao.RepuestoDao;
import com.duoc.tallermecanico.dao.RepuestoDaoException;
import com.duoc.tallermecanico.dao.RepuestoDaoImpl;
import com.duoc.tallermecanico.model.Repuesto;

import java.util.List;

public class RepuestoRepositoryImpl implements RepuestoRepository {
    private final RepuestoDao dao;

    public RepuestoRepositoryImpl() {
        this.dao = new RepuestoDaoImpl();
    }

    @Override
    public List<Repuesto> obtenerRepuestos() throws RepuestoDaoException {
        return this.dao.obtenerRepuestos();
    }

    @Override
    public Repuesto obtenerRepuestoPorId(Long id) throws RepuestoDaoException {
        return this.dao.obtenerRepuestoPorId(id);
    }

    @Override
    public void crearRepuesto(Repuesto repuesto) throws RepuestoDaoException {
        this.dao.crearRepuesto(repuesto);
    }

    @Override
    public void actualizarRepuesto(Long id, Repuesto repuesto) throws RepuestoDaoException {
        this.dao.actualizarRepuesto(id, repuesto);
    }

    @Override
    public void eliminarRepuestoPorId(Long id) throws RepuestoDaoException {
        this.dao.eliminarRepuestoPorId(id);
    }
}
