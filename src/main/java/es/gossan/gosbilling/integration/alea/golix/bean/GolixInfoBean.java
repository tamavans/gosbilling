package es.gossan.gosbilling.integration.alea.golix.bean;

import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.integration.alea.golix.business.IGolixBusiness;
import es.gossan.gosbilling.provision.pr.bean.GolixStatusEnum;
import es.gossan.it.golix.client.model.Cliente;
import es.gossan.it.golix.client.model.DeviceConfiguration;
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
    private String codCliente;

    private List<OptareParam> tiposTest;
    private OptareDiagnosticDTO resultadoTest;

    private String selectedTest;

    private Cliente clienteGolix;
    private DeviceConfiguration deviceConfiguration;
    private GolixStatusEnum golixStatus;

    @Override
    public void init() {
        try {
            abonado = abonadosCCBusiness.findById(processRequest());
            tiposTest = golixBusiness.tiposTest(abonado.getAbonadoGolix().getIdHogar());
            clienteGolix = golixBusiness.buscarCliente(golixBusiness.generarIdExterno(abonado));
            deviceConfiguration = golixBusiness.deviceConfiguration(golixBusiness.generarIdExterno(abonado));
            golixStatus = golixBusiness.provisionStatus(golixBusiness.generarIdExterno(abonado));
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

        codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());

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

    public String volver() {
        String outcome = null;

        if (StringUtils.isNoneBlank(codCliente)) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
        }

        return outcome;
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

    public Cliente getClienteGolix() {
        return clienteGolix;
    }

    public void setClienteGolix(Cliente clienteGolix) {
        this.clienteGolix = clienteGolix;
    }

    public DeviceConfiguration getDeviceConfiguration() {
        return deviceConfiguration;
    }

    public void setDeviceConfiguration(DeviceConfiguration deviceConfiguration) {
        this.deviceConfiguration = deviceConfiguration;
    }

    public GolixStatusEnum getGolixStatus() {
        return golixStatus;
    }

    public void setGolixStatus(GolixStatusEnum golixStatus) {
        this.golixStatus = golixStatus;
    }

}
