package es.gossan.gosbilling.integracion.masmovil.bean;

import java.text.SimpleDateFormat;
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
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.integracion.masmovil.IMasMovilBusiness;
import es.gossan.services.dto.telefonia.movil.CodDescDTO;
import es.gossan.services.dto.telefonia.movil.LineaTelefonicaDTO;
import es.gossan.services.dto.telefonia.movil.mm.MasMovilConstantes;

public class MasMovilDetallePortabilidadBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -2192978689227854018L;
    private static final Logger logger = Logger.getLogger(MasMovilDetallePortabilidadBean.class);

    private IMasMovilBusiness masMovilBusiness;
    private LineaTelefonicaDTO dto;
    private String codCliente;

    @Override
    public void init() {
        String contrato = JSFUtils.instance.getParameter(AttributeEnum.ID.name().toLowerCase());
        codCliente = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        try {
            if (!StringUtils.isBlank(contrato)) {
                dto = masMovilBusiness.consultaDetallePortabilidades(contrato);
                if (dto != null && !StringUtils.isBlank(dto.getOperadorDonante())) {
                    List<CodDescDTO> listaOperadores = masMovilBusiness.listadoOperadores(dto.getReferenciaCliente());

                    if (listaOperadores != null && !listaOperadores.isEmpty()) {
                        for (CodDescDTO oper : listaOperadores) {
                            if (oper.getId().equalsIgnoreCase(dto.getOperadorDonante())) {
                                dto.setOperadorDonante(oper.getDesc());
                                break;
                            }
                        }
                    }
                    if (!StringUtils.isBlank(dto.getFechaVentanaCambio())) {
                        try {
                            dto.setFechaVentanaCambio(new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT)
                                    .format(new SimpleDateFormat(MasMovilConstantes.Formatos.FECHA_PORTABILIDAD).parse(dto.getFechaVentanaCambio())));
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }
            }
        } catch (BusinessException e) {
            dto = null;
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            dto = null;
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

    public LineaTelefonicaDTO getDto() {
        return dto;
    }

    public void setDto(LineaTelefonicaDTO dto) {
        this.dto = dto;
    }

    public String getCodCliente() {
        return codCliente;
    }

    public void setCodCliente(String codCliente) {
        this.codCliente = codCliente;
    }

    public String volver() {
        String outcome = null;
        if (!StringUtils.isBlank(codCliente))
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + codCliente;
        else
            outcome = StaticRed.MASMOVIL_LIST_PORT + StaticRed.JSF_STATIC_REDIRECT;
        return outcome;
    }

}
