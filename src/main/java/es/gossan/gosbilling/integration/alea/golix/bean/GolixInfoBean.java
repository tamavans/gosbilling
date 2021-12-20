package es.gossan.gosbilling.integration.alea.golix.bean;

import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.integration.alea.golix.business.IGolixBusiness;
import es.gossan.it.golix.client.model.Cliente;
import es.gossan.it.golix.client.model.OptareDiagnosticDTO;
import es.gossan.it.golix.client.model.OptareParam;

public class GolixInfoBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = 8392567168160968871L;

    private static final Logger logger = Logger.getLogger(GolixInfoBean.class);

    private IAbonadosCCBusiness abonadosCCBusiness;
    private IGolixBusiness golixBusiness;

    private AbonadosCCDTO abonado;

    private List<OptareParam> tiposTest;
    private OptareDiagnosticDTO resultadoTest;

    private String selectedTest;

    @Override
    public void init() {
        try {
            abonado = abonadosCCBusiness.findById(processRequest());
            tiposTest = golixBusiness.tiposTest(abonado.getAbonadoGolix().getIdHogar());
        } catch (BusinessException e) {
            abonado = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            abonado = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private AbonadosCCDTO processRequest() {
        AbonadosCCDTO abonadoLocal = null;

        if (!StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase()))) {
            abonadoLocal = new AbonadosCCDTO();
            abonadoLocal.setId(Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase())));
        }

        return abonadoLocal;
    }

    public void exeTest() {
        try {
            Cliente cliente = golixBusiness.buscarCliente(golixBusiness.generarIdExterno(abonado));

            resultadoTest = golixBusiness.test(selectedTest, cliente.getId());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public IGolixBusiness getGolixBusiness() {
        return golixBusiness;
    }

    public void setGolixBusiness(IGolixBusiness golixBusiness) {
        this.golixBusiness = golixBusiness;
    }

    public List<OptareParam> getTiposTest() {
        return tiposTest;
    }

    public void setTiposTest(List<OptareParam> tiposTest) {
        this.tiposTest = tiposTest;
    }

    public OptareDiagnosticDTO getResultadoTest() {
        return resultadoTest;
    }

    public void setResultadoTest(OptareDiagnosticDTO resultadoTest) {
        this.resultadoTest = resultadoTest;
    }

    public String getSelectedTest() {
        return selectedTest;
    }

    public void setSelectedTest(String selectedTest) {
        this.selectedTest = selectedTest;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }
}
