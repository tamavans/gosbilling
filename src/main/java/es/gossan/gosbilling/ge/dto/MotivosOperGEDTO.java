package es.gossan.gosbilling.ge.dto;

import es.gossan.core.dto.BasicDTO;

/**
 * Motivos realizar baja cliente
 * 
 * @author jmsanchezmartagon
 * 
 */
public class MotivosOperGEDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -1152537020820925484L;

    // id --> COD_MOTIVO NUMBER(10,0) Codigo del motivo
    // name --> TXT_MOTIVO VARCHAR2(100 BYTE) Descripcion del motivo
    private Long codOperacion; // COD_OPERACION NUMBER(10,0) Codigo de la operacion (1-baja, 2-rehabilitacion)
    private Boolean visible;

    /**
     * @return the codOperacion
     */
    public Long getCodOperacion() {
        return codOperacion;
    }

    /**
     * @param codOperacion
     *            the codOperacion to set
     */
    public void setCodOperacion(Long codOperacion) {
        this.codOperacion = codOperacion;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }

}