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
    private MotivosOperEnum operacion;
    private Boolean visible;

    public MotivosOperGEDTO() {

    }

    public MotivosOperGEDTO(Long id) {
        setId(id);
    }

    public Long getCodOperacion() {
        if (operacion != null) {
            return operacion.getValor();
        } else {
            return null;
        }
    }

    public void setCodOperacion(Long codOperacion) {
        if (codOperacion != null) {
            this.operacion = MotivosOperEnum.fromValue(codOperacion);
        } else {
            this.operacion = null;
        }
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }

    public MotivosOperEnum getOperacion() {
        return operacion;
    }

    public void setOperacion(MotivosOperEnum operacion) {
        this.operacion = operacion;
    }

    public Integer getIndVisible() {
        if (visible == null) {
            return null;
        } else if (visible.equals(Boolean.TRUE)) {
            return 1;
        } else {
            return 0;
        }
    }

    public void setIndVisible(Integer indVisible) {
        if (indVisible == null) {
            this.visible = null;
        } else if (indVisible == 1) {
            this.visible = true;
        } else {
            this.visible = false;
        }
    }

}