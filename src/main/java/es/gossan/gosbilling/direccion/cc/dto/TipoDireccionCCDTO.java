package es.gossan.gosbilling.direccion.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class TipoDireccionCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1434665002708932170L;

    public TipoDireccionCCDTO() {
    }

    public TipoDireccionCCDTO(Long id, String name) {
        setId(id);
        setName(name);
    }
}