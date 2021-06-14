package es.gossan.gosbilling.provision.pr.bean;

import java.util.ArrayList;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteServicioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteServicioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.integration.alea.golix.business.IGolixBusiness;
import es.gossan.gosbilling.provision.pr.business.IPaqueteServicioGolixPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.PaqueteServicioGolixPRDTO;

public class PaqueteServicioGolixBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 9133236977427010684L;

    private static final Logger logger = Logger.getLogger(PaqueteServicioGolixBean.class);

    private IPaquetesMKBusiness paquetesMKBusiness;
    private IPaqueteServicioMKBusiness paqueteServicioMKBusiness;
    private IPaqueteServicioGolixPRBusiness paqueteServicioGolixPRBusiness;
    private IGolixBusiness golixBusiness;

    private List<PaquetesMKDTO> paquetes = null;
    private List<PaqueteServicioGolixPRDTO> list = null;
    private List<String> templates = null;

    private PaquetesMKDTO paqueteSeleccionado;

    @Override
    public void init() {
        try {
            paquetes = paquetesMKBusiness.findAll(null);
            templates = golixBusiness.templates();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        } finally {
            paqueteSeleccionado = new PaquetesMKDTO();

            if (paquetes == null) {
                paquetes = new ArrayList<>();
            }

            if (templates == null) {
                templates = new ArrayList<>();
            }
        }
    }

    public void paqueteChangeListener() {
        try {
            cargarList();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void cargarList() throws BusinessException, RuleException {
        PaqueteServicioGolixPRDTO paqueteServicioGolix = new PaqueteServicioGolixPRDTO();
        paqueteServicioGolix.setPaquete(paqueteSeleccionado);
        List<PaqueteServicioGolixPRDTO> listPaqueteServicioGolix = paqueteServicioGolixPRBusiness.find(paqueteServicioGolix);

        PaqueteServicioMKDTO paqueteServicio = new PaqueteServicioMKDTO();
        paqueteServicio.setPaquete(paqueteSeleccionado);
        List<PaqueteServicioMKDTO> listPaqueteServicio = paqueteServicioMKBusiness.find(paqueteServicio);

        list = new ArrayList<>();

        for (PaqueteServicioMKDTO paqueteServicioIt : listPaqueteServicio) {

            boolean existe = false;

            for (PaqueteServicioGolixPRDTO paqueteServicioGolixIt : listPaqueteServicioGolix) {
                existe = paqueteServicioIt.getServicio().getId().equals(paqueteServicioGolixIt.getServicio().getId());
                if (existe) {
                    list.add(paqueteServicioGolixIt);
                    break;
                }
            }

            if (!existe) {
                paqueteServicioGolix = new PaqueteServicioGolixPRDTO();
                paqueteServicioGolix.setPaquete(paqueteServicioIt.getPaquete());
                paqueteServicioGolix.setServicio(paqueteServicioIt.getServicio());
                list.add(paqueteServicioGolix);
            }
        }
    }

    public void guardar() {
        try {
            List<PaqueteServicioGolixPRDTO> listGuardar = new ArrayList<>();

            for (PaqueteServicioGolixPRDTO item : list) {
                if (!(StringUtils.isBlank(item.getTemplate()) && !item.getbCatv() && !item.getbIptv() && !item.getbVoip() && !item.getbCustom1()
                        && !item.getbCustom2() && !item.getbCustom3())) {
                    listGuardar.add(item);
                }
            }

            PaqueteServicioGolixPRDTO paqueteServicioGolix = new PaqueteServicioGolixPRDTO();
            paqueteServicioGolix.setPaquete(paqueteSeleccionado);

            paqueteServicioGolixPRBusiness.delete(paqueteServicioGolix);

            if (!listGuardar.isEmpty())
                paqueteServicioGolixPRBusiness.createAll(listGuardar);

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

    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }

    public IPaqueteServicioMKBusiness getPaqueteServicioMKBusiness() {
        return paqueteServicioMKBusiness;
    }

    public void setPaqueteServicioMKBusiness(IPaqueteServicioMKBusiness paqueteServicioMKBusiness) {
        this.paqueteServicioMKBusiness = paqueteServicioMKBusiness;
    }

    public IPaqueteServicioGolixPRBusiness getPaqueteServicioGolixPRBusiness() {
        return paqueteServicioGolixPRBusiness;
    }

    public void setPaqueteServicioGolixPRBusiness(IPaqueteServicioGolixPRBusiness paqueteServicioGolixPRBusiness) {
        this.paqueteServicioGolixPRBusiness = paqueteServicioGolixPRBusiness;
    }

    public List<PaquetesMKDTO> getPaquetes() {
        return paquetes;
    }

    public void setPaquetes(List<PaquetesMKDTO> paquetes) {
        this.paquetes = paquetes;
    }

    public List<PaqueteServicioGolixPRDTO> getList() {
        return list;
    }

    public void setList(List<PaqueteServicioGolixPRDTO> list) {
        this.list = list;
    }

    public PaquetesMKDTO getPaqueteSeleccionado() {
        return paqueteSeleccionado;
    }

    public void setPaqueteSeleccionado(PaquetesMKDTO paqueteSeleccionado) {
        this.paqueteSeleccionado = paqueteSeleccionado;
    }

    public IGolixBusiness getGolixBusiness() {
        return golixBusiness;
    }

    public void setGolixBusiness(IGolixBusiness golixBusiness) {
        this.golixBusiness = golixBusiness;
    }

    public List<String> getTemplates() {
        return templates;
    }

    public void setTemplates(List<String> templates) {
        this.templates = templates;
    }
}
