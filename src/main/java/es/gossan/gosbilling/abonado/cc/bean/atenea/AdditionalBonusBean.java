package es.gossan.gosbilling.abonado.cc.bean.atenea;

import java.io.Serializable;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.atenea.ContractAdditionalBonusBusiness;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class AdditionalBonusBean implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 3021516375388924126L;

    private static final Logger logger = Logger.getLogger(AdditionalBonusBean.class);

    private IConceptosBIBusiness conceptosBIBusiness;
    private ContractAdditionalBonusBusiness contractAdditionalBonusBusiness;

    private List<ConceptosBIDTO> bonusAvailables = null;

    private Long codAbonado = null;
    private Long codCliente = null;

    private Long[] selectedBonus = new Long[] {};

    public void init() {

        setCustomerAndSubscriber();

        try {
            loadBonus();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void setCustomerAndSubscriber() {
        codCliente = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase()));
        codAbonado = Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase()));
    }

    private void loadBonus() throws BusinessException, RuleException {
        ConceptosBIDTO filtro = new ConceptosBIDTO();
        filtro.setProducto(new ProductoGEDTO(Constantes.PRODUCTO_ATENEA_MOVIL_BONUS));
        bonusAvailables = conceptosBIBusiness.find(filtro);
    }

    public String contract() {
        String outcome = null;

        if (selectedBonus != null && selectedBonus.length > 0) {

            try {

                contractAdditionalBonusBusiness.crontract(codCliente, codAbonado, selectedBonus);

                outcome = new StringBuilder(StaticRed.SERVICIOS_CLIENTE).append(StaticRed.JSF_STATIC_REDIRECT)
                        .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(codCliente).append(StaticRed.AND)
                        .append(AttributeEnum.SUCCESS.name().toLowerCase()).append("=true").toString();
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, Boolean.TRUE);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }

        return outcome;
    }

    public String cancel() {
        return new StringBuilder(StaticRed.SERVICIOS_CLIENTE).append(StaticRed.JSF_STATIC_REDIRECT)
                .append(AttributeEnum.COD_CLIENTE.name().toLowerCase()).append("=").append(codCliente).toString();
    }

    public Long[] getSelectedBonus() {
        return selectedBonus;
    }

    public void setSelectedBonus(Long[] selectedBonus) {
        this.selectedBonus = selectedBonus;
    }

    public List<ConceptosBIDTO> getBonusAvailables() {
        return bonusAvailables;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setContractAdditionalBonusBusiness(ContractAdditionalBonusBusiness contractAdditionalBonusBusiness) {
        this.contractAdditionalBonusBusiness = contractAdditionalBonusBusiness;
    }

}
