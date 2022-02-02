package es.gossan.gosbilling.abonado.cc.bean.atenea;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Limits;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Line;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Portability;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Restrictions;
import es.gossan.gosbilling.abonado.cc.dto.atenea.Titular;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.it.atenea.model.line.create.AteneaTimeZone;
import es.gossan.it.atenea.model.line.create.Language;

public enum SubscriberToLine {
    get;

    public Line from(AbonadosCCDTO subscriber) throws RuleException {
        Line line = new Line();
        line.setMsisdn(subscriber.getTxtTerminal());
        // line.setOfferId(subscriber.getPaquete().getId());

        Map<Long, String> attributes = subscriber.getAttributeMap();
        line.setIccid(attributes.get(Constantes.ATRIBUTO_MOVIL_ICCID));

        setupPortability(line, attributes);

        setupRestrictions(line, attributes);

        setupLmits(line, attributes);

        setupMailbox(line, attributes);

        return line;
    }

    private void setupPortability(Line line, Map<Long, String> attributes) throws RuleException {

        if (attributes.getOrDefault(Constantes.ATRIBUTO_MOVIL_TIPO_ALTA, "").equals(Constantes.TIPO_ALTA_MOVIL_PORTABILIDAD)) {
            line.setPortability(new Portability());
            line.getPortability().setIccidOrigin(attributes.get(Constantes.ATRIBUTO_MOVIL_ICCID_DONANTE));
            line.getPortability().setPrepay(!StringUtils.isBlank(line.getPortability().getIccidOrigin()));

            String portDate = attributes.get(Constantes.ATRIBUTO_MOVIL_FEC_PORTABILIDAD);
            if (!StringUtils.isBlank(portDate)) {
                try {
                    line.getPortability().setCahngeTime(new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT).parse(portDate));
                } catch (ParseException pe) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_VALIDA_BAD_WINDOW_CHANGE),
                            pe);
                }
            }

            String otherTitularFiscalId = attributes.get(Constantes.ATRIBUTO_MOVIL_TITULAR_FISCAL_ID);
            if (!StringUtils.isBlank(otherTitularFiscalId)) {
                line.getPortability().setOtherTitular(true);
                line.getPortability().setTitular(new Titular());
                line.getPortability().getTitular().setDocument(otherTitularFiscalId);
                line.getPortability().getTitular().setDocumentType(Long.parseLong(attributes.get(Constantes.ATRIBUTO_MOVIL_TITULAR_FISCAL_TIPO)));
                line.getPortability().getTitular().setNacionalidad(Long.parseLong(attributes.get(Constantes.ATRIBUTO_MOVIL_TITULAR_NACIONALIDAD)));

                line.getPortability().getTitular()
                        .setType(Integer.parseInt(attributes.getOrDefault(Constantes.ATRIBUTO_MOVIL_TITULAR_TIPO_CLIENTE, "1")));

                line.getPortability().getTitular().setName(attributes.get(Constantes.ATRIBUTO_MOVIL_TITULAR_NOMBRE));
                line.getPortability().getTitular().setFirstName(attributes.get(Constantes.ATRIBUTO_MOVIL_TITULAR_PRIMER_APELLIDO));
                line.getPortability().getTitular().setLastName(attributes.get(Constantes.ATRIBUTO_MOVIL_TITULAR_SEGUNDO_APELLIDO));
            }
        }
    }

    private void setupRestrictions(Line line, Map<Long, String> attributes) {
        line.setRestrictions(new Restrictions());
        line.getRestrictions()
                .setOutgoingCalls(UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_OUTGOING_CALLS)));
        line.getRestrictions().setData(UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DATA)));
        line.getRestrictions().setInternationalCalls(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_INTERNATIONA_CALLS)));
        line.getRestrictions().setPremiumInformationNumbers(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_PREMIUM_INFORMATION_NUMBERS)));
        line.getRestrictions()
                .setOutgoingSms(UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_OUTGOING_SMS)));
        line.getRestrictions()
                .setIncomingSms(UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_INCOMING_SMS)));

        line.getRestrictions().setDisableInternationalFordwarding(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_INTERNATIONAL_FORDWARDING)));
        line.getRestrictions().setDisableGlobalRoaming(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_GLOBAL_ROAMING)));
        line.getRestrictions()
                .setZonesRoaming(UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_ZONES_ROAMING)));
        line.getRestrictions()
                .setDataRoaming(UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DATA_ROAMING)));
        line.getRestrictions()
                .setVoiceRoaming(UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_VOICE_ROAMING)));
        line.getRestrictions().setDisablePremiumEntertainmentNumbers(UtilsEnum.instance
                .esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_ENTERTAINMENT_NUMBERS)));
        line.getRestrictions().setDisablePremiumSms(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_SMS)));
        line.getRestrictions().setDisablePremiumCall118Ab(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_118AB)));
        line.getRestrictions().setDisablePremiumCall901902(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_901_902)));
        line.getRestrictions().setDisablePremiumCall905907(
                UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_RESTRICTIONS_DISABLE_PREMIUM_905_907)));
    }

    private void setupLmits(Line line, Map<Long, String> attributes) {

        line.setLimits(new Limits());

        line.getLimits().setSendSmsBehavior(UtilsEnum.instance.esConfirmacionPositiva(attributes.get(Constantes.ATRIBUTO_MOVIL_LIMITS_SMS_BEHAVIOR)));

        String limitValue = attributes.get(Constantes.ATRIBUTO_MOVIL_LIMITS_BILLSHOCK_LIMIT);
        if (!StringUtils.isBlank(limitValue))
            line.getLimits().setBillshockLimit(Integer.parseInt(limitValue));

        limitValue = attributes.get(Constantes.ATRIBUTO_MOVIL_LIMITS_CONSUMPTION_LIMIT);
        if (!StringUtils.isBlank(limitValue))
            line.getLimits().setConsumptionLimit(Integer.parseInt(limitValue));

        limitValue = attributes.get(Constantes.ATRIBUTO_MOVIL_LIMITS_SHARE_CONSUMPTION_LIMIT);
        if (!StringUtils.isBlank(limitValue))
            line.getLimits().setSharedConsumptionLimit(Double.parseDouble(StringUtils.replace(limitValue, ",", ".")));

    }

    private void setupMailbox(Line line, Map<Long, String> attributes) {
        line.setMailbox(attributes.getOrDefault(Constantes.ATRIBUTO_MOVIL_MAILBOX_LANG, Language.es.name()));
        line.setTimezone(
                Integer.parseInt(attributes.getOrDefault(Constantes.ATRIBUTO_MOVIL_MAILBOX_TZ, String.valueOf(AteneaTimeZone.PENINSULAR.value()))));
    }
}
