package es.gossan.gosbilling.abonado.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;

public class AbonadoObsCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7259246382927867362L;

    private AbonadosCCDTO abonado;
    private Long codSec;

    private MotivosOperGEDTO motivo;
    private Date fecOperacion; // null yes, Fecha de operacion sobre el abonado.
    private String txtObservacion; // null yes, max: 300; Texto de la observacion
    private AbonadoObsOperacionEnum operacion;

    public AbonadoObsCCDTO() {
    }

    /**
     * @return the fecOperacion
     */
    public Date getFecOperacion() {
        return fecOperacion;
    }

    /**
     * @return the txtObservacion
     */
    public String getTxtObservacion() {
        return txtObservacion;
    }

    /**
     * @return the txtOperacion
     */
    public String getTxtOperacion() {
        if (operacion != null) {
            return operacion.getValue();
        } else {
            return null;
        }
    }

    /**
     * @param fecOperacion
     *            the fecOperacion to set
     */
    public void setFecOperacion(Date fecOperacion) {
        this.fecOperacion = fecOperacion;
    }

    /**
     * @param txtObservacion
     *            the txtObservacion to set
     */
    public void setTxtObservacion(String txtObservacion) {
        this.txtObservacion = txtObservacion;
    }

    /**
     * @param txtOperacion
     *            the txtOperacion to set
     */
    public void setTxtOperacion(String txtOperacion) {
        if (txtOperacion != null) {
            this.operacion = AbonadoObsOperacionEnum.fromValue(txtOperacion);
        } else {
            this.operacion = null;
        }
    }

    /**
     * @return the codSec
     */
    public Long getCodSec() {
        return codSec;
    }

    /**
     * @param codSec
     *            the codSec to set
     */
    public void setCodSec(Long codSec) {
        this.codSec = codSec;
    }

    /**
     * @return the abonado
     */
    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    /**
     * @param abonado
     *            the abonado to set
     */
    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    /**
     * @return the motivo
     */
    public MotivosOperGEDTO getMotivo() {
        return motivo;
    }

    /**
     * @param motivo
     *            the motivo to set
     */
    public void setMotivo(MotivosOperGEDTO motivo) {
        this.motivo = motivo;
    }

    public AbonadoObsOperacionEnum getOperacion() {
        return operacion;
    }

    public void setOperacion(AbonadoObsOperacionEnum operacion) {
        this.operacion = operacion;
    }

}