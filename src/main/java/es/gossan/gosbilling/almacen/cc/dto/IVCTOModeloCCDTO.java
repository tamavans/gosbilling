package es.gossan.gosbilling.almacen.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class IVCTOModeloCCDTO extends BasicDTO {

    /**
     * serial uuid
     */
    private static final long serialVersionUID = -2189773467965130045L;
    // id --> COD_MODELO NUMBER(10,0) NOT NULL
    // name --> ,TXT_MODELO VARCHAR2(300) NOT NULL
    private int numPuertos; // ,NUM_PUERTOS NUMBER(5,0) NOT NULL
    // description --> TXT_DESCRIPCION VARCHAR2(500)

    public IVCTOModeloCCDTO() {
    }

    public IVCTOModeloCCDTO setNameObject(String name) {
        setName(name);
        return this;
    }

    public int getNumPuertos() {
        return numPuertos;
    }

    public void setNumPuertos(int numPuertos) {
        this.numPuertos = numPuertos;
    }
}