package es.gossan.gosbilling.facturas.bi.bean;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.facturas.bi.business.INumSerieBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.INumSerieFormatoBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.NumSerieFormatoBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieFormatoBIDTO;

public class NumSerieFormatoBean extends BasicBean {

    private static final long serialVersionUID = -395448135151014792L;

    private static final Logger logger = Logger.getLogger(NumSerieFormatoBean.class);

    private INumSerieBIBusiness numSerieBIBusiness;
    private INumSerieFormatoBIBusiness numSerieFormatoBIBusiness;
    private NumSerieFormatoBIDTO numSerieFormato;
    private NumSerieFormatoBIDTO numSerieFormatoSelected;
    private List<NumSerieFormatoBIDTO> listNumSerieFormato;
    private List<SelectItem> tiposDocumento = new ArrayList<>();
    private List<SelectItem> listaNumeracion = new ArrayList<>();
    private Long nuevaNumeracion = null;
    private Integer cantidadDigitos = 0;
    private String formato = null;
    private static final String YYYY_FORMAT = "%YYYY%";
    private static final String YY_FORMAT = "%YY%";
    private static final String LD_FORMAT = "%ld";

    // param
    private Long codNumSerie;
    private NumSerieBIDTO numSerie = null;

    @Override
    public void init() {
        try {
            codNumSerie = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase()));
            clean();
            cargarListNumSerieFormato();
            getSelectTiposDocumento();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    public void guardar() {
        try {
            if (numSerieFormato.getId() == null) {
                numSerieFormato.setNumSerie(numSerie);
                numSerieFormatoBIBusiness.create(numSerieFormato);
            } else {
                numSerieFormatoBIBusiness.modify(numSerieFormato);
            }

            clean();
            cargarListNumSerieFormato();

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void eliminar() {
        try {
            if (numSerieFormatoSelected != null) {
                numSerieFormatoBIBusiness.delete(numSerieFormatoSelected);
                numSerieFormatoSelected = null;

                clean();
                cargarListNumSerieFormato();
            }
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void clean() {
        cantidadDigitos = 0;
        numSerieFormato = new NumSerieFormatoBIDTO();
        formato = null;
        nuevaNumeracion = null;
        listaNumeracion = new ArrayList<>();
    }

    private void cargarListNumSerieFormato() throws BusinessException, RuleException {
        numSerie = numSerieBIBusiness.findById(new NumSerieBIDTO(codNumSerie));
        NumSerieFormatoBIDTO filtroNumSerieFormato = new NumSerieFormatoBIDTO();
        filtroNumSerieFormato.setNumSerie(numSerie);
        listNumSerieFormato = numSerieFormatoBIBusiness.find(filtroNumSerieFormato);
        getSelectNumeracion();
    }

    private void getSelectNumeracion() {

        nuevaNumeracion = 1l;

        for (NumSerieFormatoBIDTO item : listNumSerieFormato) {
            if (nuevaNumeracion <= item.getCodNumFactura()) {
                nuevaNumeracion = item.getCodNumFactura() + 1l;
            }

            SelectItem selectItem = new SelectItem(item.getCodNumFactura(), item.getCodNumFactura().toString());
            boolean sItemExists = false;

            for (SelectItem sItem : listaNumeracion) {
                if (sItem.getValue().equals(selectItem.getValue())) {
                    sItemExists = true;
                    break;
                }
            }

            if (!sItemExists) {
                listaNumeracion.add(selectItem);
            }
        }

        Collections.sort(listaNumeracion, new Comparator<SelectItem>() {
            @Override
            public int compare(SelectItem o1, SelectItem o2) {
                return StringUtils.compare(o1.getLabel(), o2.getLabel());
            }
        });

    }

    private void getSelectTiposDocumento() {
        for (TipoDocumentoEnum tipo : TipoDocumentoEnum.values()) {
            tiposDocumento.add(new SelectItem(tipo, tipo.getName()));
        }
    }

    public void prepareModify() {
        if (numSerieFormatoSelected != null) {
            numSerieFormato = UtilsEnum.instance.clone(numSerieFormatoSelected);
            numSerieFormatoSelected = null;
            setFormatPreview();
        }
    }

    public String redireccionSeriesFacturacion() {
        String view = null;
        if (codNumSerie != null && numSerie.getId() != null) {
            view = StaticRed.SERIES_FACTURACION + "?faces-redirect=true&amp;id=" + numSerie.getId();
        }
        return view;
    }

    public void setYearFourDigitsHandler() {
        numSerieFormato.setName((numSerieFormato.getName() != null ? numSerieFormato.getName() : "") + YYYY_FORMAT);
        setFormatPreview();
    }

    public void setYearTwoDigitsHandler() {
        numSerieFormato.setName((numSerieFormato.getName() != null ? numSerieFormato.getName() : "") + YY_FORMAT);
        setFormatPreview();
    }

    public void setBillingNumberHandler() {
        if (cantidadDigitos != null && cantidadDigitos > 0) {
            numSerieFormato.setName((numSerieFormato.getName() != null ? numSerieFormato.getName() : "") + ("%0" + cantidadDigitos + "ld"));
        } else {
            numSerieFormato.setName((numSerieFormato.getName() != null ? numSerieFormato.getName() : "") + LD_FORMAT);
        }
        setFormatPreview();
    }

    public void setFormatPreview() {

        if (numSerieFormato.getName() == null) {
            formato = null;
            return;
        }

        formato = numSerieFormato.getName();

        if (!NumSerieFormatoBIBusiness.isFormatoValido(formato)) {
            formato = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SERIES_FORMATO_INVALID);
            return;
        }

        Date date = new Date();
        DateFormat dateFormat;

        if (formato.contains(YYYY_FORMAT)) {
            dateFormat = new SimpleDateFormat("yyyy");
            formato = formato.replace(YYYY_FORMAT, dateFormat.format(date));
        }

        if (formato.contains(YY_FORMAT)) {
            dateFormat = new SimpleDateFormat("yy");
            formato = formato.replace(YY_FORMAT, dateFormat.format(date));
        }

        if (formato.contains("ld")) {
            formato = formato.replace("ld", "d");
            formato = String.format(formato, 1);
        }
    }

    public void setNumSerieBIBusiness(INumSerieBIBusiness numSerieBIBusiness) {
        this.numSerieBIBusiness = numSerieBIBusiness;
    }

    public void setNumSerieFormatoBIBusiness(INumSerieFormatoBIBusiness numSerieFormatoBIBusiness) {
        this.numSerieFormatoBIBusiness = numSerieFormatoBIBusiness;
    }

    public List<NumSerieFormatoBIDTO> getListNumSerieFormato() {
        return listNumSerieFormato;
    }

    public void setListNumSerieFormato(List<NumSerieFormatoBIDTO> listNumSerieFormato) {
        this.listNumSerieFormato = listNumSerieFormato;
    }

    public NumSerieFormatoBIDTO getNumSerieFormato() {
        return numSerieFormato;
    }

    public void setNumSerieFormato(NumSerieFormatoBIDTO numSerieFormato) {
        this.numSerieFormato = numSerieFormato;
    }

    public NumSerieFormatoBIDTO getNumSerieFormatoSelected() {
        return numSerieFormatoSelected;
    }

    public void setNumSerieFormatoSelected(NumSerieFormatoBIDTO numSerieFormatoSelected) {
        this.numSerieFormatoSelected = numSerieFormatoSelected;
    }

    public Long getCodNumSerie() {
        return codNumSerie;
    }

    public void setCodNumSerie(Long codNumSerie) {
        this.codNumSerie = codNumSerie;
    }

    public NumSerieBIDTO getNumSerie() {
        return numSerie;
    }

    public void setNumSerie(NumSerieBIDTO numSerie) {
        this.numSerie = numSerie;
    }

    public List<SelectItem> getTiposDocumento() {
        return tiposDocumento;
    }

    public void setTiposDocumento(List<SelectItem> tiposDocumento) {
        this.tiposDocumento = tiposDocumento;
    }

    public Integer getCantidadDigitos() {
        return cantidadDigitos;
    }

    public void setCantidadDigitos(Integer cantidadDigitos) {
        this.cantidadDigitos = cantidadDigitos;
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        this.formato = formato;
    }

    public List<SelectItem> getListaNumeracion() {
        return listaNumeracion;
    }

    public void setListaNumeracion(List<SelectItem> listaNumeracion) {
        this.listaNumeracion = listaNumeracion;
    }

    public Long getNuevaNumeracion() {
        return nuevaNumeracion;
    }

    public void setNuevaNumeracion(Long nuevaNumeracion) {
        this.nuevaNumeracion = nuevaNumeracion;
    }
}
