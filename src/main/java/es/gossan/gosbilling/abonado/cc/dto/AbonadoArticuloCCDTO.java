package es.gossan.gosbilling.abonado.cc.dto;

import java.util.Date;
import java.util.List;

import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;

public class AbonadoArticuloCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 4931077129959309027L;

    /**
     * private Long codSec; --> id
     **/
    private AbonadosCCDTO abonado;
    private IVArticulosCCDTO articulo;
    private String refArticulo;
    private String numSerie;
    private CargosBIDTO cargosExtra;
    private Double numUnidades;
    private Date fecInst;
    private Date fecDesinst;
    // private boolean bindSnmpCiclico;
    private Integer indSnmpCiclico;
    private Long numSegundosCiclo;
    private Date fecUltimaEjecucion;
    // private boolean bboolPermiteTimeOut;
    private Integer boolPermiteTimeOut;
    private String txtAlias;
    private String txtAgrupacionUmbrales;
    private Long numReintentosSnmp;
    private Long codUltimaAlarma;
    private Long notCodArticulo; // filtra para no traerse aqullos articulos cuyo id se especifique. Find
    // un abonado aritculo está deshabilitado cuando tiene informado una fecha fin y el valor se ha leido de bbdd.
    private boolean deshabilitado = false;
    private transient boolean recuperable = false;
    private transient boolean enstock = false;
    private Long codAlmacen;

    /**
     * equipo con el que es asociado el abonado
     */
    private IVStocksAtributosCCDTO equipo = null;

    /**
     * indica que el registro se puede borrar -aclaracion: no indica que se borre sino que puede ser borrado-
     */
    private boolean erasable;

    /**
     * Indica que ha sido marcado como baja del sistema.
     */
    private transient boolean baja;

    /**
     * indica si el articulo pertenece al stock, por defecto true.
     */
    private transient boolean stock;

    /**
     * marca un equipo para desintalarlo, tiene efecto sobre la persistencia desvinculando al abonado del equipo.
     */
    private transient boolean marcaDesinstalar;

    private transient List<SelectItem> valuesRefs;

    private transient Boolean articuloIdentificaAbonado = null;

    private List<Long> articulosAFiltrar = null;

    public AbonadoArticuloCCDTO() {
        baja = false;
        stock = true;
        marcaDesinstalar = false;
        deshabilitado = false;
        cargosExtra = new CargosBIDTO();
    }

    public AbonadoArticuloCCDTO(Long codAbonado) {
        this();
        abonado = new AbonadosCCDTO(codAbonado);
    }

    public AbonadoArticuloCCDTO(Long codAbonado, Long codArticulo, Long codSec) {
        this();
        abonado = new AbonadosCCDTO(codAbonado);
        articulo = new IVArticulosCCDTO(codArticulo, null);
        this.setId(codSec);
    }

    public AbonadoArticuloCCDTO setAbonadoObject(AbonadosCCDTO abonado) {
        this.abonado = abonado;
        return this;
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
     * @return the articulo
     */
    public IVArticulosCCDTO getArticulo() {
        return articulo;
    }

    /**
     * @param articulo
     *            the articulo to set
     */
    public void setArticulo(IVArticulosCCDTO articulo) {
        this.articulo = articulo;
    }

    /**
     * @return the refArticulo
     */
    public String getRefArticulo() {
        return refArticulo;
    }

    /**
     * @param refArticulo
     *            the refArticulo to set
     */
    public void setRefArticulo(String refArticulo) {
        this.refArticulo = refArticulo;
    }

    /**
     * @return the numSerie
     */
    public String getNumSerie() {
        return numSerie;
    }

    /**
     * @param numSerie
     *            the numSerie to set
     */
    public void setNumSerie(String numSerie) {
        this.numSerie = numSerie;
    }

    /**
     * @return the fecInst
     */
    public Date getFecInst() {
        return fecInst;
    }

    /**
     * @param fecInst
     *            the fecInst to set
     */
    public void setFecInst(Date fecInst) {
        this.fecInst = fecInst;
    }

    /**
     * @return the fecDesinst
     */
    public Date getFecDesinst() {
        return fecDesinst;
    }

    /**
     * @param fecDesinst
     *            the fecDesinst to set
     */
    public void setFecDesinst(Date fecDesinst) {
        this.fecDesinst = fecDesinst;
    }

    /**
     * @return the indSnmpCiclico
     */
    public Integer getIndSnmpCiclico() {
        return indSnmpCiclico;
    }

    /**
     * @param indSnmpCiclico
     *            the indSnmpCiclico to set
     */
    public void setIndSnmpCiclico(Integer indSnmpCiclico) {
        this.indSnmpCiclico = indSnmpCiclico;
    }

    /**
     * @return the numSegundosCiclo
     */
    public Long getNumSegundosCiclo() {
        return numSegundosCiclo;
    }

    /**
     * @param numSegundosCiclo
     *            the numSegundosCiclo to set
     */
    public void setNumSegundosCiclo(Long numSegundosCiclo) {
        this.numSegundosCiclo = numSegundosCiclo;
    }

    /**
     * @return the fecUltimaEjecucion
     */
    public Date getFecUltimaEjecucion() {
        return fecUltimaEjecucion;
    }

    /**
     * @param fecUltimaEjecucion
     *            the fecUltimaEjecucion to set
     */
    public void setFecUltimaEjecucion(Date fecUltimaEjecucion) {
        this.fecUltimaEjecucion = fecUltimaEjecucion;
    }

    /**
     * @return the boolPermiteTimeOut
     */
    public Integer getBoolPermiteTimeOut() {
        return boolPermiteTimeOut;
    }

    /**
     * @param boolPermiteTimeOut
     *            the boolPermiteTimeOut to set
     */
    public void setBoolPermiteTimeOut(Integer boolPermiteTimeOut) {
        this.boolPermiteTimeOut = boolPermiteTimeOut;
    }

    /**
     * @return the txtAlias
     */
    public String getTxtAlias() {
        return txtAlias;
    }

    /**
     * @param txtAlias
     *            the txtAlias to set
     */
    public void setTxtAlias(String txtAlias) {
        this.txtAlias = txtAlias;
    }

    /**
     * @return the txtAgrupacionUmbrales
     */
    public String getTxtAgrupacionUmbrales() {
        return txtAgrupacionUmbrales;
    }

    /**
     * @param txtAgrupacionUmbrales
     *            the txtAgrupacionUmbrales to set
     */
    public void setTxtAgrupacionUmbrales(String txtAgrupacionUmbrales) {
        this.txtAgrupacionUmbrales = txtAgrupacionUmbrales;
    }

    /**
     * @return the numReintentosSnmp
     */
    public Long getNumReintentosSnmp() {
        return numReintentosSnmp;
    }

    /**
     * @param numReintentosSnmp
     *            the numReintentosSnmp to set
     */
    public void setNumReintentosSnmp(Long numReintentosSnmp) {
        this.numReintentosSnmp = numReintentosSnmp;
    }

    /**
     * @return the codUltimaAlarma
     */
    public Long getCodUltimaAlarma() {
        return codUltimaAlarma;
    }

    /**
     * @param codUltimaAlarma
     *            the codUltimaAlarma to set
     */
    public void setCodUltimaAlarma(Long codUltimaAlarma) {
        this.codUltimaAlarma = codUltimaAlarma;
    }

    /**
     * @return the bindSnmpCiclico
     */
    public boolean isBindSnmpCiclico() {
        return (indSnmpCiclico != null && indSnmpCiclico.intValue() == 1);
    }

    /**
     * @param bindSnmpCiclico
     *            the bindSnmpCiclico to set
     */
    public void setBindSnmpCiclico(boolean bindSnmpCiclico) {
        this.indSnmpCiclico = bindSnmpCiclico ? 1 : 0;
    }

    /**
     * @return the bboolPermiteTimeOut
     */
    public boolean isBboolPermiteTimeOut() {
        return (boolPermiteTimeOut != null && boolPermiteTimeOut.intValue() == 1);
    }

    /**
     * @param bboolPermiteTimeOut
     *            the bboolPermiteTimeOut to set
     */
    public void setBboolPermiteTimeOut(boolean bboolPermiteTimeOut) {
        this.boolPermiteTimeOut = bboolPermiteTimeOut ? 1 : 0;
    }

    /**
     * @return the baja
     */
    public boolean isBaja() {
        return baja;
    }

    /**
     * @param baja
     *            the baja to set
     */
    public void setBaja(boolean baja) {
        this.baja = baja;
    }

    /**
     * @return the erasable
     */
    public boolean isErasable() {
        return erasable;
    }

    /**
     * @param erasable
     *            the erasable to set
     */
    public void setErasable(boolean erasable) {
        this.erasable = erasable;
    }

    /**
     * @return the stock
     */
    public boolean isStock() {
        return stock;
    }

    /**
     * @param stock
     *            the stock to set
     */
    public void setStock(boolean stock) {
        this.stock = stock;
    }

    /**
     * @return the equipo
     */
    public IVStocksAtributosCCDTO getEquipo() {
        return equipo;
    }

    /**
     * @param equipo
     *            the equipo to set
     */
    public void setEquipo(IVStocksAtributosCCDTO equipo) {
        this.equipo = equipo;
    }

    /**
     * @return the valuesRefs
     */
    public List<SelectItem> getValuesRefs() {
        return valuesRefs;
    }

    /**
     * @param valuesRefs
     *            the valuesRefs to set
     */
    public void setValuesRefs(List<SelectItem> valuesRefs) {
        this.valuesRefs = valuesRefs;
    }

    /**
     * @return the marcaDesinstalar
     */
    public boolean isMarcaDesinstalar() {
        return marcaDesinstalar;
    }

    /**
     * @param marcaDesinstalar
     *            the marcaDesinstalar to set
     */
    public void setMarcaDesinstalar(boolean marcaDesinstalar) {
        this.marcaDesinstalar = marcaDesinstalar;
    }

    /**
     * @return the deshabilitado
     */
    public boolean isDeshabilitado() {
        return deshabilitado;
    }

    /**
     * @param deshabilitado
     *            the deshabilitado to set
     */
    public void setDeshabilitado(boolean deshabilitado) {
        this.deshabilitado = deshabilitado;
    }

    /**
     * @return the notCodArticulo
     */
    public Long getNotCodArticulo() {
        return notCodArticulo;
    }

    /**
     * @param notCodArticulo
     *            the notCodArticulo to set
     */
    public void setNotCodArticulo(Long notCodArticulo) {
        this.notCodArticulo = notCodArticulo;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        if (abonado != null && abonado.getId() != null) {
            result = prime * result + abonado.getId().intValue();
        }

        if (articulo != null && this.articulo.getId() != null) {
            result = prime * result + articulo.getId().intValue();
        }

        if (getId() != null) {
            result = prime * result + getId().intValue();
        }

        result = prime * result + ((refArticulo == null) ? 0 : refArticulo.hashCode());
        result = prime * result + ((numSerie == null) ? 0 : numSerie.hashCode());
        result = prime * result + ((txtAlias == null) ? 0 : txtAlias.hashCode());
        result = prime * result + ((fecInst == null) ? 0 : fecInst.hashCode());
        result = prime * result + ((fecDesinst == null) ? 0 : fecDesinst.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        final AbonadoArticuloCCDTO oclas = (AbonadoArticuloCCDTO) obj;

        if (oclas.getAbonado() == getAbonado()
                || oclas.getAbonado() != null && this.getAbonado() != null && (oclas.getAbonado().getId() == this.getAbonado().getId()
                        || oclas.getAbonado().getId() != null && oclas.getAbonado().getId().equals(this.getAbonado().getId()))) {
            if (oclas.getArticulo() == getArticulo()
                    || oclas.getArticulo() != null && this.getArticulo() != null && (oclas.getArticulo().getId() == this.getArticulo().getId()
                            || oclas.getArticulo().getId() != null && oclas.getArticulo().getId().equals(this.getArticulo().getId()))) {
                if (getId() != oclas.getId() || getId() != null && !getId().equals(oclas.getId())) {
                    if (StringUtils.equals(oclas.numSerie, this.numSerie)) {
                        if (StringUtils.equals(oclas.refArticulo, this.refArticulo)) {
                            if (StringUtils.equals(oclas.txtAlias, this.txtAlias)) {
                                if (UtilsEnum.instance.equalsObject(oclas.fecInst, this.fecInst)) {
                                    if (UtilsEnum.instance.equalsObject(oclas.fecDesinst, this.fecDesinst)) {
                                        return true;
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
     * @return the numUnidades
     */
    public Double getNumUnidades() {
        return numUnidades;
    }

    /**
     * @param numUnidades
     *            the numUnidades to set
     */
    public void setNumUnidades(Double numUnidades) {
        this.numUnidades = numUnidades;
    }

    /**
     * @return the cargosExtra
     */
    public CargosBIDTO getCargosExtra() {
        return cargosExtra;
    }

    /**
     * @param cargosExtra
     *            the cargosExtra to set
     */
    public void setCargosExtra(CargosBIDTO cargosExtra) {
        this.cargosExtra = cargosExtra;
    }

    /**
     * @return the recuperable
     */
    public final boolean isRecuperable() {
        return recuperable;
    }

    /**
     * @param recuperable
     *            the recuperable to set
     */
    public final void setRecuperable(boolean recuperable) {
        this.recuperable = recuperable;
    }

    /**
     * @return the enstock
     */
    public final boolean isEnstock() {
        return enstock;
    }

    /**
     * @param enstock
     *            the enstock to set
     */
    public final void setEnstock(boolean enstock) {
        this.enstock = enstock;
    }

    /**
     * @return the codAlmacen
     */
    public final Long getCodAlmacen() {
        return codAlmacen;
    }

    /**
     * @param codAlmacen
     *            the codAlmacen to set
     */
    public final void setCodAlmacen(Long codAlmacen) {
        this.codAlmacen = codAlmacen;
    }

    public Boolean getArticuloIdentificaAbonado() {
        return articuloIdentificaAbonado;
    }

    public void setArticuloIdentificaAbonado(Boolean articuloIdentificaAbonado) {
        this.articuloIdentificaAbonado = articuloIdentificaAbonado;
    }

    public List<Long> getArticulosAFiltrar() {
        return articulosAFiltrar;
    }

    public void setArticulosAFiltrar(List<Long> articulosAFiltrar) {
        this.articulosAFiltrar = articulosAFiltrar;
    }

}