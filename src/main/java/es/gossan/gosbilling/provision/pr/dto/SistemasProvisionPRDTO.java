package es.gossan.gosbilling.provision.pr.dto;

import es.gossan.core.dto.BasicDTO;

public class SistemasProvisionPRDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6540187646982567823L;

    // ID --> ID NUMBER(10,0) NOT NULL
    // name --> , TXT_NAME VARCHAR2(200) NOT NULL

    // , IND_ALTA_COMPATIBLE NUMBER(1) DEFAULT 0
    private Integer indAltaCompatible;

    // , IND_VISIBLE_ABONADO NUMBER(1) DEFAULT 0
    private Integer indVisibleAbonado;

    // , IND_VISILE_ALTA NUMBER(1) DEFAULT 0
    private Integer indVisibleAlta;

    public SistemasProvisionPRDTO() {
    }

    public SistemasProvisionPRDTO setIndVisibleAbonadoObject(Integer indVisibleAbonado) {
        this.indVisibleAbonado = indVisibleAbonado;
        return this;
    }

    public SistemasProvisionPRDTO setIndVisibleAltaObject(Integer indVisibleAlta) {
        this.indVisibleAlta = indVisibleAlta;
        return this;
    }

    public Integer getIndAltaCompatible() {
        return indAltaCompatible;
    }

    public void setIndAltaCompatible(Integer indAltaCompatible) {
        this.indAltaCompatible = indAltaCompatible;
    }

    public Integer getIndVisibleAbonado() {
        return indVisibleAbonado;
    }

    public void setIndVisibleAbonado(Integer indVisibleAbonado) {
        this.indVisibleAbonado = indVisibleAbonado;
    }

    public Integer getIndVisibleAlta() {
        return indVisibleAlta;
    }

    public void setIndVisibleAlta(Integer indVisibleAlta) {
        this.indVisibleAlta = indVisibleAlta;
    }
}