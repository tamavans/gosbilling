package es.gossan.gosbilling.query.ge.bean;

import java.io.ByteArrayInputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.StreamedContent;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.support.rowset.SqlRowSet;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.table.ColumnModel;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.IExcelFacade;
import es.gossan.excel.billing.request.RequestInformesConsultas;
import es.gossan.excel.exception.ExcelException;
import es.gossan.excel.parser.TipoParser;
import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CajasCODTO;
import es.gossan.gosbilling.clientes.cc.bean.AdjuntoDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.comunicaciones.procesos.ProcesoEnvioCorreoConsulta;
import es.gossan.gosbilling.comunicaciones.procesos.ProcesoEnvioSMSConsulta;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.ge.business.ITecnologiaGEBusiness;
import es.gossan.gosbilling.ge.dto.TecnologiaGEDTO;
import es.gossan.gosbilling.param.cc.business.ICATClienteBusiness;
import es.gossan.gosbilling.param.cc.business.IGRPImpresionBusiness;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.reporting.business.ILogReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.business.ReportingBusiness;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.dto.LogReportDTO;
import es.gossan.gosbilling.param.re.reporting.parser.FieldTypeParser;
import es.gossan.gosbilling.param.re.reporting.parser.JasperReportsParser;
import es.gossan.gosbilling.param.re.reporting.parser.LockReport;
import es.gossan.gosbilling.param.re.reporting.parser.TipoLogReportingEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.query.ge.business.IActionsGEBusiness;
import es.gossan.gosbilling.query.ge.business.IQueryActionsGEBusiness;
import es.gossan.gosbilling.query.ge.business.IQueryGEBusiness;
import es.gossan.gosbilling.query.ge.dto.ActionGEDTO;
import es.gossan.gosbilling.query.ge.dto.QueryActionsGEDTO;
import es.gossan.gosbilling.query.ge.dto.QueryGEDTO;
import es.gossan.gosbilling.query.ge.dto.TipoQueryGEDTO;
import es.gossan.gosbilling.tarificacion.ra.business.IPlanTarifRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.PlanTarifRADTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class InformesConsultasBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -5560771008216837861L;
    private static final Logger logger = Logger.getLogger(InformesConsultasBean.class);

    private IPeriodosBIBusiness periodosBIBusiness;
    private ICATClienteBusiness catClienteBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private IGRPImpresionBusiness grpImpresionBusiness;
    private ICajasCOBusiness cajasCOBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private IProvinciaGEBusiness provinciaGEBusiness;
    private ITecnologiaGEBusiness tecnologiaGEBusiness;
    private IPlanTarifRABusiness planTarifRABusiness;
    private IQueryActionsGEBusiness queryActionsGEBusiness;
    private IActionsGEBusiness actionsGEBusiness;
    private IQueryGEBusiness queryGEBusiness;
    private DataSourceTransactionManager dsManager;
    private IExcelFacade excelFacade;
    private ProcessQueryActionBean processQueryActionBean;
    private IParamGSBusiness paramGSBusiness;
    private ILogReportingBusiness logReportingBusiness;

    private List<SelectItem> consultas;
    private Map<Long, QueryGEDTO> mapa;
    private List<Map<String, String>> datos;
    private List<Map<String, String>> selected = null;
    private List<SelectItem> acciones = null;
    private List<ColumnModel> columns;
    private QueryGEDTO dto;
    private Long selectedQuery;
    private Long selectedAccion;
    private StreamedContent file;
    private boolean visibleQueryForm;
    private List<FieldItemDTO> listParam;
    private boolean tieneParametros;
    private boolean anadirDominios = false;
    private boolean notificarMail = false;
    private boolean notificarSMS = false;
    private Integer tipoNotificacion = null; // 1-SMS 2-MAIL
    private String asunto;
    private String mensaje;
    private String notificacionCorreo;
    private boolean logInformesDDBB;
    private List<AdjuntoDTO> adjuntos;

    @Override
    public void init() {
        List<QueryGEDTO> elist;
        ParamGSDTO param;

        try {
            QueryGEDTO filtro = new QueryGEDTO();
            consultas = new ArrayList<>();

            mapa = new HashMap<>();
            filtro.setTipo(new TipoQueryGEDTO());
            filtro.getTipo().setId(TipoQueryEnum.INFORME_CONSULTA.getValor());
            elist = queryGEBusiness.find(filtro);

            if (elist != null && !elist.isEmpty()) {
                for (QueryGEDTO item : elist) {
                    mapa.put(item.getId(), item);
                    if (StringUtils.isBlank(item.getTxtPermiso()) || GosPermisosEnum.tienePermiso(item.getTxtPermiso())) {
                        consultas.add(new SelectItem(item.getId(), item.getName()));
                    }
                }
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.ACTIVAR_LOG_INFORMES);
            logInformesDDBB = param != null && !StringUtils.isBlank(param.getValor());
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void runAction() {
        ActionGEDTO action;

        try {
            if (selected.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_QUERY_DATOS_OBLIGATORIO)));
            } else {
                action = new ActionGEDTO();
                action.setId(selectedAccion);

                processQueryActionBean.run(actionsGEBusiness.findById(action), selected, notificacionCorreo);

                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);

                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_LLAMA_DEM)));
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    public void notificarMail() {
        this.asunto = null;
        this.mensaje = null;
        this.notificacionCorreo = null;
        this.adjuntos = null;
        this.tipoNotificacion = 2;
    }

    public void notificarSMS() {
        this.asunto = null;
        this.mensaje = null;
        this.notificacionCorreo = null;
        this.adjuntos = null;
        this.tipoNotificacion = 1;
    }

    public void mostrarQuery() {
        if (selectedQuery != null && mapa != null) {
            dto = mapa.get(selectedQuery);
            datos = null;
            tieneParametros = !StringUtils.isBlank(dto.getTxtParam());
            notificarMail = false;
            notificarSMS = false;
        }
    }

    private List<SelectItem> cargarAcciones(QueryGEDTO query) throws BusinessException, RuleException {
        List<QueryActionsGEDTO> queryActions;
        List<SelectItem> selectActions = new ArrayList<>();

        queryActions = queryActionsGEBusiness.find(new QueryActionsGEDTO(query));

        for (QueryActionsGEDTO queryAction : queryActions) {
            selectActions.add(new SelectItem(queryAction.getAction().getId(), queryAction.getAction().getName()));
        }

        return selectActions;
    }

    public void ejecutarConsulta(ActionEvent event) {
        if (dto != null && !StringUtils.isBlank(dto.getTxtQuery()) && !StringUtils.isBlank(dto.getTxtField())) {
            if (isDisableSyncReport(dto.getTxtQuery())) {
                executeQueryReport();
            } else {
                synchronized (LockReport.class) {
                    executeQueryReport();
                }
            }
        }
    }

    private boolean isDisableSyncReport(String query) {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DISABLE_SYNC_REPORTS);
            return param != null && StringUtils.isNotBlank(param.getValor())
                    && ("ALL".equals(param.getValor()) || StringUtils.contains(param.getValor(), query));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
        return false;
    }

    private void executeQueryReport() {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        Map<String, String> itMap = null;
        Integer contador;
        LogReportDTO log = new LogReportDTO();

        try {
            acciones = cargarAcciones(dto);

            conn = dsManager.getDataSource().getConnection();
            stmt = conn.createStatement();

            try {
                log.setError(0);
                log.setTxtNombre(dto.getName());
                log.setNumIni(String.valueOf(System.currentTimeMillis()));
                log.setTxtUser(JSFUtils.instance.getUser().getUsername());
                log.setTipo(TipoLogReportingEnum.QUERY.getValue());

                logger.info("##### Informe>>  " + log.getTxtNombre() + " - " + dto.getId());
                rs = stmt.executeQuery(dto.getTxtQuery());
            } catch (SQLException e) {
                log.setError(1);
                throw e;
            } finally {
                log.setNumFin(String.valueOf(System.currentTimeMillis()));
                if (logInformesDDBB) {
                    logReportingBusiness.addTrace(log);
                } else {
                    logger.info("##### Informe>>  " + log.getTxtNombre() + " # error: " + log.getError() + " # ini: " + log.getNumIni() + " # fin: "
                            + log.getNumFin());
                }
            }

            datos = new ArrayList<>();
            String[] fields = getFields(dto);
            String[] fieldsSearch = getFields(dto);

            Arrays.sort(fieldsSearch);

            if (fields != null) {
                notificarSMS = (Arrays.binarySearch(fieldsSearch, "TELEFONO") >= 0) || //
                        (Arrays.binarySearch(fieldsSearch, "TELÉFONO")) >= 0 || //
                        (Arrays.binarySearch(fieldsSearch, "TELÉFONO MÓVIL") >= 0) || //
                        (Arrays.binarySearch(fieldsSearch, "TELEFONO MOVIL")) >= 0 || //
                        (Arrays.binarySearch(fieldsSearch, "TELEFONO MÓVIL") >= 0) || //
                        (Arrays.binarySearch(fieldsSearch, "TELÉFONO MOVIL")) >= 0;
                notificarMail = (Arrays.binarySearch(fieldsSearch, "MAIL") >= 0);
            }

            contador = 0;

            while (rs.next()) {
                itMap = new HashMap<>();
                itMap.put("_id_", contador.toString());
                for (String key : fields) {
                    key = key.trim();
                    itMap.put(key, rs.getString(key));
                }
                datos.add(itMap);
                contador++;
            }

            if (datos != null && !datos.isEmpty()) {
                columns = new ArrayList<>();
                for (String key : fields) {
                    key = key.trim();
                    columns.add(new ColumnModel(key, key));
                }

                RequestInformesConsultas request = new RequestInformesConsultas();
                request.setTipo(TipoParser.INFORMES_CONSULTAS);
                request.setList(datos);
                request.setQueryInfo(dto);
                request.setNameFile(dto.getName() + " " + new SimpleDateFormat("yyyy-MM-dd").format(new Date()));

                try {
                    file = excelFacade.exportarExcel(request);
                } catch (ExcelException e) {
                    logger.error(e.getMessage(), e);
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
            }
        } catch (SQLException sqle) {
            logger.error(sqle.getMessage(), sqle);
        } catch (BusinessException | RuleException e1) {
            logger.error(e1.getMessage(), e1);
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    public void ejecutarConsultaParametrizada(ActionEvent event) {
        try {
            if (dto != null && !StringUtils.isBlank(dto.getTxtQuery()) && !StringUtils.isBlank(dto.getTxtField())) {
                if (isDisableSyncReport(dto.getName())) {
                    executeQueryReportParam();
                } else {
                    synchronized (LockReport.class) {
                        executeQueryReportParam();
                    }
                }
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }
    }

    private void executeQueryReportParam() throws BusinessException {
        Map<String, String> itMap = null;
        NamedParameterJdbcTemplate jdbcTemplate = null;
        MapSqlParameterSource paramSource = new MapSqlParameterSource();
        SqlRowSet sqlrs = null;
        Integer contador;
        LogReportDTO log = new LogReportDTO();

        try {
            acciones = cargarAcciones(dto);
        } catch (BusinessException | RuleException e1) {
            logger.error(e1.getMessage(), e1);
        }

        jdbcTemplate = new NamedParameterJdbcTemplate(dsManager.getDataSource());
        if (listParam != null && !listParam.isEmpty()) {
            for (FieldItemDTO item : listParam) {
                paramSource.addValue(item.getName(), item.getValue());
            }
        }

        if (anadirDominios) {
            GosUserDTO gu = JSFUtils.instance.getUser();
            if (gu != null && gu.getDominios() != null && !gu.getDominios().isEmpty()) {

                StringBuilder sbuild = new StringBuilder();
                for (DomainDTO d : gu.getDominios()) {
                    sbuild.append(d.getId()).append(",");
                }
                paramSource.addValue(ReportingBusiness.PARAMETRO_DOMINIO, sbuild.substring(0, sbuild.length() - 1));
            } else {
                paramSource.addValue(ReportingBusiness.PARAMETRO_DOMINIO, -1);
            }
        }

        try {
            log.setError(0);
            log.setTxtNombre(dto.getName());
            log.setNumIni(String.valueOf(System.currentTimeMillis()));
            log.setTxtUser(JSFUtils.instance.getUser().getUsername());
            log.setTipo(TipoLogReportingEnum.QUERY.getValue());
            logger.info("##### Informe>>  " + log.getTxtNombre() + " - " + dto.getId());
            // lanzando query ...
            sqlrs = jdbcTemplate.queryForRowSet(dto.getTxtQuery(), paramSource);
        } catch (DataAccessException e) {
            log.setError(1);
            throw e;
        } finally {
            log.setNumFin(String.valueOf(System.currentTimeMillis()));
            if (logInformesDDBB) {
                logReportingBusiness.addTrace(log);
            } else {
                logger.info("##### Informe>>  " + log.getTxtNombre() + " # error: " + log.getError() + " # ini: " + log.getNumIni() + " # fin: "
                        + log.getNumFin());
            }
        }

        datos = new ArrayList<>();
        String[] fields = getFields(dto);
        String[] fieldsSearch = getFields(dto);

        Arrays.sort(fieldsSearch);

        if (fields != null) {
            notificarSMS = (Arrays.binarySearch(fieldsSearch, "TELEFONO") >= 0) || //
                    (Arrays.binarySearch(fieldsSearch, "TELÉFONO")) >= 0 || //
                    (Arrays.binarySearch(fieldsSearch, "TELÉFONO MÓVIL") >= 0) || //
                    (Arrays.binarySearch(fieldsSearch, "TELEFONO MOVIL")) >= 0 || //
                    (Arrays.binarySearch(fieldsSearch, "TELEFONO MÓVIL") >= 0) || //
                    (Arrays.binarySearch(fieldsSearch, "TELÉFONO MOVIL")) >= 0;
            notificarMail = (Arrays.binarySearch(fieldsSearch, "MAIL") >= 0);
        }

        contador = 0;

        while (sqlrs.next()) {
            itMap = new HashMap<>();
            itMap.put("_id_", contador.toString());
            for (String key : fields) {
                key = key.trim();
                itMap.put(key, sqlrs.getString(key));
            }
            datos.add(itMap);
            contador++;
        }
        // fin recuperación de datos

        if (datos != null && !datos.isEmpty()) {
            columns = new ArrayList<>();
            for (String key : fields) {
                key = key.trim();
                columns.add(new ColumnModel(key, key));
            }

            RequestInformesConsultas request = new RequestInformesConsultas();
            request.setTipo(TipoParser.INFORMES_CONSULTAS);
            request.setList(datos);
            request.setQueryInfo(dto);
            request.setNameFile(dto.getName() + " " + new SimpleDateFormat("yyyy-MM-dd").format(new Date()));

            try {
                file = excelFacade.exportarExcel(request);
                visibleQueryForm = false;
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SEARCH_EMPTY)));
        }
    }

    private String[] getFields(QueryGEDTO dto) {
        String[] fields = dto.getTxtField().split(",");
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        return fields;
    }

    public void mostrarFormulario(ActionEvent event) {
        SimpleDateFormat sdf = new SimpleDateFormat(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.CORE_GENERIC_DATE_FORMAT_SHORT));

        List<PeriodosBIDTO> listPeriodos = null;
        List<SelectItem> periodos = null;

        List<FormaPagoCODTO> listFormaPago = null;
        List<SelectItem> formasPago = null;

        List<GRPImpresionDTO> listGRPImpresion = null;
        List<SelectItem> grpImpresiones = null;

        List<CATClienteDTO> listCATCliente = null;
        List<SelectItem> catClientes = null;

        List<CajasCODTO> listCajas = null;
        List<SelectItem> cajas = null;

        List<LocalidadGEDTO> listLocalidad = null;
        List<SelectItem> localidades = null;

        List<ProvinciaGEDTO> listProvincia = null;
        List<SelectItem> provincias = null;

        List<TecnologiaGEDTO> listTecnologia = null;
        List<SelectItem> tecnologias = null;

        List<PlanTarifRADTO> listPlanTarifario = null;
        List<SelectItem> planesTarifarios = null;

        visibleQueryForm = true;
        dto.getTxtField();
        listParam = null;

        if (!StringUtils.isBlank(dto.getTxtField())) {

            try {
                listParam = (new JasperReportsParser(new ByteArrayInputStream(dto.getTxtParam().getBytes()))).parserData();
                anadirDominios = StringUtils.indexOf(dto.getTxtParam(), "name=\"" + ReportingBusiness.PARAMETRO_DOMINIO + "\"") > 0;
                if (listParam != null && !listParam.isEmpty()) {
                    for (FieldItemDTO fitem : listParam) {
                        if (fitem.getMode() == FieldTypeParser.COMBO.ordinal()) {

                            if (StringUtils.indexOfIgnoreCase(fitem.getName(), "CODPERIODO") > -1
                                    || StringUtils.indexOfIgnoreCase(fitem.getName(), "COD_PERIODO") > -1) {

                                if (periodos == null) {
                                    PeriodosBIDTO filtro = new PeriodosBIDTO();
                                    filtro.setIndMostrar(1);
                                    filtro.setFechaLimite(periodosBIBusiness.fechaLimiteMostrarPeriodosCombo());
                                    try {
                                        periodos = new ArrayList<SelectItem>();

                                        if (!fitem.isRequired()) {
                                            periodos.add(new SelectItem(0, ""));
                                        }

                                        listPeriodos = periodosBIBusiness.find(filtro);

                                        if (listPeriodos != null && !listPeriodos.isEmpty()) {
                                            for (PeriodosBIDTO item : listPeriodos) {
                                                periodos.add(new SelectItem(item.getId(),
                                                        UtilsMessagesEnum.instance.getMessage(
                                                                FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_CICLOS_PERIODOS,
                                                                String.valueOf(item.getCodCiclo()), sdf.format(item.getFecDesde()),
                                                                sdf.format(item.getFecHasta()))));
                                            }
                                        }
                                    } catch (RuleException e) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                                    }
                                }

                                fitem.setList(periodos);
                            } else if (StringUtils.indexOfIgnoreCase(fitem.getName(), "COD_FORMAPAGO") > -1) {
                                if (formasPago == null) {
                                    try {
                                        formasPago = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            formasPago.add(new SelectItem(0, ""));
                                        }

                                        listFormaPago = formaPagoCOBusiness.find(new FormaPagoCODTO());

                                        if (listFormaPago != null && !listFormaPago.isEmpty()) {
                                            for (FormaPagoCODTO item : listFormaPago) {
                                                formasPago.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    } catch (RuleException e) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                                    }
                                }

                                fitem.setList(formasPago);
                            } else if (StringUtils.equalsIgnoreCase("COD_GRP_IMPRESION", fitem.getName())) {
                                if (grpImpresiones == null) {
                                    try {
                                        grpImpresiones = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            grpImpresiones.add(new SelectItem(0, ""));
                                        }

                                        listGRPImpresion = grpImpresionBusiness.find(new GRPImpresionDTO());

                                        if (listGRPImpresion != null && !listGRPImpresion.isEmpty()) {
                                            for (GRPImpresionDTO item : listGRPImpresion) {
                                                grpImpresiones.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    } catch (RuleException e) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                                    }
                                }

                                fitem.setList(grpImpresiones);
                            } else if (StringUtils.equalsIgnoreCase("COD_CAT_CLIENTE", fitem.getName())) {
                                if (catClientes == null) {
                                    try {
                                        catClientes = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            catClientes.add(new SelectItem(0, ""));
                                        }

                                        listCATCliente = catClienteBusiness.find(new CATClienteDTO());

                                        if (listCATCliente != null && !listCATCliente.isEmpty()) {
                                            for (CATClienteDTO item : listCATCliente) {
                                                catClientes.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    } catch (RuleException e) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                                    }
                                }

                                fitem.setList(catClientes);
                            } else if (StringUtils.equalsIgnoreCase("COD_CAJA", fitem.getName())) {
                                if (cajas == null) {
                                    try {
                                        cajas = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            cajas.add(new SelectItem(0, ""));
                                        }

                                        listCajas = cajasCOBusiness.find(new CajasCODTO());

                                        if (listCajas != null && !listCajas.isEmpty()) {
                                            for (CajasCODTO item : listCajas) {
                                                cajas.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    } catch (RuleException e) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                                    }
                                }

                                fitem.setList(cajas);
                            } else if (StringUtils.equalsIgnoreCase("COD_LOCALIDAD", fitem.getName())) {
                                if (localidades == null) {
                                    try {
                                        localidades = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            localidades.add(new SelectItem(0, ""));
                                        }

                                        listLocalidad = localidadGEBusiness.find(new LocalidadGEDTO());

                                        if (listLocalidad != null && !listLocalidad.isEmpty()) {
                                            for (LocalidadGEDTO item : listLocalidad) {
                                                localidades.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    } catch (RuleException e) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                                    }
                                }

                                fitem.setList(localidades);
                            } else if (StringUtils.equalsIgnoreCase("COD_PROVINCIA", fitem.getName())) {
                                if (provincias == null) {
                                    try {
                                        provincias = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            provincias.add(new SelectItem(0, ""));
                                        }

                                        listProvincia = provinciaGEBusiness.find(new ProvinciaGEDTO());

                                        if (listProvincia != null && !listProvincia.isEmpty()) {
                                            for (ProvinciaGEDTO item : listProvincia) {
                                                provincias.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    } catch (RuleException e) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                                    }
                                }

                                fitem.setList(provincias);
                            } else if (StringUtils.equalsIgnoreCase("COD_TECNOLOGIA", fitem.getName())) {
                                if (tecnologias == null) {
                                    try {
                                        tecnologias = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            tecnologias.add(new SelectItem(0, ""));
                                        }

                                        listTecnologia = tecnologiaGEBusiness.find(new TecnologiaGEDTO());

                                        if (listTecnologia != null && !listTecnologia.isEmpty()) {
                                            for (TecnologiaGEDTO item : listTecnologia) {
                                                tecnologias.add(new SelectItem(item.getId(), item.getName()));
                                            }
                                        }
                                    } catch (RuleException e) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                                    }
                                }

                                fitem.setList(tecnologias);
                            } else if (StringUtils.equalsIgnoreCase("COD_PLAN_TARIFARIO", fitem.getName())) {
                                if (planesTarifarios == null) {
                                    try {
                                        planesTarifarios = new ArrayList<>();

                                        if (!fitem.isRequired()) {
                                            planesTarifarios.add(new SelectItem(0, ""));
                                        }

                                        listPlanTarifario = planTarifRABusiness.find(new PlanTarifRADTO());

                                        if (listPlanTarifario != null && !listPlanTarifario.isEmpty()) {
                                            for (PlanTarifRADTO item : listPlanTarifario) {
                                                planesTarifarios.add(new SelectItem(item.getCodPlantarif(), item.getName()));
                                            }
                                        }
                                    } catch (RuleException e) {
                                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, e);
                                    }
                                }

                                fitem.setList(planesTarifarios);
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        }
    }

    public void notificacionEnvio(ActionEvent e) {

        if (tipoNotificacion == 2) {
            if (StringUtils.isBlank(asunto)) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INFORME_CONSULTA_VALIDAR_ASUNTO)));
            } else {
                if (StringUtils.isBlank(mensaje)) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INFORME_CONSULTA_VALIDAR_MENSAJE)));
                } else {
                    new ProcesoEnvioCorreoConsulta(asunto, mensaje, notificacionCorreo, datos, adjuntos).start();
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_LLAMA_DEM)));
                }
            }
        } else if (tipoNotificacion == 1) {

            if (StringUtils.isBlank(mensaje)) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INFORME_CONSULTA_VALIDAR_MENSAJE)));
            } else {
                new ProcesoEnvioSMSConsulta(mensaje, notificacionCorreo, datos).start();
                JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_LLAMA_DEM)));
            }
        }

    }

    public void handleFileUpload(FileUploadEvent event) {

        if (event.getFile() != null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Succesful", event.getFile().getFileName() + " is uploaded."));

            if (adjuntos == null) {
                adjuntos = new ArrayList<>();
            }
            adjuntos.add(new AdjuntoDTO(event.getFile().getFileName(), event.getFile().getContent()));
        }
    }

    public void cerrarFormulario(ActionEvent event) {
        visibleQueryForm = false;
    }

    public StreamedContent downloadFile() {
        try {
            file.getStream().reset();
            return file;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            return null;
        }
    }

    /**
     * @return the queryGEBusiness
     */
    public IQueryGEBusiness getQueryGEBusiness() {
        return queryGEBusiness;
    }

    /**
     * @param queryGEBusiness
     *            the queryGEBusiness to set
     */
    public void setQueryGEBusiness(IQueryGEBusiness queryGEBusiness) {
        this.queryGEBusiness = queryGEBusiness;
    }

    /**
     * @return the consultas
     */
    public List<SelectItem> getConsultas() {
        return consultas;
    }

    /**
     * @param consultas
     *            the consultas to set
     */
    public void setConsultas(List<SelectItem> consultas) {
        this.consultas = consultas;
    }

    /**
     * @return the mapa
     */
    public Map<Long, QueryGEDTO> getMapa() {
        return mapa;
    }

    /**
     * @param mapa
     *            the mapa to set
     */
    public void setMapa(Map<Long, QueryGEDTO> mapa) {
        this.mapa = mapa;
    }

    /**
     * @return the selectedQuery
     */
    public Long getSelectedQuery() {
        return selectedQuery;
    }

    /**
     * @param selectedQuery
     *            the selectedQuery to set
     */
    public void setSelectedQuery(Long selectedQuery) {
        this.selectedQuery = selectedQuery;
    }

    /**
     * @return the dto
     */
    public QueryGEDTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(QueryGEDTO dto) {
        this.dto = dto;
    }

    /**
     * @return the dsManager
     */
    public DataSourceTransactionManager getDsManager() {
        return dsManager;
    }

    /**
     * @param dsManager
     *            the dsManager to set
     */
    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

    /**
     * @return the datos
     */
    public List<Map<String, String>> getDatos() {
        return datos;
    }

    /**
     * @param datos
     *            the datos to set
     */
    public void setDatos(List<Map<String, String>> datos) {
        this.datos = datos;
    }

    /**
     * @return the columns
     */
    public List<ColumnModel> getColumns() {
        return columns;
    }

    /**
     * @param columns
     *            the columns to set
     */
    public void setColumns(List<ColumnModel> columns) {
        this.columns = columns;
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
     * @return the visibleQueryForm
     */
    public boolean isVisibleQueryForm() {
        return visibleQueryForm;
    }

    /**
     * @param visibleQueryForm
     *            the visibleQueryForm to set
     */
    public void setVisibleQueryForm(boolean visibleQueryForm) {
        this.visibleQueryForm = visibleQueryForm;
    }

    /**
     * @return the listParam
     */
    public List<FieldItemDTO> getListParam() {
        return listParam;
    }

    /**
     * @param listParam
     *            the listParam to set
     */
    public void setListParam(List<FieldItemDTO> listParam) {
        this.listParam = listParam;
    }

    /**
     * @return the tieneParametros
     */
    public boolean isTieneParametros() {
        return tieneParametros;
    }

    /**
     * @param tieneParametros
     *            the tieneParametros to set
     */
    public void setTieneParametros(boolean tieneParametros) {
        this.tieneParametros = tieneParametros;
    }

    /**
     * @return the periodosBIBusiness
     */
    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    /**
     * @param periodosBIBusiness
     *            the periodosBIBusiness to set
     */
    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public String getAsunto() {
        return asunto;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getNotificacionCorreo() {
        return notificacionCorreo;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public void setNotificacionCorreo(String notificacionCorreo) {
        this.notificacionCorreo = notificacionCorreo;
    }

    public final ICATClienteBusiness getCatClienteBusiness() {
        return catClienteBusiness;
    }

    public final IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    public final IGRPImpresionBusiness getGrpImpresionBusiness() {
        return grpImpresionBusiness;
    }

    public final ICajasCOBusiness getCajasCOBusiness() {
        return cajasCOBusiness;
    }

    public final ILocalidadGEBusiness getLocalidadGEBusiness() {
        return localidadGEBusiness;
    }

    public final IProvinciaGEBusiness getProvinciaGEBusiness() {
        return provinciaGEBusiness;
    }

    public final ITecnologiaGEBusiness getTecnologiaGEBusiness() {
        return tecnologiaGEBusiness;
    }

    public final IPlanTarifRABusiness getPlanTarifRABusiness() {
        return planTarifRABusiness;
    }

    public final void setCatClienteBusiness(ICATClienteBusiness catClienteBusiness) {
        this.catClienteBusiness = catClienteBusiness;
    }

    public final void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public final void setGrpImpresionBusiness(IGRPImpresionBusiness grpImpresionBusiness) {
        this.grpImpresionBusiness = grpImpresionBusiness;
    }

    public final void setCajasCOBusiness(ICajasCOBusiness cajasCOBusiness) {
        this.cajasCOBusiness = cajasCOBusiness;
    }

    public final void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    public final void setProvinciaGEBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    public final void setTecnologiaGEBusiness(ITecnologiaGEBusiness tecnologiaGEBusiness) {
        this.tecnologiaGEBusiness = tecnologiaGEBusiness;
    }

    public final void setPlanTarifRABusiness(IPlanTarifRABusiness planTarifRABusiness) {
        this.planTarifRABusiness = planTarifRABusiness;
    }

    public final List<Map<String, String>> getSelected() {
        return selected;
    }

    public final void setSelected(List<Map<String, String>> selected) {
        this.selected = selected;
    }

    public List<SelectItem> getAcciones() {
        return acciones;
    }

    public void setAcciones(List<SelectItem> acciones) {
        this.acciones = acciones;
    }

    public Long getSelectedAccion() {
        return selectedAccion;
    }

    public void setSelectedAccion(Long selectedAccion) {
        this.selectedAccion = selectedAccion;
    }

    public boolean isNotificarMail() {
        return notificarMail;
    }

    public void setNotificarMail(boolean notificarMail) {
        this.notificarMail = notificarMail;
    }

    public boolean isNotificarSMS() {
        return notificarSMS;
    }

    public void setNotificarSMS(boolean notificarSMS) {
        this.notificarSMS = notificarSMS;
    }

    public IQueryActionsGEBusiness getQueryActionsGEBusiness() {
        return queryActionsGEBusiness;
    }

    public void setQueryActionsGEBusiness(IQueryActionsGEBusiness queryActionsGEBusiness) {
        this.queryActionsGEBusiness = queryActionsGEBusiness;
    }

    public Integer getTipoNotificacion() {
        return tipoNotificacion;
    }

    public void setTipoNotificacion(Integer tipoNotificacion) {
        this.tipoNotificacion = tipoNotificacion;
    }

    public IActionsGEBusiness getActionsGEBusiness() {
        return actionsGEBusiness;
    }

    public void setActionsGEBusiness(IActionsGEBusiness actionsGEBusiness) {
        this.actionsGEBusiness = actionsGEBusiness;
    }

    public ProcessQueryActionBean getProcessQueryActionBean() {
        return processQueryActionBean;
    }

    public void setProcessQueryActionBean(ProcessQueryActionBean processQueryActionBean) {
        this.processQueryActionBean = processQueryActionBean;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public ILogReportingBusiness getLogReportingBusiness() {
        return logReportingBusiness;
    }

    public void setLogReportingBusiness(ILogReportingBusiness logReportingBusiness) {
        this.logReportingBusiness = logReportingBusiness;
    }

    public final List<AdjuntoDTO> getAdjuntos() {
        return adjuntos;
    }

    public final void setAdjuntos(List<AdjuntoDTO> adjuntos) {
        this.adjuntos = adjuntos;
    }

}
