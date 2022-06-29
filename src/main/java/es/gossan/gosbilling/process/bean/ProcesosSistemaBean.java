package es.gossan.gosbilling.process.bean;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ComponentSystemEvent;
import javax.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;
import org.apache.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.bean.CallBackAction;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.impresion.OrigenPeticionEnum;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.process.bean.AccionesSistemaProcesos.COBROS;
import es.gossan.gosbilling.process.bean.AccionesSistemaProcesos.FACTURACION;
import es.gossan.gosbilling.process.dto.ProcesoFacturaDTO;
import es.gossan.gosbilling.sepa.business.IGenDebitoBusiness;
import es.gossan.gosbilling.simulacion.facturas.bi.business.IFacturaSimulacionBIBusiness;
import es.gossan.gosbilling.ssh.business.ISSHBusiness;

public class ProcesosSistemaBean extends BasicBean {

    private static final String ATRIBUTO_ELE = "ele";
    public static final String PROCESO_TASACCION = "/raServ";
    public static final String PROCESO_BILLING = "/cachem";
    /**
     * serial uid
     */
    private static final long serialVersionUID = -1961744707769138353L;
    private static final Logger logger = Logger.getLogger(ProcesosSistemaBean.class);

    // NEGOCIO
    private IParamGSBusiness paramGSBusiness;
    private ISSHBusiness sshBusiness;

    // Lanzador de procesos
    private LanzadorFacturaClienteBean lanzador;
    private PasoContabilidadClienteBean pasoContabilidadClienteBean;
    private MostrarFicherosContableBean mostrarFicherosContableBean;
    private GenImpresionBean genImpresionBean;
    private ClienteRatingTarifBean clienteRatingTarifBean;
    private RecuperadorAnomaliasBean recuperadorAnomaliasBean;
    private PasoCobrosBean pasoCobrosBean;
    private GenerarCSBBean generarCSBBean;
    private GenerarCSBExtraordinarioBean generarCSBExtraordinarioBean;
    private IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness;
    private MostrarCSBN19Bean mostrarCSBN19Bean;
    private MostrarLogMailBean mostrarLogMailBean;
    private MostrarProcesoImpresionFacturasBean mostrarProcesoImpresionFacturasBean;
    private DataSourceTransactionManager dsManager;
    private DeshacerAcciones deshacerAcciones;
    private IGenDebitoBusiness genDebitoBusiness;
    private IGenDebitoBusiness genDebitoStripeBusiness;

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
        initPage = false;
        sshBusiness.setCba(new CallBackAction() {
            @Override
            public void action() {
                ProcesosSistemaBean.this.actualizarAcciones();
            }
        });

