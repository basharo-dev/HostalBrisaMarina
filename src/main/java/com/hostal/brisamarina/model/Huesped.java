package com.hostal.brisamarina.model;

public class Huesped {
    private String documentoIdentidad;
    private String nombreCompleto;
    private String correo;

    public Huesped(String documentoIdentidad, String nombreCompleto, String correo) throws DatosInvalidosException {
        setDocumentoIndentidad(documentoIdentidad);
        setNombreCompleto(nombreCompleto);
        setCorreo(correo);
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public final void setDocumentoIndentidad(String documentoIdentidad) throws DatosInvalidosException {
        if (documentoIdentidad == null || documentoIdentidad.trim().isEmpty()) {
            throw new DatosInvalidosException("El documento de indentidad (RUT o Pasaporte) es obligatorio");
        }
        this.documentoIdentidad = documentoIdentidad.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }
    public final void setNombreCompleto(String nombreCompleto) throws DatosInvalidosException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new DatosInvalidosException("El nombre del huesped es obligatorio");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public final void setCorreo(String correo) throws DatosInvalidosException {
        if (correo == null || correo.trim().isEmpty() || !correo.contains("@")) {
            throw new DatosInvalidosException("Debe ingresar un correo electronico valido");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + documentoIdentidad + ")";
    }
}