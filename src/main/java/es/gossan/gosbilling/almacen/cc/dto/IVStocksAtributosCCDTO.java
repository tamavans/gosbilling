package es.gossan.gosbilling.almacen.cc.dto;

import es.gossan.core.dto.BasicDTO;

public class IVStocksAtributosCCDTO extends BasicDTO {

    /**
     * 
     */
    private static final long serialVersionUID = -5587858278240247247L;

    private Long codSeq;
    private Long newCodSeq = null; // solo en la actualización de almacen to almacen
    private Long newCodAlmacen = null; // solo en la actualización de almacen to almacen
    private IVStocksCCDTO stock;
    private Long codAtributo;
    private String txtAtributo;
    private Long codAbonado;
    private Boolean libres = null; // si está a true filtra en find por aquellos registros sin asociar al abonado.
    private Long codOrden;
    /**
     * indica que se borrarrá.
     */
    private boolean flagDel;
    private String txtTerminal;
    private Long cliente;

    public IVStocksAtributosCCDTO() {
    }

    public IVStocksAtributosCCDTO(IVStocksCCDTO stock) {
        this.stock = stock;

    }

    public IVStocksAtributosCCDTO(Long codSeq, Long codAlm, Long codArt, Long codAtt, Long codAb) {
        this(codSeq, new IVStocksCCDTO(codAlm, codArt), codAtt, null, codAb, false);
    }

    public IVStocksAtributosCCDTO(Long codSeq, Long codAlm, Long codArt, Long codAtt, String nameAtt, Long codAb) {
        this(codSeq, new IVStocksCCDTO(codAlm, codArt), codAtt, nameAtt, codAb, false);
    }

    public IVStocksAtributosCCDTO(Long codSeq, Long codAlm, Long codArt, Long codAtt, String nameAtt, Long codAb, boolean flagDel) {
        this(codSeq, new IVStocksCCDTO(codAlm, codArt), codAtt, nameAtt, codAb, flagDel);
    }

    public IVStocksAtributosCCDTO(Long codSeq, IVStocksCCDTO stock, Long codAtributo, String txtAtrib, Long codAb, boolean flagDel) {
        this.codAbonado = codAb;
        this.codSeq = codSeq;
        this.stock = stock;
        this.codAtributo = codAtributo;
        this.txtAtributo = txtAtrib;
        this.flagDel = flagDel;
    }

    public IVStocksAtributosCCDTO(Long codSeq, IVStocksCCDTO stock, Long codAtributo, String txtAtrib, Long codAb, boolean flagDel, Long codOrden) {
        this(codSeq, stock, codAtributo, txtAtrib, codAb, flagDel);
        this.codOrden = codOrden;
    }

    /**
     * @return the codSeq
     */
    public Long getCodSeq() {
        return codSeq;
    }

    /**
     * @param codSeq
     *            the codSeq to set
     */
    public void setCodSeq(Long codSeq) {
        this.codSeq = codSeq;
    }

    /**
     * @return the stock
     */
    public IVStocksCCDTO getStock() {
        return stock;
    }

    /**
     * @param stock
     *            the stock to set
     */
    public void setStock(IVStocksCCDTO stock) {
        this.stock = stock;
    }

    /**
     * @return the codAtributo
     */
    public Long getCodAtributo() {
        return codAtributo;
    }

    /**
     * @param codAtributo
     *            the codAtributo to set
     */
    public void setCodAtributo(Long codAtributo) {
        this.codAtributo = codAtributo;
    }

    /**
     * @return the txtAtributo
     */
    public String getTxtAtributo() {
        return txtAtributo;
    }

    /**
     * @param txtAtributo
     *            the txtAtributo to set
     */
    public void setTxtAtributo(String txtAtributo) {
        this.txtAtributo = txtAtributo;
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
     * @return the flagDel
     */
    public boolean isFlagDel() {
        return flagDel;
    }

    /**
     * @param flagDel
     *            the flagDel to set
     */
    public void setFlagDel(boolean flagDel) {
        this.flagDel = flagDel;
    }

    /**
     * @return the cliente
     */
    public Long getCliente() {
        return cliente;
    }

    /**
     * @param cliente
     *            the cliente to set
     */
    public void setCliente(Long cliente) {
        this.cliente = cliente;
    }

    /**
     * @return the libres
     */
    public Boolean getLibres() {
        return libres;
    }

    /**
     * @param libres
     *            the libres to set
     */
    public void setLibres(Boolean libres) {
        this.libres = libres;
    }

    /**
     * @return the newCodSeq
     */
    public Long getNewCodSeq() {
        return newCodSeq;
    }

    /**
     * @param newCodSeq
     *            the newCodSeq to set
     */
    public void setNewCodSeq(Long newCodSeq) {
        this.newCodSeq = newCodSeq;
    }

    /**
     * @return the newCodAlmacen
     */
    public Long getNewCodAlmacen() {
        return newCodAlmacen;
    }

    /**
     * @param newCodAlmacen
     *            the newCodAlmacen to set
     */
    public void setNewCodAlmacen(Long newCodAlmacen) {
        this.newCodAlmacen = newCodAlmacen;
    }

    /**
     * @return the txtTerminal
     */
    public String getTxtTerminal() {
        return txtTerminal;
    }

    /**
     * @param txtTerminal
     *            the txtTerminal to set
     */
    public void setTxtTerminal(String txtTerminal) {
        this.txtTerminal = txtTerminal;
    }

    /**
     * @return the codOrden
     */
    public final Long getCodOrden() {
        return codOrden;
    }

    /**
     * @param codOrden
     *            the codOrden to set
     */
    public final void setCodOrden(Long codOrden) {
        this.codOrden = codOrden;
    }

}
