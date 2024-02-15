package es.gossan.gosbilling.services.mail.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class RecPassInternoBean extends BasicBean {

    private static final long serialVersionUID = 1807629223798592829L;

    private static final Logger logger = Logger.getLogger(RecPassInternoBean.class);
    public static final String TEMPLATE_MAIL_ENVIO_PASS = "recuperar_pass.vm";

    private IClienteCCBusiness clienteCCBusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void init() {
    }

    public void send(ClienteCCDTO cliente) {
        try {
            cliente = clienteCCBusiness.findById(cliente);

            if (cliente != null && !StringUtils.isBlank(cliente.getTxtEmail()) && !StringUtils.isBlank(cliente.getTxtPasswordWeb())) {

                cliente.setTxtPasswordWeb(UtilsEnum.instance.generarCadenaAleatoria(8));
                clienteCCBusiness.modify(cliente);

                MailDTO mdto = new MailDTO();
                Map<String, String> map = new HashMap<String, String>();

                // Plantilla y asunto
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ASUNTO_RECUPERAR_PASS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    mdto.setSubject(StringUtils.trim(param.getValor()));
                } else {
                    mdto.setSubject(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ENVIO_PASS_CLIENTE));
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PLANTILLA_RECUPERAR_PASS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    mdto.setTemplate(param.getValor());
                } else {
                    mdto.setTemplate(TEMPLATE_MAIL_ENVIO_PASS);
                }

                mdto.setMails(new ArrayList<String>());
                for (String correo : StringUtils.split(StringUtils.replace(cliente.getTxtEmail(), ",", ";"), ";")) {
                    if (!StringUtils.isBlank(correo)) {
                        mdto.getMails().add(correo);
                    }
                }

                if (!mdto.getMails().isEmpty()) {
                    String aux = StringUtils.trim(cliente.getTxtNombre());
                    if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                        aux += " " + StringUtils.trim(cliente.getTxtApellido());
                    }
                    if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                        aux += " " + StringUtils.trim(cliente.getTxtLastApellido());
                    }

                    map.put("name", aux);
                    aux = null;
                    map.put(Constantes.Mail.Body.RecuperarPass.COD_CLIENTE, StringUtils.trim(String.valueOf(cliente.getCodCliente())));
                    map.put(Constantes.Mail.Body.RecuperarPass.PASSWD, StringUtils.trim(cliente.getTxtPasswordWeb()));
                    map.put(Constantes.Mail.Body.RecuperarPass.USER, StringUtils.trim(cliente.getTxtUsuarioWeb()));
                    map.put(Constantes.Mail.Body.RecuperarPass.DATE, (new SimpleDateFormat("dd/MM/yyyy")).format(new Date()));
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        map.put(Constantes.Mail.Body.RecuperarPass.COMPANY, StringUtils.trim(param.getValor()));
                    }
                    param = null;

                    clienteMailBusiness.sendMail(mdto, map, new AttachementDTO[] {});
                    clienteMailBusiness = null;
                    paramGSBusiness = null;

                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.sii.comunicacion.exito")));
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }

    }

    public IClienteMailBusiness getClienteMailBusiness() {
        return clienteMailBusiness;
    }

    public void setClienteMailBusiness(IClienteMailBusiness clienteMailBusiness) {
        this.clienteMailBusiness = clienteMailBusiness;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

}
