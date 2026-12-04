package com.duoc.tallermecanico.model;

import java.time.Year;

public abstract class Repuesto {
    private long id;
    private boolean esOriginal;
    private String descripcion;
    private int anioModeloCompatible;
    private double precio;

    public Repuesto(long id, boolean esOriginal, String descripcion,
                    int anioModeloCompatible, double precio) {
        this.setId(id);
        this.setEsOriginal(esOriginal);
        this.setDescripcion(descripcion);
        this.setAnioModeloCompatible(anioModeloCompatible);
        this.setPrecio(precio);
    }

    // Campo calculado: NO se persiste en la BD
    public String getCompatibilidad() {
        return anioModeloCompatible < 2010 ? "Vehículo Antiguo" : "Vehículo Moderno";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID no puede ser negativo.");
        }
        this.id = id;
    }

    public boolean isEsOriginal() {
        return esOriginal;
    }

    public void setEsOriginal(boolean esOriginal) {
        this.esOriginal = esOriginal;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        if (descripcion.trim().length() > 100) {
            throw new IllegalArgumentException("La descripción no puede superar los 100 caracteres.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getAnioModeloCompatible() {
        return anioModeloCompatible;
    }

    public void setAnioModeloCompatible(int anioModeloCompatible) {
        int anioMaximo = Year.now().getValue() + 1;
        if (anioModeloCompatible < 1900 || anioModeloCompatible > anioMaximo) {
            throw new IllegalArgumentException(
                    "El año del modelo compatible debe estar entre 1900 y " + anioMaximo + ".");
        }
        this.anioModeloCompatible = anioModeloCompatible;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (Double.isNaN(precio) || Double.isInfinite(precio) || precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0.");
        }
        this.precio = precio;
    }

    @Override
    public String toString() {
        return "Repuesto{" +
                "id=" + id +
                ", esOriginal=" + esOriginal +
                ", descripcion='" + descripcion + '\'' +
                ", anioModeloCompatible=" + anioModeloCompatible +
                ", precio=" + precio +
                '}';
    }
}