        ParamGSDTO param;
        try {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.BI_DIR_CONTABLE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                directorioPasoContableFacturacion = param.getValor();
            }
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_DIR_CONTABLE);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                directorioPasoContableCobros = param.getValor();
            }
            param = null;

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CO_STRIPE_FORMA_PAGO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                try {
                    formaPagoSTRIPE = Integer.parseInt(param.getValor());
                } catch (Exception ex) {
                    formaPagoSTRIPE = null;
                    logger.error(ex.getMessage(), ex);
                }
            }

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
        }

    }

    /**
     * Inicializa las acciones en funcion de los procesos en ejecución, comprueba el estado de cada proceso.
     * 
     * @throws BusinessException
     *             Error de negocio en la consulta de parametros.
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
        int error = 0; // todo lo que sea distinto de 0 es un error.
        SelectItem selectItem = null; // variable auxiliar para procesar los parametros de gestion impresion
        List<SelectItem> gestionImpresion = new ArrayList<SelectItem>(); // gestion impresion
        List<SelectItem> procesosExtra = new ArrayList<SelectItem>(); // procesos extra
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
            comboFacturas = new ArrayList<SelectItem>();
            permisos = false;
            for (AccionesSistemaProcesos.FACTURACION item : AccionesSistemaProcesos.FACTURACION.values()) {

                switch (item) {
                    case ARRANCAR_PROCESO:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION);
                        break;
                    case PARAR_PROCESO:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PPROC_FACTURACION);
                        break;
                    case PASO_A_CONTABILIDAD:
                    case MOSTRAR_FICHEROS_CONTABLES:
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
            selectItem = null; // liberamos la referencia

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
            selectItem = null;

            // tarificacion
            comboTarificacion = new ArrayList<SelectItem>();
            for (AccionesSistemaProcesos.TARIFICACION item : AccionesSistemaProcesos.TARIFICACION.values()) {
                comboTarificacion.add(new SelectItem(item.getValue(), UtilsMessagesEnum.instance.getMessage(item.getKeyMessage())));
            }

            // cobros
            comboCobros = new ArrayList<SelectItem>();
            permisos = false;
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
                    case PASO_A_CONTABILIDAD:
                    case MOSTRAR_FICHEROS_CONTABLES:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PASO_CONTABILIDAD)
                                || GosPermisosEnum.tienePermiso(GosPermisosEnum.PASO_CONTABILIDAD_SIM);
                        break;
                    case DESHACER_REMESA:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_DESHACER_REMESA);
                        break;
                    case CARGOS_EN_TARJETA:
                        permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.CARGOS_EN_TARJETA);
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
            try {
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
                                szPid[servBilling] = StringUtils.split(salida, " ")[1]; // salida.substring(8, 14);
                                servBilling++;
                            }
                            if (salida.indexOf(PROCESO_TASACCION) != -1) {
                                // gossan 8419 1 ppid != 1
                                if (!StringUtils.equalsIgnoreCase(StringUtils.trim(StringUtils.substring(salida, 15, 20)), "1")) {
                                    servRating++;
                                }
                            }
                            maquina = salida;
                        }

                        baos.close();
                        breader.close();

                    }

                    ProcesoFacturaDTO procesoFactura = null;
                    facturas = new ArrayList<ProcesoFacturaDTO>();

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
                        procesoFactura.setOperaciones(new ArrayList<SelectItem>());
                        permisos = false;
                        // no asignamos por que sólo se asignan estaso
                        for (AccionesSistemaProcesos.FACTURACION item : Arrays.asList(AccionesSistemaProcesos.FACTURACION.ARRANCAR_PROCESO,
                                AccionesSistemaProcesos.FACTURACION.PROCESO_CLIENTE, AccionesSistemaProcesos.FACTURACION.PASO_A_CONTABILIDAD,
                                AccionesSistemaProcesos.FACTURACION.MOSTRAR_FICHEROS_CONTABLES,
                                AccionesSistemaProcesos.FACTURACION.ELIMINAR_SIMULACIONES, AccionesSistemaProcesos.FACTURACION.MOSTRAR_IMPRESIONES,
                                AccionesSistemaProcesos.FACTURACION.MOSTRAR_LOG_MAIL, AccionesSistemaProcesos.FACTURACION.DESHACER_FACTURACION)) {
                            switch (item) {
                                case ARRANCAR_PROCESO:
                                    permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION);
                                    break;
                                case PROCESO_CLIENTE:
                                    permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE)
                                            || GosPermisosEnum.tienePermiso(GosPermisosEnum.APROC_FACTURACION_CLIENTE_SIM);
                                    break;
                                case PASO_A_CONTABILIDAD:
                                case MOSTRAR_FICHEROS_CONTABLES:
                                    permisos = GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT)
                                            || GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT_SIM);
                                    break;
                                case ELIMINAR_SIMULACIONES:
                                    permisos = true;
                                    break;
                                case MOSTRAR_IMPRESIONES:
                                    param = paramGSBusiness
                                            .obtenerParametro(FinalParamGSEnum.PROCESO_GENERADOR_IMPRESION.getKey() + String.valueOf(0));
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

                        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_GEN_IMPRESION) && gestionImpresion != null
                                && !gestionImpresion.isEmpty()) {
                            procesoFactura.getOperaciones().addAll(gestionImpresion);
                        }
                        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.EJECUCION_COMANDOS) && procesosExtra != null && !procesosExtra.isEmpty()) {
                            procesoFactura.getOperaciones().addAll(procesosExtra);
                        }
                        procesoFactura.setEnabled(false);
                        facturas.add(procesoFactura);

                    } // fini proceso Factura por defecto.
                    gestionImpresion = null; // liberamos la referencia.
                    procesosExtra = null;

                    tarificacion = new ArrayList<ProcesoFacturaDTO>();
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

            } catch (IOException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            }
        } catch (BusinessException e) {
            // Error de sistema
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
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
                    // Añadir logica operaciones genericas.
                    // TODO: cargar todos los parametros ProcesoGeneradordeImpresion N y añadirlos al array con key ProcesoGeneradordeImpresionXMLN
                    try {
                        if (StringUtils.contains(dto.getValor(), FinalParamGSEnum.BI_START_PROCESS.name())) {
                            sshBusiness.ejecutarComando(dto.getValor());
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                        } else {
                            // Por defecto generar impresion
                            ParamGSDTO param = paramGSBusiness.obtenerParametro(dto.getValor());
                            if (param != null && !StringUtils.isBlank(param.getValor())) {
                                switch (param.getTipo()) {
                                    case MARCA_ESPECIAL:
                                        genImpresionBean.abrir(new CallBackAction() {
                                            @Override
                                            public void action() {
                                                lanzarGenImpresionMail();
                                            }
                                        }, param.getValor());
                                        break;
                                    default:
                                        genImpresionBean.abrir(new CallBackAction() {
                                            @Override
                                            public void action() {
                                                lanzarGenImpresion();
                                            }
                                        }, param.getValor());
                                }
                            }
                        }
                    } catch (BusinessException e) {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                    }
                    // TODO: Mensaje- No se ha especificado la acción a ejecutar en el campo Facturación
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            // TODO: Mensaje- No se ha especificado la acción a ejecutar en el campo Facturación
        }
    }

    private void eliminarSimulaciones() {
        try {
            int total = this.facturaSimulacionBIBusiness.borrarTodasSimulaciones();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_PROCESO_SISTEMA_ELIMINAR_SIMULACION_INFO, String.valueOf(total))));
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private void lanzarGenImpresionMail() {
        String urlServiciosExternos = "/gossresources/FacadeServlet?GetConn=jdbc.a";
        Map<String, Object> map = FacesContext.getCurrentInstance().getExternalContext().getApplicationMap();

        List<FacturaBIDTO> list = null;

        if (!Boolean.TRUE.equals((Boolean) map.get(ProcesoImpresionFactura.FLAG_PROCESO_ARRANCADO))) {
            try {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
                if (param != null) {
                    urlServiciosExternos = param.getValor();
                    if (StringUtils.isBlank(urlServiciosExternos)) {
                        urlServiciosExternos = "https://localhost:8083/gossresources/FacadeServlet?GetConn=jdbc.a";
                    }
                }

                list = new ArrayList<FacturaBIDTO>();

                JdbcTemplate jdbcTemplate = new JdbcTemplate(dsManager.getDataSource());

                if (this.genImpresionBean.isEnvioPorFormaPago()) {
                    list = jdbcTemplate.query(
                            this.genImpresionBean.getPic().getQuery(), new String[] { String.valueOf(this.genImpresionBean.getCodPeriodo()),
                                    String.valueOf(genImpresionBean.getCodImpresion()), String.valueOf(this.genImpresionBean.getCodFormaPago()) },
                            new RowMapper<FacturaBIDTO>() {
                                public FacturaBIDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                                    FacturaBIDTO f = new FacturaBIDTO();
                                    f.setFecEmision(rs.getDate("fec_emision"));
                                    f.setId(rs.getLong("NUM_FACTINTERNO"));
                                    f.setMail(rs.getString("TXT_EMAIL"));
                                    /*
                                     * El campo COD_CLIENTE es necesitario para obtener el locale del cliente, controlamos el error en el caso de no
                                     * existir
                                     */
                                    try {
                                        f.setCodCliente(rs.getLong("COD_CLIENTE"));
                                    } catch (Exception e) {
                                        f.setCodCliente(null);
                                    }
                                    return f;
                                }
                            });
                } else {
                    list = jdbcTemplate.query(this.genImpresionBean.getPic().getQuery(), new String[] {
                            String.valueOf(this.genImpresionBean.getCodPeriodo()), String.valueOf(genImpresionBean.getCodImpresion()) },
                            new RowMapper<FacturaBIDTO>() {
                                public FacturaBIDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                                    FacturaBIDTO f = new FacturaBIDTO();
                                    f.setFecEmision(rs.getDate("fec_emision"));
                                    f.setId(rs.getLong("NUM_FACTINTERNO"));
                                    f.setMail(rs.getString("TXT_EMAIL"));
                                    /*
                                     * El campo COD_CLIENTE es necesitario para obtener el locale del cliente, controlamos el error en el caso de no
                                     * existir
                                     */
                                    try {
                                        f.setCodCliente(rs.getLong("COD_CLIENTE"));
                                    } catch (Exception e) {
                                        f.setCodCliente(null);
                                    }

                                    try {
                                        f.setNumFactura(rs.getString("NUM_FACTURA"));
                                    } catch (Exception e) {
                                        f.setNumFactura(null);
                                    }

                                    return f;
                                }
                            });
                }
                Properties javaMailProperties = null;
                Map<String, String> mapConfig = new HashMap<String, String>();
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

                if (!mapConfig.containsKey("origenPeticion")) {
                    mapConfig.put("origenPeticion", Integer.toString(OrigenPeticionEnum.ENVIO_FACTURA_MASIVO.getValor()));
                }

                ProcesoImpresionFactura proceso = new ProcesoImpresionFactura(mapConfig, javaMailProperties, genImpresionBean.getEmail(),
                        genImpresionBean.getFichero(), urlServiciosExternos, map, list, true);

                proceso.start();
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IMPRESION_PROCESO_LANZADO)));
                this.genImpresionBean.cerrar();

            } catch (BusinessException be) {
                logger.error(be.getMessage(), be);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), new BusinessException(ex.getMessage(), ex));
            }
        } else {
            // Hay un proceso de envio de impresion de factura por mail en ejecución, no puede lanzar otro hasta que finalice.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_IMPRESION_PROCESO_EN_EJECUCION)));
        }
    }

    private void lanzarGenImpresion() {
        String urlstring = GosSystemEnum.instance.value(GosSystemEnum.SERVICIOS_EXTERNOS);
        HttpResponse response = null;
        ParamGSDTO param = null;

        if (!StringUtils.isBlank(genImpresionBean.getFichero())) {

            try {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
                if (param != null && !StringUtils.isBlank(param.getValor())) {
                    urlstring = param.getValor();
                }
            } catch (BusinessException e1) {
                logger.error("Parametro error Servicios Externos", e1);
                urlstring = GosSystemEnum.instance.value(GosSystemEnum.SERVICIOS_EXTERNOS);
            }

            try {
                // indicamos la operacion a realizar
                urlstring += "&InicGenImpresion=" + genImpresionBean.getUrlFile();

                // ? method.getParams().setParameter("tipo", "ACCION_PENDIENTE_DEFINIR");

                if (genImpresionBean.getCodImpresion() != null) {
                    urlstring += "&tipoimpresion=" + String.valueOf(genImpresionBean.getCodImpresion());
                }

                if (genImpresionBean.getCodPeriodo() != null) {
                    urlstring += "&CodPeriodo=" + String.valueOf(genImpresionBean.getCodPeriodo());
                }

                if (!StringUtils.isBlank(genImpresionBean.getFichero())) {
                    urlstring += "&tFichero=" + URLEncoder.encode(genImpresionBean.getFichero(), "UTF-8");
                }

                if (!StringUtils.isBlank(genImpresionBean.getEmail())) {
                    urlstring += "&tEmail=" + URLEncoder.encode(genImpresionBean.getEmail(), "UTF-8");
                }

                if (genImpresionBean.getCodFormaPago() != null) {
                    urlstring += "&codFormaPago=" + String.valueOf(genImpresionBean.getCodFormaPago());
                }

                String paramPrefix = "idGOSSAN";
                String paramPrefixTipo = "Tipo";
                if (genImpresionBean.getList() != null && !genImpresionBean.getList().isEmpty()) {
                    for (FieldItemDTO item : genImpresionBean.getList()) {
                        if (StringUtils.isBlank(item.getValue())) {
                            urlstring += "&" + paramPrefix + item.getId() + "=" + URLEncoder.encode(item.getValue(), "UTF-8");
                            urlstring += "&" + paramPrefixTipo + item.getId() + "=String";
                        }
                    }
                }

                // Create a method instance.

                HttpPost method = new HttpPost(urlstring);
                HttpContext context = new BasicHttpContext();
                HttpClient client = null;

                if (StringUtils.startsWithIgnoreCase(urlstring.trim(), "https")) {
                    client = UtilsEnum.instance.createHTTPSSLClient();
                } else {
                    client = new DefaultHttpClient();
                }

                response = client.execute(method, context);
                response.getEntity().getContent();

                this.genImpresionBean.cerrar();
            } catch (ClientProtocolException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));

            } catch (IOException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));

            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }

            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_LLAMA_DEM)));
        } else {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_IMPRESION_IMPRESION_FILE_NAME)));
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
                                    } catch (BusinessException e) {
                                        logger.error(e.getMessage(), e);
                                        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                                StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                                    } catch (RuleException e) {
                                        logger.debug(e.getMessage(), e);
                                        FacesContext.getCurrentInstance().addMessage(null,
                                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                                    }
                                }
                            });
                            break;

                        case ARRANCAR_CLIENTE_RA_ANOMALIA:
                            recuperadorAnomaliasBean.abrir();
                            break;
                        // case ARRANCAR_GEN_ALARMA_PREPAGO:
                        // break;
                    }
                } else {
                    // TODO: Mensaje- No se ha especificado la acción a ejecutar en el campo Tarificación
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        } else {
            // TODO: Mensaje- No se ha especificado la acción a ejecutar en el campo Tarificación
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
                        generarCSBExtraordinarioBean.abrir(new CallBackAction() {
                            @Override
                            public void action() {
                                accionCSBExtra();
                            }
                        });
                        break;
                    case RECEPCION_CSB:

                        actionCobros = new StringBuilder(StaticRed.RECEPCION_CSB).append(StaticRed.JSF_STATIC_REDIRECT).toString();
                        // recepcionCSBBean.abrir();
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
                }
            } else {
                // TODO: Mensaje- No se ha especificado la acción a ejecutar en el campo Cobros
            }
        } else {
            // TODO: Mensaje- No se ha especificado la acción a ejecutar en el campo Cobros
        }
    }

    /**
     * 
     */
    private void accionCSB() {
        SimpleDateFormat sdf = new SimpleDateFormat("ddMMyy");
        List<String> listado = new ArrayList<String>();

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
                    } catch (RuleException re) {
                        FacesContext.getCurrentInstance().addMessage(null,
                                new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
                    } catch (Exception ex) {
                        logger.error(ex.getMessage(), ex);
                        // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        // UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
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

                } catch (RuleException re) {
                    logger.error(re.getMessage(), re);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, re.getMessage()));
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                }
                // new Thread(genDebitoBean).start();
                // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage());
            } else {

                if (!StringUtils.isBlank(generarCSBBean.getFichero())) {
                    listado.add(" -f " + generarCSBBean.getFichero());
                }

                if (generarCSBBean.getFecha() != null) {
                    listado.add(" -d " + sdf.format(generarCSBBean.getFecha()));
                }

                if (generarCSBBean.getFormaPago() != null) {
                    listado.add(" -r " + String.valueOf(generarCSBBean.getFormaPago().longValue()));
                }

                if (generarCSBBean.getFormaPagoDestino() != null) {
                    listado.add(" -e " + String.valueOf(generarCSBBean.getFormaPagoDestino().longValue()));
                }

                if (Boolean.TRUE.equals(generarCSBBean.getSimulacion())) {
                    listado.add(" -g 1");
                }

                try {
                    sshBusiness.ejecutarComando(FinalParamGSEnum.CO_GENDEBITOLANZADOR, listado.toArray(new String[] {}));
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    logger.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                }
                // cada vez que se lanza devuelve dos ficheros uno de resumen y otro con los datos
                // generarCSBBean.cerrar();
            }
        }
        generarCSBBean.leerFicheros();
        // CO_DIR_GENDEBITO a gs_param leer los ficheros.
        // CO_DIR_GENDEBITO=/home/web/GosBilling/CO/gendebito
        // TODO: mostrar el listado de ficheros
    }

    /**
     * 
     */
    private void accionCSBExtra() {

        if (formaPagoSTRIPE != null && generarCSBExtraordinarioBean.getFormaPago() == formaPagoSTRIPE.intValue()) {
            genDebitoStripeBusiness.init();

            genDebitoStripeBusiness.setSimular(generarCSBExtraordinarioBean.getSimulacion());
            genDebitoStripeBusiness.setNombreFichero(generarCSBExtraordinarioBean.getFichero());
            genDebitoStripeBusiness.setIdFormaPago(generarCSBExtraordinarioBean.getFormaPago());
            genDebitoStripeBusiness.setRemesaExpress(Boolean.TRUE);
            genDebitoStripeBusiness.setCorreoNotificacion(generarCSBExtraordinarioBean.getCorreoNotificacion());
            GosUser go = JSFUtils.instance.getUser();
            if (go != null)
                genDebitoStripeBusiness.setUsername(go.getSessionProfile().name() + go.getUsername());
            try {
                genDebitoStripeBusiness.doRemesa();
            } catch (RuleException re) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        } else {

            if (Boolean.TRUE.equals(generarCSBExtraordinarioBean.getJavaDebito())) {
                genDebitoBusiness.init();
                genDebitoBusiness.setSimular(generarCSBExtraordinarioBean.getSimulacion());
                genDebitoBusiness.setNombreFichero(generarCSBExtraordinarioBean.getFichero());
                genDebitoBusiness.setFechaCobro(generarCSBExtraordinarioBean.getFecha());
                genDebitoBusiness.setIdFormaPago(null);
                // genDebitoBean.setIdFormaPago(generarCSBExtraordinarioBean.getFormaPago());
                genDebitoBusiness.setFormaCobro(generarCSBExtraordinarioBean.getFormaPago());
                genDebitoBusiness.setRemesaExpress(Boolean.TRUE);
                genDebitoBusiness.setCorreoNotificacion(generarCSBExtraordinarioBean.getCorreoNotificacion());
                try {
                    genDebitoBusiness.doRemesa();
                } catch (RuleException re) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
                } catch (Exception ex) {
                    logger.error(ex.getMessage());
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                }
                // new Thread(genDebitoBean).start();
                // FacesContext.getCurrentInstance().addMessage(null, new FacesMessage());
            } else {
                List<String> params = new ArrayList<String>();
                SimpleDateFormat sdf = new SimpleDateFormat("ddMMyy");

                if (GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_EXTRA_SIM)
                        && !GosPermisosEnum.tienePermiso(GosPermisosEnum.GENERAR_CSB_N19_EXTRA)) {
                    generarCSBExtraordinarioBean.setSimulacion(true);
                }

                if (!StringUtils.isBlank(generarCSBExtraordinarioBean.getFichero())) {
                    params.add(" -f " + generarCSBExtraordinarioBean.getFichero());
                }

                if (generarCSBExtraordinarioBean.getFecha() != null) {
                    params.add(" -d " + sdf.format(generarCSBExtraordinarioBean.getFecha()));
                }

                if (generarCSBExtraordinarioBean.getFormaPago() != null) {
                    params.add(" -m " + String.valueOf(generarCSBExtraordinarioBean.getFormaPago().longValue()));
                } else {
                    params.add(" -m "); // indica q es una extra ordinaria
                }

                if (Boolean.TRUE.equals(generarCSBExtraordinarioBean.getSimulacion())) {
                    params.add(" -g 1");
                }
                try {
                    sshBusiness.ejecutarComando(FinalParamGSEnum.CO_GENDEBITOLANZADOR, params.toArray(new String[] {}));
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_SUCCESS)));
                } catch (RuleException re) {
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, re.getMessage()));
                } catch (Exception ex) {
                    logger.error(ex.getMessage(), ex);
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                }
            }
        }
        generarCSBExtraordinarioBean.leerFicheros();
    }

    /**
     * lo usamos tanto para el paso a contabilidad de facturación como el de cobros el parametro identificador introduce un parametro que servirá a
     * gosresources para ver cual de los dos tiene que ejecutar si facturación es true añade &GetAccounting=true en otro caso &GetCOAccounting=true
     * 
     * @param identificador
     */
    private void pasoAContabilidad(boolean facturacion) {
        String urlstring = ""; // GosSystemEnum.instance.value(GosSystemEnum.SERVICIOS_EXTERNOS);
        // Create a method instance.
        ParamGSDTO param = null;

        try {

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SERVICIOS_EXTERNOS);
            if (param != null) {
                urlstring = param.getValor();
                if (StringUtils.isBlank(urlstring)) {
                    urlstring = GosSystemEnum.instance.value(GosSystemEnum.SERVICIOS_EXTERNOS);
                }
            }

            if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT_SIM)
                    && !GosPermisosEnum.tienePermiso(GosPermisosEnum.PROC_CONTABILIDAD_FACT)) {
                pasoContabilidadClienteBean.setSimulacion(true);
            }

            if (!StringUtils.isBlank(urlstring)) {
                // indicador de operacion
                if (facturacion) {
                    urlstring += "&GetAccounting=true";
                } else {
                    urlstring += "&GetCOAccounting=true";
                }

                if (!StringUtils.isBlank(pasoContabilidadClienteBean.getMail())) {
                    urlstring += "&MAIL=" + URLEncoder.encode(pasoContabilidadClienteBean.getMail(), "UTF-8");
                }

                if (pasoContabilidadClienteBean.getCliente() != null) {
                    urlstring += "&CODCLIENTE=" + String.valueOf(pasoContabilidadClienteBean.getCliente());
                }
                if (pasoContabilidadClienteBean.getClienteDesde() != null) {
                    urlstring += "&CODCLIENTEDESDE=" + String.valueOf(pasoContabilidadClienteBean.getClienteDesde());
                }
                if (pasoContabilidadClienteBean.getClienteHasta() != null) {
                    urlstring += "&CODCLIENTEHASTA=" + String.valueOf(pasoContabilidadClienteBean.getClienteHasta());
                }
                if (pasoContabilidadClienteBean.getCodPeriodo() != null) {
                    urlstring += "&PERIODO=" + String.valueOf(pasoContabilidadClienteBean.getCodPeriodo());
                }
                if (pasoContabilidadClienteBean.getFichero() != null) {
                    urlstring += "&NAMEFICHERO=" + URLEncoder.encode(pasoContabilidadClienteBean.getFichero(), "UTF-8");
                }
                if (pasoContabilidadClienteBean.isSimulacion()) {
                    urlstring += "&SIMULACION=1";
                }

                HttpPost method = new HttpPost(urlstring);
                HttpContext context = new BasicHttpContext();
                HttpClient client = null;

                if (StringUtils.startsWithIgnoreCase(urlstring.trim(), "https")) {
                    client = UtilsEnum.instance.createHTTPSSLClient();
                } else {
                    client = new DefaultHttpClient();
                }

                HttpResponse response = client.execute(method, context);
                logger.info(response.getEntity().getContent());

                if (response.getStatusLine() == null || response.getStatusLine().getStatusCode() != 200) {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GEN_PROC_CONTABLE)));
                    this.getPasoContabilidadClienteBean().cerrar();
                }
            } else {
                logger.error("Parametro nulo!!");
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));

            }

        } catch (BusinessException be) {
            logger.error(be.getMessage(), be);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(be.getMessage())));
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));

        }
    }

    /**
     * acciones
     * 
     * @return
     */
    public String doAction() {
        return null;
    }

    public String doActionCobros() {
        return actionCobros;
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
     * @return the facturas
     */
    public List<ProcesoFacturaDTO> getFacturas() {
        return facturas;
    }

    /**
     * @param facturas
     *            the facturas to set
     */
    public void setFacturas(List<ProcesoFacturaDTO> facturas) {
        this.facturas = facturas;
    }

    /**
     * @return the tarificacion
     */
    public List<ProcesoFacturaDTO> getTarificacion() {
        return tarificacion;
    }

    /**
     * @param tarificacion
     *            the tarificacion to set
     */
    public void setTarificacion(List<ProcesoFacturaDTO> tarificacion) {
        this.tarificacion = tarificacion;
    }

    /**
     * @return the cobros
     */
    public List<ProcesoFacturaDTO> getCobros() {
        return cobros;
    }

    /**
     * @param cobros
     *            the cobros to set
     */
    public void setCobros(List<ProcesoFacturaDTO> cobros) {
        this.cobros = cobros;
    }

    /**
     * @return the lanzador
     */
    public LanzadorFacturaClienteBean getLanzador() {
        return lanzador;
    }

    /**
     * @param lanzador
     *            the lanzador to set
     */
    public void setLanzador(LanzadorFacturaClienteBean lanzador) {
        this.lanzador = lanzador;
    }

    public ISSHBusiness getSshBusiness() {
        return sshBusiness;
    }

    public void setSshBusiness(ISSHBusiness sshBusiness) {
        this.sshBusiness = sshBusiness;
    }

    /**
     * @return the pasoContabilidadClienteBean
     */
    public PasoContabilidadClienteBean getPasoContabilidadClienteBean() {
        return pasoContabilidadClienteBean;
    }

    /**
     * @param pasoContabilidadClienteBean
     *            the pasoContabilidadClienteBean to set
     */
    public void setPasoContabilidadClienteBean(PasoContabilidadClienteBean pasoContabilidadClienteBean) {
        this.pasoContabilidadClienteBean = pasoContabilidadClienteBean;
    }

    /**
     * @return the genImpresionBean
     */
    public GenImpresionBean getGenImpresionBean() {
        return genImpresionBean;
    }

    /**
     * @param genImpresionBean
     *            the genImpresionBean to set
     */
    public void setGenImpresionBean(GenImpresionBean genImpresionBean) {
        this.genImpresionBean = genImpresionBean;
    }

    /**
     * @return the clienteRatingTarifBean
     */
    public ClienteRatingTarifBean getClienteRatingTarifBean() {
        return clienteRatingTarifBean;
    }

    /**
     * @param clienteRatingTarifBean
     *            the clienteRatingTarifBean to set
     */
    public void setClienteRatingTarifBean(ClienteRatingTarifBean clienteRatingTarifBean) {
        this.clienteRatingTarifBean = clienteRatingTarifBean;
    }

    /**
     * @return the recuperadorAnomaliasBean
     */
    public RecuperadorAnomaliasBean getRecuperadorAnomaliasBean() {
        return recuperadorAnomaliasBean;
    }

    /**
     * @param recuperadorAnomaliasBean
     *            the recuperadorAnomaliasBean to set
     */
    public void setRecuperadorAnomaliasBean(RecuperadorAnomaliasBean recuperadorAnomaliasBean) {
        this.recuperadorAnomaliasBean = recuperadorAnomaliasBean;
    }

    /**
     * @return the pasoCobrosBean
     */
    public PasoCobrosBean getPasoCobrosBean() {
        return pasoCobrosBean;
    }

    /**
     * @param pasoCobrosBean
     *            the pasoCobrosBean to set
     */
    public void setPasoCobrosBean(PasoCobrosBean pasoCobrosBean) {
        this.pasoCobrosBean = pasoCobrosBean;
    }

    /**
     * @return the generarCSBBean
     */
    public GenerarCSBBean getGenerarCSBBean() {
        return generarCSBBean;
    }

    /**
     * @param generarCSBBean
     *            the generarCSBBean to set
     */
    public void setGenerarCSBBean(GenerarCSBBean generarCSBBean) {
        this.generarCSBBean = generarCSBBean;
    }

    /**
     * @return the generarCSBExtraordinarioBean
     */
    public GenerarCSBExtraordinarioBean getGenerarCSBExtraordinarioBean() {
        return generarCSBExtraordinarioBean;
    }

    /**
     * @param generarCSBExtraordinarioBean
     *            the generarCSBExtraordinarioBean to set
     */
    public void setGenerarCSBExtraordinarioBean(GenerarCSBExtraordinarioBean generarCSBExtraordinarioBean) {
        this.generarCSBExtraordinarioBean = generarCSBExtraordinarioBean;
    }

    /**
     * @return the facturaSimulacionBIBusiness
     */
    public IFacturaSimulacionBIBusiness getFacturaSimulacionBIBusiness() {
        return facturaSimulacionBIBusiness;
    }

    /**
     * @param facturaSimulacionBIBusiness
     *            the facturaSimulacionBIBusiness to set
     */
    public void setFacturaSimulacionBIBusiness(IFacturaSimulacionBIBusiness facturaSimulacionBIBusiness) {
        this.facturaSimulacionBIBusiness = facturaSimulacionBIBusiness;
    }

    /**
     * @return the mostrarCSBN19Bean
     */
    public MostrarCSBN19Bean getMostrarCSBN19Bean() {
        return mostrarCSBN19Bean;
    }

    /**
     * @param mostrarCSBN19Bean
     *            the mostrarCSBN19Bean to set
     */
    public void setMostrarCSBN19Bean(MostrarCSBN19Bean mostrarCSBN19Bean) {
        this.mostrarCSBN19Bean = mostrarCSBN19Bean;
    }

    /**
     * @return the mostrarProcesoImpresionFacturasBean
     */
    public MostrarProcesoImpresionFacturasBean getMostrarProcesoImpresionFacturasBean() {
        return mostrarProcesoImpresionFacturasBean;
    }

    /**
     * @param mostrarProcesoImpresionFacturasBean
     *            the mostrarProcesoImpresionFacturasBean to set
     */
    public void setMostrarProcesoImpresionFacturasBean(MostrarProcesoImpresionFacturasBean mostrarProcesoImpresionFacturasBean) {
        this.mostrarProcesoImpresionFacturasBean = mostrarProcesoImpresionFacturasBean;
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
     * @return the mostrarFicherosContableBean
     */
    public MostrarFicherosContableBean getMostrarFicherosContableBean() {
        return mostrarFicherosContableBean;
    }

    /**
     * @param mostrarFicherosContableBean
     *            the mostrarFicherosContableBean to set
     */
    public void setMostrarFicherosContableBean(MostrarFicherosContableBean mostrarFicherosContableBean) {
        this.mostrarFicherosContableBean = mostrarFicherosContableBean;
    }

    /**
     * @return the deshacerAcciones
     */
    public final DeshacerAcciones getDeshacerAcciones() {
        return deshacerAcciones;
    }

    /**
     * @param deshacerAcciones
     *            the deshacerAcciones to set
     */
    public final void setDeshacerAcciones(DeshacerAcciones deshacerAcciones) {
        this.deshacerAcciones = deshacerAcciones;
    }

    public IGenDebitoBusiness getGenDebitoBusiness() {
        return genDebitoBusiness;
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

    public IGenDebitoBusiness getGenDebitoStripeBusiness() {
        return genDebitoStripeBusiness;
    }

    public void setGenDebitoStripeBusiness(IGenDebitoBusiness genDebitoStripeBusiness) {
        this.genDebitoStripeBusiness = genDebitoStripeBusiness;
    }

}
