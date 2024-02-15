package es.gossan.gosbilling.abonado.cc.bean.atenea;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCIFNIF;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Line;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Titular;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

final class LineComponenteValidation {

    private LineComponenteValidation() {
    }

    public static boolean validate(Line line, FacesContext context) {
        boolean passValidation = true;

        if (!UtilsEnum.instance.esTelefonoMovil(line.getMsisdn())) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                    FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_NOT_MSISDN, (StringUtils.isBlank(line.getMsisdn())) ? "" : line.getMsisdn())));
            return false;
        }

        if (line.getPortability() != null) {

            if (line.getPortability().getCahngeTime() != null && line.getPortability().getCahngeTime().before(new Date())) {
                passValidation = false;
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_FUTURE_DATE, line.getMsisdn())));
            }

            if (line.getPortability().isPrepay() && StringUtils.isBlank(line.getPortability().getIccidOrigin())) {
                passValidation = false;

                context.addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "",
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                                        UtilsMessagesEnum.instance.getMessage("es.gossan.gosbilling.cc.abonado.create.mobile.fields.iccid_orig"))));
            }

            if (line.getPortability().getTitular() != null && line.getPortability().isOtherTitular()) {
                passValidation = validateTitular(line, line.getPortability().getTitular(), context) && passValidation;
            }
        }

        if (line.getRestrictions().isOutgoingCalls() && line.getRestrictions().isInternationalCalls()) {
            passValidation = false;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_PORT_OTITULAR_RESTRICTIONS_OUTGOING, line.getMsisdn())));
        }

        if (line.getLimits() != null) {
            if (line.getLimits().getBillshockLimit() != null && line.getLimits().getBillshockLimit() < 0) {
                passValidation = false;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_LIMIT_BIGGER_THAN_ZERO,
                                        UtilsMessagesEnum.instance
                                                .getMessage("es.gossan.gosbilling.cc.abonado.create.mobile.fields.share.limit.billshockLimit"))));
            }
            if (line.getLimits().getConsumptionLimit() != null && line.getLimits().getConsumptionLimit() < 0) {
                passValidation = false;
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_LIMIT_BIGGER_THAN_ZERO,
                                        UtilsMessagesEnum.instance
                                                .getMessage("es.gossan.gosbilling.cc.abonado.create.mobile.fields.share.limit.consumptionLimit"))));
            }
            if (line.getLimits().getSharedConsumptionLimit() != null && line.getLimits().getSharedConsumptionLimit() < 0) {
                passValidation = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_LIMIT_BIGGER_THAN_ZERO,
                                UtilsMessagesEnum.instance
                                        .getMessage("es.gossan.gosbilling.cc.abonado.create.mobile.fields.share.limit.sharedConsumptionLimit"))));
            }
        }

        return passValidation;
    }

    private static boolean validateTitular(Line line, Titular titular, FacesContext context) {

        boolean passValidation = true;

        if (StringUtils.isBlank(titular.getName())) {
            passValidation = false;
            if (titular.getDocumentType().intValue() != TipoIdentificacionEnum.CIF.getValue()) {
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_PORT_OTITULAR_NAME, line.getMsisdn())));
            } else {
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_PORT_OTITULAR_RS, line.getMsisdn())));
            }
        }

        if (titular.getDocumentType().intValue() != TipoIdentificacionEnum.CIF.getValue() && StringUtils.isBlank(titular.getFirstName())) {
            passValidation = false;
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_PORT_OTITULAR_FISRTNAME, line.getMsisdn())));
        }

        if (titular.getDocumentType() == TipoIdentificacionEnum.PASAPORTE.getValue()
                && (titular.getNacionalidad() == null || titular.getNacionalidad() <= 0)) {
            passValidation = false;
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_NATION_PASS, line.getMsisdn())));
        }

        if (titular.getDocumentType() == TipoIdentificacionEnum.CIF.getValue() && !ValidateCIFNIF.instance.validateCIF(titular.getDocument())) {
            passValidation = false;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_PORT_OTITULAR_IDFISCAL, line.getMsisdn())));
        }

        if ((titular.getDocumentType() == TipoIdentificacionEnum.DNI.getValue() || titular.getDocumentType() == TipoIdentificacionEnum.NIF.getValue())
                && !ValidateCIFNIF.instance.validateNIF(titular.getDocument())) {
            passValidation = false;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_PORT_OTITULAR_IDFISCAL, line.getMsisdn())));
        }

        if ((titular.getDocumentType() == TipoIdentificacionEnum.NIE.getValue()) && !ValidateCIFNIF.instance.validateNIE(titular.getDocument())) {
            passValidation = false;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREATELINE_REQUIRED_PORT_OTITULAR_IDFISCAL, line.getMsisdn())));
        }
        return passValidation;
    }

}
