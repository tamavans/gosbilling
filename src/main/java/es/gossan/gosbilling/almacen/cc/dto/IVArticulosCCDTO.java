package es.gossan.gosbilling.almacen.cc.dto;

import java.util.Date;

import es.gossan.core.dto.BasicDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;

public class IVArticulosCCDTO extends BasicDTO {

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

    public IVArticulosCCDTO() {
    }

    public IVArticulosCCDTO(Long id) {
        setId(id);
    }

    public IVArticulosCCDTO(Long id, String name) {
        setId(id);
        setName(name);
    }

    public Boolean getBindGenCargoExtra() {
        return indGenCargoExtra != null && indGenCargoExtra.intValue() == 1;
    }

    public void setBindGenCargoExtra(Boolean bindGenCargoExtra) {
        indGenCargoExtra = Boolean.TRUE.equals(bindGenCargoExtra) ? 1 : null;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public Double getImpLista() {
        return impLista;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public void setImpLista(Double impLista) {
        this.impLista = impLista;
    }

    public Double getImpVenta() {
        return impVenta;
    }

    public void setImpVenta(Double impVenta) {
        this.impVenta = impVenta;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public Double getImpCoste() {
        return impCoste;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public void setImpCoste(Double impCoste) {
        this.impCoste = impCoste;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public Double getNumMargen() {
        return numMargen;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public void setNumMargen(Double numMargen) {
        this.numMargen = numMargen;
    }

    public String getTxtMarca() {
        return txtMarca;
    }

    public void setTxtMarca(String txtMarca) {
        this.txtMarca = txtMarca;
    }

    public String getTxtModelo() {
        return txtModelo;
    }

    public void setTxtModelo(String txtModelo) {
        this.txtModelo = txtModelo;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public Long getNumUmbralMin() {
        return numUmbralMin;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public void setNumUmbralMin(Long numUmbralMin) {
        this.numUmbralMin = numUmbralMin;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public Long getNumUmbralMax() {
        return numUmbralMax;
    }

    /**
     * @deprecated No se usa en la aplicación.
     */
    @Deprecated
    public void setNumUmbralMax(Long numUmbralMax) {
        this.numUmbralMax = numUmbralMax;
    }

    public Long getNumAtributos() {
        return numAtributos;
    }

    public void setNumAtributos(Long numAtributos) {
        this.numAtributos = numAtributos;
    }

    public Date getFecActualizacion() {
        return fecActualizacion;
    }

    public void setFecActualizacion(Date fecActualizacion) {
        this.fecActualizacion = fecActualizacion;
    }

    public ConceptosBIDTO getConcepto() {
        return concepto;
    }

    public void setConcepto(ConceptosBIDTO concepto) {
        this.concepto = concepto;
    }

    public Long getCodGrupoServicio() {
        return codGrupoServicio;
    }

    public void setCodGrupoServicio(Long codGrupoServicio) {
        this.codGrupoServicio = codGrupoServicio;
    }

    public Long getCodProducto() {
        return codProducto;
    }

    public void setCodProducto(Long codProducto) {
        this.codProducto = codProducto;
    }

    public Long getCodAlmacen() {
        return codAlmacen;
    }

    public void setCodAlmacen(Long codAlmacen) {
        this.codAlmacen = codAlmacen;
    }

    public Integer getIndGenCargoExtra() {
        return indGenCargoExtra;
    }

    public void setIndGenCargoExtra(Integer indGenCargoExtra) {
        this.indGenCargoExtra = indGenCargoExtra;
    }

    public IVCATArticulosCCDTO getCategoria() {
        return categoria;
    }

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
