package es.gossan.gosbilling.comunicaciones.business;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.ClienteMailBusiness;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.comunicaciones.dto.ComunicacionesDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.param.sp.business.IMensajesSPBusiness;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.MensajesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

public class ComunicacionesBusiness implements IComunicacionesBusiness {

    private static final Logger logger = Logger.getLogger(ComunicacionesBusiness.class);

    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private IMensajesSPBusiness mensajesSPBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private IParamGSBusiness paramGSBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private IClienteCCBusiness clienteCCBusiness;
    private IClienteMailBusiness clienteMailBusiness;

    public void init() {
    }

    /**
     * 
     * @return Devuelve el numero de avisos generados
     * @throws BusinessException
     * @throws RuleException
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public long generarComunicacionesDevoluciones() throws BusinessException, RuleException {

        long numAvisos = 0;
        ParamGSDTO param = null;
        Long estado = null, tipo = null, trabajo = null, codasignacion = null;
        List<IncidenciasPasosSPDTO> list = null;
        String telefono;

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ESTADO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            try {
                estado = Long.parseLong(param.getValor().trim());
            } catch (Exception ex) {
                estado = null;
            }
        }
        if (estado != null) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TIPO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    tipo = Long.parseLong(param.getValor().trim());
                } catch (Exception ex) {
                    tipo = null;
                }
            }
            if (tipo != null) {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TRABAJO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    try {
                        trabajo = Long.parseLong(param.getValor().trim());
                    } catch (Exception ex) {
                        trabajo = null;
                    }
                }
                if (trabajo != null) {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_ASIGNA);
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        try {
                            codasignacion = Long.parseLong(param.getValor().trim());
                        } catch (Exception ex) {
                            codasignacion = null;
                        }
                    }
                }
            }
        }
        param = null;

        if (estado == null || tipo == null || trabajo == null || codasignacion == null) {
            logger.warn("Falta estado, trabajo, tipo o codigo de asignación");
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_GEN_DEVOLUCIONES_FALTAN_PARAM_GS));
        }

        IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
        filtro.setEstado(new EstadosSPDTO(estado));
        filtro.setTipo(new TiposSPDTO(tipo));
        filtro.setTrabajo(new TrabajosSPDTO(trabajo));
        filtro.setCodAsignacion(codasignacion);
        list = incidenciasPasosSPBusiness.obtenerIncidenciasDevolucionesComunicacion(filtro);
        filtro = null;

        if (list != null && !list.isEmpty()) {
            AlarmasRADTO alarma = null;
            IncidenciasPasosSPDTO incidencia = null;

            for (IncidenciasPasosSPDTO item : list) {

                telefono = obtenerNumeroTelefono(item.getIncidencia().getCliente());

                if (telefono != null) {

                    // Insert into RA_ALARMAS
                    alarma = new AlarmasRADTO();
                    alarma.setCliente(item.getIncidencia().getCliente());
                    alarma.setPeriodo(new PeriodosBIDTO(0l));
                    alarma.setBoolEjecutado(3);
                    alarma.setFecEjecucion(null);
                    alarma.setNumCaducidad(1l);
                    alarma.setImpAlarma(0d);
                    alarma.setTxtDirmail("smsto:" + telefono);
                    alarma.setTxtSubject(parseoIncidenciaTxtSMS(parseoGeneralTxtSMS(obtenerTxtSMS(item.getIncidencia().getCliente())), item));
                    alarma.setFecIntro(new Date());
                    alarma.setBoolCorteSoftsitch(0);
                    alarma.setNumIntentosSnmp(0l);
                    alarma.setCodTipAlarma(0l);
                    alarmasRABusiness.create(alarma);
                    alarma = null;

                    // Avanazar la incidencia para marcarla como procesada (sp_inciencias_pasos y sp_incidencias_asignaciones)
                    // GESTIONDEUDA_TRABAJO_POST
                    incidencia = new IncidenciasPasosSPDTO();
                    incidencia.setIncidencia(item.getIncidencia());
                    incidencia.setCodSeq(item.getCodSeq());
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTIONDEUDA_TRABAJO_POST);
                    incidencia.setTrabajo(new TrabajosSPDTO());
                    if (param != null && !StringUtils.isBlank(param.getValor())) {
                        try {
                            incidencia.getTrabajo().setId(Long.parseLong(param.getValor()));
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                    incidenciasPasosSPBusiness.anvanzarIncidenciaTrabajo(incidencia);
                    incidencia = null;
                    numAvisos++;
                }
            }
        }

        return numAvisos;
    }

    private String obtenerTxtSMSCliente(ClienteCCDTO cliente) throws BusinessException, RuleException {
        ClienteAtributoCCDTO clienteAtributo = new ClienteAtributoCCDTO();
        List<ClienteAtributoCCDTO> clienteAtributoList;

        clienteAtributo.setCliente(cliente);
        clienteAtributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_LOCALE_CLIENTE));

        clienteAtributoList = clienteAtributoCCBusiness.find(clienteAtributo);

        if (clienteAtributoList == null || clienteAtributoList.isEmpty()) {
            return null;
        } else {
            return obtenerTxtSMSGsParam(FinalParamGSEnum.GESTIONDEUDA_MENSAJE_SMS + "_" + clienteAtributoList.get(0).getName());
        }
    }

    private String obtenerTxtSMSGsParam(String txtParam) throws RuleException, BusinessException {
        ParamGSDTO param = null;
        String txtSMS = null;

        param = paramGSBusiness.obtenerParametro(txtParam);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            MensajesSPDTO sms = new MensajesSPDTO();
            try {
                try {
                    sms.setId(Long.parseLong(param.getValor().trim()));
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    throw new RuleException(
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_GEN_DEVOLUCIONES_FALTAN_PARAM_GS));
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_GEN_DEVOLUCIONES_FALTAN_PARAM_GS));
            }
            sms = mensajesSPBusiness.findById(sms);
            txtSMS = sms.getName();
            sms = null;
        }

        return txtSMS;
    }

    private String obtenerTxtSMS(ClienteCCDTO cliente) throws BusinessException, RuleException {
        String txtSMS = null;

        txtSMS = obtenerTxtSMSCliente(cliente);

        if (StringUtils.isBlank(txtSMS)) {
            txtSMS = obtenerTxtSMSGsParam(FinalParamGSEnum.GESTIONDEUDA_MENSAJE_SMS.toString());
        }

        if (StringUtils.isBlank(txtSMS)) {
            logger.warn("Falta el parametros Mensaje SMS");
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_COMUNICACIONES_GEN_DEVOLUCIONES_FALTAN_PARAM_GS));
        }

        return txtSMS;
    }

    private String parseoIncidenciaTxtSMS(String txtSMS, IncidenciasPasosSPDTO incidenciaPasos) throws BusinessException, RuleException {
        DecimalNumberConverter fdc = new DecimalNumberConverter();

        if (StringUtils.indexOf(txtSMS, "|ACUMDEUDA|") >= 0) {
            CarteraCODTO co = new CarteraCODTO();
            co.setCodCliente(incidenciaPasos.getIncidencia().getCliente().getId());
            txtSMS = StringUtils.replace(txtSMS, "|ACUMDEUDA|", fdc.getAsString(null, null, carteraCOBusiness.obtenerImporteClienteCartera(co)));
        }

        if (StringUtils.indexOf(txtSMS, "|DEUDADEV|") >= 0) {
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodIncidencia(incidenciaPasos.getIncidencia().getId());
            List<Double> valorDeuda = introCarteraCOBusiness.obtenerImporteIncidencia(intro);
            if (valorDeuda != null && !valorDeuda.isEmpty()) {
                txtSMS = StringUtils.replace(txtSMS, "|DEUDADEV|", fdc.getAsString(null, null, valorDeuda.get(0)));
            } else {
                logger.error("No se ha encontrado el valor de la deuda");
            }
        }

        Pattern pattern = Pattern.compile("\\|DEUDADEV\\+([0-9]+|[0-9]+[\\.,\\,][0-9]+)\\|");
        Matcher matcher = pattern.matcher(txtSMS);

        if (matcher.find()) {
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodIncidencia(incidenciaPasos.getIncidencia().getId());
            List<Double> valorDeuda = introCarteraCOBusiness.obtenerImporteIncidencia(intro);
            if (valorDeuda != null && !valorDeuda.isEmpty()) {
                txtSMS = matcher.replaceAll(fdc.getAsString(null, null, valorDeuda.get(0) + Double.parseDouble(matcher.group(1).replace(",", "."))));
            } else {
                logger.error("No se ha encontrado el valor de la deuda");
            }
        }

        if (StringUtils.indexOf(txtSMS, "|NUMFACTURA|") >= 0) {
            txtSMS = StringUtils.replace(txtSMS, "|NUMFACTURA|", incidenciaPasos.getIncidencia().getNumFactura());
        }

        if (StringUtils.indexOf(txtSMS, "|CODCLIENTE|") >= 0) {
            txtSMS = StringUtils.replace(txtSMS, "|CODCLIENTE|", incidenciaPasos.getIncidencia().getCliente().getId().toString());
        }

        return txtSMS;
    }

    private String parseoGeneralTxtSMS(String txtSMS) {
        SimpleDateFormat sdf = new SimpleDateFormat(UtilsEnum.instance.DATE_FORMAT);
        GregorianCalendar gc = null;
        if (StringUtils.indexOf(txtSMS, "|FECHA|") >= 0) {
            gc = new GregorianCalendar();
            txtSMS = StringUtils.replace(txtSMS, "|FECHA|", sdf.format(gc.getTime()));
        }

        if (StringUtils.indexOf(txtSMS, "|FECHA+1|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(GregorianCalendar.DAY_OF_YEAR, 1);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+1|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+2|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(GregorianCalendar.DAY_OF_YEAR, 2);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+2|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+3|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(GregorianCalendar.DAY_OF_YEAR, 3);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+3|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+4|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(GregorianCalendar.DAY_OF_YEAR, 4);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+4|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+5|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(GregorianCalendar.DAY_OF_YEAR, 5);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+5|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+6|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(GregorianCalendar.DAY_OF_YEAR, 6);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+6|", sdf.format(gc.getTime()));
        }
        if (StringUtils.indexOf(txtSMS, "|FECHA+7|") >= 0) {
            gc = new GregorianCalendar();
            gc.add(GregorianCalendar.DAY_OF_YEAR, 7);
            txtSMS = StringUtils.replace(txtSMS, "|FECHA+7|", sdf.format(gc.getTime()));
        }
        gc = null;

        return txtSMS;
    }

    private String obtenerNumeroTelefono(ClienteCCDTO cliente) {
        String telefono = null;

        if (cliente.getTxtNumtelf1() != null) {
            telefono = cliente.getTxtNumtelf1().trim();
            telefono = StringUtils.replace(telefono, " ", "");
            telefono = StringUtils.replace(telefono, "-", "");

            if (telefono.length() > 9) {
                telefono = telefono.substring(0, 9);
            }

            try {
                Long.parseLong(telefono);

                if (!telefono.startsWith("6") && !telefono.startsWith("71") && !telefono.startsWith("72") && !telefono.startsWith("73")
                        && !telefono.startsWith("74")) {
                    telefono = null;
                }
            } catch (Exception ex) {
                telefono = null;
                System.out.println("El cliente " + cliente.getId() + " tiene como número de teléfono 1 una cadena no válida.");
            }
        }

        if (telefono == null) {
            telefono = cliente.getTxtNumtelf2().trim();
            telefono = StringUtils.replace(telefono, " ", "");
            telefono = StringUtils.replace(telefono, "-", "");

            if (telefono.length() > 9) {
                telefono = telefono.substring(0, 9);
            }

            try {
                Long.parseLong(telefono);

                if (!telefono.startsWith("6") && !telefono.startsWith("71") && !telefono.startsWith("72") && !telefono.startsWith("73")
                        && !telefono.startsWith("74")) {
                    telefono = null;
                }
            } catch (Exception ex) {
                telefono = null;
                System.out.println("El cliente " + cliente.getId() + " tiene como número de teléfono 2 una cadena no válida.");
            }
        }

        return telefono;
    }

    /**
     * 
     * @return Devuelve el numero de incidencias avanzadas.
     * @throws BusinessException
     * @throws RuleException
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public long avanzarIncidenciasEnBloque(ComunicacionesDTO dto) throws BusinessException {
        long contador = 0;// contador de incidencias procesadas
        List<IncidenciasPasosSPDTO> incidencias = null;
        if (dto != null && dto.getCodTrabajoActual() != null && dto.getCodTrabajoSiguiente() != null && dto.getNumdias() != null
                && dto.getNumdias().longValue() > 0) {
            IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
            filtro.setTrabajo(new TrabajosSPDTO(dto.getCodTrabajoActual()));
            filtro.setNumdias(dto.getNumdias());
            incidencias = incidenciasPasosSPBusiness.obtenerIncidenciasPorTrabajo(filtro);
            filtro = null;
            ClienteBloqueoCCDTO clibl = null;
            if (incidencias != null && !incidencias.isEmpty()) {
                for (IncidenciasPasosSPDTO item : incidencias) {
                    item.setTrabajo(new TrabajosSPDTO(dto.getCodTrabajoSiguiente()));
                    // crea los registros en sp_incidencias_pasos y sp-incidenicas-asignaciones.
                    incidenciasPasosSPBusiness.anvanzarIncidenciaTrabajo(item);
                    contador++;

                    if (Boolean.TRUE.equals(dto.getBloquear())) {
                        clibl = new ClienteBloqueoCCDTO();
                        clibl.setCodIncidencia(item.getIncidencia().getId());
                        if (JSFUtils.instance.getUser() != null) {
                            clibl.setUsuario(JSFUtils.instance.getUser().getUsername());
                        } else {
                            clibl.setUsuario("No informado");
                        }
                        clibl.setFecAlta(new Date());
                        clienteBloqueoCCBusiness.bloquearPorIncidencia(clibl);
                    }
                }
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error en los datos internos");
        }
        return contador;
    }

    /**
     * <p>
     * El parametro que controla el funcionamiento de las notificaciones es RED_SYS_NOTIFICACION_PAGO_RECIBIDO_COD_TRABAJOS_INCIDENCIA_NOTIFICAR.
     * </p>
     * 
     * <p>
     * Funcionamiento:
     * </p>
     * 
     * <lu>
     * 
     * <li>Si no existe se notificará todos los pagos.</li>
     * 
     * <li>Si existe y el pago no tiene asociada una incidencia no se notifica el pago.</li>
     * 
     * <li>Si existe, el pago tiene asociada una incidencia y está cerrada no se notifica el pago.</li>
     * 
     * <li>Si existe, el pago tiene asociada una incidencia, no está cerrada y no está en los trabajos indicados en el parámetro se cierra la
     * incidencia y no se notifica el pago.</li>
     * 
     * <li>Si existe, el pago tiene asociada una incidencia, no está cerrada y está en los trabajos indicados en el parámetro se notifica el
     * pago.</li>
     * 
     * </lu>
     */
    @Override
    public void notificarPago(CarteraCODTO cartera) {
        try {
            if (cartera == null)
                return;

            if (cartera.getFactura() == null || cartera.getFactura().getId() == null)
                return;

            ParamGSDTO param = null;
            String asunto = null;
            String mails = null;
            String urlClienteGossan = null;
            String codigoTrabajosIncidenciaNotificar = null;
            MailDTO mail = new MailDTO();
            Map<String, String> params = new HashMap<>();
            boolean notificar = true;

            // Si no existe el parámetro con los mail de destino consideramos que no se quiere utilizar la funcionalidad
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_MAILS);
            if (param == null || StringUtils.isEmpty(param.getValor())) {
                return;
            } else {
                mails = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_ASUNTO);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                asunto = param.getValor();
            } else {
                logger.info("Falta el parámetro " + FinalParamGSEnum.NOTIFICACION_PAGO_ASUNTO.name());
                return;
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_URL_CLIENTE_GOSSAN);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                urlClienteGossan = param.getValor();
            } else {
                logger.info("Falta el parámetro " + FinalParamGSEnum.NOTIFICACION_PAGO_URL_CLIENTE_GOSSAN.name());
                return;
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOTIFICACION_PAGO_COD_TRABAJOS_INCIDENCIA_NOTIFICAR);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                codigoTrabajosIncidenciaNotificar = param.getValor();
            }

            // Verifico los diferentes estado en los que se tiene que parar el proceso de notificación
            if (codigoTrabajosIncidenciaNotificar != null) {
                notificar = false;

                IntroCarteraCODTO introCartera = new IntroCarteraCODTO();
                introCartera.setFactura(cartera.getFactura());
                List<IntroCarteraCODTO> listIntroCartera = introCarteraCOBusiness.obtenerCodIncidencias(introCartera);

                if (listIntroCartera != null && !listIntroCartera.isEmpty()) {

                    for (IntroCarteraCODTO iIntroCartera : listIntroCartera) {

                        IncidenciasPasosSPDTO incidenciasPasos = incidenciasPasosSPBusiness
                                .findById(new IncidenciasPasosSPDTO(iIntroCartera.getCodIncidencia()));

                        if (incidenciasPasos.getEstado().getId() != EstadosSPEnum.FINAL.getValue()
                                && Arrays.asList(UtilsEnum.instance.tokenizer(codigoTrabajosIncidenciaNotificar))
                                        .contains(incidenciasPasos.getTrabajo().getId().toString())) {
                            notificar = true;
                        }
                    }
                }
            }

            if (notificar) {
                mail.setSubject(asunto);
                mail.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_NOTIFICACION_PAGO);
                mail.setMails(new ArrayList<>());

                EmailValidator emv = EmailValidator.getInstance();

                for (String m : UtilsEnum.instance.tokenizer(mails)) {
                    if (emv.validarMail(m)) {
                        mail.getMails().add(m);
                    }
                }

                if (!mail.getMails().isEmpty()) {
                    ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(cartera.getCodCliente()));

                    params.put("codCliente", cliente.getId().toString());
                    params.put("cliente", cliente.getName());
                    params.put("numFactura", cartera.getFactura().getNumFactura());
                    params.put("impFactura", cartera.getImpSaldo().toString());
                    params.put("email", StringUtils.isBlank(cliente.getTxtEmail()) ? "" : cliente.getTxtEmail());
                    params.put("telefono1", StringUtils.isBlank(cliente.getTxtNumtelf1()) ? "" : cliente.getTxtNumtelf1());
                    params.put("telefono2", StringUtils.isBlank(cliente.getTxtNumtelf2()) ? "" : cliente.getTxtNumtelf2());
                    params.put("urlCliente", new StringBuilder(urlClienteGossan).append(cliente.getId()).toString());

                    clienteMailBusiness.sendMail(mail, params);
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    /**
     * @return the incidenciasPasosSPBusiness
     */
    public IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    /**
     * @param incidenciasPasosSPBusiness
     *            the incidenciasPasosSPBusiness to set
     */
    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    /**
     * @return the introCarteraCOBusiness
     */
    public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    /**
     * @param introCarteraCOBusiness
     *            the introCarteraCOBusiness to set
     */
    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    /**
     * @return the carteraCOBusiness
     */
    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    /**
     * @param carteraCOBusiness
     *            the carteraCOBusiness to set
     */
    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    /**
     * @return the mensajesSPBusiness
     */
    public IMensajesSPBusiness getMensajesSPBusiness() {
        return mensajesSPBusiness;
    }

    /**
     * @param mensajesSPBusiness
     *            the mensajesSPBusiness to set
     */
    public void setMensajesSPBusiness(IMensajesSPBusiness mensajesSPBusiness) {
        this.mensajesSPBusiness = mensajesSPBusiness;
    }

    /**
     * @return the alarmasRABusiness
     */
    public IAlarmasRABusiness getAlarmasRABusiness() {
        return alarmasRABusiness;
    }

    /**
     * @param alarmasRABusiness
     *            the alarmasRABusiness to set
     */
    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    /**
     * @return the paramGSBusiness
     */
    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the clienteBloqueoCCBusiness
     */
    public IClienteBloqueoCCBusiness getClienteBloqueoCCBusiness() {
        return clienteBloqueoCCBusiness;
    }

    /**
     * @param clienteBloqueoCCBusiness
     *            the clienteBloqueoCCBusiness to set
     */
    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    public IClienteAtributoCCBusiness getClienteAtributoCCBusiness() {
        return clienteAtributoCCBusiness;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public IClienteMailBusiness getClienteMailBusiness() {
        return clienteMailBusiness;
    }

    public void setClienteMailBusiness(IClienteMailBusiness clienteMailBusiness) {
        this.clienteMailBusiness = clienteMailBusiness;
    }

}
