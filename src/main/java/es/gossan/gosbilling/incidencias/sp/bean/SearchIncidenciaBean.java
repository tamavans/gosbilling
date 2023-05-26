package es.gossan.gosbilling.incidencias.sp.bean;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.UUID;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.data.PageEvent;
import org.primefaces.event.data.SortEvent;
import org.primefaces.model.StreamedContent;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.BasicDTO;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.IExcelFacade;
import es.gossan.excel.billing.request.RequestBuscadorIncidencia;
import es.gossan.excel.exception.ExcelException;
import es.gossan.excel.parser.TipoParser;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasAtributosMastSPBusiness;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosMastSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasAtributosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.lucene.business.SearchLuceneIncidence;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.business.IInformesREBusiness;
import es.gossan.gosbilling.param.re.dto.InformesREDTO;
import es.gossan.gosbilling.param.re.reporting.business.IReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.dto.ReportingDTO;
import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;
import es.gossan.gosbilling.param.sp.business.IAsignacionesSPBusiness;
import es.gossan.gosbilling.param.sp.business.IEstadosSPBusiness;
import es.gossan.gosbilling.param.sp.business.IPrioridadesSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITiposSPBusiness;
import es.gossan.gosbilling.param.sp.business.ITrabajosSPBusiness;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;
import es.gossan.gosbilling.param.sp.dto.PrioridadesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TiposSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

