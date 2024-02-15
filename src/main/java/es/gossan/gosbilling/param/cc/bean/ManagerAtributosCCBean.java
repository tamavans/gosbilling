package es.gossan.gosbilling.param.cc.bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.param.cc.business.IAtributosBusiness;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.cc.dto.TiposAtributoCCEnum;

/**
 * @author jmsanchezmartagon
 * 
 */
public class ManagerAtributosCCBean extends CRUDBean<AtributosDTO, IAtributosBusiness> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 8304815618093494135L;
    /**
     * log4classs
     */
    public static final Logger log = Logger.getLogger(ManagerAtributosCCBean.class);

    private List<AtributosDTO> filteredValue;
    private List<SelectItem> zona;
    private List<SelectItem> zonaCliente;
    private List<SelectItem> zonaAbonado;

    @Override
    public void init() {
        setDto(new AtributosDTO());
        setCriteria(new AtributosDTO());
        setList(new ArrayList<AtributosDTO>());
        super.find();

        zonaCliente = new ArrayList<>();
        zonaCliente.add(new SelectItem(0, UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.clientes.edit.pestana.personal")));
        zonaCliente.add(new SelectItem(1, UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.clientes.edit.pestana.direccion")));
        zonaCliente.add(new SelectItem(2, UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.clientes.edit.pestana.facturas")));
        zonaCliente.add(new SelectItem(3, UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.clientes.edit.pestana.odatos")));

        zonaAbonado = new ArrayList<>();
        zonaAbonado.add(new SelectItem(0, UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.abonado.edit.pestana.abono")));
        zonaAbonado.add(new SelectItem(1, UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.abonado.edit.pestana.instalacion")));
        zonaAbonado.add(new SelectItem(2, UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.abonado.edit.pestana.facturas")));
        zonaAbonado.add(new SelectItem(3, UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.abonado.edit.pestana.tarificaion")));
        zonaAbonado.add(new SelectItem(4, UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.abonado.edit.pestana.articulos")));

        getDto().setTipo(TiposAtributoCCEnum.ABONADOS.getValue());
        zona = zonaAbonado;
    }

    public void clean(ActionEvent event) {
        FormReset.instance.cleanFields(event);
        setDto(new AtributosDTO());
        getDto().setTipo(TiposAtributoCCEnum.ABONADOS.getValue());
        zona = zonaAbonado;
    }

    @Override
    public void prepareModify() {
        super.prepareModify();
        zona = null;
        if (getDto().getTipo() != null) {
            if (getDto().getTipo().intValue() == TiposAtributoCCEnum.CLIENTES.getValue()) {
                zona = zonaCliente;
            }
            if (getDto().getTipo().intValue() == TiposAtributoCCEnum.ABONADOS.getValue()) {
                zona = zonaAbonado;
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                setDto(new AtributosDTO());
                find();
                break;

            default:
                break;
        }
    }

    public void handleAtributoCliAb() {
        zona = null;
        if (getDto().getTipo() != null) {
            if (getDto().getTipo().intValue() == TiposAtributoCCEnum.CLIENTES.getValue()) {
                zona = zonaCliente;
            }
            if (getDto().getTipo().intValue() == TiposAtributoCCEnum.ABONADOS.getValue()) {
                zona = zonaAbonado;
            }
        }
        getDto().setIndZona(null);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void fail(es.gossan.core.bean.CRUDBean.OPERATIONS ope) {
        // No hacemos redirección
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return log;
    }

    /**
     * @return the filteredValue
     */
    public List<AtributosDTO> getFilteredValue() {
        return filteredValue;
    }

    /**
     * @param filteredValue
     *            the filteredValue to set
     */
    public void setFilteredValue(List<AtributosDTO> filteredValue) {
        this.filteredValue = filteredValue;
    }

    public void checkIndObligatorio() {
        if (!getDto().isBindVisible())
            getDto().setBindObligatorio(false);
    }

    public List<SelectItem> getZona() {
        return zona;
    }

    public List<SelectItem> getZonaCliente() {
        return zonaCliente;
    }

    public List<SelectItem> getZonaAbonado() {
        return zonaAbonado;
    }

    public void setZona(List<SelectItem> zona) {
        this.zona = zona;
    }

    public void setZonaCliente(List<SelectItem> zonaCliente) {
        this.zonaCliente = zonaCliente;
    }

    public void setZonaAbonado(List<SelectItem> zonaAbonado) {
        this.zonaAbonado = zonaAbonado;
    }

}
