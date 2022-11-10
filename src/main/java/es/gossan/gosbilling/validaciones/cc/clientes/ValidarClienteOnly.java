package es.gossan.gosbilling.validaciones.cc.clientes;

import java.util.ArrayList;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.alarmas.ra.bean.TiposAlarmasEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmaBoolEjecutadoEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.alarmas.ra.process.EnvioAlarmasRADE;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarClienteOnly extends ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException {
        super.validar(cliente);

        if (cliente != null) {

            String iban = StringUtils.trim(cliente.getTxtNumformatopago());
            if (!StringUtils.isBlank(iban)) {
                // si la entidad es una de estas
                // [13:28:39] Onlycable: Francisco (rebu): 0019
                // [13:28:39] Onlycable: Francisco (rebu): 0217
                // [13:28:41] Onlycable: Francisco (rebu): 0236
                // [13:28:43] Onlycable: Francisco (rebu): 1465

                // --> la forma de pago no puede ser :
                // pago 9,41 ni 50

                String entidad = StringUtils.substring(iban, 4, 8);
                if (cliente.getFormapago() != null && cliente.getFormapago().getId() != null

                        && (cliente.getFormapago().getId().longValue() == 9l || cliente.getFormapago().getId().longValue() == 41l
                                || cliente.getFormapago().getId().longValue() == 50l)

                        && (!StringUtils.startsWith(iban, "ES") || StringUtils.equalsIgnoreCase("0019", entidad)
                                || StringUtils.equalsIgnoreCase("0130", entidad) || StringUtils.equalsIgnoreCase("0217", entidad)
                                || StringUtils.equalsIgnoreCase("0236", entidad) || StringUtils.equalsIgnoreCase("1465", entidad))) {
                    // ---> El IBAN es extragenero utiliza una forma de pago SEPA BASICO
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_IBAN_EXTRANFPGO));
                }
                entidad = null;
            }

            if (!StringUtils.isBlank(cliente.getTxtUsuarioWeb())) {
                Long valor;
                try {
                    valor = super.getDao().buscarWebUserUnico(cliente);
                } catch (Exception e) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_USU),
                            new BusinessException(UtilsEnum.instance.toStringObject(cliente), e)); // para q envie el mail.
                }
                if (valor != null && valor.longValue() > 0) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_USU));
                }
            }

            if (!StringUtils.isBlank(cliente.getTxtUsuarioWeb()) && StringUtils.isBlank(cliente.getTxtPasswordWeb())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_PASS_OBL));
            }

            if (!StringUtils.isBlank(cliente.getTxtPasswordWeb()) && StringUtils.trim(cliente.getTxtPasswordWeb()).length() < 6) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.VE_CLIENTE_ONLY_WEB_PASS));
            }

            if (!StringUtils.isBlank(cliente.getTxtUsuarioWeb()) && !StringUtils.isBlank(cliente.getTxtPasswordWeb())) {
                AlarmasRADTO a = null;

                if ((!StringUtils.isBlank(cliente.getTxtNumtelf1()) && UtilsEnum.instance.esTelefono(cliente.getTxtNumtelf1()))
                        || (!StringUtils.isBlank(cliente.getTxtNumtelf2()) && UtilsEnum.instance.esTelefono(cliente.getTxtNumtelf1()))) {
                    a = new AlarmasRADTO();
                    a.setTxtDirmail(EnvioAlarmasRADE.PREFIJO_SMSTO
                            + (StringUtils.isBlank(cliente.getTxtNumtelf1()) ? cliente.getTxtNumtelf2() : cliente.getTxtNumtelf1()));
                } else {
                    if (!StringUtils.isBlank(cliente.getTxtEmail())) {
                        a = new AlarmasRADTO();
                        a.setTxtDirmail(EnvioAlarmasRADE.PREFIJO_MAILTO + cliente.getTxtEmail());
                    }
                }

                if (a != null) {

                    boolean generarAlarma = false;

                    try {
                        Integer count = super.getDao().existe(cliente);
                        generarAlarma = count == null || count.intValue() == 0;
                    } catch (Exception ex) {
                        Logger.getLogger(ValidarClienteWikiker.class).error(ex.getMessage(), ex);
                    }

                    if (generarAlarma) {

                        String locale = "";

                        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {
                            for (ClienteAtributoCCDTO atr : cliente.getAtributos()) {
                                if (atr.getAtributo().getId() == Constantes.ATRIBUTO_LOCALE_CLIENTE) {
                                    locale = "_" + StringUtils.trim(atr.getName());
                                }
                            }
                        }

                        a.setBoolEjecutadoEnum(AlarmaBoolEjecutadoEnum.SIN_PROCESAR);
                        a.setCodTipAlarma(TiposAlarmasEnum.NOTIFICACION.getValue());

                        ParamGSDTO param = getParamGSBusiness().obtenerParametro(FinalParamGSEnum.ALARMA_AREA_CLIENTE_SUBJECT.getKey() + locale);
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            a.setTxtSubject(param.getValor());
                            param = getParamGSBusiness().obtenerParametro(FinalParamGSEnum.ALARMA_AREA_CLIENTE_BODY.getKey() + locale);
                            if (param != null && !StringUtils.isBlank(param.getValor())) {
                                a.setTxtTexto(param.getValor());
                                a.setTxtTexto(StringUtils.replace(a.getTxtTexto(), "|name|", cliente.getTxtNombre()));
                                a.setTxtTexto(StringUtils.replace(a.getTxtTexto(), "|user|", cliente.getTxtUsuarioWeb()));
                                a.setTxtTexto(StringUtils.replace(a.getTxtTexto(), "|passwd|", cliente.getTxtPasswordWeb()));
                                if (cliente.getAlarmas() == null)
                                    cliente.setAlarmas(new ArrayList<>());
                                cliente.getAlarmas().add(a);
                            }
                        }
                    }

                }
            }

            cliente.setIndFacturable(1);
        }

    }

}
