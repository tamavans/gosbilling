package es.gossan.gosbilling.integration.alea.felix.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.alea.felix.rest.dto.CPEStatusDTO;
import es.gossan.alea.felix.rest.dto.CustomerTechnicalInfoReportDTO;
import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integration.alea.felix.business.IAleaBusiness;

public class CpeStatus extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 4899209050600795592L;
    private static final Logger logger = Logger.getLogger(CpeStatus.class);

    private IAleaBusiness aleaBusiness;

    private CPEStatusDTO cpesDTO = null;
    private CustomerTechnicalInfoReportDTO ctirDTO;
    private String sId = null;
    private String sBack = null;

    @Override
    public void init() {
        String sSerialNumber;

        try {
            sSerialNumber = JSFUtils.instance.getParameter("serialNumber");
            sId = JSFUtils.instance.getParameter("cod_cliente");
            sBack = JSFUtils.instance.getParameter("back");

            aleaBusiness.configure(new ClienteCCDTO(Long.parseLong(sId)));

            cpesDTO = aleaBusiness.cpeStatus(sSerialNumber);
            ctirDTO = aleaBusiness.customerTechnicalInfoReport(sSerialNumber);
        } catch (RuleException re) {
            logger.error(re.getMessage(), re);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
        } catch (BusinessException e) {
            cpesDTO = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(e.getMessage(), e.getArgs())));
        }
    }

    public final CPEStatusDTO getCpesDTO() {
        return cpesDTO;
    }

    public final void setCpesDTO(CPEStatusDTO cpesDTO) {
        this.cpesDTO = cpesDTO;
    }

    public final CustomerTechnicalInfoReportDTO getCtirDTO() {
        return ctirDTO;
    }

    public final void setCtirDTO(CustomerTechnicalInfoReportDTO ctirDTO) {
        this.ctirDTO = ctirDTO;
    }

    public IAleaBusiness getAleaBusiness() {
        return aleaBusiness;
    }

    public void setAleaBusiness(IAleaBusiness aleaBusiness) {
        this.aleaBusiness = aleaBusiness;
    }

    public String volver() {
        if (sBack.equals("servicios-cliente")) {
            return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + sId;
        } else if (sBack.equals("perfil-cliente")) {
            return StaticRed.PERFIL_USUARIO_ALEA_FELIX + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + sId;
        } else {
            return "";
        }
    }
}
