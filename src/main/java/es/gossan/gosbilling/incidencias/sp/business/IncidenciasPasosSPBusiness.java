package es.gossan.gosbilling.incidencias.sp.business;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.MailBusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.validator.EmailValidator;
import es.gossan.core.mail.business.ClienteMailBusiness;
import es.gossan.core.mail.business.IClienteMailBusiness;
import es.gossan.core.mail.dto.AttachementDTO;
import es.gossan.core.mail.dto.MailDTO;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.clientes.cc.business.IGestionDocumentalCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAsignacionesSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasFirmasSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.PDARertornoSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.SubIncidenciaSPDTO;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasPasosSPMapper;
import es.gossan.gosbilling.lucene.business.IndexLuceneIncidenceBusiness;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingException;
import es.gossan.gosbilling.param.re.reporting.parser.ReportingParserFacade;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.business.IEstadosSPBusiness;
import es.gossan.gosbilling.param.sp.business.INotificacionesSPBusiness;
import es.gossan.gosbilling.param.sp.business.IPrioridadesSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITrabajosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.NotificacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

public class IncidenciasPasosSPBusiness extends AdapterBasicBusiness<IncidenciasPasosSPDTO, IncidenciasPasosSPMapper>
        implements IIncidenciasPasosSPBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = 3627215442967319292L;
    private static final Logger logger = Logger.getLogger(IncidenciasPasosSPBusiness.class);

    private IIncidenciasSPBusiness incidenciasSPBusiness;
    private IIncidenciasAsignacionesSPBusiness incidenciasAsignacionesSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private INotificacionesSPBusiness notificacionesSPBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private IClienteMailBusiness clienteMailBusiness;
    private IInformesREBusiness informesREBusiness;
    private IReportingBusiness reportingBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness;
    private IGestionDocumentalCCBusiness gestionDocumentalCCBusiness;
    private ISubIncidenciaSPBusiness subIncidenciaSPBusiness;
    private ITiposSPBusiness tiposSPBusiness;
    private ITrabajosSPBusiness trabajosSPBusiness;
    private IPrioridadesSPBusiness prioridadesSPBusiness;
    private IEstadosSPBusiness estadosSPBusiness;
    private IIncidenciasFirmasSPBusiness incidenciasFirmasSPBusiness;
    private IPDARertornoSPBusiness pdaRertornoSPBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;

    private IndexLuceneIncidenceBusiness luceneIncidenceBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void securityCreate(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.securityCreate(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ALTA_INCIDENCIAS)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_INCIDENCIAS)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityDelete(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.securityDelete(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ELIMINAR_INCIDENCIAS)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    private void validaIncidencia(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        // Verifico si es necesario un documento adjunto
        if (dto.getEstado().getId() == EstadosSPEnum.FINAL.getValue()) {
            TiposSPDTO tipo = tiposSPBusiness.findById(new TiposSPDTO(dto.getTipo().getId()));

            if (tipo != null && !tipo.getbFinalizarSinDocumentos() && dto.getDocumentos().isEmpty()) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_FALTA_DOCUMENTO_ADJUNTO_PARA_CERRAR));
            }
        }
    }

    @Override
    protected void beforeCreate(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);

        validaIncidencia(dto);
        dto.setCodSeq(1l);
        dto.setUsuario(JSFUtils.instance.getUser().getUsername());
        if (dto.getFecIntroduccion() == null) {
            dto.setFecIntroduccion(new Date());
        }
        incidenciasSPBusiness.create(dto.getIncidencia());
    }

    @Override
    protected void afterCreate(IncidenciasPasosSPDTO dto, IncidenciasPasosSPDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);

        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            for (AsignacionesSPDTO asig : dto.getAsignaciones()) {
                incidenciasAsignacionesSPBusiness.create(new IncidenciasAsignacionesSPDTO(dto, asig));
            }
        }

        if (dto.getAlarma() != null) {
            alarmasRABusiness.create(dto.getAlarma());
        }

        if (dto.getDocumentos() != null && !dto.getDocumentos().isEmpty()) {
            for (GestionDocumentalCCDTO item : dto.getDocumentos()) {
                if (item.getId() == null) {
                    item.setCodCliente(0l);
                    item.setCodIncidencia(dto.getIncidencia().getId());
                    gestionDocumentalCCBusiness.create(item);
                }
            }
        }

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            IncidenciasAtributosSPDTO elemento = null;
            for (IncidenciasAtributosSPDTO item : dto.getAtributos()) {
                elemento = UtilsEnum.instance.clone(item);
                elemento.setTxtValor(item.getTxtValor());
                elemento.setIncidencia(dto.getIncidencia());
                incidenciasAtributosSPBusiness.create(elemento);
            }
        }

        if (dto.getDocumentosEliminados() != null && !dto.getDocumentosEliminados().isEmpty()) {
            for (GestionDocumentalCCDTO item : dto.getDocumentosEliminados()) {
                gestionDocumentalCCBusiness.delete(item);
            }
        }

        if (dto.getSubIncidencias() != null && !dto.getSubIncidencias().isEmpty()) {
            for (IncidenciasPasosSPDTO i : dto.getSubIncidencias()) {
                create(i);
                subIncidenciaSPBusiness.create(new SubIncidenciaSPDTO(dto.getIncidencia().getId(), i.getIncidencia().getId()));
            }
        }

        luceneIncidenceBusiness.createDocument(created);
    }

    @Override
    protected IncidenciasPasosSPDTO beforeFind(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        dto = super.beforeFind(dto);

        if (dto.getIncidencia() == null) {
            dto.setIncidencia(new IncidenciasSPDTO());
        }

        if (dto.getIncidencia().getCliente() == null) {
            dto.getIncidencia().setCliente(new ClienteCCDTO());
        }

        GosUser gu = JSFUtils.instance.getUser();
        if (gu.getDominios() != null && !gu.getDominios().isEmpty() && dto.getIncidencia() != null) {
            dto.getIncidencia().getCliente().setListadoDominio(gu.getDominios());
        }

        return dto;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void lanzarNotificaciones(IncidenciasPasosSPDTO dto) throws BusinessException, RuleException {
        lanzarNotificaciones(dto, "");
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public void lanzarNotificaciones(IncidenciasPasosSPDTO dto, String preSubject) throws BusinessException, RuleException {
        ParamGSDTO param = null;
        String parteTrabajo = null;
        String envioServiceTonic = null;
        String[] mailServiceTonic = null;

        /*
         * Verifico que está configurado que puedo enviar las notificaciones
         */
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_NOTIF_INCIDENCIA);
        if (param == null || StringUtils.isEmpty(param.getValor())) {
            return;
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INCIDENCIA_TEMPLATE_SERIVCETONIC);
        if (param != null && !StringUtils.isEmpty(param.getValor())) {
            envioServiceTonic = param.getValor();
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INCIDENCIA_MAIL_SERIVCETONIC);
            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                mailServiceTonic = param.getValorMultiple();
            }
        }

        NotificacionesSPDTO notif = new NotificacionesSPDTO();
        notif.setEstado(dto.getEstado());
        notif.setTipo(dto.getTipo());
        notif.setTrabajo(dto.getTrabajo());

        notif = notificacionesSPBusiness.obtenerNotificacion(notif);

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ENVIO_EMAIL_INCIDENCIA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            parteTrabajo = StringUtils.trim(param.getValor());
        }

        if (notif != null || !StringUtils.isBlank(parteTrabajo)) {
            String SEP = ": ";
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            MailDTO mdto = new MailDTO();
            Map<String, String> map = new HashMap<String, String>();

            if (dto.getTipo() != null && dto.getTipo().getId() != null && StringUtils.isBlank(dto.getTipo().getName())) {
                dto.setTipo(tiposSPBusiness.findById(dto.getTipo()));
            }

            if (notif != null && !StringUtils.isBlank(notif.getAsunto())) {
                mdto.setSubject(preSubject + notif.getAsunto());
            } else {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ENVIO_EMAIL_INCIDENCIA_ASUNTO_TIPO);
                if (param == null || StringUtils.isBlank(param.getValor()) || dto.getTipo() == null || StringUtils.isBlank(dto.getTipo().getName())) {
                    mdto.setSubject(preSubject + UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_NUM) + SEP
                            + String.valueOf(dto.getIncidencia().getId()));
                } else {
                    mdto.setSubject(preSubject + dto.getTipo().getName() + SEP + String.valueOf(dto.getIncidencia().getId()));
                }

            }

            if (notif != null && !StringUtils.isBlank(notif.getPlantilla())) {
                mdto.setTemplate(notif.getPlantilla());
            } else {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.TEMPLATE_MAIL_ENVIO_NOTIFICACION);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    mdto.setTemplate(param.getValor());
                } else {
                    mdto.setTemplate(ClienteMailBusiness.TEMPLATE_MAIL_ENVIO_NOTIFICACION);
                }
            }

            mdto.setMails(new ArrayList<String>());
            if (notif != null && notif.getIndCliente() != null && notif.getIndCliente().intValue() == 1) {
                if (!StringUtils.isBlank(dto.getIncidencia().getCliente().getTxtEmail())) {
                    String mails = StringUtils.replace(dto.getIncidencia().getCliente().getTxtEmail(), ",", ";");
                    for (String m : StringUtils.split(mails, ";"))
                        if (!StringUtils.isBlank(m))
                            mdto.getMails().add(StringUtils.trim(m));
                }
            } else {
                EmailValidator emv = EmailValidator.getInstance();
                if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
                    for (AsignacionesSPDTO item : dto.getAsignaciones()) {
                        if (!StringUtils.isBlank(item.getEmail())) {
                            for (String m : StringUtils.split(StringUtils.replace(item.getEmail(), ",", ";"), ";")) {
                                if (emv.validarMail(m)) {
                                    mdto.getMails().add(m);
                                }
                            }
                        }
                    }
                }

                /*
                 * Añador la dirección de envío por defecto
                 */
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.INCIDENCIA_ENVIO_MAIL_DEFECTO);
                if (param != null && !StringUtils.isEmpty(param.getValor())) {
                    if (mdto.getBccmails() == null)
                        mdto.setBccmails(new ArrayList<>());

                    for (String m : StringUtils.split(StringUtils.replace(param.getValor(), ",", ";"), ";")) {
                        if (emv.validarMail(m)) {
                            mdto.getBccmails().add(m);
                        }
                    }
                }
            }

            if ((mdto.getMails() != null && !mdto.getMails().isEmpty()) || (mdto.getBccmails() != null && !mdto.getBccmails().isEmpty())) {
                // parametros
                map.put(Constantes.Mail.Body.Incidencias.INCIDENCIA, mdto.getSubject());
                map.put(Constantes.Mail.Body.Incidencias.SOLO_INCIDENCIA, String.valueOf(dto.getIncidencia().getId()));

                map.put(Constantes.Mail.Body.Incidencias.CLIENTE,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_CLIENTE) + SEP
                                + String.valueOf(dto.getIncidencia().getCliente().getId()));
                map.put(Constantes.Mail.Body.Incidencias.SOLO_CLIENTE, String.valueOf(dto.getIncidencia().getCliente().getId()));

                map.put(Constantes.Mail.Body.Incidencias.NOMBRE_CLIENTE, dto.getIncidencia().getCliente().getTxtNombre());

                if (dto.getIncidencia().getAbonado() != null && !StringUtils.isBlank(dto.getIncidencia().getAbonado().getTxtTerminal())) {
                    map.put(Constantes.Mail.Body.Incidencias.ABONADO,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_ABONADO) + SEP
                                    + dto.getIncidencia().getAbonado().getTxtTerminal());
                }

                if (dto.getIncidencia().getAbonado() != null && dto.getIncidencia().getAbonado().getDireccion() != null) {
                    map.put(Constantes.Mail.Body.Incidencias.DIRECCION,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_DIRECCION) + SEP
                                    + (new DireccionCCConverter()).getAsString(null, null, dto.getIncidencia().getAbonado().getDireccion()));
                }

                if (dto.getEstado() != null) {

                    if (StringUtils.isBlank(dto.getEstado().getName()) && dto.getEstado().getId() != null) {
                        dto.setEstado(estadosSPBusiness.findById(dto.getEstado()));
                    }

                    map.put(Constantes.Mail.Body.Incidencias.ESTADO,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_ESTADO) + SEP
                                    + dto.getEstado().getName());
                }

                if (dto.getTrabajo() != null) {

                    if (StringUtils.isBlank(dto.getTrabajo().getName()) && dto.getTrabajo().getId() != null) {
                        dto.setTrabajo(trabajosSPBusiness.findById(dto.getTrabajo()));
                    }

                    map.put(Constantes.Mail.Body.Incidencias.TRABAJO,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_TRABAJO) + SEP
                                    + dto.getTrabajo().getName());
                }

                if (dto.getPrioridad() != null) {

                    if (StringUtils.isBlank(dto.getPrioridad().getName()) && dto.getPrioridad().getId() != null) {
                        dto.setPrioridad(prioridadesSPBusiness.findById(dto.getPrioridad()));
                    }

                    map.put(Constantes.Mail.Body.Incidencias.PRIORIDAD,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_PRIORIDAD) + SEP
                                    + dto.getPrioridad().getName());
                }

                if (dto.getTipo() != null && !StringUtils.isBlank(dto.getTipo().getName())) {
                    map.put(Constantes.Mail.Body.Incidencias.RAZON,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_RAZON) + SEP + dto.getTipo().getName());
                }

                if (dto.getFecCita() != null) {
                    String hora = "";
                    if (!StringUtils.isBlank(dto.getHoraCita()) && dto.getHoraCita().trim().length() >= 6) {
                        String aux = dto.getHoraCita().trim();
                        hora = aux.substring(0, 2) + ":" + aux.substring(2, 4) + ":" + aux.substring(4);
                    }
                    map.put(Constantes.Mail.Body.Incidencias.CITA,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_CITA) + SEP + sdf.format(dto.getFecCita())
                                    + " " + hora);
                }

                if (!StringUtils.isBlank(dto.getTxtDescripcion())) {
                    map.put(Constantes.Mail.Body.Incidencias.DESCRIPCION,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_DESCRIPCION) + SEP
                                    + dto.getTxtDescripcion());
                    map.put(Constantes.Mail.Body.Incidencias.SOLO_DESCRIPCION, dto.getTxtDescripcion());
                }

                if (!StringUtils.isBlank(dto.getTxtAccion())) {
                    map.put(Constantes.Mail.Body.Incidencias.ACCION_CORRECTIVA,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIA_ACCION_CORRECTIVA) + SEP
                                    + dto.getTxtAccion());
                }

                if (dto.getFecIntroduccion() != null) {
                    map.put(Constantes.Mail.Body.Incidencias.SOLO_FECHA_INTRODUCCION, sdf.format(dto.getFecIntroduccion()));
                }

                if (dto.getIncidencia().getCliente().getCatCliente() != null
                        && !StringUtils.isBlank(dto.getIncidencia().getCliente().getCatCliente().getName())) {
                    map.put(Constantes.Mail.Body.Incidencias.SOLO_TXT_CATEGORIA_CLIENTE, dto.getIncidencia().getCliente().getCatCliente().getName());
                }

                if (!StringUtils.isBlank(dto.getIncidencia().getNumFactura())) {
                    map.put(Constantes.Mail.Body.Incidencias.FACTURA, String.valueOf(dto.getIncidencia().getNumFactura()));
                }

                AttachementDTO attach = null;
                attach = new AttachementDTO();
                attach.setName("I" + String.valueOf(dto.getIncidencia().getId()) + ".pdf");
                ByteArrayInputStream bais = null;

                if (notif != null) {
                    if (notif.getInforme() != null && !StringUtils.isBlank(notif.getInforme().getFichero())) {
                        try {
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            org.apache.commons.io.IOUtils.copy(generarInforme(notif.getInforme().getFichero(), dto.getIncidencia().getId()), baos);
                            byte[] bytes = baos.toByteArray();
                            bais = new ByteArrayInputStream(bytes);
                            attach.setStream(bais);
                        } catch (Exception e) {
                            attach.setStream(null);
                            logger.error(e.getMessage(), e);
                        }
                    }
                } else {
                    try {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        org.apache.commons.io.IOUtils.copy(generarInforme(parteTrabajo, dto.getIncidencia().getId()), baos);
                        byte[] bytes = baos.toByteArray();
                        bais = new ByteArrayInputStream(bytes);
                        attach.setStream(bais);
                    } catch (Exception e) {
                        attach.setStream(null);
                        logger.error(e.getMessage(), e);
                    }
                }
                try {
                    if (attach.getStream() != null) {
                        clienteMailBusiness.sendMail(mdto, map, new AttachementDTO[] { attach });
                    } else {
                        clienteMailBusiness.sendMail(mdto, map, new AttachementDTO[] {});
                    }

                    if (!StringUtils.isBlank(envioServiceTonic)) {
                        mdto.setTemplate(envioServiceTonic);
                        mdto.setBccmails(new ArrayList<>());
                        mdto.setCcmails(Arrays.asList(mailServiceTonic));
                        if (bais != null) {
                            bais.reset();
                            attach.setStream(bais);
                            clienteMailBusiness.sendMail(mdto, map, new AttachementDTO[] { attach });
                        } else {
                            clienteMailBusiness.sendMail(mdto, map, new AttachementDTO[] {});
                        }
                    }
                } catch (MailBusinessException mbe) {
                    logger.error(mbe.getMessage(), mbe);
                }
            }
        }
    }

    public InputStream generarInforme(String informe, Long codIncidencia) throws BusinessException, RuleException {
        InformesREDTO dto = null;
        ReportingDTO repoDto = new ReportingDTO();

        try {
            dto = new InformesREDTO();
            dto.setFichero(informe);
            dto = informesREBusiness.findById(dto);

            repoDto.setFieldItem(ReportingParserFacade.instance
                    .getParser(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8")))).parserData());
            if (repoDto.getFieldItem() != null && !repoDto.getFieldItem().isEmpty()) {
                InformesREDTO infoFiltro = new InformesREDTO();
                InformesREDTO infovalue = null;
                for (FieldItemDTO item : repoDto.getFieldItem()) {
                    if (StringUtils.equalsIgnoreCase(item.getName(), "COD_INCIDENCIA")) {
                        item.setValue(String.valueOf(codIncidencia));
                    }

                    if (item.isSubreport()) {
                        logger.info("###> CARGANDO SUBINFORME " + String.valueOf(item.getValue()));
                        infoFiltro.setFichero(item.getValue());
                        infovalue = informesREBusiness.findById(infoFiltro);
                        if (infovalue == null || infovalue.getInforme() == null) {
                            logger.info("###> NO EXISTE");
                        }
                        item.setIs(new ByteArrayInputStream(infovalue.getInforme().getBytes(Charset.forName("UTF-8"))));
                    }
                }
            }
            repoDto.setName(dto.getFichero());
            repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8"))));
            repoDto.setTipo(TipoReportingEnum.PDF);
            return reportingBusiness.generarInforme(repoDto);

        } catch (ReportingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    protected void beforeModify(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el dto de entrada - dao: " + getDao().getClass().getName());
        }

        validaIncidencia(dto);
    }

    @Override
    protected IncidenciasPasosSPDTO doModify(IncidenciasPasosSPDTO dto) throws BusinessInternalException {
        IncidenciasPasosSPDTO ipasos = doFindById(dto);
        if (ipasos != null && (!UtilsEnum.instance.equalsBASICDTO(dto.getIncidencia().getAbonado(), ipasos.getIncidencia().getAbonado())
                || !UtilsEnum.instance.equalsObject(dto.getIncidencia().getCodPlantilla(), ipasos.getIncidencia().getCodPlantilla()))) {
            incidenciasSPBusiness.modify(dto.getIncidencia());
            ipasos.getIncidencia().setAbonado(dto.getIncidencia().getAbonado());
        }

        if (!IncidenciasPasosSPDTO.equalIncidencias(dto, ipasos)) {
            dto.setModificado(Boolean.TRUE);
            dto.setCodSeq(dto.getCodSeq() + 1);
            dto.setFecIntroduccion(new Date());
            dto.setUsuario(JSFUtils.instance.getUser().getUsername());
            return super.doCreate(dto);
        } else {
            dto.setModificado(Boolean.FALSE);
            return dto;
        }
    }

    @Override
    protected void afterModify(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        if (Boolean.TRUE.equals(dto.getModificado())) {
            if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
                for (AsignacionesSPDTO asig : dto.getAsignaciones()) {
                    incidenciasAsignacionesSPBusiness.create(new IncidenciasAsignacionesSPDTO(dto, asig));
                }
            }
        }

        if (dto.getAlarma() != null) {
            alarmasRABusiness.create(dto.getAlarma());
        }

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            IncidenciasAtributosSPDTO elemento = null;
            for (IncidenciasAtributosSPDTO item : dto.getAtributos()) {
                if (item.getIncidencia() == null) {
                    if (!StringUtils.isBlank(item.getTxtValor())) {
                        elemento = UtilsEnum.instance.clone(item);
                        elemento.setTxtValor(item.getTxtValor());
                        elemento.setIncidencia(dto.getIncidencia());
                        incidenciasAtributosSPBusiness.create(elemento);
                    }
                } else {
                    if (!StringUtils.isBlank(item.getTxtValor())) {
                        incidenciasAtributosSPBusiness.modify(item);
                    } else {
                        incidenciasAtributosSPBusiness.delete(item);
                    }
                }
            }
        }

        if (dto.getDocumentos() != null && !dto.getDocumentos().isEmpty()) {
            for (GestionDocumentalCCDTO item : dto.getDocumentos()) {
                if (item.getId() == null) {
                    item.setCodCliente(0l);
                    item.setCodIncidencia(dto.getIncidencia().getId());
                    gestionDocumentalCCBusiness.create(item);
                }
            }
        }

        if (dto.getDocumentosEliminados() != null && !dto.getDocumentosEliminados().isEmpty()) {
            for (GestionDocumentalCCDTO item : dto.getDocumentosEliminados()) {
                gestionDocumentalCCBusiness.delete(item);
            }
        }

        if (dto.getSubIncidencias() != null && !dto.getSubIncidencias().isEmpty()) {
            List<SubIncidenciaSPDTO> silist = subIncidenciaSPBusiness.find(new SubIncidenciaSPDTO(dto.getIncidencia().getId(), null));
            Map<Long, SubIncidenciaSPDTO> map = new HashMap<Long, SubIncidenciaSPDTO>();
            if (silist != null) {
                for (SubIncidenciaSPDTO item : silist) {
                    map.put(item.getCodSubIncidencia(), item);
                }
            }
            for (IncidenciasPasosSPDTO i : dto.getSubIncidencias()) {
                if (Boolean.TRUE.equals(i.getCheckEstado())) {
                    i.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
                }
                if (i.getIncidencia() != null && i.getIncidencia().getId() != null) {
                    if (map.containsKey(i.getIncidencia().getId())) {
                        map.remove(i.getIncidencia().getId());
                    }
                    modify(i);
                } else {
                    create(i);
                    subIncidenciaSPBusiness.create(new SubIncidenciaSPDTO(dto.getIncidencia().getId(), i.getIncidencia().getId()));
                }
            }

            // borramos los que se han desvinculado
            if (!map.isEmpty()) {
                for (SubIncidenciaSPDTO ele : map.values()) {
                    subIncidenciaSPBusiness.delete(ele);
                    delete(new IncidenciasPasosSPDTO(ele.getCodSubIncidencia()));
                }
            }
        }

        luceneIncidenceBusiness.updateDocument(dto);
    }

    @Override
    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void avanzarIncidencia(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getIncidencia() != null && dto.getIncidencia().getId() != null) {
            try {
                getDao().avanzarIncidencia(dto);

                dto = this.getDao().getById(dto);

                incidenciasAsignacionesSPBusiness.actualizarIncidenciasAsignaciones(new IncidenciasAsignacionesSPDTO(dto, null));
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Parametros incorrectos");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void anvanzarIncidenciaTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getIncidencia() != null && dto.getIncidencia().getId() != null && dto.getTrabajo() != null
                && dto.getTrabajo().getId() != null && dto.getCodSeq() != null) {
            try {
                Long codsecPrevio = dto.getCodSeq();
                getDao().anvanzarIncidenciaTrabajo(dto);
                IncidenciasAsignacionesSPDTO asig = new IncidenciasAsignacionesSPDTO();
                asig.setIncidenciaPaso(new IncidenciasPasosSPDTO(dto.getIncidencia().getId()));
                asig.getIncidenciaPaso().setCodSeq(codsecPrevio);
                // inserta lso registros para la incidencia avanzada. cod_sec, cod_incidencia
                incidenciasAsignacionesSPBusiness.actualizarIncidenciasAsignaciones(asig);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Parametros incorrectos");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IncidenciasPasosSPDTO> obtenerIncidenciasPorTrabajo(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getTrabajo() != null && dto.getTrabajo().getId() != null && dto.getNumdias() != null
                && dto.getNumdias().longValue() > 0) {
            try {
                return getDao().obtenerIncidenciasPorTrabajo(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Parametros incorrectos");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IncidenciasPasosSPDTO> obtenerHistorico(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getIncidencia() != null && dto.getIncidencia().getId() != null) {
            try {
                return getDao().obtenerHistorico(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Parametros incorrectos");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IncidenciasPasosSPDTO> calendarioIncidencias(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto != null && dto.getIniCal() != null && dto.getFinCal() != null) {
            try {
                return getDao().calendarioIncidencias(dto);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            } catch (SQLException e) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), e);
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Parametros incorrectos");
        }
    }

    @Override
    protected void beforeFindById(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "No se informado el id en la consulta al dao: " + getDao().getClass().getName());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    /**
     * {@inheritDoc}
     */
    public List<IncidenciasPasosSPDTO> obtenerIncidenciasDevolucionesComunicacion(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto == null || dto.getTipo() == null || dto.getTipo().getId() == null || dto.getEstado() == null || dto.getEstado().getId() == null
                || dto.getTrabajo() == null || dto.getTrabajo().getId() == null || dto.getCodAsignacion() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            return getDao().obtenerIncidenciasDevolucionesComunicacion(dto);
        } catch (Exception be) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), be);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<IncidenciasPasosSPDTO> find4Home(IncidenciasPasosSPDTO dto) throws BusinessException {
        List<IncidenciasPasosSPDTO> list = null;
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        if (dto.getAsignaciones() != null && !dto.getAsignaciones().isEmpty()) {
            try {

                if (dto.getIncidencia() == null) {
                    dto.setIncidencia(new IncidenciasSPDTO());
                }

                if (dto.getIncidencia().getCliente() == null) {
                    dto.getIncidencia().setCliente(new ClienteCCDTO());
                }

                list = getDao().find4Home(dto);
                if (list != null && !list.isEmpty()) {
                    List<AsignacionesSPDTO> ntec = null;
                    StringBuilder sbuild = null;
                    for (IncidenciasPasosSPDTO i : list) {
                        ntec = asignacionesSPBusiness.obtenerAsignacionesIncidencias(
                                new AsignacionesSPDTO().setCodIncidencia(i.getIncidencia().getId()).setCodSeq(i.getCodSeq()));
                        if (ntec != null && !ntec.isEmpty()) {
                            sbuild = new StringBuilder();
                            for (AsignacionesSPDTO ele : ntec) {
                                sbuild.append(", ").append(ele.getName());
                            }
                            i.setTxtAsignaciones(sbuild.substring(2));
                            i.setAsignaciones(ntec);
                        }
                    }

                }
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerCodSecMax(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto == null || dto.getIncidencia() == null || dto.getIncidencia().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerCodSecMax(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    protected void beforeDelete(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);

        if (dto.getIncidencia() == null || dto.getIncidencia().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros. Codigo incidencia.");
        }

        try {
            if (getDao().erasable(dto).longValue() != 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_ELIMINAR_EN_USO));
            }
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "Error al procesar la query - dao: " + getDao().getClass().getName());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    protected void afterDelete(IncidenciasPasosSPDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        incidenciasSPBusiness.delete(dto.getIncidencia());
        incidenciasAsignacionesSPBusiness.deleteIncidencia(dto.getIncidencia().getId());

        List<GestionDocumentalCCDTO> listDocumentos = gestionDocumentalCCBusiness
                .find(new GestionDocumentalCCDTO().setCodIncidenciaObject(dto.getIncidencia().getId()));
        if (listDocumentos != null && !listDocumentos.isEmpty()) {
            for (GestionDocumentalCCDTO documentoLoop : listDocumentos) {
                gestionDocumentalCCBusiness.delete(documentoLoop);
            }
        }

        List<IncidenciasAtributosSPDTO> listAtributos = incidenciasAtributosSPBusiness
                .find(new IncidenciasAtributosSPDTO().setIncidenciaObject(dto.getIncidencia()));
        if (listAtributos != null && !listAtributos.isEmpty()) {
            for (IncidenciasAtributosSPDTO atributoLoop : listAtributos) {
                incidenciasAtributosSPBusiness.delete(atributoLoop);
            }
        }

        IncidenciasFirmasSPDTO firmaFilter = new IncidenciasFirmasSPDTO();
        firmaFilter.setCodIncidencia(dto.getIncidencia().getId());
        List<IncidenciasFirmasSPDTO> listFirmas = incidenciasFirmasSPBusiness.find(firmaFilter);
        if (listFirmas != null && !listFirmas.isEmpty()) {
            for (IncidenciasFirmasSPDTO firmaLoop : listFirmas) {
                incidenciasFirmasSPBusiness.delete(firmaLoop);
            }
        }

        PDARertornoSPDTO pdaFilter = new PDARertornoSPDTO();
        pdaFilter.setCodIncidencia(dto.getIncidencia().getId());
        List<PDARertornoSPDTO> listPda = pdaRertornoSPBusiness.find(pdaFilter);
        if (listPda != null && !listPda.isEmpty()) {
            for (PDARertornoSPDTO pdaLoop : listPda) {
                pdaRertornoSPBusiness.delete(pdaLoop);
            }
        }

        IntroCarteraCODTO introCarteraFilter = new IntroCarteraCODTO();
        introCarteraFilter.setCodIncidencia(dto.getIncidencia().getId());
        List<IntroCarteraCODTO> listIntroCartera = introCarteraCOBusiness.find(introCarteraFilter);
        if (listIntroCartera != null && !listIntroCartera.isEmpty()) {
            for (IntroCarteraCODTO introCarteraLoop : listIntroCartera) {
                introCarteraLoop.setCodIncidencia(null);
                introCarteraCOBusiness.updateIncidencia(introCarteraLoop);
            }
        }

        // No hacemos nada con CO_CARTERA, ya que en el save no se asinga valor.

        // No hacemos nada con PR_IPD_LOG, ya que se trata de un log.

        luceneIncidenceBusiness.deleteDocument(dto);
    }

    @Override
    protected void afterFind(List<IncidenciasPasosSPDTO> dto) throws RuleException, BusinessException {
        super.afterFind(dto);
        loadExtraData(dto, 0, 101);
    }

    /**
     * @param list
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public final void loadExtraData(List<IncidenciasPasosSPDTO> list, int ini, int max) throws BusinessException {
        Map<Long, ClienteCCDTO> cacheCliente = new HashMap<Long, ClienteCCDTO>();
        Map<Long, AbonadosCCDTO> cacheAbonado = new HashMap<Long, AbonadosCCDTO>();
        if (list != null && !list.isEmpty()) {
            try {
                IncidenciasPasosSPDTO aux = null;
                List<AsignacionesSPDTO> ntec = null;
                StringBuilder sbuild = null;
                ClienteCCDTO caux = null;
                AbonadosCCDTO baux = null;
                int contador = 0;
                for (IncidenciasPasosSPDTO i : list) {

                    if (contador >= ini) {
                        if (!Boolean.TRUE.equals(i.getActualizado())) {
                            // tecnicos
                            ntec = asignacionesSPBusiness.obtenerAsignacionesIncidencias(
                                    new AsignacionesSPDTO().setCodIncidencia(i.getIncidencia().getId()).setCodSeq(i.getCodSeq()));
                            if (ntec != null && !ntec.isEmpty()) {
                                sbuild = new StringBuilder();
                                for (AsignacionesSPDTO ele : ntec) {
                                    sbuild.append(", ").append(ele.getName());
                                }
                                i.setTxtAsignaciones(StringUtils.substring(sbuild.toString(), 2));
                                i.setAsignaciones(ntec);
                            }

                            // fecha y usuario
                            aux = getDao().obtenerFechaUsuarioCreacion(i);
                            if (aux != null) {
                                i.setFecCreacion(aux.getFecIntroduccion());
                                i.setUsuCreacion(aux.getUsuario());
                            }

                            // obtener cliente.
                            if (i.getIncidencia().getCliente() != null && i.getIncidencia().getCliente().getId() != null) {
                                caux = cacheCliente.get(i.getIncidencia().getCliente().getId());
                                if (caux == null) {
                                    caux = getDao().obtenerCliente(i);
                                    if (caux != null) {
                                        cacheCliente.put(caux.getId(), caux);
                                    }
                                }
                                i.getIncidencia().setCliente(caux);
                                if (caux != null && caux.getDireccion() != null) {
                                    i.setTxtLocalidadCliente(caux.getDireccion().getLocalidad().getName());
                                }
                            }

                            // obtener abonados
                            if (i.getIncidencia().getAbonado() != null && i.getIncidencia().getAbonado().getId() != null) {
                                baux = cacheAbonado.get(i.getIncidencia().getAbonado().getId());
                                if (baux == null) {
                                    baux = getDao().obtenerAbonado(i);
                                    if (baux != null) {
                                        cacheAbonado.put(baux.getId(), baux);
                                    }
                                }
                                i.getIncidencia().setAbonado(baux);
                                if (baux != null && baux.getDireccion() != null)
                                    i.setTxtLocalidadAbonado(i.getIncidencia().getAbonado().getDireccion().getLocalidad().getName());
                            }

                            try {
                                IncidenciasPasosSPDTO iWtext = getDao().getHeavyTextField(i);
                                if (iWtext != null) {
                                    i.setTxtDescripcion(iWtext.getTxtDescripcion());
                                    i.setTxtAccion(iWtext.getTxtAccion());
                                }
                            } catch (Exception ex) {
                                logger.error(ex.getMessage(), ex);
                            }

                            IncidenciasAtributosSPDTO filtroAtributos = new IncidenciasAtributosSPDTO();
                            filtroAtributos.setIncidencia(new IncidenciasSPDTO(i.getIncidencia().getId()));
                            i.setAtributos(incidenciasAtributosSPBusiness.find(filtroAtributos));

                            i.setActualizado(Boolean.TRUE);
                        }
                    }
                    if (++contador > (ini + max)) {
                        break;
                    }

                }

            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long incidenciasAbiertasImpagados(IncidenciasPasosSPDTO dto) throws BusinessException {
        if (dto == null || dto.getFecIntroduccion() == null || dto.getIncidencia() == null || dto.getIncidencia().getCliente() == null
                || dto.getIncidencia().getCliente().getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }

        try {
            return getDao().incidenciasAbiertasImpagados(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    public Date maxFecIntroduccion() throws GossanMapperException, SQLException {
        return getDao().maxFecIntroduccion();
    }

    @Override
    public Date minFecIntroduccion() throws GossanMapperException, SQLException {
        return getDao().minFecIntroduccion();
    }

    /**
     * @return the incidenciasSPBusiness
     */
    public IIncidenciasSPBusiness getIncidenciasSPBusiness() {
        return incidenciasSPBusiness;
    }

    /**
     * @param incidenciasSPBusiness
     *            the incidenciasSPBusiness to set
     */
    public void setIncidenciasSPBusiness(IIncidenciasSPBusiness incidenciasSPBusiness) {
        this.incidenciasSPBusiness = incidenciasSPBusiness;
    }

    /**
     * @return the incidenciasAsignacionesSPBusiness
     */
    public IIncidenciasAsignacionesSPBusiness getIncidenciasAsignacionesSPBusiness() {
        return incidenciasAsignacionesSPBusiness;
    }

    /**
     * @param incidenciasAsignacionesSPBusiness
     *            the incidenciasAsignacionesSPBusiness to set
     */
    public void setIncidenciasAsignacionesSPBusiness(IIncidenciasAsignacionesSPBusiness incidenciasAsignacionesSPBusiness) {
        this.incidenciasAsignacionesSPBusiness = incidenciasAsignacionesSPBusiness;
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
     * @return the notificacionesSPBusiness
     */
    public INotificacionesSPBusiness getNotificacionesSPBusiness() {
        return notificacionesSPBusiness;
    }

    /**
     * @param notificacionesSPBusiness
     *            the notificacionesSPBusiness to set
     */
    public void setNotificacionesSPBusiness(INotificacionesSPBusiness notificacionesSPBusiness) {
        this.notificacionesSPBusiness = notificacionesSPBusiness;
    }

    /**
     * @return the clienteMailBusiness
     */
    public IClienteMailBusiness getClienteMailBusiness() {
        return clienteMailBusiness;
    }

    /**
     * @param clienteMailBusiness
     *            the clienteMailBusiness to set
     */
    public void setClienteMailBusiness(IClienteMailBusiness clienteMailBusiness) {
        this.clienteMailBusiness = clienteMailBusiness;
    }

    /**
     * @return the informesREBusiness
     */
    public IInformesREBusiness getInformesREBusiness() {
        return informesREBusiness;
    }

    /**
     * @param informesREBusiness
     *            the informesREBusiness to set
     */
    public void setInformesREBusiness(IInformesREBusiness informesREBusiness) {
        this.informesREBusiness = informesREBusiness;
    }

    /**
     * @return the reportingBusiness
     */
    public IReportingBusiness getReportingBusiness() {
        return reportingBusiness;
    }

    /**
     * @param reportingBusiness
     *            the reportingBusiness to set
     */
    public void setReportingBusiness(IReportingBusiness reportingBusiness) {
        this.reportingBusiness = reportingBusiness;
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
     * @return the incidenciasAtributosSPBusiness
     */
    public final IIncidenciasAtributosSPBusiness getIncidenciasAtributosSPBusiness() {
        return incidenciasAtributosSPBusiness;
    }

    /**
     * @param incidenciasAtributosSPBusiness
     *            the incidenciasAtributosSPBusiness to set
     */
    public final void setIncidenciasAtributosSPBusiness(IIncidenciasAtributosSPBusiness incidenciasAtributosSPBusiness) {
        this.incidenciasAtributosSPBusiness = incidenciasAtributosSPBusiness;
    }

    /**
     * @return the gestionDocumentalCCBusiness
     */
    public final IGestionDocumentalCCBusiness getGestionDocumentalCCBusiness() {
        return gestionDocumentalCCBusiness;
    }

    /**
     * @param gestionDocumentalCCBusiness
     *            the gestionDocumentalCCBusiness to set
     */
    public final void setGestionDocumentalCCBusiness(IGestionDocumentalCCBusiness gestionDocumentalCCBusiness) {
        this.gestionDocumentalCCBusiness = gestionDocumentalCCBusiness;
    }

    /**
     * @return the subIncidenciaSPBusiness
     */
    public final ISubIncidenciaSPBusiness getSubIncidenciaSPBusiness() {
        return subIncidenciaSPBusiness;
    }

    /**
     * @param subIncidenciaSPBusiness
     *            the subIncidenciaSPBusiness to set
     */
    public final void setSubIncidenciaSPBusiness(ISubIncidenciaSPBusiness subIncidenciaSPBusiness) {
        this.subIncidenciaSPBusiness = subIncidenciaSPBusiness;
    }

    /**
     * @return the asignacionesSPBusiness
     */
    public final IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    /**
     * @param asignacionesSPBusiness
     *            the asignacionesSPBusiness to set
     */
    public final void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    public final ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    public final ITrabajosSPBusiness getTrabajosSPBusiness() {
        return trabajosSPBusiness;
    }

    public final IPrioridadesSPBusiness getPrioridadesSPBusiness() {
        return prioridadesSPBusiness;
    }

    public final IEstadosSPBusiness getEstadosSPBusiness() {
        return estadosSPBusiness;
    }

    public final void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    public final void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    public final void setPrioridadesSPBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        this.prioridadesSPBusiness = prioridadesSPBusiness;
    }

    public final void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

    public void setLuceneIncidenceBusiness(IndexLuceneIncidenceBusiness luceneIncidenceBusiness) {
        this.luceneIncidenceBusiness = luceneIncidenceBusiness;
    }

    public IIncidenciasFirmasSPBusiness getIncidenciasFirmasSPBusiness() {
        return incidenciasFirmasSPBusiness;
    }

    public void setIncidenciasFirmasSPBusiness(IIncidenciasFirmasSPBusiness incidenciasFirmasSPBusiness) {
        this.incidenciasFirmasSPBusiness = incidenciasFirmasSPBusiness;
    }

    public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public IPDARertornoSPBusiness getPdaRertornoSPBusiness() {
        return pdaRertornoSPBusiness;
    }

    public void setPdaRertornoSPBusiness(IPDARertornoSPBusiness pdaRertornoSPBusiness) {
        this.pdaRertornoSPBusiness = pdaRertornoSPBusiness;
    }

}
