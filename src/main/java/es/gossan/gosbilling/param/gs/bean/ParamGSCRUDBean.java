package es.gossan.gosbilling.param.gs.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.CRUDBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.FormReset;
import es.gossan.core.spring.factory.CacheGSParamFactory;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.RestUtils;
import es.gossan.core.utils.RestUtils.HTTP_METHOD;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.direccion.cc.business.IDireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.dto.TipoGSEnum;
import es.gossan.gosbilling.systen.bean.CheckPointBean;

public class ParamGSCRUDBean extends CRUDBean<ParamGSDTO, IParamGSBusiness> {

    /**
     * 
     */
    private static final long serialVersionUID = 6333424416763047097L;
    public static final Logger logger = Logger.getLogger(ParamGSCRUDBean.class);

    private IDireccionCCBusiness direccionCCBusiness;
    private CacheGSParamFactory cacheGSParamFactory;

    private List<ParamGSDTO> filterValue;
    public boolean mode;

    @Override
    public void init() {
        setDto(new ParamGSDTO());
        getDto().setTipo(TipoGSEnum.SIMPLE.getValue());
        setCriteria(new ParamGSDTO());
        setList(new ArrayList<ParamGSDTO>());
        super.find();
        mode = true;
    }

    @Override
    public void success(OPERATIONS ope) {
        switch (ope) {
            case SAVE:
            case UPDATE:
            case DELETE:
                setDto(new ParamGSDTO());
                mode = true;
                find();
                break;

            default:
                break;
        }
    }

    public void clean(ActionEvent evt) {
        if (evt != null) {
            FormReset.instance.cleanFields(evt);
        }
        setDto(new ParamGSDTO());
        mode = true;
    }

    public void prepareModify() {
        if (getSelected() != null) {
            setDto(getSelected());
            getDto().setId(3l); // Saltar la condicion y haga el update en CRUD
            setSelected(null);
            mode = false;
        }
    }

    public void formatearDir(ActionEvent evt) {
        List<DireccionCCDTO> direcciones;

        try {
            direcciones = direccionCCBusiness.findAll(null);

            for (DireccionCCDTO direccion : direcciones) {
                direccionCCBusiness.modify(direccion);
            }

            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, "Operacion realizada con éxito."));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public void refrescarGSPARAM() {

        cacheGSParamFactory.refresh();

        String urlRefresh = "https://localhost:8083/gosresources/FacadeServlet?GetConn=jdbc.1&updatec=true";
        try {
            ParamGSDTO param = super.getBusiness().obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlRefresh = param.getValor().trim() + "&updatec=true";
            }
            String result = RestUtils.instance.doRequest(HTTP_METHOD.GET, urlRefresh, "", "");
            if (StringUtils.contains(result, "Actualizado")) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL)));
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void runCheckPoint() {
        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    new CheckPointBean().doTaskNow();
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                }

            }
        }).start();
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
    }

    @Override
    public void fail(OPERATIONS ope) {
        // TODO Auto-generated method stub

    }

    @Override
    public Logger getLogger() {
        // TODO Auto-generated method stub
        return logger;
    }

    /**
     * @return the mode
     */
    public boolean isMode() {
        return mode;
    }

    /**
     * @param mode
     *            the mode to set
     */
    public void setMode(boolean mode) {
        this.mode = mode;
    }

    /**
     * @return the filterValue
     */
    public List<ParamGSDTO> getFilterValue() {
        return filterValue;
    }

    /**
     * @param filterValue
     *            the filterValue to set
     */
    public void setFilterValue(List<ParamGSDTO> filterValue) {
        this.filterValue = filterValue;
    }

    public final IDireccionCCBusiness getDireccionCCBusiness() {
        return direccionCCBusiness;
    }

    public final void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }

    public void setCacheGSParamFactory(CacheGSParamFactory cacheGSParamFactory) {
        this.cacheGSParamFactory = cacheGSParamFactory;
    }

}
