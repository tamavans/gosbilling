package es.gossan.gosbilling.alarmas.ra.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;

public class AlarmasRADTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6645080000391954862L;

    private ClienteCCDTO cliente; // codCliente;
    private PeriodosBIDTO periodo; // codPeriodo;
    private Long codAbonado;
    private AlarmaBoolEjecutadoEnum boolEjecutadoEnum;
    private Date fecEjecucion;
    private Long numCaducidad;
    private Double impAlarma;
    private String txtDirmail;
    private String txtSubject;
    private Date fecIntro; // Def sysdate
    private Integer boolCorteSoftsitch;
    private Long numIntentosSnmp; // Def 0
    private Long codTipAlarma; // Def 0
    private Integer codPreaviso24;
    private Integer codPreaviso48;
    private Integer codPreaviso72;
    private Date fecAviso;
    private String txtTexto;
    private Long codProvision;
    private String txtUsuario;

    // campo sólo para el alta
    private Integer formaPago;

    private List<AlarmasRADTO> alarmasSeleccionadas = null;

    public AlarmasRADTO() {
    }

    /**
     * @return the cliente
     */
    public ClienteCCDTO getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(ClienteCCDTO cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the periodo
     */
    public PeriodosBIDTO getPeriodo() {
        return periodo;
    }

    /**
     * @param periodo
     *            the periodo to set
     */
    public void setPeriodo(PeriodosBIDTO periodo) {
        this.periodo = periodo;
    }

    /**
     * @return the boolEjecutado
     */
    public Integer getBoolEjecutado() {
        if (boolEjecutadoEnum != null) {
            return boolEjecutadoEnum.getValue();
        } else {
            return null;
        }
    }

    /**
     * @param boolEjecutado
     *            the boolEjecutado to set
     */
    public void setBoolEjecutado(Integer boolEjecutado) {
        if (boolEjecutado != null) {
            this.boolEjecutadoEnum = AlarmaBoolEjecutadoEnum.fromValue(boolEjecutado);
        } else {
            this.boolEjecutadoEnum = null;
        }
    }

    /**
     * @return the fecEjecucion
     */
    public Date getFecEjecucion() {
        return fecEjecucion;
    }

    /**
     * @param fecEjecucion
     *            the fecEjecucion to set
     */
    public void setFecEjecucion(Date fecEjecucion) {
        this.fecEjecucion = fecEjecucion;
    }

    /**
     * @return the numCaducidad
     */
    public Long getNumCaducidad() {
        return numCaducidad;
    }

    /**
     * @param numCaducidad
     *            the numCaducidad to set
     */
    public void setNumCaducidad(Long numCaducidad) {
        this.numCaducidad = numCaducidad;
    }

    /**
     * @return the impAlarma
     */
    public Double getImpAlarma() {
        return impAlarma;
    }

    /**
     * @param impAlarma
     *            the impAlarma to set
     */
    public void setImpAlarma(Double impAlarma) {
        this.impAlarma = impAlarma;
    }

    /**
     * @return the txtDirmail
     */
    public String getTxtDirmail() {
        return txtDirmail;
    }

    /**
     * @param txtDirmail
     *            the txtDirmail to set
     */
    public void setTxtDirmail(String txtDirmail) {
        this.txtDirmail = txtDirmail;
    }

    /**
     * @return the txtSubject
     */
    public String getTxtSubject() {
        return txtSubject;
    }

    /**
     * @param txtSubject
     *            the txtSubject to set
     */
    public void setTxtSubject(String txtSubject) {
        this.txtSubject = txtSubject;
    }

    /**
     * @return the fecIntro
     */
    public Date getFecIntro() {
        return fecIntro;
    }

    /**
     * @param fecIntro
     *            the fecIntro to set
     */
    public void setFecIntro(Date fecIntro) {
        this.fecIntro = fecIntro;
    }

    /**
     * @return the boolCorteSoftsitch
     */
    public Integer getBoolCorteSoftsitch() {
        return boolCorteSoftsitch;
    }

    /**
     * @param boolCorteSoftsitch
     *            the boolCorteSoftsitch to set
     */
    public void setBoolCorteSoftsitch(Integer boolCorteSoftsitch) {
        this.boolCorteSoftsitch = boolCorteSoftsitch;
    }

    /**
     * @return the numIntentosSnmp
     */
    public Long getNumIntentosSnmp() {
        return numIntentosSnmp;
    }

    /**
     * @param numIntentosSnmp
     *            the numIntentosSnmp to set
     */
    public void setNumIntentosSnmp(Long numIntentosSnmp) {
        this.numIntentosSnmp = numIntentosSnmp;
    }

    /**
     * @return the codTipAlarma
     */
    public Long getCodTipAlarma() {
        return codTipAlarma;
    }

    /**
     * @param codTipAlarma
     *            the codTipAlarma to set
     */
    public void setCodTipAlarma(Long codTipAlarma) {
        this.codTipAlarma = codTipAlarma;
    }

    /**
     * @return the codPreaviso24
     */
    public Integer getCodPreaviso24() {
        return codPreaviso24;
    }

    /**
     * @param codPreaviso24
     *            the codPreaviso24 to set
     */
    public void setCodPreaviso24(Integer codPreaviso24) {
        this.codPreaviso24 = codPreaviso24;
    }

    /**
     * @return the codPreaviso48
     */
    public Integer getCodPreaviso48() {
        return codPreaviso48;
    }

    /**
     * @param codPreaviso48
     *            the codPreaviso48 to set
     */
    public void setCodPreaviso48(Integer codPreaviso48) {
        this.codPreaviso48 = codPreaviso48;
    }

    /**
     * @return the codPreaviso72
     */
    public Integer getCodPreaviso72() {
        return codPreaviso72;
    }

    /**
     * @param codPreaviso72
     *            the codPreaviso72 to set
     */
    public void setCodPreaviso72(Integer codPreaviso72) {
        this.codPreaviso72 = codPreaviso72;
    }

    /**
     * @return the fecAviso
     */
    public Date getFecAviso() {
        return fecAviso;
    }

    /**
     * @param fecAviso
     *            the fecAviso to set
     */
    public void setFecAviso(Date fecAviso) {
        this.fecAviso = fecAviso;
    }

    /**
     * @return the txtTexto
     */
    public String getTxtTexto() {
        return txtTexto;
    }

    /**
     * @param txtTexto
     *            the txtTexto to set
     */
    public void setTxtTexto(String txtTexto) {
        this.txtTexto = txtTexto;
    }

    /**
     * @return the formaPago
     */
    public Integer getFormaPago() {
        return formaPago;
    }

    /**
     * @param formaPago
     *            the formaPago to set
     */
    public void setFormaPago(Integer formaPago) {
        this.formaPago = formaPago;
    }

    /**
     * @return the bcodPreaviso24
     */
    public Boolean getBcodPreaviso24() {
        return codPreaviso24 != null && codPreaviso24.intValue() == 1;
    }

    /**
     * @param bcodPreaviso24
     *            the bcodPreaviso24 to set
     */
    public void setBcodPreaviso24(Boolean bcodPreaviso24) {
        codPreaviso24 = bcodPreaviso24 != null && bcodPreaviso24 ? 1 : 0;
    }

    /**
     * @return the bcodPreaviso48
     */
    public Boolean getBcodPreaviso48() {
        return codPreaviso48 != null && codPreaviso48.intValue() == 1;
    }

    /**
     * @param bcodPreaviso48
     *            the bcodPreaviso48 to set
     */
    public void setBcodPreaviso48(Boolean bcodPreaviso48) {
        this.codPreaviso48 = bcodPreaviso48 != null && bcodPreaviso48 ? 1 : 0;
    }

    /**
     * @return the bcodPreaviso72
     */
    public Boolean getBcodPreaviso72() {
        return codPreaviso72 != null && codPreaviso72.intValue() == 1;
    }

    /**
     * @param bcodPreaviso72
     *            the bcodPreaviso72 to set
     */
    public void setBcodPreaviso72(Boolean bcodPreaviso72) {
        this.codPreaviso72 = bcodPreaviso72 != null && bcodPreaviso72 ? 1 : 0;
    }

    /**
     * @return the corteSoftsitch
     */
    public Boolean getCorteSoftsitch() {
        return boolCorteSoftsitch != null && boolCorteSoftsitch.intValue() == 1;
    }

    /**
     * @param corteSoftsitch
     *            the corteSoftsitch to set
     */
    public void setCorteSoftsitch(Boolean corteSoftsitch) {
        this.boolCorteSoftsitch = corteSoftsitch != null && corteSoftsitch ? 1 : 0;
    }

    /**
     * @return the alarmasSeleccionadas
     */
    public List<AlarmasRADTO> getAlarmasSeleccionadas() {
        return alarmasSeleccionadas;
    }

    /**
     * @param alarmasSeleccionadas
     *            the alarmasSeleccionadas to set
     */
    public void setAlarmasSeleccionadas(List<AlarmasRADTO> alarmasSeleccionadas) {
        this.alarmasSeleccionadas = alarmasSeleccionadas;
    }

    /**
     * @return the codAbonado
     */
    public Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @return the codProvision
     */
    public Long getCodProvision() {
        return codProvision;
    }

    /**
     * @param codProvision
     *            the codProvision to set
     */
    public void setCodProvision(Long codProvision) {
        this.codProvision = codProvision;
    }

    /**
     * @return the txtUsuario
     */
    public String getTxtUsuario() {
        return txtUsuario;
    }

    /**
     * @param txtUsuario
     *            the txtUsuario to set
     */
    public void setTxtUsuario(String txtUsuario) {
        this.txtUsuario = txtUsuario;
    }

    public AlarmaBoolEjecutadoEnum getBoolEjecutadoEnum() {
        return boolEjecutadoEnum;
    }

    public void setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum boolEjecutadoEnum) {
        this.boolEjecutadoEnum = boolEjecutadoEnum;
    }

}