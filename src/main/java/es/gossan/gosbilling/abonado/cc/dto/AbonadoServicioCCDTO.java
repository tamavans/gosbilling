package es.gossan.gosbilling.abonado.cc.dto;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.ServiciosMKDTO;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;

/**
 * 
 * 
 * @author jmsanchezmartagon
 * 
 */
public class AbonadoServicioCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 1166078270529752982L;
    public static final String TOKEN = ",";
    /*
     * Pk id --> COD_SEC No NUMBER(10,0)
     */
    private AbonadosCCDTO abonado;
    private ServiciosMKDTO servicio;
    private Date fecDesde;
    private Date fecHasta;
    private Date fecBaja;
    private Date fecOperacion;
    private Double numUnidades;
    private Double impPrecio; // NUMBER(14,4)
    private Long numCiclosFact;
    private Long numCiclosAplicarDesc;// ciclos restantes, lo leemos de bi sólo para mostrar en pantalla.
    private Long numCiclosAplicar;
    private Integer indFacturable;
    // periodica 1 ; inicial 0 ; se usa como filtro para buscar los servicios de los abonados
    // 'serviciosParaRehabilitar'
    private Integer tipoFacturacion = null;

    /*
     * por defecto en el alta informar un 1.
     */
    private Integer indProrrateo;
    private String txtConcepto;

    // 0/null= sin descuento 1=importe, 2 = porcentaje
    private Integer indTipoDescuento;
    private Double numDescuento;
    private String txtDescuento;

    /**
     * Indica si el servicio ha sido seleccionado.
     */
    private transient boolean seleccionado;
    private transient boolean vigente;
    private transient boolean visible;
    private transient PaqueteServicioMKDTO origen;

    /*
     * Almacena todas las referencias de los articulos asociados con el servicio. Se pueden asociar varios articulos por lo que será necesario usar un
     * token para serar uno de otros, usaremos la coma ','.
     */

    private String articulos;

    private Boolean finalizar;

    private String idProvision;

    private MotivosOperGEDTO motivoOper;
    private String obsMotivoOper;

    public AbonadoServicioCCDTO() {
        this(null);
    }

    public AbonadoServicioCCDTO(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    public AbonadoServicioCCDTO addService(ServiciosMKDTO servicio) {
        this.servicio = servicio;
        return this;
    }

    public String toString() {
        StringBuilder sbuild = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);

        if (abonado != null)
            sbuild.append("#ab:").append(String.valueOf(abonado.getId()));

        sbuild.append("#sec:").append(String.valueOf(getId()));

        if (servicio != null)
            sbuild.append("#serv:").append(String.valueOf(servicio.getId()));

        if (fecDesde != null)
            sbuild.append("#fdesde:").append(sdf.format(fecDesde));
        if (fecHasta != null)
            sbuild.append("#fhasta:").append(sdf.format(fecHasta));
        if (fecBaja != null)
            sbuild.append("#fbaja:").append(sdf.format(fecBaja));

        if (this.impPrecio != null)
            sbuild.append("#precio:").append(String.valueOf(impPrecio.doubleValue()));
        if (numCiclosFact != null)
            sbuild.append("#ncf:").append(String.valueOf(this.numCiclosFact.intValue())); // NUM_CICLOS_FACT
        if (numCiclosAplicar != null)
            sbuild.append("#nca:").append(String.valueOf(this.numCiclosAplicar.intValue()));// NUM_CICLOS_APLICAR

        if (this.indFacturable != null)
            sbuild.append("#facturable:").append(String.valueOf(this.indFacturable.intValue()));

        if (this.indProrrateo != null)
            sbuild.append("#prorreteo:").append(String.valueOf(this.indProrrateo.intValue()));
        if (this.txtConcepto != null)
            sbuild.append("#concepto:").append(txtConcepto);
        if (this.numUnidades != null) {
            sbuild.append("#nun:").append(String.valueOf(numUnidades));
        }
        if (this.indTipoDescuento != null) {
            sbuild.append("#td:").append(String.valueOf(indTipoDescuento));
        }
        if (this.numDescuento != null) {
            sbuild.append("#nd:").append(String.valueOf(numDescuento));
        }

        return sbuild.toString();
    }

    public AbonadoServicioCCDTO setFecDesdeObject(Date fecDesde) {
        this.fecDesde = fecDesde;
        return this;
    }

    /**
     * @return the origen
     */
    public PaqueteServicioMKDTO getOrigen() {
        return origen;
    }

    /**
     * @param origen
     *            the origen to set
     */
    public void setOrigen(PaqueteServicioMKDTO origen) {
        this.origen = origen;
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
     * @return the servicio
     */
    public ServiciosMKDTO getServicio() {
        return servicio;
    }

    /**
     * @param servicio
     *            the servicio to set
     */
    public void setServicio(ServiciosMKDTO servicio) {
        this.servicio = servicio;
    }

    /**
     * @return the fecDesde
     */
    public Date getFecDesde() {
        return fecDesde;
    }

    /**
     * @param fecDesde
     *            the fecDesde to set
     */
    public void setFecDesde(Date fecDesde) {
        this.fecDesde = fecDesde;
    }

    /**
     * @return the fecHasta
     */
    public Date getFecHasta() {
        return fecHasta;
    }

    /**
     * @param fecHasta
     *            the fecHasta to set
     */
    public void setFecHasta(Date fecHasta) {
        this.fecHasta = fecHasta;
    }

    /**
     * @return the impPrecio
     */
    public Double getImpPrecio() {
        return impPrecio;
    }

    /**
     * @param impPrecio
     *            the impPrecio to set
     */
    public void setImpPrecio(Double impPrecio) {
        this.impPrecio = impPrecio;
    }

    /**
     * @return the numCiclosFact
     */
    public Long getNumCiclosFact() {
        return numCiclosFact;
    }

    /**
     * @param numCiclosFact
     *            the numCiclosFact to set
     */
    public void setNumCiclosFact(Long numCiclosFact) {
        this.numCiclosFact = numCiclosFact;
    }

    /**
     * @return the numCiclosAplicar
     */
    public Long getNumCiclosAplicar() {
        return numCiclosAplicar;
    }

    /**
     * @param numCiclosAplicar
     *            the numCiclosAplicar to set
     */
    public void setNumCiclosAplicar(Long numCiclosAplicar) {
        this.numCiclosAplicar = numCiclosAplicar;
    }

    /**
     * @return the indFacturable
     */
    public Integer getIndFacturable() {
        return indFacturable;
    }

    /**
     * @param indFacturable
     *            the indFacturable to set
     */
    public void setIndFacturable(Integer indFacturable) {
        this.indFacturable = indFacturable;
    }

    /**
     * @return the indProrrateo
     */
    public Integer getIndProrrateo() {
        return indProrrateo;
    }

    /**
     * @param indProrrateo
     *            the indProrrateo to set
     */
    public void setIndProrrateo(Integer indProrrateo) {
        this.indProrrateo = indProrrateo;
    }

    /**
     * @return the txtConcepto
     */
    public String getTxtConcepto() {
        return txtConcepto;
    }

    /**
     * @param txtConcepto
     *            the txtConcepto to set
     */
    public void setTxtConcepto(String txtConcepto) {
        this.txtConcepto = txtConcepto;
    }

    /**
     * @return the seleccionado
     */
    public boolean isSeleccionado() {
        return seleccionado;
    }

    /**
     * @param seleccionado
     *            the seleccionado to set
     */
    public void setSeleccionado(boolean seleccionado) {
        this.seleccionado = seleccionado;
    }

    /**
     * @return the bIndFacturable
     */
    public boolean isbIndFacturable() {
        return indFacturable != null && indFacturable == 1;
    }

    /**
     * @param bIndFacturable
     *            the bIndFacturable to set
     */
    public void setbIndFacturable(boolean bIndFacturable) {
        this.indFacturable = bIndFacturable ? 1 : 0;
    }

    /**
     * @return the fecBaja
     */
    public Date getFecBaja() {
        return fecBaja;
    }

    /**
     * @param fecBaja
     *            the fecBaja to set
     */
    public void setFecBaja(Date fecBaja) {
        this.fecBaja = fecBaja;
    }

    /**
     * @return the articulo
     */
    public String getArticulos() {
        return articulos;
    }

    /**
     * @param articulo
     *            the articulo to set
     */
    public void setArticulos(String articulos) {
        this.articulos = articulos;
    }

    public int hashCode() {
        int hash = 7;
        if (this.getId() != null && this.getAbonado() != null && this.getAbonado().getId() != null && this.getServicio() != null
                && this.getServicio().getId() != null) {
            hash = 31 * hash + this.getId().intValue();
            hash = 31 * hash + this.getAbonado().getId().intValue();
            hash = 31 * hash + this.getServicio().getId().intValue();
        } else {
            hash = 31 * hash + this.getDtoID().intValue();
        }
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AbonadoServicioCCDTO)) {
            return false;
        }
        AbonadoServicioCCDTO abserv = (AbonadoServicioCCDTO) obj;

        if (getId() == abserv.getId() || (getId() != null && abserv.getId() != null && getId().equals(abserv.getId()))) {
            if (abonado == abserv.getAbonado() || (abonado != null && abserv.getAbonado() != null
                    && UtilsEnum.instance.equalsObject(abonado.getId(), abserv.getAbonado().getId()))) {
                if (servicio == abserv.getServicio() || (servicio != null && abserv.getServicio() != null
                        && UtilsEnum.instance.equalsObject(servicio.getId(), abserv.getServicio().getId()))) {
                    if (UtilsEnum.instance.equalsObject(fecDesde, abserv.getFecDesde())) {
                        if (UtilsEnum.instance.equalsObject(fecHasta, abserv.getFecHasta())) {
                            if (UtilsEnum.instance.equalsObject(impPrecio, abserv.getImpPrecio())) {
                                if (UtilsEnum.instance.equalsObject(numCiclosFact, abserv.getNumCiclosFact())) {
                                    if (UtilsEnum.instance.equalsObject(numCiclosAplicar, abserv.getNumCiclosAplicar())) {

                                        if (UtilsEnum.instance.equalsObject(indFacturable, abserv.getIndFacturable())) {
                                            if (UtilsEnum.instance.equalsObject(indProrrateo, abserv.getIndProrrateo())) {
                                                if (StringUtils.equalsIgnoreCase(txtConcepto, abserv.getTxtConcepto())) {
                                                    if (StringUtils.equalsIgnoreCase(txtDescuento, abserv.getTxtDescuento())) {
                                                        if (StringUtils.equalsIgnoreCase(articulos, abserv.getArticulos())) {
                                                            if (UtilsEnum.instance.equalsObject(numUnidades, abserv.getNumUnidades())) {
                                                                if (UtilsEnum.instance.equalsObject(indTipoDescuento, abserv.indTipoDescuento)
                                                                        || (indTipoDescuento == null && abserv.indTipoDescuento != null
                                                                                && abserv.indTipoDescuento.intValue() == 0)
                                                                        || (abserv.indTipoDescuento == null && indTipoDescuento != null
                                                                                && indTipoDescuento.intValue() == 0)) {
                                                                    if (UtilsEnum.instance.equalsObject(numDescuento, abserv.getNumDescuento())) {
                                                                        return true;
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * @return the finalizar
     */
    public Boolean getFinalizar() {
        return finalizar;
    }

    /**
     * @param finalizar
     *            the finalizar to set
     */
    public void setFinalizar(Boolean finalizar) {
        this.finalizar = finalizar;
    }

    /**
     * @return the fecOperacion
     */
    public Date getFecOperacion() {
        return fecOperacion;
    }

    /**
     * @param fecOperacion
     *            the fecOperacion to set
     */
    public void setFecOperacion(Date fecOperacion) {
        this.fecOperacion = fecOperacion;
    }

    /**
     * @return the tipoFacturacion
     */
    public Integer getTipoFacturacion() {
        return tipoFacturacion;
    }

    /**
     * @param tipoFacturacion
     *            the tipoFacturacion to set
     */
    public void setTipoFacturacion(Integer tipoFacturacion) {
        this.tipoFacturacion = tipoFacturacion;
    }

    public Double getNumUnidades() {
        return numUnidades;
    }

    public void setNumUnidades(Double numUnidades) {
        this.numUnidades = numUnidades;
    }

    public String getIdProvision() {
        return idProvision;
    }

    public void setIdProvision(String idProvision) {
        this.idProvision = idProvision;
    }

    public boolean isVigente() {
        return vigente;
    }

    public void setVigente(boolean vigente) {
        this.vigente = vigente;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public Long getNumCiclosAplicarDesc() {
        return numCiclosAplicarDesc;
    }

    public void setNumCiclosAplicarDesc(Long numCiclosAplicarDesc) {
        this.numCiclosAplicarDesc = numCiclosAplicarDesc;
    }

    public Integer getIndTipoDescuento() {
        return indTipoDescuento;
    }

    public void setIndTipoDescuento(Integer indTipoDescuento) {
        this.indTipoDescuento = indTipoDescuento;
    }

    public Double getNumDescuento() {
        return numDescuento;
    }

    public void setNumDescuento(Double numDescuento) {
        this.numDescuento = numDescuento;
    }

    public String getTxtDescuento() {
        return txtDescuento;
    }

    public void setTxtDescuento(String txtDescuento) {
        this.txtDescuento = txtDescuento;
    }

    public MotivosOperGEDTO getMotivoOper() {
        return motivoOper;
    }

    public void setMotivoOper(MotivosOperGEDTO motivoOper) {
        this.motivoOper = motivoOper;
    }

    public String getObsMotivoOper() {
        return obsMotivoOper;
    }

    public void setObsMotivoOper(String obsMotivoOper) {
        this.obsMotivoOper = obsMotivoOper;
    }

}