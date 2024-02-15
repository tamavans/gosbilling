package es.gossan.gosbilling.integracion.masmovil.bean;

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
import es.gossan.gosbilling.integracion.masmovil.IMasMovilBusiness;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.gosbilling.provision.pr.bean.TipoAccionProgramada;
import es.gossan.gosbilling.provision.pr.business.IAccionesProgramadasPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.AccionesProgramadasPRDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;

public class MasMovilQueryNewLineBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -4320265730715687270L;

    private static final Logger logger = Logger.getLogger(MasMovilQueryNewLineBean.class);

    private IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IMasMovilBusiness masMovilBusiness;

    private LineaTelefonicaDTO linea = null;
    private String codCliente = null;
    private String codAbonado = null;
    private String refCliente = null;
    private String iccid = null;

    @Override
    public void init() {
        codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        codAbonado = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());
        iccid = JSFUtils.instance.getParameter(AttributeEnum.ICCID.name().toLowerCase());
        refCliente = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        try {
            AbonadosCCDTO abonado = new AbonadosCCDTO(Long.parseLong(codAbonado));
            abonado = abonadosCCBusiness.getMinimalById(abonado);
            if (StringUtils.containsIgnoreCase(abonado.getTxtTerminal(), MMDataAttributes.ICCID.name())) {
                consulta();
            } else {
                linea = new LineaTelefonicaDTO();
                linea.setCod(abonado.getTxtTerminal());
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public String verAbonado() {
        return StaticRed.EDITAR_ABONADO + "?faces-redirect=true&amp;id=" + String.valueOf(codAbonado);
    }

    public String verCliente() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
    }

    public void consulta() {
        try {
            LineaTelefonicaDTO filtro = new LineaTelefonicaDTO();
            filtro.setReferenciaCliente(refCliente);
            filtro.setIcc(iccid);
            List<LineaTelefonicaDTO> lineasActivas = masMovilBusiness.findLine(filtro);
            filtro = null;
            if (lineasActivas != null && !lineasActivas.isEmpty()) {
                linea = lineasActivas.get(0);
            }

            if (linea != null) {
                AbonadosCCDTO abonado = new AbonadosCCDTO(Long.parseLong(codAbonado));
                abonado = abonadosCCBusiness.findById(abonado);
                abonado.setTxtAlias(abonado.getTxtTerminal());
                abonado.setTxtTerminal(linea.getTelefono());
                abonadosCCBusiness.modify(abonado);
                AccionesProgramadasPRDTO accionFinalizada = new AccionesProgramadasPRDTO();
                accionFinalizada.setCodProvision(ProvisionEnum.MASMOVIL.getValue());
                accionFinalizada.setIndAccion(TipoAccionProgramada.POST_ALTA.getId());
                accionFinalizada.setTxtRequest("%" + MMDataAttributes.ICCID.name() + "%" + iccid + "%");
                accionFinalizada.setFiltrarNoEjecutada(Boolean.TRUE);

                List<AccionesProgramadasPRDTO> list = accionesProgramadasPRBusiness.find(accionFinalizada);
                if (list != null && list.size() == 1) {
                    accionesProgramadasPRBusiness.delete(list.get(0));
                }
            }
        } catch (RuleException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        } catch (BusinessException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));

        }
    }

    public IMasMovilBusiness getMasMovilBusiness() {
        return masMovilBusiness;
    }

    public void setMasMovilBusiness(IMasMovilBusiness masMovilBusiness) {
        this.masMovilBusiness = masMovilBusiness;
    }

    public IAccionesProgramadasPRBusiness getAccionesProgramadasPRBusiness() {
        return accionesProgramadasPRBusiness;
    }

    public void setAccionesProgramadasPRBusiness(IAccionesProgramadasPRBusiness accionesProgramadasPRBusiness) {
        this.accionesProgramadasPRBusiness = accionesProgramadasPRBusiness;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public LineaTelefonicaDTO getLinea() {
        return linea;
    }

    public void setLinea(LineaTelefonicaDTO linea) {
        this.linea = linea;
    }

}
