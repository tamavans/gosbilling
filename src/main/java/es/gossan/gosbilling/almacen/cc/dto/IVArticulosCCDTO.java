package es.gossan.gosbilling.almacen.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;

public class IVArticulosCCDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4439420676161146847L;

    /**
     * 
     * private Long codArticulo; --> id
     * 
     * private String txtArticulo; --> name
     **/

    private Date fecActualizacion;
    private Double impLista;
    private Double impVenta;
    private Double impCoste;
    private Double numMargen;
    private Double unidadesMinimas;
    private String txtMarca;
    private String txtModelo;
    private IVCATArticulosCCDTO categoria;

    // se utilizar para indicar el número mínmo de artículos en stock para que se dispare una alarma (no se usa hasta el momento)
    private Long numUmbralMin;

    // se utilizar para indicar el número Máximo de artículos en stock para que se dispare una alarma (no se usa hasta el momento)
    private Long numUmbralMax;

    private Long numAtributos;
    private Long codGrupoServicio; // grupo de servicio, solo form alta.
    private Long codProducto; // grupo de servicio, solo form alta.
    private Long codCtacontable; // cuenta contable, solo form alta.
    private ConceptosBIDTO concepto;
    private Long codAlmacen = null; // filtra los articulos dado un código de almacne.
    private Integer indGenCargoExtra; // siv vale 1 genera cargo extra en otro caso nada
    private Integer identificadorAbonado; // usar artículo como identificaodr de abonado

    /**
     * xdefecto
     */
    public IVArticulosCCDTO() {
    }

    public IVArticulosCCDTO(Long id) {
        setId(id);
    }

    /**
     * xArticulos
     */
    public IVArticulosCCDTO(Long id, String name) {
        setId(id);
        setName(name);
    }

    /**
     * @return the bindGenCargoExtra
     */
    public Boolean getBindGenCargoExtra() {
        return indGenCargoExtra != null && indGenCargoExtra.intValue() == 1;
    }

    /**
     * @param bindGenCargoExtra
     *            the bindGenCargoExtra to set
     */
    public void setBindGenCargoExtra(Boolean bindGenCargoExtra) {
        indGenCargoExtra = Boolean.TRUE.equals(bindGenCargoExtra) ? 1 : null;
    }

    /**
     * @return the impLista
     */
    public Double getImpLista() {
        return impLista;
    }

    /**
     * @param impLista
     *            the impLista to set
     */
    public void setImpLista(Double impLista) {
        this.impLista = impLista;
    }

    /**
     * @return the impVenta
     */
    public Double getImpVenta() {
        return impVenta;
    }

    /**
     * @param impVenta
     *            the impVenta to set
     */
    public void setImpVenta(Double impVenta) {
        this.impVenta = impVenta;
    }

    /**
     * @return the impCoste
     */
    public Double getImpCoste() {
        return impCoste;
    }

    /**
     * @param impCoste
     *            the impCoste to set
     */
    public void setImpCoste(Double impCoste) {
        this.impCoste = impCoste;
    }

    /**
     * @return the numMargen
     */
    public Double getNumMargen() {
        return numMargen;
    }

    /**
     * @param numMargen
     *            the numMargen to set
     */
    public void setNumMargen(Double numMargen) {
        this.numMargen = numMargen;
    }

    /**
     * @return the txtMarca
     */
    public String getTxtMarca() {
        return txtMarca;
    }

    /**
     * @param txtMarca
     *            the txtMarca to set
     */
    public void setTxtMarca(String txtMarca) {
        this.txtMarca = txtMarca;
    }

    /**
     * @return the txtModelo
     */
    public String getTxtModelo() {
        return txtModelo;
    }

    /**
     * @param txtModelo
     *            the txtModelo to set
     */
    public void setTxtModelo(String txtModelo) {
        this.txtModelo = txtModelo;
    }

    /**
     * @return the numUmbralMin
     */
    public Long getNumUmbralMin() {
        return numUmbralMin;
    }

    /**
     * @param numUmbralMin
     *            the numUmbralMin to set
     */
    public void setNumUmbralMin(Long numUmbralMin) {
        this.numUmbralMin = numUmbralMin;
    }

    /**
     * @return the numUmbralMax
     */
    public Long getNumUmbralMax() {
        return numUmbralMax;
    }

    /**
     * @param numUmbralMax
     *            the numUmbralMax to set
     */
    public void setNumUmbralMax(Long numUmbralMax) {
        this.numUmbralMax = numUmbralMax;
    }

    /**
     * @return the numAtributos
     */
    public Long getNumAtributos() {
        return numAtributos;
    }

    /**
     * @param numAtributos
     *            the numAtributos to set
     */
    public void setNumAtributos(Long numAtributos) {
        this.numAtributos = numAtributos;
    }

    /**
     * @return the fecActualizacion
     */
    public Date getFecActualizacion() {
        return fecActualizacion;
    }

    /**
     * @param fecActualizacion
     *            the fecActualizacion to set
     */
    public void setFecActualizacion(Date fecActualizacion) {
        this.fecActualizacion = fecActualizacion;
    }

    /**
     * @return the concepto
     */
    public ConceptosBIDTO getConcepto() {
        return concepto;
    }

    /**
     * @param concepto
     *            the concepto to set
     */
    public void setConcepto(ConceptosBIDTO concepto) {
        this.concepto = concepto;
    }

    /**
     * @return the codGrupoServicio
     */
    public Long getCodGrupoServicio() {
        return codGrupoServicio;
    }

    /**
     * @param codGrupoServicio
     *            the codGrupoServicio to set
     */
    public void setCodGrupoServicio(Long codGrupoServicio) {
        this.codGrupoServicio = codGrupoServicio;
    }

    /**
     * @return the codProducto
     */
    public Long getCodProducto() {
        return codProducto;
    }

    /**
     * @param codProducto
     *            the codProducto to set
     */
    public void setCodProducto(Long codProducto) {
        this.codProducto = codProducto;
    }

    /**
     * @return the codAlmacen
     */
    public Long getCodAlmacen() {
        return codAlmacen;
    }

    /**
     * @param codAlmacen
     *            the codAlmacen to set
     */
    public void setCodAlmacen(Long codAlmacen) {
        this.codAlmacen = codAlmacen;
    }

    /**
     * @return the indGenCargoExtra
     */
    public Integer getIndGenCargoExtra() {
        return indGenCargoExtra;
    }

    /**
     * @param indGenCargoExtra
     *            the indGenCargoExtra to set
     */
    public void setIndGenCargoExtra(Integer indGenCargoExtra) {
        this.indGenCargoExtra = indGenCargoExtra;
    }

    /**
     * @return the categoria
     */
    public IVCATArticulosCCDTO getCategoria() {
        return categoria;
    }

    /**
     * @param categoria
     *            the categoria to set
     */
    public void setCategoria(IVCATArticulosCCDTO categoria) {
        this.categoria = categoria;
    }

    public Integer getIdentificadorAbonado() {
        return identificadorAbonado;
    }

    public void setIdentificadorAbonado(Integer identificadorAbonado) {
        this.identificadorAbonado = identificadorAbonado;
    }

    public IVArticulosCCDTO setIdentificadorAbonadoObject(Integer identificadorAbonado) {
        this.identificadorAbonado = identificadorAbonado;
        return this;
    }

    public boolean isBidentificadorAbonado() {
        return this.identificadorAbonado != null && this.identificadorAbonado.intValue() == 1;
    }

    public void setBidentificadorAbonado(boolean bidentificadorAbonado) {
        this.identificadorAbonado = bidentificadorAbonado ? 1 : 0;
    }

    public Double getUnidadesMinimas() {
        return unidadesMinimas;
    }

    public void setUnidadesMinimas(Double unidadesMinimas) {
        this.unidadesMinimas = unidadesMinimas;
    }

    public Long getCodCtacontable() {
        return codCtacontable;
    }

    public void setCodCtacontable(Long codCtacontable) {
        this.codCtacontable = codCtacontable;
    }

}
