package es.gossan.gosbilling.query.ge.dto;

import es.gossan.core.dto.BasicDTO;

public class TipoQueryGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7868878752455175795L;

    // id --> cod_tipo
    // name --> txt_tipo 200

    private Boolean mostrarPV;// inidica que no muestra el proceso de validación utilizado para las querys

    /**
     * @return the mostrarPV
     */
    public Boolean getMostrarPV() {
        return mostrarPV;
    }

    /**
     * @param mostrarPV
     *            the mostrarPV to set
     */
    public void setMostrarPV(Boolean mostrarPV) {
        this.mostrarPV = mostrarPV;
    }

}