package com.duoc.tallermecanico.model;

import java.util.List;

public class Neumatico extends Repuesto {
    public static final List<String> RODADOS = List.of("Aro 14", "Aro 15", "Aro 16");

    private boolean esRadial;
    private String rodado;

    public Neumatico(long id, boolean esOriginal, String descripcion, int anioModeloCompatible,
                     double precio, boolean esRadial, String rodado) {
        super(id, esOriginal, descripcion, anioModeloCompatible, precio);
        this.setEsRadial(esRadial);
        this.setRodado(rodado);
    }

    public boolean isEsRadial() {
        return esRadial;
    }

    public void setEsRadial(boolean esRadial) {
        this.esRadial = esRadial;
    }

    public String getRodado() {
        return rodado;
    }

    public void setRodado(String rodado) {
        if (rodado == null || !RODADOS.contains(rodado)) {
            throw new IllegalArgumentException("Rodado inválido. Opciones: " + RODADOS);
        }
        this.rodado = rodado;
    }

    @Override
    public String toString() {
        return "Neumatico{" +
                "esRadial=" + esRadial +
                ", rodado='" + rodado + '\'' +
                "} " + super.toString();
    }
}