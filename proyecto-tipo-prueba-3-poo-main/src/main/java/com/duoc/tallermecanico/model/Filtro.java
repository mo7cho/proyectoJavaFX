package com.duoc.tallermecanico.model;

import java.util.List;

public class Filtro extends Repuesto {
    public static final List<String> TIPOS_FILTRO = List.of("Aceite", "Aire", "Combustible");

    private boolean esReutilizable;
    private String tipoFiltro;

    public Filtro(long id, boolean esOriginal, String descripcion, int anioModeloCompatible,
                  double precio, boolean esReutilizable, String tipoFiltro) {
        super(id, esOriginal, descripcion, anioModeloCompatible, precio);
        this.setEsReutilizable(esReutilizable);
        this.setTipoFiltro(tipoFiltro);
    }

    public boolean isEsReutilizable() {
        return esReutilizable;
    }

    public void setEsReutilizable(boolean esReutilizable) {
        this.esReutilizable = esReutilizable;
    }

    public String getTipoFiltro() {
        return tipoFiltro;
    }

    public void setTipoFiltro(String tipoFiltro) {
        if (tipoFiltro == null || !TIPOS_FILTRO.contains(tipoFiltro)) {
            throw new IllegalArgumentException("Tipo de filtro inválido. Opciones: " + TIPOS_FILTRO);
        }
        this.tipoFiltro = tipoFiltro;
    }

    @Override
    public String toString() {
        return "Filtro{" +
                "esReutilizable=" + esReutilizable +
                ", tipoFiltro='" + tipoFiltro + '\'' +
                "} " + super.toString();
    }
}