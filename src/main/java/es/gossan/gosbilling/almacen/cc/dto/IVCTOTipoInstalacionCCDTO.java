package es.gossan.gosbilling.almacen.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class IVCTOTipoInstalacionCCDTO extends BasicDTO {

    /**
     * serail uid
     */
    private static final long serialVersionUID = -6645494317424275421L;

    public IVCTOTipoInstalacionCCDTO setNameObject(String name) {
        setName(name);
        return this;
    }
}