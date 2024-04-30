package es.gossan.gosbilling.process.bean;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.impresion.OrigenPeticionEnum;
import es.gossan.gosbilling.integracion.GosResourcesConn;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.gs.dto.TipoGSEnum;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.process.bean.AccionesSistemaProcesos.COBROS;
import es.gossan.gosbilling.process.bean.AccionesSistemaProcesos.FACTURACION;
import es.gossan.gosbilling.process.dto.ProcesoFacturaDTO;
import es.gossan.gosbilling.sepa.business.IGenDebitoBusiness;
import es.gossan.gosbilling.simulacion.facturas.bi.business.IFacturaSimulacionBIBusiness;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.model.SelectItem;

public class ProcesosSistemaBean extends BasicBean {

    private static final long serialVersionUID = -1961744707769138353L;
    private static final Logger logger = Logger.getLogger(ProcesosSistemaBean.class);

    private static final String MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML = "Falta columna %s en consulta XML.";
    private static final String COLUMN_NUM_FACTURA = "NUM_FACTURA";
    private static final String COLUMN_COD_CLIENTE = "COD_CLIENTE";
    private static final String COLUMN_TXT_EMAIL = "TXT_EMAIL";
    private static final String COLUMN_NUM_FACTINTERNO = "NUM_FACTINTERNO";
    private static final String COLUMN_FEC_EMISION = "FEC_EMISION";
    private static final String ATRIBUTO_ELE = "ele";
    public static final String PROCESO_TASACCION = "/raServ";
    public static final String PROCESO_BILLING = "/cachem";

    // NEGOCIO
    private IParamGSBusiness paramGSBusiness;
    private transient ISSHBusiness sshBusiness;

    // Lanzador de procesos
    private LanzadorFacturaClienteBean lanzador;
    private PasoContabilidadClienteBean pasoContabilidadClienteBean;
    private MostrarFicherosContableBean mostrarFicherosContableBean;
    private GenImpresionBean genImpresionBean;
    private ClienteRatingTarifBean clienteRatingTarifBean;
    private RecuperadorAnomaliasBean recuperadorAnomaliasBean;
    private PasoCobrosBean pasoCobrosBean;
    private GenerarCSBBean generarCSBBean;
    private IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness;
    private MostrarCSBN19Bean mostrarCSBN19Bean;
    private MostrarLogMailBean mostrarLogMailBean;
    private MostrarProcesoImpresionFacturasBean mostrarProcesoImpresionFacturasBean;
    private DataSourceTransactionManager dsManager;
    private DeshacerAcciones deshacerAcciones;
    private transient IGenDebitoBusiness genDebitoBusiness;
    private transient IGenDebitoBusiness genDebitoStripeBusiness;
    private transient GosResourcesConn gosResourcesConn;

    private Integer formaPagoSTRIPE = null;

    // Listado de acciones
    private List<ProcesoFacturaDTO> facturas;
    private List<ProcesoFacturaDTO> tarificacion;
    private List<ProcesoFacturaDTO> cobros;

    private String directorioPasoContableFacturacion = "";
    private String directorioPasoContableCobros = "";
    private boolean initPage = false;

    private String actionCobros = null;

