/**
 * 
 */
package es.gossan.core.utils.bean;

import java.util.ArrayList;
import java.util.List;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.mapper.ConnectionProfileEnum;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.bean.ModoFacturaEnum;
import es.gossan.gosbilling.facturas.bi.bean.TipoConcepto;
import jakarta.faces.model.SelectItem;

/**
 * 
 * Contiene los listados básicos para los combos. Datos estáticos!!!!
 * 
 * Para datos dinamicos utilizar CombosBusinessBean.java
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CombosBean extends BasicBean {

    /**
     * serail uid
     */
    private static final long serialVersionUID = 7907480420174243439L;
    private List<SelectItem> datasources;
    private List<SelectItem> sino;
    private List<SelectItem> tiposAtributos;
    private List<SelectItem> tiposFiltros;
    private List<SelectItem> origDest;
    private List<SelectItem> cargoAbono;
    private List<SelectItem> tipoConcepto;
    private List<SelectItem> modoFactura;
    private List<SelectItem> periodoFactura;
    private List<SelectItem> tipoServicio;

    @Override
    public void init() {
        datasources = new ArrayList<SelectItem>();

        for (ConnectionProfileEnum profile : ConnectionProfileEnum.values()) {
            if (profile.isActive()) {
                datasources.add(new SelectItem(profile.name(), profile.name().toLowerCase()));
            }
        }

        sino = new ArrayList<SelectItem>();
        sino.add(new SelectItem(0, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_NO)));
        sino.add(new SelectItem(1, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_SI)));

        tiposAtributos = new ArrayList<SelectItem>();
        for (int i = 1; i < 3; i++) { // Excluir 0 --> Todos
            tiposAtributos
                    .add(new SelectItem(i, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_TIPOS_ATRIBUTOS + String.valueOf(i))));
        }

        tiposFiltros = new ArrayList<SelectItem>();
        for (int i = 0; i < 4; i++) {
            tiposFiltros
                    .add(new SelectItem(i, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_TIPO_FILTROS + String.valueOf(i))));
        }

        origDest = new ArrayList<SelectItem>();
        for (int i = 0; i < 2; i++) {
            origDest.add(new SelectItem(i, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_ORIG_DEST + String.valueOf(i))));
        }

        cargoAbono = new ArrayList<SelectItem>();
        for (int i = 0; i < 2; i++) {
            cargoAbono.add(new SelectItem(i, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_CARGO_ABONO + String.valueOf(i))));
        }

        tipoConcepto = new ArrayList<SelectItem>();
        for (TipoConcepto tp : TipoConcepto.values()) {
            tipoConcepto.add(new SelectItem(tp.getValue(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_TIPO_CONCEPTO + String.valueOf(tp.getValue()))));
        }

        modoFactura = new ArrayList<SelectItem>();
        for (ModoFacturaEnum item : ModoFacturaEnum.values()) {
            modoFactura.add(new SelectItem(item.getValue(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_MODO_FACTURA + String.valueOf(item.getValue()))));
        }

        periodoFactura = new ArrayList<SelectItem>();
        for (int i = 0; i < 2; i++) {
            periodoFactura.add(new SelectItem(new Integer(i),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_TIPO_PERIODO_FACTURA + String.valueOf(i))));
        }

        tipoServicio = new ArrayList<SelectItem>();
        for (int i = 1; i <= 2; i++) {
            tipoServicio
                    .add(new SelectItem(i, UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_TIPO_SERVICIO + String.valueOf(i))));
        }

    }

    /**
     * @return the datasources
     */
    public List<SelectItem> getDatasources() {
        return datasources;
    }

    /**
     * @param datasources
     *            the datasources to set
     */
    public void setDatasources(List<SelectItem> datasources) {
        this.datasources = datasources;
    }

    /**
     * @return the sino
     */
    public List<SelectItem> getSino() {
        return sino;
    }

    /**
     * @param sino
     *            the sino to set
     */
    public void setSino(List<SelectItem> sino) {
        this.sino = sino;
    }

    /**
     * @return the tiposAtributos
     */
    public List<SelectItem> getTiposAtributos() {
        return tiposAtributos;
    }

    /**
     * @param tiposAtributos
     *            the tiposAtributos to set
     */
    public void setTiposAtributos(List<SelectItem> tiposAtributos) {
        this.tiposAtributos = tiposAtributos;
    }

    /**
     * @return the tiposFiltros
     */
    public List<SelectItem> getTiposFiltros() {
        return tiposFiltros;
    }

    /**
     * @param tiposFiltros
     *            the tiposFiltros to set
     */
    public void setTiposFiltros(List<SelectItem> tiposFiltros) {
        this.tiposFiltros = tiposFiltros;
    }

    /**
     * @return the origDest
     */
    public List<SelectItem> getOrigDest() {
        return origDest;
    }

    /**
     * @param origDest
     *            the origDest to set
     */
    public void setOrigDest(List<SelectItem> origDest) {
        this.origDest = origDest;
    }

    /**
     * @return the cargoAbono
     */
    public List<SelectItem> getCargoAbono() {
        return cargoAbono;
    }

    /**
     * @param cargoAbono
     *            the cargoAbono to set
     */
    public void setCargoAbono(List<SelectItem> cargoAbono) {
        this.cargoAbono = cargoAbono;
    }

    /**
     * @return the tipoConcepto
     */
    public List<SelectItem> getTipoConcepto() {
        return tipoConcepto;
    }

    /**
     * @param tipoConcepto
     *            the tipoConcepto to set
     */
    public void setTipoConcepto(List<SelectItem> tipoConcepto) {
        this.tipoConcepto = tipoConcepto;
    }

    /**
     * @return the modoFactura
     */
    public List<SelectItem> getModoFactura() {
        return modoFactura;
    }

    /**
     * @param modoFactura
     *            the modoFactura to set
     */
    public void setModoFactura(List<SelectItem> modoFactura) {
        this.modoFactura = modoFactura;
    }

    /**
     * @return the tipoServicio
     */
    public List<SelectItem> getTipoServicio() {
        return tipoServicio;
    }

    /**
     * @param tipoServicio
     *            the tipoServicio to set
     */
    public void setTipoServicio(List<SelectItem> tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    /**
     * @return the periodoFactura
     */
    public List<SelectItem> getPeriodoFactura() {
        return periodoFactura;
    }

    /**
     * @param periodoFactura
     *            the periodoFactura to set
     */
    public void setPeriodoFactura(List<SelectItem> periodoFactura) {
        this.periodoFactura = periodoFactura;
    }

}
