package es.gossan.gosbilling.validaciones.cc.clientes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.ObjectMapper;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.alarmas.ra.bean.TiposAlarmasEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmaBoolEjecutadoEnum;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.alarmas.ra.process.EnvioAlarmasRADE;
import es.gossan.gosbilling.clientes.cc.bean.TipoIdentificacionEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.validaciones.cc.ValidarEntidades;

public class ValidarClienteWikiker extends ValidarClienteImpl implements ValidarEntidades<ClienteCCDTO> {

    private static Logger logger = Logger.getLogger(ValidarClienteWikiker.class);

    @Override
    public void validar(ClienteCCDTO cliente) throws RuleException, BusinessException {
        super.validar(cliente);

        if ((cliente.getTipoIdentificador().getId() == TipoIdentificacionEnum.DNI.getValue()
                || cliente.getTipoIdentificador().getId() == TipoIdentificacionEnum.DNI_SIN_VALIDAR.getValue()
                || cliente.getTipoIdentificador().getId() == TipoIdentificacionEnum.NIF.getValue()
                || cliente.getTipoIdentificador().getId() == TipoIdentificacionEnum.NIE.getValue()
                || cliente.getTipoIdentificador().getId() == TipoIdentificacionEnum.PASAPORTE.getValue())
                && StringUtils.isBlank(cliente.getTxtApellido())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_PRIMER_APELL_OBL));
        }

        boolean esClientePotencial = false;
        if (cliente.getAtributos() != null && !cliente.getAtributos().isEmpty()) {
            for (ClienteAtributoCCDTO at : cliente.getAtributos()) {
                if (at.getAtributo() != null && at.getAtributo().getId() != null
                        && at.getAtributo().getId().longValue() == Constantes.ATRIBUTO_CLIENTE_POTENCIAL
                        && ("SI".equalsIgnoreCase(at.getName()) || "SÍ".equalsIgnoreCase(at.getName()) || "YES".equalsIgnoreCase(at.getName()))) {
                    esClientePotencial = true;
                    break;
                }
            }
        }

        if (!esClientePotencial) {
            ParamGSDTO param = getParamGSBusiness().obtenerParametro(FinalParamGSEnum.ALARMA_AREA_CLIENTE_SUBJECT);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                if (!StringUtils.isBlank(cliente.getTxtEmail()) && !StringUtils.isBlank(cliente.getTxtUsuarioWeb())
                        && !StringUtils.isBlank(cliente.getTxtPasswordWeb())) {
                    boolean generarAlarma = false;

                    try {
                        Integer count = super.getDao().existe(cliente);
                        generarAlarma = count == null || count.intValue() == 0;
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }

                    if (generarAlarma) {

                        AlarmasRADTO a = new AlarmasRADTO();
                        a.setTxtDirmail(EnvioAlarmasRADE.PREFIJO_MAILTO + cliente.getTxtEmail());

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

                        a.setTxtSubject(param.getValor());
                        param = getParamGSBusiness().obtenerParametro(FinalParamGSEnum.ALARMA_AREA_CLIENTE_TEMPLATE.getKey() + locale);
                        try {
                            if (param != null && !StringUtils.isBlank(param.getValor())) {
                                ObjectMapper omapper = new ObjectMapper();
                                Map<String, String> map = new HashMap<>();
                                map.put("template", param.getValor());
                                map.put("user", cliente.getTxtUsuarioWeb());
                                map.put("passwd", cliente.getTxtPasswordWeb());
                                map.put("name", cliente.getTxtNombre());

                                a.setTxtTexto(omapper.writeValueAsString(map));
                                if (cliente.getAlarmas() == null)
                                    cliente.setAlarmas(new ArrayList<>());
                                cliente.getAlarmas().add(a);
                            }
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                }

            }
        }
    }

}
