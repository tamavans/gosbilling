package es.gossan.gosbilling.cajas.co.dto;

import es.gossan.core.dto.BasicDTO;

public class ConceptosCajaCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 9044115937940054799L;

    // id --> COD_CONCEPTO NUMBER(10,0)
    // name --> TXT_NOMBRE VARCHAR2(100 BYTE)
    // descrip --> TXT_DESCRIPCION VARCHAR2(500 BYTE)
    private Long indDefecto; // IND_DEFECTO NUMBER(3,0)

    public ConceptosCajaCODTO() {
    }

    public ConceptosCajaCODTO(Long id) {
        setId(id);
    }

    /**
     * @return the indDefecto
     */
    public Long getIndDefecto() {
        return indDefecto;
    }

    /**
     * @param indDefecto
     *            the indDefecto to set
     */
    public void setIndDefecto(Long indDefecto) {
        this.indDefecto = indDefecto;
    }

}