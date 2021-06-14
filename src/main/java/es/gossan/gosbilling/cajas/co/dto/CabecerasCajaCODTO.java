package es.gossan.gosbilling.cajas.co.dto;

import java.util.Date;
import java.util.List;

import es.gossan.core.dto.BasicDTO;

public class CabecerasCajaCODTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6265350349975589139L;

    // id --> COD_CABECERA_CAJA NUMBER(15,0)
    private CajasCODTO caja; // COD_CAJA NUMBER(10,0)
    private Date fecApertura; // FEC_APERTURA DATE
    private Double impInicial; // IMP_INICIAL NUMBER(15,5)
    private String txtUsuario; // TXT_USUARIO VARCHAR2(50 BYTE)
    private Double impTotal; // IMP_TOTAL NUMBER(15,5)
    private Double impSobrante; // IMP_SOBRANTE NUMBER(15,5)
    private Double impFaltante; // IMP_FALTANTE NUMBER(15,5)
    // description --> // TXT_DESCRIPCION VARCHAR2(1000 BYTE)
    private Date fecCierre; // FEC_CIERRE DATE
    private boolean activa; // filtro que indica que coja la cabecera activa (no cerrada) de la caja indicada.

    private List<ArqueosCODTO> arqueos;

    public CabecerasCajaCODTO() {
        this(null);
    }

    public CabecerasCajaCODTO(Long id) {
        setId(id);
    }

    /**
     * @return the caja
     */
    public CajasCODTO getCaja() {
        return caja;
    }

    /**
     * @param caja
     *            the caja to set
     */
    public void setCaja(CajasCODTO caja) {
        this.caja = caja;
    }

    /**
     * @return the fecApertura
     */
    public Date getFecApertura() {
        return fecApertura;
    }

    /**
     * @param fecApertura
     *            the fecApertura to set
     */
    public void setFecApertura(Date fecApertura) {
        this.fecApertura = fecApertura;
    }

    /**
     * @return the impInicial
     */
    public Double getImpInicial() {
        return impInicial;
    }

    /**
     * @param impInicial
     *            the impInicial to set
     */
    public void setImpInicial(Double impInicial) {
        this.impInicial = impInicial;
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

    /**
     * @return the impTotal
     */
    public Double getImpTotal() {
        return impTotal;
    }

    /**
     * @param impTotal
     *            the impTotal to set
     */
    public void setImpTotal(Double impTotal) {
        this.impTotal = impTotal;
    }

    /**
     * @return the impSobrante
     */
    public Double getImpSobrante() {
        return impSobrante;
    }

    /**
     * @param impSobrante
     *            the impSobrante to set
     */
    public void setImpSobrante(Double impSobrante) {
        this.impSobrante = impSobrante;
    }

    /**
     * @return the impFaltante
     */
    public Double getImpFaltante() {
        return impFaltante;
    }

    /**
     * @param impFaltante
     *            the impFaltante to set
     */
    public void setImpFaltante(Double impFaltante) {
        this.impFaltante = impFaltante;
    }

    /**
     * @return the fecCierre
     */
    public Date getFecCierre() {
        return fecCierre;
    }

    /**
     * @param fecCierre
     *            the fecCierre to set
     */
    public void setFecCierre(Date fecCierre) {
        this.fecCierre = fecCierre;
    }

    /**
     * @return the activa
     */
    public boolean isActiva() {
        return activa;
    }

    /**
     * @param activa
     *            the activa to set
     */
    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    /**
     * @return the arqueos
     */
    public List<ArqueosCODTO> getArqueos() {
        return arqueos;
    }

    /**
     * @param arqueos
     *            the arqueos to set
     */
    public void setArqueos(List<ArqueosCODTO> arqueos) {
        this.arqueos = arqueos;
    }

}