    @Override
    public void init() {
        try {
            initPage = false;
            sshBusiness.setCba(new CallBackAction() {
                @Override
                public void action() {
                    ProcesosSistemaBean.this.actualizarAcciones();
                }
            });

            ParamGSDTO param;
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_DIR_CONTABLE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                directorioPasoContableFacturacion = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_CONTABLE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                directorioPasoContableCobros = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_STRIPE_FORMA_PAGO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                formaPagoSTRIPE = UtilsEnum.instance.parseIntDefault(param.getValor(), null);
            }
        } catch (Exception e) {
            setInitFacesMessageManagerException(e, logger);
        }
    }

    /**
     * Inicializa las acciones en funcion de los procesos en ejecución, comprueba el estado de cada proceso.
     * 
     * @param event
     *            El evento del sistema que ha ocurrido y que está siendo manejado.<br>
     *            Proporciona información relacionada con el evento y el componente asociado.
     */
    public void iniAccionesEstado(ComponentSystemEvent event) {
        if (!initPage) {
            initPage = true;
            actualizarAcciones();
        }
    }

    private void actualizarAcciones() {
        ParamGSDTO param = null; // uso generico para extraer los valores.
        String comando = null; // comando inicial para obtener los datos de la maquina.
        ByteArrayOutputStream baos = null; // almacena el resultado de la ejecución del comando.
        int error = 0; // lo que sea distinto de 0 es un error.
        SelectItem selectItem = null; // variable auxiliar para procesar los parametros de gestion impresion
        List<SelectItem> gestionImpresion = new ArrayList<>(); // gestion impresion
        List<SelectItem> procesosExtra = new ArrayList<>(); // procesos extra
        List<SelectItem> comboFacturas;
        List<SelectItem> comboTarificacion;
        List<SelectItem> comboCobros;
        boolean permisos = false;

        try {
            // comprobar estado
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.REM_GETONLINE);
            if (param != null) {
                comando = param.getValor();
            }

            // CARGAR LOS COMBOS POR DEFECTO
            // Facturación
            comboFacturas = new ArrayList<>();

            for (AccionesSistemaProcesos.FACTURACION item : AccionesSistemaProcesos.FACTURACION.values()) {

                switch (item) {
                    case ARRANCAR_PROCESO:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION);
                        break;
                    case PARAR_PROCESO:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PPROC_FACTURACION);
                        break;
                    case PASO_A_CONTABILIDAD, MOSTRAR_FICHEROS_CONTABLES:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT)
                                || GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT_SIM);
                        break;
                    case PROCESO_CLIENTE:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE)
                                || GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE_SIM);
                        break;
                    case ELIMINAR_SIMULACIONES:
                        permisos = true;
                        break;
                    case MOSTRAR_IMPRESIONES:
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION.getKey() + String.valueOf(0));
                        permisos = param != null && !StringUtils.isBlank(param.getValor())
                                && GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_GEN_IMPRESION);
                        break;
                    case MOSTRAR_LOG_MAIL:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_GEN_IMPRESION);
                        break;
                    case DESHACER_FACTURACION:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_DESHACER_FACTURACION);
                        break;
                    default:
                        permisos = false;
                }
                if (permisos) {
                    comboFacturas.add(new SelectItem(item.getValue(), UtilsMessagesEnum.instance.getMessage(item.getKeyMessage())));
                }
            }

            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_GEN_IMPRESION)) {
                // cargar todos los parametros ProcesoGeneradordeImpresion N y añadirlos al array con key ProcesoGeneradordeImpresionXMLN
                for (int x = 0; x < 500; x++) { // condición sin significado, la uso para evitar un bucle infinito.
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION.getKey() + String.valueOf(x));
                    if (param != null) {
                        selectItem = new SelectItem(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION_XML.getKey() + String.valueOf(x), param.getValor());
                        gestionImpresion.add(selectItem);
                        comboFacturas.add(selectItem);
                    } else {
                        break;
                    }
                }
            }

            // ejecución de procesos/ script extras
            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.EJECUCION_COMANDOS)) {
                // cargar todos los parametros ProcesoGeneradordeImpresion N y añadirlos al array con key ProcesoGeneradordeImpresionXMLN
                for (int x = 0; x < 500; x++) { // condición sin significado, la uso para evitar un bucle infinito.
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_START_PROCESS_NAME.getKey() + String.valueOf(x));
                    if (param != null) {
                        selectItem = new SelectItem(FinalParamGSEnum.BI_START_PROCESS.getKey() + String.valueOf(x), param.getValor());
                        procesosExtra.add(selectItem);
                        comboFacturas.add(selectItem);
                    } else {
                        break;
                    }
                }
            }

            // tarificacion
            comboTarificacion = new ArrayList<>();
            for (AccionesSistemaProcesos.TARIFICACION item : AccionesSistemaProcesos.TARIFICACION.values()) {
                comboTarificacion.add(new SelectItem(item.getValue(), UtilsMessagesEnum.instance.getMessage(item.getKeyMessage())));
            }

            // cobros
            comboCobros = new ArrayList<>();

            for (AccionesSistemaProcesos.COBROS item : AccionesSistemaProcesos.COBROS.values()) {
                switch (item) {
                    case GENERAR_CSB:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19)
                                || GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_SIM);
                        break;
                    case GENERAR_CSB_EXTRAORDINARIO:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_EXTRA)
                                || GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_EXTRA_SIM);
                        break;
                    case PASO_A_COBRO:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PASO_COBRO);
                        break;
                    case RECEPCION_CSB:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.RECEPCION_CSB_N19);
                        break;
                    case MOSTRAR_CSB:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_EXTRA)
                                || GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_EXTRA_SIM);
                        break;
                    case DESHACER_PASO_A_COBROS:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_DESHACER_PASO_A_COBROS);
                        break;
                    case PASO_A_CONTABILIDAD, MOSTRAR_FICHEROS_CONTABLES:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PASO_CONTABILIDAD)
                                || GosPermisosEnum.tienePermiso(GosPermisosEnum.PASO_CONTABILIDAD_SIM);
                        break;
                    case DESHACER_REMESA:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_DESHACER_REMESA);
                        break;
                    case CARGOS_EN_TARJETA:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.CARGOS_EN_TARJETA);
                        break;
                    case ENVIAR_FACTURAS_ELECTRONICAS:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.ENVIAR_FACTURAS_ELECTRONICAS);
                        break;
                    default:
                        permisos = false;
                }

                if (permisos) {
                    comboCobros.add(new SelectItem(item.getValue(), UtilsMessagesEnum.instance.getMessage(item.getKeyMessage())));
                }
            }

            // OBTENER INFORMACION DE PROCESOS Y GENERAR COMBOS DE PANTALLA
            // obtener información de los procesos

            int servBilling = 0;
            int servRating = 0;
            String maquina = "";
            String[] szPid = new String[100];

            if (!StringUtils.isBlank(comando)) {
                baos = new ByteArrayOutputStream();
                error = sshBusiness.createConexionSSH(comando, baos);
                if (error == 0) {
                    String salida = null;
                    BufferedReader breader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(baos.toByteArray())));

                    while ((salida = breader.readLine()) != null) {
                        if (salida.indexOf(PROCESO_BILLING) != -1) {
                            szPid[servBilling] = StringUtils.split(salida, " ")[1];
                            servBilling++;
                        }

                        if (salida.indexOf(PROCESO_TASACCION) != -1
                                && !StringUtils.equalsIgnoreCase(StringUtils.trim(StringUtils.substring(salida, 15, 20)), "1")) {
                            servRating++;
                        }

                        maquina = salida;
                    }

                    baos.close();
                    breader.close();
                }

                ProcesoFacturaDTO procesoFactura = null;
                facturas = new ArrayList<>();

                for (int i = 0; i < servBilling; i++) {
                    procesoFactura = new ProcesoFacturaDTO();
                    procesoFactura.setOperaciones(comboFacturas);
                    procesoFactura.setMaquina(maquina);
                    procesoFactura.setPid(szPid[i]);
                    procesoFactura.setEnabled(true);
                    facturas.add(procesoFactura);
                }

                // Caso no hay servicio arrancado.
                if (servBilling == 0) {
                    procesoFactura = new ProcesoFacturaDTO();
                    procesoFactura.setOperaciones(new ArrayList<>());

                    // no asignamos por que sólo se asignan estaso
                    for (AccionesSistemaProcesos.FACTURACION item : Arrays.asList(AccionesSistemaProcesos.FACTURACION.ARRANCAR_PROCESO,
                            AccionesSistemaProcesos.FACTURACION.PROCESO_CLIENTE, AccionesSistemaProcesos.FACTURACION.PASO_A_CONTABILIDAD,
                            AccionesSistemaProcesos.FACTURACION.MOSTRAR_FICHEROS_CONTABLES, AccionesSistemaProcesos.FACTURACION.ELIMINAR_SIMULACIONES,
                            AccionesSistemaProcesos.FACTURACION.MOSTRAR_IMPRESIONES, AccionesSistemaProcesos.FACTURACION.MOSTRAR_LOG_MAIL,
                            AccionesSistemaProcesos.FACTURACION.DESHACER_FACTURACION)) {
                        switch (item) {
                            case ARRANCAR_PROCESO:
                                permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION);
                                break;
                            case PROCESO_CLIENTE:
                                permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE)
                                        || GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE_SIM);
                                break;
                            case PASO_A_CONTABILIDAD, MOSTRAR_FICHEROS_CONTABLES:
                                permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT)
                                        || GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT_SIM);
                                break;
                            case ELIMINAR_SIMULACIONES:
                                permisos = true;
                                break;
                            case MOSTRAR_IMPRESIONES:
                                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION.getKey() + String.valueOf(0));
                                permisos = param != null && !StringUtils.isBlank(param.getValor())
                                        && GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_GEN_IMPRESION);
                                break;

                            case MOSTRAR_LOG_MAIL:
                                permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_GEN_IMPRESION);
                                break;

                            case DESHACER_FACTURACION:
                                permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_DESHACER_FACTURACION);
                                break;
                            default:
                                permisos = false;
                        }
                        if (permisos) {
                            procesoFactura.getOperaciones()
                                    .add(new SelectItem(item.getValue(), UtilsMessagesEnum.instance.getMessage(item.getKeyMessage())));
                        }
                    }

                    if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_GEN_IMPRESION) && gestionImpresion != null && !gestionImpresion.isEmpty()) {
                        procesoFactura.getOperaciones().addAll(gestionImpresion);
                    }
                    if (GosPermisosEnum.tienePermiso(GosPermisosEnum.EJECUCION_COMANDOS) && procesosExtra != null && !procesosExtra.isEmpty()) {
                        procesoFactura.getOperaciones().addAll(procesosExtra);
                    }
                    procesoFactura.setEnabled(false);
                    facturas.add(procesoFactura);

                } // fini proceso Factura por defecto.

                tarificacion = new ArrayList<>();
                for (int i = 0; i < servRating; i++) {
                    procesoFactura = new ProcesoFacturaDTO();
                    procesoFactura.setEnabled(true);
                    procesoFactura.setMaquina(maquina);
                    procesoFactura.setOperaciones(comboTarificacion);
                    tarificacion.add(procesoFactura);
                }

                if (servRating == 0) {
                    procesoFactura = new ProcesoFacturaDTO();
                    procesoFactura.setEnabled(false);
                    procesoFactura.setOperaciones(Arrays.asList(new SelectItem(AccionesSistemaProcesos.TARIFICACION.ARRANCAR_PROCESO.getValue(),
                            UtilsMessagesEnum.instance.getMessage(AccionesSistemaProcesos.TARIFICACION.ARRANCAR_PROCESO.getKeyMessage()))));
                    tarificacion.add(procesoFactura);
                }

                procesoFactura = new ProcesoFacturaDTO();
                procesoFactura.setOperaciones(comboCobros);
                cobros = Arrays.asList(procesoFactura);
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void accionFacturacion(ActionEvent evt) {
        ProcesoFacturaDTO dto = (ProcesoFacturaDTO) evt.getComponent().getAttributes().get(ATRIBUTO_ELE);

        if (!StringUtils.isBlank(dto.getValor())) {
            AccionesSistemaProcesos.FACTURACION operacion = AccionesSistemaProcesos.FACTURACION.inverse(dto.getValor());

            try {
                if (operacion != null) {
                    switch (operacion) {
                        case ARRANCAR_PROCESO:
                            sshBusiness.ejecutarComando(FinalParamGSEnum.BI_STARTSERVER);
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                            break;
                        case PARAR_PROCESO:
                            if (!StringUtils.isBlank(dto.getPid())) {
                                sshBusiness.ejecutarComando(FinalParamGSEnum.BI_STOPSERVER, dto.getPid());
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                            } else {
                                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL)));
                            }
                            break;
                        case PROCESO_CLIENTE:
                            lanzador.abrir();
                            break;
                        case PASO_A_CONTABILIDAD:
                            pasoContabilidadClienteBean.abrir(new CallBackAction() {
                                @Override
                                public void action() {
                                    pasoAContabilidad(true);
                                }
                            });
                            break;
                        case MOSTRAR_FICHEROS_CONTABLES:
                            mostrarFicherosContableBean.abrir(directorioPasoContableFacturacion);
                            break;
                        case MOSTRAR_LOG_MAIL:
                            mostrarLogMailBean.abrir();
                            break;
                        case ELIMINAR_SIMULACIONES:
                            eliminarSimulaciones();
                            break;
                        case MOSTRAR_IMPRESIONES:
                            mostrarProcesoImpresionFacturasBean.abrir();
                            break;
                        case DESHACER_FACTURACION:
                            deshacerAcciones.abrirPopup(FACTURACION.DESHACER_FACTURACION, null);
                            break;
                    }
                } else {
                    if (StringUtils.contains(dto.getValor(), FinalParamGSEnum.BI_START_PROCESS.name())) {
                        sshBusiness.ejecutarComando(dto.getValor());
                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                    } else {
                        // Por defecto generar impresion
                        ParamGSDTO param = paramGSBusiness.obtenerParametro(dto.getValor());
                        if (param != null && !StringUtils.isBlank(param.getValor())) {
                            if (param.getTipo().equals(TipoGSEnum.MARCA_ESPECIAL)) {
                                genImpresionBean.abrir(new CallBackAction() {

                                    @Override
                                    public void action() {
                                        lanzarGenImpresionMail();
                                    }
                                }, param.getValor());
                            } else {
                                genImpresionBean.abrir(new CallBackAction() {
                                    @Override
                                    public void action() {
                                        lanzarGenImpresion();
                                    }
                                }, param.getValor());
                            }
                        }
                    }
                }
            } catch (Exception e) {
                setFacesMessageManagerException(e, logger);
            }
        }
    }

    private void eliminarSimulaciones() {
        try {
            int total = this.facturaSimulacionBIBusiness.borrarTodasSimulaciones();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_SISTEMA_ELIMINAR_SIMULACION_INFO, String.valueOf(total))));
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    private void lanzarGenImpresionMail() {
        String urlServiciosExternos = "/gossresources/FacadeServlet?GetConn=jdbc.a";
        Map<String, Object> map = FacesContext.getCurrentInstance().getExternalContext().getApplicationMap();

        List<FacturaBIDTO> list = null;

        if (!Boolean.TRUE.equals(map.get(ProcesoImpresionFactura.FLAG_PROCESO_ARRANCADO))) {
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
                if (param != null) {
                    urlServiciosExternos = param.getValor();
                    if (StringUtils.isBlank(urlServiciosExternos)) {
                        urlServiciosExternos = "https://localhost:8083/gossresources/FacadeServlet?GetConn=jdbc.a";
                    }
                }

                JdbcTemplate jdbcTemplate = new JdbcTemplate(dsManager.getDataSource());

                if (genImpresionBean.isEnvioPorFormaPago()) {
                    list = jdbcTemplate.query(//
                            genImpresionBean.getPic().getQuery(), //
                            new String[] { String.valueOf(genImpresionBean.getCodPeriodo()), String.valueOf(genImpresionBean.getCodImpresion()),
                                    String.valueOf(genImpresionBean.getCodFormaPago()) }, //
                            new int[] { Types.VARCHAR, Types.VARCHAR, Types.VARCHAR }, //
                            new RowMapper<FacturaBIDTO>() {
                                @Override
                                public FacturaBIDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                                    FacturaBIDTO f = new FacturaBIDTO();

                                    try {
                                        f.setFecEmision(rs.getDate(COLUMN_FEC_EMISION));
                                    } catch (SQLException e) {
                                        throw new SQLException(String.format(MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML, COLUMN_FEC_EMISION), e);
                                    }

                                    try {
                                        f.setId(rs.getLong(COLUMN_NUM_FACTINTERNO));
                                    } catch (SQLException e) {
                                        throw new SQLException(String.format(MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML, COLUMN_NUM_FACTINTERNO), e);
                                    }

                                    try {
                                        f.setMail(rs.getString(COLUMN_TXT_EMAIL));
                                    } catch (SQLException e) {
                                        throw new SQLException(String.format(MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML, COLUMN_TXT_EMAIL), e);
                                    }

                                    /*
                                     * El campo COD_CLIENTE es necesitario para obtener el locale del cliente, controlamos el error en el caso de no
                                     * existir
                                     */
                                    try {
                                        f.setCodCliente(rs.getLong(COLUMN_COD_CLIENTE));
                                    } catch (Exception e) {
                                        f.setCodCliente(null);
                                    }

                                    try {
                                        f.setNumFactura(rs.getString(COLUMN_NUM_FACTURA));
                                    } catch (Exception e) {
                                        f.setNumFactura(null);
                                    }

                                    return f;
                                }
                            });
                } else {
                    list = jdbcTemplate.query(//
                            genImpresionBean.getPic().getQuery(),
                            new String[] { String.valueOf(genImpresionBean.getCodPeriodo()), String.valueOf(genImpresionBean.getCodImpresion()) }, //
                            new int[] { Types.VARCHAR, Types.VARCHAR }, //
                            new RowMapper<FacturaBIDTO>() {
                                @Override
                                public FacturaBIDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                                    FacturaBIDTO f = new FacturaBIDTO();

                                    try {
                                        f.setFecEmision(rs.getDate(COLUMN_FEC_EMISION));
                                    } catch (SQLException e) {
                                        throw new SQLException(String.format(MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML, COLUMN_FEC_EMISION), e);
                                    }

                                    try {
                                        f.setId(rs.getLong(COLUMN_NUM_FACTINTERNO));
                                    } catch (SQLException e) {
                                        throw new SQLException(String.format(MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML, COLUMN_NUM_FACTINTERNO), e);
                                    }

                                    try {
                                        f.setMail(rs.getString(COLUMN_TXT_EMAIL));
                                    } catch (SQLException e) {
                                        throw new SQLException(String.format(MESSAGE_FALTA_COLUMNA_S_EN_CONSULTA_XML, COLUMN_TXT_EMAIL), e);
                                    }

                                    /*
                                     * El campo COD_CLIENTE es necesitario para obtener el locale del cliente, controlamos el error en el caso de no
                                     * existir
                                     */
                                    try {
                                        f.setCodCliente(rs.getLong(COLUMN_COD_CLIENTE));
                                    } catch (Exception e) {
                                        f.setCodCliente(null);
                                    }

                                    try {
                                        f.setNumFactura(rs.getString(COLUMN_NUM_FACTURA));
                                    } catch (Exception e) {
                                        f.setNumFactura(null);
                                    }

                                    return f;
                                }
                            });
                }

                Properties javaMailProperties = null;
                Map<String, String> mapConfig = new HashMap<>();
                if (this.genImpresionBean.getPic().getControl() != null && !this.genImpresionBean.getPic().getControl().isEmpty()) {
                    for (FieldItemDTO i : this.genImpresionBean.getPic().getControl()) {
                        if (StringUtils.startsWith(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES)) {
                            if (javaMailProperties == null) {
                                javaMailProperties = new Properties();
                            }
                            javaMailProperties.put(
                                    StringUtils.replace(i.getName(), ProcesoImpresionConfig.TOKEN_JAVA_MAIL_PROPERTIES, StringUtils.EMPTY),
                                    i.getValue());
                        } else {
                            mapConfig.put(i.getName(), i.getValue());
                        }

                    }
                }

                if (!mapConfig.containsKey(Constantes.Mail.Config.Facturas.ORIGEN_PETICION)) {
                    mapConfig.put(Constantes.Mail.Config.Facturas.ORIGEN_PETICION,
                            Integer.toString(OrigenPeticionEnum.ENVIO_FACTURA_MASIVO.getValor()));
                }

                ProcesoImpresionFactura proceso = new ProcesoImpresionFactura(mapConfig, javaMailProperties, genImpresionBean.getEmail(),
                        genImpresionBean.getFichero(), urlServiciosExternos, map, list, true);

                proceso.start();

                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IMPRESION_PROCESO_LANZADO)));

                this.genImpresionBean.cerrar();

            } catch (Exception e) {
                setFacesMessageManagerException(e, logger);
            }
        } else {
            // Hay un proceso de envio de impresion de factura por mail en ejecución, no puede lanzar otro hasta que finalice.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IMPRESION_PROCESO_EN_EJECUCION)));
        }
    }

    private void lanzarGenImpresion() {
        try {
            StringBuilder url = new StringBuilder(GosSystemEnum.instance.value(GosSystemEnum.SERVICIOS_EXTERNOS));
            ParamGSDTO param = null;

            if (!StringUtils.isBlank(genImpresionBean.getFichero())) {

                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    url = new StringBuilder(param.getValor());
                }

                // indicamos la operacion a realizar
                url.append("&" + Constantes.DemonioImpresionParam.INIC_GEN_IMPRESION + "=" + genImpresionBean.getUrlFile());

                if (genImpresionBean.getCodImpresion() != null) {
                    url.append("&" + Constantes.DemonioImpresionParam.TIPO_IMPRESION + "=" + genImpresionBean.getCodImpresion());
                }

                if (genImpresionBean.getCodPeriodo() != null) {
                    url.append("&" + Constantes.DemonioImpresionParam.COD_PERIODO + "=" + genImpresionBean.getCodPeriodo());
                }

                if (!StringUtils.isBlank(genImpresionBean.getFichero())) {
                    url.append("&" + Constantes.DemonioImpresionParam.T_FICHERO + "="
                            + URLEncoder.encode(genImpresionBean.getFichero(), StandardCharsets.UTF_8));
                }

                if (!StringUtils.isBlank(genImpresionBean.getEmail())) {
                    url.append("&" + Constantes.DemonioImpresionParam.T_EMAIL + "="
                            + URLEncoder.encode(genImpresionBean.getEmail(), StandardCharsets.UTF_8));
                }

                if (genImpresionBean.getCodFormaPago() != null) {
                    url.append("&" + Constantes.DemonioImpresionParam.COD_FORMA_PAGO + "=" + genImpresionBean.getCodFormaPago());
                }

                if (genImpresionBean.getList() != null && !genImpresionBean.getList().isEmpty()) {
                    for (FieldItemDTO item : genImpresionBean.getList()) {
                        if (StringUtils.isNotBlank(item.getValue())) {
                            url.append("&" + Constantes.DemonioImpresionParam.EXTRA_PARAM_PREFIX + item.getId() + "="
                                    + URLEncoder.encode(item.getValue(), StandardCharsets.UTF_8));
                            url.append("&" + Constantes.DemonioImpresionParam.EXTRA_PARAM_TYPE_PREFIX + item.getId() + "=String");
                        }
                    }
                }

                HTTPUtils.client.send(Method.POST, null, url.toString(), null, null);

                this.genImpresionBean.cerrar();

                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_LLAMA_DEM)));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_IMPRESION_FILE_NAME)));
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void accionTarificacion(ActionEvent evt) {
        ProcesoFacturaDTO dto = (ProcesoFacturaDTO) evt.getComponent().getAttributes().get(ATRIBUTO_ELE);

        if (!StringUtils.isBlank(dto.getValor())) {
            AccionesSistemaProcesos.TARIFICACION operacion = AccionesSistemaProcesos.TARIFICACION.inverse(dto.getValor());
            try {
                if (operacion != null) {
                    switch (operacion) {
                        case ARRANCAR_PROCESO:
                            sshBusiness.ejecutarComando(FinalParamGSEnum.RA_STARTSERVER);
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                            break;

                        case PARAR_PROCESO:
                            sshBusiness.ejecutarComando(FinalParamGSEnum.RA_STOPSERVER);
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                            break;

                        case ARRANCAR_CLIENTE_RA_TARIF:
                            // inica la tasación de forma manual, en la mayoría de los clientes
                            clienteRatingTarifBean.abrir(new CallBackAction() {
                                @Override
                                public void action() {
                                    try {
                                        sshBusiness.ejecutarComando(FinalParamGSEnum.RA_STARTCLIENTE);
                                        FacesContext.getCurrentInstance().addMessage(null,
                                                new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                                        clienteRatingTarifBean.cerrar();
                                    } catch (Exception e) {
                                        setFacesMessageManagerException(e, logger);
                                    }
                                }
                            });
                            break;

                        case ARRANCAR_CLIENTE_RA_ANOMALIA:
                            recuperadorAnomaliasBean.abrir();
                            break;
                    }
                }
            } catch (Exception e) {
                setFacesMessageManagerException(e, logger);
            }
        }
    }

    public void accionCobros(ActionEvent evt) {
        ProcesoFacturaDTO dto = (ProcesoFacturaDTO) evt.getComponent().getAttributes().get(ATRIBUTO_ELE);
        actionCobros = null;

        if (!StringUtils.isBlank(dto.getValor())) {
            AccionesSistemaProcesos.COBROS operacion = AccionesSistemaProcesos.COBROS.inverse((dto.getValor()));

            if (operacion != null) {
                switch (operacion) {
                    case PASO_A_COBRO:
                        pasoCobrosBean.abrir();
                        break;
                    case GENERAR_CSB:
                        generarCSBBean.abrir(new CallBackAction() {
                            @Override
                            public void action() {
                                accionCSB();
                            }
                        });
                        break;
                    case GENERAR_CSB_EXTRAORDINARIO:
                        actionCobros = new StringBuilder(StaticRed.GENERAR_REMESA_EXTRA).append(StaticRed.JSF_STATIC_REDIRECT).toString();
                        break;
                    case RECEPCION_CSB:
                        actionCobros = new StringBuilder(StaticRed.RECEPCION_CSB).append(StaticRed.JSF_STATIC_REDIRECT).toString();
                        break;
                    case MOSTRAR_CSB:
                        mostrarCSBN19Bean.abrir();
                        break;
                    case PASO_A_CONTABILIDAD:
                        pasoContabilidadClienteBean.abrir(new CallBackAction() {
                            @Override
                            public void action() {
                                pasoAContabilidad(false);
                            }
                        });
                        break;
                    case MOSTRAR_FICHEROS_CONTABLES:
                        mostrarFicherosContableBean.abrir(directorioPasoContableCobros);
                        break;
                    case DESHACER_REMESA:
                        deshacerAcciones.abrirPopup(null, COBROS.DESHACER_REMESA);
                        break;
                    case DESHACER_PASO_A_COBROS:
                        deshacerAcciones.abrirPopup(null, COBROS.DESHACER_PASO_A_COBROS);
                        break;
                    case CARGOS_EN_TARJETA:
                        actionCobros = new StringBuilder(StaticRed.CARGOS_EN_TARJETAS).append(StaticRed.JSF_STATIC_REDIRECT).toString();
                        break;
                    case ENVIAR_FACTURAS_ELECTRONICAS:
                        actionCobros = new StringBuilder(StaticRed.ENVIAR_FACTURAS_ELECTRONICAS).append(StaticRed.JSF_STATIC_REDIRECT).toString();
                        break;
                }
            }
        }
    }

    private void accionCSB() {
        SimpleDateFormat sdf = new SimpleDateFormat("ddMMyy");
        List<String> listado = new ArrayList<>();

        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_SIM) && !GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19)) {
            generarCSBBean.setSimulacion(true);
        }

        if (generarCSBBean.getFormaPago() != null && formaPagoSTRIPE != null && generarCSBBean.getFormaPago() == formaPagoSTRIPE.intValue()) {
            genDebitoStripeBusiness.init();

            genDebitoStripeBusiness.setSimular(generarCSBBean.getSimulacion());
            genDebitoStripeBusiness.setNombreFichero(generarCSBBean.getFichero());
            genDebitoStripeBusiness.setIdFormaPago(generarCSBBean.getFormaPago());
            genDebitoStripeBusiness.setRemesaExpress(Boolean.FALSE);
            genDebitoStripeBusiness.setCorreoNotificacion(generarCSBBean.getCorreoNotificacion());

            GosUser go = JSFUtils.instance.getUser();
            if (go != null)
                genDebitoStripeBusiness.setUsername(go.getSessionProfile().name() + go.getUsername());

            new Thread(new Runnable() {

                @Override
                public void run() {
                    try {
                        genDebitoStripeBusiness.doRemesa();
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                    }
                }
            }).start();

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_LLAMA_DEM)));

        } else {
            if (Boolean.TRUE.equals(generarCSBBean.getJavaDebito())) {

                genDebitoBusiness.init();
                genDebitoBusiness.setSimular(generarCSBBean.getSimulacion());
                genDebitoBusiness.setNombreFichero(generarCSBBean.getFichero());
                genDebitoBusiness.setFechaCobro(generarCSBBean.getFecha());
                genDebitoBusiness.setIdFormaPago(generarCSBBean.getFormaPago());
                genDebitoBusiness.setFormaCobro(generarCSBBean.getFormaPagoDestino());
                genDebitoBusiness.setRemesaExpress(Boolean.FALSE);
                genDebitoBusiness.setCorreoNotificacion(generarCSBBean.getCorreoNotificacion());

                GosUser go = JSFUtils.instance.getUser();
                if (go != null)
                    genDebitoBusiness.setUsername(go.getSessionProfile().name() + go.getUsername());

                try {
                    genDebitoBusiness.doRemesa();
                } catch (Exception e) {
                    setFacesMessageManagerException(e, logger);
                }
            } else {

                if (!StringUtils.isBlank(generarCSBBean.getFichero())) {
                    listado.add(" -f " + generarCSBBean.getFichero());
                }

                if (generarCSBBean.getFecha() != null) {
                    listado.add(" -d " + sdf.format(generarCSBBean.getFecha()));
                }

                if (generarCSBBean.getFormaPago() != null) {
                    listado.add(" -r " + generarCSBBean.getFormaPago().longValue());
                }

                if (generarCSBBean.getFormaPagoDestino() != null) {
                    listado.add(" -e " + generarCSBBean.getFormaPagoDestino().longValue());
                }

                if (Boolean.TRUE.equals(generarCSBBean.getSimulacion())) {
                    listado.add(" -g 1");
                }

                try {
                    sshBusiness.ejecutarComando(FinalParamGSEnum.CO_GENDEBITOLANZADOR, listado.toArray(new String[] {}));
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                } catch (Exception e) {
                    setFacesMessageManagerException(e, logger);
                }
            }
        }

        generarCSBBean.leerFicheros();
    }

    private void pasoAContabilidad(boolean facturacion) {
        try {
            if (gosResourcesConn.pasoAContabilidad( //
                    pasoContabilidadClienteBean.getMail(), //
                    pasoContabilidadClienteBean.getCliente(), //
                    pasoContabilidadClienteBean.getClienteDesde(), //
                    pasoContabilidadClienteBean.getClienteHasta(), //
                    pasoContabilidadClienteBean.getCodPeriodo(), //
                    pasoContabilidadClienteBean.getFichero(), //
                    null, //
                    facturacion, //
                    pasoContabilidadClienteBean.isSimulacion() //
            )) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_PROC_CONTABLE)));
                this.getPasoContabilidadClienteBean().cerrar();
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_PROC_CONTABLE_ERROR)));
            }
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public String doAction() {
        return null;
    }

    public String doActionCobros() {
        return actionCobros;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public List<ProcesoFacturaDTO> getFacturas() {
        return facturas;
    }

    public void setFacturas(List<ProcesoFacturaDTO> facturas) {
        this.facturas = facturas;
    }

    public List<ProcesoFacturaDTO> getTarificacion() {
        return tarificacion;
    }

    public void setTarificacion(List<ProcesoFacturaDTO> tarificacion) {
        this.tarificacion = tarificacion;
    }

    public List<ProcesoFacturaDTO> getCobros() {
        return cobros;
    }

    public void setCobros(List<ProcesoFacturaDTO> cobros) {
        this.cobros = cobros;
    }

    public LanzadorFacturaClienteBean getLanzador() {
        return lanzador;
    }

    public void setLanzador(LanzadorFacturaClienteBean lanzador) {
        this.lanzador = lanzador;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    public PasoContabilidadClienteBean getPasoContabilidadClienteBean() {
        return pasoContabilidadClienteBean;
    }

    public void setPasoContabilidadClienteBean(PasoContabilidadClienteBean pasoContabilidadClienteBean) {
        this.pasoContabilidadClienteBean = pasoContabilidadClienteBean;
    }

    public GenImpresionBean getGenImpresionBean() {
        return genImpresionBean;
    }

    public void setGenImpresionBean(GenImpresionBean genImpresionBean) {
        this.genImpresionBean = genImpresionBean;
    }

    public ClienteRatingTarifBean getClienteRatingTarifBean() {
        return clienteRatingTarifBean;
    }

    public void setClienteRatingTarifBean(ClienteRatingTarifBean clienteRatingTarifBean) {
        this.clienteRatingTarifBean = clienteRatingTarifBean;
    }

    public RecuperadorAnomaliasBean getRecuperadorAnomaliasBean() {
        return recuperadorAnomaliasBean;
    }

    public void setRecuperadorAnomaliasBean(RecuperadorAnomaliasBean recuperadorAnomaliasBean) {
        this.recuperadorAnomaliasBean = recuperadorAnomaliasBean;
    }

    public PasoCobrosBean getPasoCobrosBean() {
        return pasoCobrosBean;
    }

    public void setPasoCobrosBean(PasoCobrosBean pasoCobrosBean) {
        this.pasoCobrosBean = pasoCobrosBean;
    }

    public GenerarCSBBean getGenerarCSBBean() {
        return generarCSBBean;
    }

    public void setGenerarCSBBean(GenerarCSBBean generarCSBBean) {
        this.generarCSBBean = generarCSBBean;
    }

    public void setFacturaSimulacionBIBusiness(IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness) {
        this.facturaSimulacionBIBusiness = facturaSimulacionBIBusiness;
    }

    public MostrarCSBN19Bean getMostrarCSBN19Bean() {
        return mostrarCSBN19Bean;
    }

    public void setMostrarCSBN19Bean(MostrarCSBN19Bean mostrarCSBN19Bean) {
        this.mostrarCSBN19Bean = mostrarCSBN19Bean;
    }

    public MostrarProcesoImpresionFacturasBean getMostrarProcesoImpresionFacturasBean() {
        return mostrarProcesoImpresionFacturasBean;
    }

    public void setMostrarProcesoImpresionFacturasBean(MostrarProcesoImpresionFacturasBean mostrarProcesoImpresionFacturasBean) {
        this.mostrarProcesoImpresionFacturasBean = mostrarProcesoImpresionFacturasBean;
    }

    public DataSourceTransactionManager getDsManager() {
        return dsManager;
    }

    public void setDsManager(DataSourceTransactionManager dsManager) {
        this.dsManager = dsManager;
    }

    public MostrarFicherosContableBean getMostrarFicherosContableBean() {
        return mostrarFicherosContableBean;
    }

    public void setMostrarFicherosContableBean(MostrarFicherosContableBean mostrarFicherosContableBean) {
        this.mostrarFicherosContableBean = mostrarFicherosContableBean;
    }

    public final DeshacerAcciones getDeshacerAcciones() {
        return deshacerAcciones;
    }

    public final void setDeshacerAcciones(DeshacerAcciones deshacerAcciones) {
        this.deshacerAcciones = deshacerAcciones;
    }

    public void setGenDebitoBusiness(IGenDebitoBusiness genDebitoBusiness) {
        this.genDebitoBusiness = genDebitoBusiness;
    }

    public MostrarLogMailBean getMostrarLogMailBean() {
        return mostrarLogMailBean;
    }

    public void setMostrarLogMailBean(MostrarLogMailBean mostrarLogMailBean) {
        this.mostrarLogMailBean = mostrarLogMailBean;
    }

    public void setGenDebitoStripeBusiness(IGenDebitoBusiness genDebitoStripeBusiness) {
        this.genDebitoStripeBusiness = genDebitoStripeBusiness;
    }

    public GosResourcesConn getGosResourcesConn() {
        return gosResourcesConn;
    }

    public void setGosResourcesConn(GosResourcesConn gosResourcesConn) {
        this.gosResourcesConn = gosResourcesConn;
    }

}