public class SearchIncidenciaBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 3436521327476797605L;

    private static final Logger logger = Logger.getLogger(SearchIncidenciaBean.class);

    private static final String INCIDENCIA_COOKIE = "columns.search.incidencia";

    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IEstadosSPBusiness estadosSPBusiness;
    private ITiposSPBusiness tiposSPBusiness;
    private ITrabajosSPBusiness trabajosSPBusiness;
    private IPrioridadesSPBusiness prioridadesSPBusiness;
    private IAsignacionesSPBusiness asignacionesSPBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private IReportingBusiness reportingBusiness;
    private IInformesREBusiness informesREBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness;
    private SearchLuceneIncidence luceneIncidenceBusiness;

    private List<IncidenciasPasosSPDTO> list;
    private IncidenciasPasosSPDTO filtro;
    private IncidenciasPasosSPDTO selected;

    private List<EstadosSPDTO> estados;
    private List<SelectItem> tipos;
    private List<SelectItem> trabajos;
    private List<SelectItem> prioridades;
    private List<AsignacionesSPDTO> asigs;
    private List<IncidenciasAtributosMastSPDTO> atributos;
    private int size;

    private Long[] filtroVariosEstados;

    private List<AsignacionesSPDTO> asignaciones;

    // Exportación a excel
    private IExcelFacade excelFacade;
    private StreamedContent file;
    private StreamedContent fileImpresion;
    private StreamedContent fileInforme;

    // realiza la redireccion
    private String outcome;

    // Localidad seleccionada en el filtro.
    private BasicDTO localidad;

    private boolean mostrarOpcParteCliente = false;
    private boolean volverCliente = false;

    private Long codCliente = null;
    private Long codAbonado = null;

    private boolean imprimirInforme = true;

    private boolean colCli = true;
    private boolean colDir = true;
    private boolean colAb = false;
    private boolean colInc = false;
    private boolean colEst = true;
    private boolean colCita = true;
    private boolean colHoraCita = true;
    private boolean colFec = true;
    private boolean colAsig = false;
    private boolean colTrabajo = false;
    private boolean colLocalidad = false;
    private boolean colUsuarioCreacion = false;
    private boolean colUsuarioUltimaModificacion = false;
    private boolean colDescripcion = false;
    private boolean colAccionCorrectiva = false;
    private boolean colPrioridad = false;

    private boolean visibleCheckBoxs = false;

    private boolean luceneSearchActive = false;

    private Long userDomain = null;

    @Override
    public void init() {

        size = 0;
        try {

            GosUser gu = JSFUtils.instance.getUser();
            if (gu.getDominios() != null && !gu.getDominios().isEmpty()) {
                for (DomainDTO d : gu.getDominios()) {
                    if (userDomain == null || d.getDf() != null && d.getDf() > 0)
                        userDomain = d.getId();
                }
            }
            imprimirInforme = gu.getDominios() == null || gu.getDominios().isEmpty();

            gu = null;

            codAbonado = processRequest(AttributeEnum.COD_ABONADO.name().toLowerCase());
            codCliente = processRequest(AttributeEnum.COD_CLIENTE.name().toLowerCase());

            estados = estadosSPBusiness.findAll(null);

            tipos = UtilsEnum.instance.parser2SelectItem(tiposSPBusiness.findAll(null));
            trabajos = UtilsEnum.instance.parser2SelectItem(trabajosSPBusiness.findAll(null));
            prioridades = UtilsEnum.instance.parser2SelectItem(prioridadesSPBusiness.findAll(null));
            atributos = incidenciasAtributosMastSPBusiness.findAll(null);
            asigs = asignacionesSPBusiness.findAll(null);

            inicializarFiltro();

            volverCliente = processRequest(AttributeEnum.COD_CLIENTE.name().toLowerCase()) != null;

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.MOSTRAR_PARTE_TRABAJO);
            mostrarOpcParteCliente = param != null && !StringUtils.isBlank(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVE_LUCENE_SEARCH_INCIDENCE);
            luceneSearchActive = param != null && !StringUtils.isBlank(param.getValor());

            if ((filtro.getIncidencia().getAbonado() != null && filtro.getIncidencia().getAbonado().getId() != null)
                    || (filtro.getIncidencia().getCliente() != null && filtro.getIncidencia().getCliente().getId() != null)) {
                buscar(null);
            }

            String cookie = JSFUtils.instance.getCookie(INCIDENCIA_COOKIE);
            if (!StringUtils.isBlank(cookie)) { // 1,1,0,2,0,3,0
                String[] values = StringUtils.split(cookie, ",");
                if (values != null) {
                    if (values.length >= 13) {
                        colCli = StringUtils.equals(values[0], "1");
                        colDir = StringUtils.equals(values[1], "1");
                        colAb = StringUtils.equals(values[2], "1");
                        colInc = StringUtils.equals(values[3], "1");
                        colEst = StringUtils.equals(values[4], "1");
                        colCita = StringUtils.equals(values[5], "1");
                        colFec = StringUtils.equals(values[6], "1");
                        colAsig = StringUtils.equals(values[7], "1");
                        colTrabajo = StringUtils.equals(values[8], "1");
                        colLocalidad = StringUtils.equals(values[9], "1");
                        colUsuarioCreacion = StringUtils.equals(values[10], "1");
                        colUsuarioUltimaModificacion = StringUtils.equals(values[11], "1");
                        colHoraCita = StringUtils.equals(values[12], "1");
                    }

                    if (values.length >= 14)
                        colDescripcion = StringUtils.equals(values[13], "1");

                    if (values.length >= 15)
                        colAccionCorrectiva = StringUtils.equals(values[14], "1");

                    if (values.length >= 16)
                        colPrioridad = StringUtils.equals(values[15], "1");
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /**
     * 
     */
    private void inicializarFiltro() {
        try {
            filtro = new IncidenciasPasosSPDTO();
            filtro.setIncidencia(new IncidenciasSPDTO());
            filtro.setTipo(new TiposSPDTO());
            filtro.setPrioridad(new PrioridadesSPDTO());
            filtro.setTrabajo(new TrabajosSPDTO());

            filtro.setFiltroAtributos(new IncidenciasAtributosSPDTO());
            filtro.getFiltroAtributos().setAtributo(new IncidenciasAtributosMastSPDTO());

            filtro.getIncidencia().setAbonado(new AbonadosCCDTO(codAbonado));
            filtro.getIncidencia().setCliente(new ClienteCCDTO(codCliente));

            filtroVariosEstados = new Long[] {};

            if (codCliente == null) {

                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BUSCADOR_INCIDENCIAS_INCI_ESTADO);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    List<Long> deafultStatus = new ArrayList<>();
                    for (String estadoPreSeleccionado : param.getValorMultiple()) {
                        try {

                            deafultStatus.add(Long.parseLong(estadoPreSeleccionado));
                        } catch (Exception ex) {
                            logger.error(ex.getMessage(), ex);
                        }
                    }
                    filtroVariosEstados = deafultStatus.toArray(new Long[] {});
                }

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BUSCADOR_INCIDENCIAS_DIAS_FECHA_CREACION);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(new Date());
                    gc.add(GregorianCalendar.DAY_OF_YEAR, -Integer.parseInt(param.getValor()));
                    filtro.setFecCreacionDesde(gc.getTime());
                }
            }
        } catch (NumberFormatException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private Long processRequest(String param) {
        String value = null;
        Long longValue = null;

        if (!StringUtils.isBlank(param)) {
            value = JSFUtils.instance.getParameter(param);
            if (!StringUtils.isBlank(value)) {
                try {
                    longValue = Long.parseLong(value);
                } catch (Exception ex) {
                    logger.debug("error al parsear el parametro de entrada", ex);
                }
            }
        }
        return longValue;
    }

    /**
     * buscar incidencias.
     * 
     * @param evt
     */
    public void buscar(ActionEvent evt) {
        try {
            list = null;
            size = 0;
            file = null;
            if (filtro != null) {
                if (validar()) {

                    if (localidad != null && localidad.getId() != null) {
                        filtro.setCodlocalidad(localidad.getId());
                        filtro.setLocalidad(localidad.getName());
                    } else {
                        filtro.setCodlocalidad(null);
                        filtro.setLocalidad(null);
                    }
                    filtro.setFiltroVariosEstados(Arrays.asList(filtroVariosEstados));

                    if (luceneSearchActive) {
                        list = luceneIncidenceBusiness.search(filtro);
                    } else {
                        list = incidenciasPasosSPBusiness.find(filtro);
                    }

                    if (list != null && !list.isEmpty()) {
                        size = list.size();
                    } else {
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void sortEvent(SortEvent se) {
        if (!luceneSearchActive) {
            try {
                incidenciasPasosSPBusiness.loadExtraData(list, 0, list.size() + 1);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void pageEvent(PageEvent pe) {
        if (!luceneSearchActive) {
            try {

                incidenciasPasosSPBusiness.loadExtraData(list, 100 * (pe.getPage()), 101);
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        }
    }

    public void generarExcel(ActionEvent event) {
        try {
            if (!luceneSearchActive) {
                try {
                    incidenciasPasosSPBusiness.loadExtraData(list, 0, list.size() + 1);
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                }
            }
            if (size > 0) {
                RequestBuscadorIncidencia req = new RequestBuscadorIncidencia();
                req.setTipo(TipoParser.BUSCADOR_INCIDENCIAS);
                req.setList(list);
                req.setNameFile(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_FILENAME_INCIDENCIA)
                        + new SimpleDateFormat("yyyyMMdd").format(new Date()));
                file = excelFacade.exportarExcel(req);
            }
        } catch (ExcelException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    public boolean validar() {
        boolean valid = true;

        // comprobamos que el usuario introduce al menos un parámetro de búsqueda
        if (filtro.getIncidencia().getId() == null && (localidad == null || localidad.getId() == null) && filtro.getFecCreacionDesde() == null
                && filtro.getFecCreacionHasta() == null && filtro.getFecIntroduccion() == null && filtro.getFecHasta() == null
                && filtro.getCodAsignacion() == null && (filtro.getTrabajo() == null || filtro.getTrabajo().getId() == null)
                && (filtro.getPrioridad() == null || filtro.getPrioridad().getId() == null)
                && (filtro.getTipo() == null || filtro.getTipo().getId() == null) && (filtroVariosEstados == null || filtroVariosEstados.length == 0)
                && (filtro.getIncidencia() != null
                        && (filtro.getIncidencia().getCliente() == null || filtro.getIncidencia().getCliente().getId() == null))) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_BUSCADOR_VALIDAR_FILTROS)));
        }

        // comprobamos las fechas
        if (filtro.getFecIntroduccion() != null && filtro.getFecHasta() != null
                && UtilsEnum.instance.limpiarFecha(filtro.getFecHasta()).before(UtilsEnum.instance.limpiarFecha(filtro.getFecIntroduccion()))) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_BUSCADOR_VALIDAR_FECHAS)));
        }

        if (filtro.getFecCreacionDesde() != null && filtro.getFecCreacionHasta() != null && UtilsEnum.instance
                .limpiarFecha(filtro.getFecCreacionHasta()).before(UtilsEnum.instance.limpiarFecha(filtro.getFecCreacionDesde()))) {
            valid = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_BUSCADOR_VALIDAR_FECHAS_CREACION)));
        }
        return valid;
    }

    public void preaparaRedireccion(ActionEvent event) {
        IncidenciasPasosSPDTO ele = (IncidenciasPasosSPDTO) event.getComponent().getAttributes().get("ele");
        if (ele != null) {
            outcome = StaticRed.ALTA_INCIDENCIA + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "="
                    + ele.getIncidencia().getId();
            if (!volverCliente) {
                outcome += StaticRed.AND + AttributeEnum.BACK_SEARCH.name().toLowerCase() + "=1";
            }
        } else {
            outcome = null;
        }
    }

    public List<LocalidadGEDTO> complete(String query) {
        List<LocalidadGEDTO> results = null;

        try {
            LocalidadGEDTO filtro = new LocalidadGEDTO();
            if (!StringUtils.isBlank(query)) {
                filtro.setName("%" + query + "%");
            }
            results = localidadGEBusiness.obtenerCombo(filtro);
        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        }

        return results;
    }

    public void generarInforme(ActionEvent event) {
        InformesREDTO dto = null;
        InputStream is = null;
        ReportingDTO repoDto = new ReportingDTO();
        fileInforme = null;

        if (imprimirInforme) {
            try {
                dto = new InformesREDTO();
                dto.setFichero("LISTADOINCIDENCIAS.xml");
                dto = informesREBusiness.findById(dto);

                repoDto.setFieldItem(new ArrayList<FieldItemDTO>());
                FieldItemDTO field = new FieldItemDTO();
                // <parameter id="1" type="string" name="ESTADO" question="Estado de la incidencia" arity="single">
                field.setId("1");
                if (filtro.getEstado().getId() != null) {
                    field.setValue(String.valueOf(filtro.getEstado().getId()));
                } else {
                    field.setValue("0");
                }
                repoDto.getFieldItem().add(field);

                // <parameter id="2" type="string" name="TRABAJO" question="Trabajo de la incidencia" arity="single">
                field = new FieldItemDTO();
                field.setId("2");
                if (filtro.getTrabajo().getId() != null) {
                    field.setValue(String.valueOf(filtro.getTrabajo().getId()));
                } else {
                    field.setValue("0");
                }
                repoDto.getFieldItem().add(field);

                // <parameter id="3" type="string" name="ASIGNADO" question="A quien se le ha asignado la incidencia" arity="single">
                field = new FieldItemDTO();
                field.setId("3");
                if (filtro.getCodAsignacion() != null) {
                    field.setValue(String.valueOf(filtro.getCodAsignacion()));
                } else {
                    field.setValue("0");
                }
                repoDto.getFieldItem().add(field);

                // <parameter id="4" type="string" name="TIPO" question="Tipo de incidencia (razon)" arity="single">
                field = new FieldItemDTO();
                field.setId("4");
                if (filtro.getTipo().getId() != null) {
                    field.setValue(String.valueOf(filtro.getTipo().getId()));
                } else {
                    field.setValue("0");
                }
                repoDto.getFieldItem().add(field);

                // <parameter id="5" type="string" name="NUMERO" question="Numero de incidencia" arity="single">
                field = new FieldItemDTO();
                field.setId("5");
                if (filtro.getIncidencia().getId() != null) {
                    field.setValue(String.valueOf(filtro.getIncidencia().getId()));
                } else {
                    field.setValue("0");
                }
                repoDto.getFieldItem().add(field);

                // <parameter id="6" type="string" name="FEC_DESDE" question="Fechadesde" arity="single">
                field = new FieldItemDTO();
                field.setId("6");
                if (filtro.getFecIntroduccion() != null) {
                    field.setDvalue(filtro.getFecIntroduccion());
                } else {
                    field.setValue("01/01/1900");
                }
                repoDto.getFieldItem().add(field);

                // <parameter id="7" type="string" name="FEC_HASTA" question="Fecha hasta" arity="single">
                field = new FieldItemDTO();
                field.setId("7");
                if (filtro.getFecHasta() != null) {
                    field.setDvalue(filtro.getFecHasta());
                } else {
                    field.setValue("01/01/4000");
                }
                repoDto.getFieldItem().add(field);

                field = new FieldItemDTO();
                field.setId("8");
                if (filtro.getFecCreacionDesde() != null) {
                    field.setDvalue(filtro.getFecCreacionDesde());
                } else {
                    field.setValue("01/01/1900");
                }
                repoDto.getFieldItem().add(field);

                field = new FieldItemDTO();
                field.setId("9");
                if (filtro.getFecCreacionHasta() != null) {
                    field.setDvalue(filtro.getFecCreacionHasta());
                } else {
                    field.setValue("01/01/4000");
                }
                repoDto.getFieldItem().add(field);

                field = new FieldItemDTO();
                field.setId("10");
                if (codCliente != null) {
                    field.setValue(String.valueOf(codCliente));
                } else {
                    field.setValue("0");
                }
                repoDto.getFieldItem().add(field);

                field = new FieldItemDTO();
                field.setId("11");
                if (codAbonado != null) {
                    field.setValue(String.valueOf(codAbonado));
                } else {
                    field.setValue("0");
                }
                repoDto.getFieldItem().add(field);

                repoDto.setName(dto.getFichero());
                repoDto.setIstream(new ByteArrayInputStream(dto.getInforme().getBytes(Charset.forName("UTF-8"))));
                repoDto.setTipo(TipoReportingEnum.PDF);
                is = reportingBusiness.generarInforme(repoDto);

                if (is != null) {
                    String fileName = null;
                    if (StringUtils.isBlank(dto.getFichero())) {
                        fileName = UUID.randomUUID().toString() + TipoReportingEnum.PDF.getExtension();
                    } else {
                        fileName = dto.getFichero().substring(0, dto.getFichero().lastIndexOf("."));
                        fileName += TipoReportingEnum.PDF.getExtension();
                    }
                    fileInforme = new GosStreamedContent(is, fileName, TipoReportingEnum.PDF.getContentType());
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_BUSCADOR_ERROR_PARTE_TRABAJO)));
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    public void eliminarIncidencia(ActionEvent evt) {
        try {
            if (selected != null) {
                incidenciasPasosSPBusiness.delete(selected);
                list.remove(selected);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_DELETE_SUCCESS)));
            }
        } catch (BusinessException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String redireccionar() {
        return outcome;
    }

    public void openNewTab() {
        if (selected != null)
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, JSFUtils.instance.getContextPATH() + StaticRed.ALTA_INCIDENCIA
                    + StaticRed.HTTP_STATIC_REDIRECT + AttributeEnum.ID.name().toLowerCase() + "=" + selected.getIncidencia().getId());
    }

    public String descargarParte() {
        if (selected != null) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN,
                    JSFUtils.instance.getContextPATH() + "/user/incidencias/descarga-incidencia.xhtml?id="
                            + String.valueOf(selected.getIncidencia().getId()) + "&amp;cod_cliente="
                            + String.valueOf(selected.getIncidencia().getCliente().getId()));
        }
        return null;
    }

    public void prepararImpresionCliente(ActionEvent event) {
        if (selected != null) {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.URLOPEN, JSFUtils.instance.getContextPATH()
                    + "/user/incidencias/descarga-incidencia.xhtml?id=" + String.valueOf(selected.getIncidencia().getId()) + "&amp;parte_trabajo=1");
        }
    }

    public void saveCheckItem(ActionEvent evt) {
        visibleCheckBoxs = false;
        StringBuilder sbuild = new StringBuilder();

        sbuild.append(colCli ? "1" : "0").append(",");
        sbuild.append(colDir ? "1" : "0").append(",");
        sbuild.append(colAb ? "1" : "0").append(",");
        sbuild.append(colInc ? "1" : "0").append(",");
        sbuild.append(colEst ? "1" : "0").append(",");
        sbuild.append(colCita ? "1" : "0").append(",");
        sbuild.append(colFec ? "1" : "0").append(",");
        sbuild.append(colAsig ? "1" : "0").append(",");
        sbuild.append(colTrabajo ? "1" : "0").append(",");
        sbuild.append(colLocalidad ? "1" : "0").append(",");
        sbuild.append(colUsuarioCreacion ? "1" : "0").append(",");
        sbuild.append(colUsuarioUltimaModificacion ? "1" : "0").append(",");
        sbuild.append(colHoraCita ? "1" : "0").append(",");
        sbuild.append(colDescripcion ? "1" : "0").append(",");
        sbuild.append(colAccionCorrectiva ? "1" : "0").append(",");
        sbuild.append(colPrioridad ? "1" : "0");

        JSFUtils.instance.setCookie(INCIDENCIA_COOKIE, sbuild.toString());
    }

    public String altaIncidencia() {
        return StaticRed.ALTA_INCIDENCIA + "?faces-redirect=true&amp;" + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + String.valueOf(codCliente);
    }

    public void openCheckItem(ActionEvent evt) {
        visibleCheckBoxs = true;
    }

    public void handleFilterAttr() {

        filtro.getFiltroAtributos().setTxtValor("");
        if (filtro.getFiltroAtributos() != null && filtro.getFiltroAtributos().getAtributo() != null
                && filtro.getFiltroAtributos().getAtributo().getId() != null) {
            boolean encontrado = false;
            for (IncidenciasAtributosMastSPDTO a : atributos) {
                if (a.getId().longValue() == filtro.getFiltroAtributos().getAtributo().getId().longValue()) {
                    encontrado = true;

                    // filtro.getFiltroAtributos().getAtributo().setCodTipoIncidencia(a.getCodTipoIncidencia());
                    // filtro.getFiltroAtributos().getAtributo().setIndObligatorio(a.getIndObligatorio());
                    // filtro.getFiltroAtributos().getAtributo().setIndVisible(a.getIndVisible());
                    filtro.getFiltroAtributos().setAtributo(new IncidenciasAtributosMastSPDTO(a.getId()));
                    filtro.getFiltroAtributos().getAtributo().setIndTipo(a.getIndTipo());
                    filtro.getFiltroAtributos().getAtributo().setTxtValores(a.getTxtValores());
                    if (filtro.getFiltroAtributos().getAtributo().getIndTipo() != null
                            && filtro.getFiltroAtributos().getAtributo().getIndTipo().intValue() == 3) {
                        List<SelectItem> list = filtro.getFiltroAtributos().getAtributo().getValores();
                        if (list != null && !list.isEmpty()) {
                            boolean hasEmpty = false;
                            for (SelectItem s : list) {
                                if (s.getValue() == null || StringUtils.isBlank(s.getLabel())
                                        || (s.getValue() instanceof String && StringUtils.isBlank((String) s.getValue()))) {
                                    hasEmpty = true;
                                    break;
                                }
                            }
                            if (!hasEmpty) {
                                list.add(0, new SelectItem(null, ""));
                            }
                            filtro.getFiltroAtributos().getAtributo().setValores(list);
                        }
                    }

                    break;
                }
            }
            if (!encontrado)
                filtro.getFiltroAtributos().setAtributo(new IncidenciasAtributosMastSPDTO());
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
     * @return the estadosSPBusiness
     */
    public IEstadosSPBusiness getEstadosSPBusiness() {
        return estadosSPBusiness;
    }

    /**
     * @param estadosSPBusiness
     *            the estadosSPBusiness to set
     */
    public void setEstadosSPBusiness(IEstadosSPBusiness estadosSPBusiness) {
        this.estadosSPBusiness = estadosSPBusiness;
    }

    /**
     * @return the tiposSPBusiness
     */
    public ITiposSPBusiness getTiposSPBusiness() {
        return tiposSPBusiness;
    }

    /**
     * @param tiposSPBusiness
     *            the tiposSPBusiness to set
     */
    public void setTiposSPBusiness(ITiposSPBusiness tiposSPBusiness) {
        this.tiposSPBusiness = tiposSPBusiness;
    }

    /**
     * @return the trabajosSPBusiness
     */
    public ITrabajosSPBusiness getTrabajosSPBusiness() {
        return trabajosSPBusiness;
    }

    /**
     * @param trabajosSPBusiness
     *            the trabajosSPBusiness to set
     */
    public void setTrabajosSPBusiness(ITrabajosSPBusiness trabajosSPBusiness) {
        this.trabajosSPBusiness = trabajosSPBusiness;
    }

    /**
     * @return the prioridadesSPBusiness
     */
    public IPrioridadesSPBusiness getPrioridadesSPBusiness() {
        return prioridadesSPBusiness;
    }

    /**
     * @param prioridadesSPBusiness
     *            the prioridadesSPBusiness to set
     */
    public void setPrioridadesSPBusiness(IPrioridadesSPBusiness prioridadesSPBusiness) {
        this.prioridadesSPBusiness = prioridadesSPBusiness;
    }

    /**
     * @return the list
     */
    public List<IncidenciasPasosSPDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<IncidenciasPasosSPDTO> list) {
        this.list = list;
    }

    /**
     * @return the filtro
     */
    public IncidenciasPasosSPDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(IncidenciasPasosSPDTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the estados
     */
    public List<EstadosSPDTO> getEstados() {
        return estados;
    }

    /**
     * @param estados
     *            the estados to set
     */
    public void setEstados(List<EstadosSPDTO> estados) {
        this.estados = estados;
    }

    /**
     * @return the tipos
     */
    public List<SelectItem> getTipos() {
        return tipos;
    }

    /**
     * @param tipos
     *            the tipos to set
     */
    public void setTipos(List<SelectItem> tipos) {
        this.tipos = tipos;
    }

    /**
     * @return the trabajos
     */
    public List<SelectItem> getTrabajos() {
        return trabajos;
    }

    /**
     * @param trabajos
     *            the trabajos to set
     */
    public void setTrabajos(List<SelectItem> trabajos) {
        this.trabajos = trabajos;
    }

    /**
     * @return the prioridades
     */
    public List<SelectItem> getPrioridades() {
        return prioridades;
    }

    /**
     * @param prioridades
     *            the prioridades to set
     */
    public void setPrioridades(List<SelectItem> prioridades) {
        this.prioridades = prioridades;
    }

    /**
     * @return the asignaciones
     */
    public List<AsignacionesSPDTO> getAsignaciones() {
        return asignaciones;
    }

    /**
     * @param asignaciones
     *            the asignaciones to set
     */
    public void setAsignaciones(List<AsignacionesSPDTO> asignaciones) {
        this.asignaciones = asignaciones;
    }

    /**
     * @return the asigs
     */
    public List<AsignacionesSPDTO> getAsigs() {
        return asigs;
    }

    /**
     * @param asigs
     *            the asigs to set
     */
    public void setAsigs(List<AsignacionesSPDTO> asigs) {
        this.asigs = asigs;
    }

    /**
     * @return the asignacionesSPBusiness
     */
    public IAsignacionesSPBusiness getAsignacionesSPBusiness() {
        return asignacionesSPBusiness;
    }

    /**
     * @param asignacionesSPBusiness
     *            the asignacionesSPBusiness to set
     */
    public void setAsignacionesSPBusiness(IAsignacionesSPBusiness asignacionesSPBusiness) {
        this.asignacionesSPBusiness = asignacionesSPBusiness;
    }

    /**
     * @return the size
     */
    public int getSize() {
        return size;
    }

    /**
     * @param size
     *            the size to set
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * @return the excelFacade
     */
    public IExcelFacade getExcelFacade() {
        return excelFacade;
    }

    /**
     * @param excelFacade
     *            the excelFacade to set
     */
    public void setExcelFacade(IExcelFacade excelFacade) {
        this.excelFacade = excelFacade;
    }

    /**
     * @return the file
     */
    public StreamedContent getFile() {
        return file;
    }

    /**
     * @param file
     *            the file to set
     */
    public void setFile(StreamedContent file) {
        this.file = file;
    }

    /**
     * @return the localidadGEBusiness
     */
    public ILocalidadGEBusiness getLocalidadGEBusiness() {
        return localidadGEBusiness;
    }

    /**
     * @param localidadGEBusiness
     *            the localidadGEBusiness to set
     */
    public void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    /**
     * @return the localidad
     */
    public BasicDTO getLocalidad() {
        return localidad;
    }

    /**
     * @param localidad
     *            the localidad to set
     */
    public void setLocalidad(BasicDTO localidad) {
        this.localidad = localidad;
    }

    /**
     * @return the selected
     */
    public IncidenciasPasosSPDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(IncidenciasPasosSPDTO selected) {
        this.selected = selected;
    }

    /**
     * @return the fileImpresion
     */
    public StreamedContent getFileImpresion() {
        return fileImpresion;
    }

    /**
     * @param fileImpresion
     *            the fileImpresion to set
     */
    public void setFileImpresion(StreamedContent fileImpresion) {
        this.fileImpresion = fileImpresion;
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
     * @return the mostrarOpcParteCliente
     */
    public boolean isMostrarOpcParteCliente() {
        return mostrarOpcParteCliente;
    }

    /**
     * @param mostrarOpcParteCliente
     *            the mostrarOpcParteCliente to set
     */
    public void setMostrarOpcParteCliente(boolean mostrarOpcParteCliente) {
        this.mostrarOpcParteCliente = mostrarOpcParteCliente;
    }

    /**
     * @return the fileInforme
     */
    public StreamedContent getFileInforme() {
        return fileInforme;
    }

    /**
     * @param fileInforme
     *            the fileInforme to set
     */
    public void setFileInforme(StreamedContent fileInforme) {
        this.fileInforme = fileInforme;
    }

    /**
     * @return the volverCliente
     */
    public boolean isVolverCliente() {
        return volverCliente;
    }

    /**
     * @param volverCliente
     *            the volverCliente to set
     */
    public void setVolverCliente(boolean volverCliente) {
        this.volverCliente = volverCliente;
    }

    /**
     * @return the imprimirInforme
     */
    public final boolean isImprimirInforme() {
        return imprimirInforme;
    }

    /**
     * @param imprimirInforme
     *            the imprimirInforme to set
     */
    public final void setImprimirInforme(boolean imprimirInforme) {
        this.imprimirInforme = imprimirInforme;
    }

    /**
     * @return the visibleCheckBoxs
     */
    public final boolean isVisibleCheckBoxs() {
        return visibleCheckBoxs;
    }

    /**
     * @param visibleCheckBoxs
     *            the visibleCheckBoxs to set
     */
    public final void setVisibleCheckBoxs(boolean visibleCheckBoxs) {
        this.visibleCheckBoxs = visibleCheckBoxs;
    }

    /**
     * @return the colCli
     */
    public final boolean isColCli() {
        return colCli;
    }

    /**
     * @param colCli
     *            the colCli to set
     */
    public final void setColCli(boolean colCli) {
        this.colCli = colCli;
    }

    /**
     * @return the colDir
     */
    public final boolean isColDir() {
        return colDir;
    }

    /**
     * @param colDir
     *            the colDir to set
     */
    public final void setColDir(boolean colDir) {
        this.colDir = colDir;
    }

    /**
     * @return the colAb
     */
    public final boolean isColAb() {
        return colAb;
    }

    /**
     * @param colAb
     *            the colAb to set
     */
    public final void setColAb(boolean colAb) {
        this.colAb = colAb;
    }

    /**
     * @return the colInc
     */
    public final boolean isColInc() {
        return colInc;
    }

    /**
     * @param colInc
     *            the colInc to set
     */
    public final void setColInc(boolean colInc) {
        this.colInc = colInc;
    }

    /**
     * @return the colEst
     */
    public final boolean isColEst() {
        return colEst;
    }

    /**
     * @param colEst
     *            the colEst to set
     */
    public final void setColEst(boolean colEst) {
        this.colEst = colEst;
    }

    /**
     * @return the colCita
     */
    public final boolean isColCita() {
        return colCita;
    }

    /**
     * @param colCita
     *            the colCita to set
     */
    public final void setColCita(boolean colCita) {
        this.colCita = colCita;
    }

    /**
     * @return the colFec
     */
    public final boolean isColFec() {
        return colFec;
    }

    /**
     * @param colFec
     *            the colFec to set
     */
    public final void setColFec(boolean colFec) {
        this.colFec = colFec;
    }

    /**
     * @return the colAsig
     */
    public final boolean isColAsig() {
        return colAsig;
    }

    /**
     * @param colAsig
     *            the colAsig to set
     */
    public final void setColAsig(boolean colAsig) {
        this.colAsig = colAsig;
    }

    /**
     * @return the colTrabajo
     */
    public final boolean isColTrabajo() {
        return colTrabajo;
    }

    /**
     * @param colTrabajo
     *            the colTrabajo to set
     */
    public final void setColTrabajo(boolean colTrabajo) {
        this.colTrabajo = colTrabajo;
    }

    public final boolean isColLocalidad() {
        return colLocalidad;
    }

    public final void setColLocalidad(boolean colLocalidad) {
        this.colLocalidad = colLocalidad;
    }

    public final boolean isColUsuarioCreacion() {
        return colUsuarioCreacion;
    }

    public final boolean isColUsuarioUltimaModificacion() {
        return colUsuarioUltimaModificacion;
    }

    public final void setColUsuarioCreacion(boolean colUsuarioCreacion) {
        this.colUsuarioCreacion = colUsuarioCreacion;
    }

    public final void setColUsuarioUltimaModificacion(boolean colUsuarioUltimaModificacion) {
        this.colUsuarioUltimaModificacion = colUsuarioUltimaModificacion;
    }

    public boolean isColHoraCita() {
        return colHoraCita;
    }

    public void setColHoraCita(boolean colHoraCita) {
        this.colHoraCita = colHoraCita;
    }

    public IIncidenciasAtributosMastSPBusiness getIncidenciasAtributosMastSPBusiness() {
        return incidenciasAtributosMastSPBusiness;
    }

    public void setIncidenciasAtributosMastSPBusiness(IIncidenciasAtributosMastSPBusiness incidenciasAtributosMastSPBusiness) {
        this.incidenciasAtributosMastSPBusiness = incidenciasAtributosMastSPBusiness;
    }

    public List<IncidenciasAtributosMastSPDTO> getAtributos() {
        return atributos;
    }

    public void setAtributos(List<IncidenciasAtributosMastSPDTO> atributos) {
        this.atributos = atributos;
    }

    public boolean isColDescripcion() {
        return colDescripcion;
    }

    public void setColDescripcion(boolean colDescripcion) {
        this.colDescripcion = colDescripcion;
    }

    public boolean isColAccionCorrectiva() {
        return colAccionCorrectiva;
    }

    public void setColAccionCorrectiva(boolean colAccionCorrectiva) {
        this.colAccionCorrectiva = colAccionCorrectiva;
    }

    public void setLuceneIncidenceBusiness(SearchLuceneIncidence luceneIncidenceBusiness) {
        this.luceneIncidenceBusiness = luceneIncidenceBusiness;
    }

    public Long[] getFiltroVariosEstados() {
        return filtroVariosEstados;
    }

    public void setFiltroVariosEstados(Long[] filtroVariosEstados) {
        this.filtroVariosEstados = filtroVariosEstados;
    }

    public boolean isColPrioridad() {
        return colPrioridad;
    }

    public void setColPrioridad(boolean colPrioridad) {
        this.colPrioridad = colPrioridad;
    }

}
