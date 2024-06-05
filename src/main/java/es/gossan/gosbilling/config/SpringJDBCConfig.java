package es.gossan.gosbilling.config;

import javax.sql.DataSource;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.web.context.ContextLoader;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.annotation.SessionScope;

import es.gossan.core.mapper.ConnectionProfileEnum;
import es.gossan.core.utils.Constantes;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoArticuloCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoAtributoCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoConsumoMinimoCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoGolixCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoGolixVoipCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoObsCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadoServicioCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadosCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadosDescTarifCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.PenalizacionAbonadoCCMapper;
import es.gossan.gosbilling.abonado.cc.mapper.PenalizacionCCMapper;
import es.gossan.gosbilling.alarmas.ra.mapper.AlarmasRAMapper;
import es.gossan.gosbilling.alarmas.ra.mapper.ProvisionRAMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVAlmacenCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVArticulosCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVCATArticulosCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVCTOAbonadoCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVCTOCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVCTOModeloCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVCTOTipoInstalacionCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVOrdenListaCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVOrdenesCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVProveedorCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVStocksAtributosCCMapper;
import es.gossan.gosbilling.almacen.cc.mapper.IVStocksCCMapper;
import es.gossan.gosbilling.cajas.co.mapper.ArqueosCOMapper;
import es.gossan.gosbilling.cajas.co.mapper.CabecerasCajaCOMapper;
import es.gossan.gosbilling.cajas.co.mapper.CajasCOMapper;
import es.gossan.gosbilling.cajas.co.mapper.CajasUsuariosCOMapper;
import es.gossan.gosbilling.cajas.co.mapper.ConceptosCajaCOMapper;
import es.gossan.gosbilling.cajas.co.mapper.OperacionesCajaCOMapper;
import es.gossan.gosbilling.callcenter.cl.mapper.AccionAsignacionesCLMapper;
import es.gossan.gosbilling.callcenter.cl.mapper.AccionCLMapper;
import es.gossan.gosbilling.callcenter.cl.mapper.AsistenteAsignacionesCLMapper;
import es.gossan.gosbilling.callcenter.cl.mapper.AsistenteCLMapper;
import es.gossan.gosbilling.callcenter.cl.mapper.BlackListCLMapper;
import es.gossan.gosbilling.callcenter.cl.mapper.PantallaCLMapper;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteAtributoCCMapper;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteBloqueoCCMapper;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteCCMapper;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteFacturasCCMapper;
import es.gossan.gosbilling.clientes.cc.mapper.DireccionClienteCCMapper;
import es.gossan.gosbilling.clientes.cc.mapper.GestionDocumentalCCMapper;
import es.gossan.gosbilling.clientes.cc.mapper.IndexClienteCCMapper;
import es.gossan.gosbilling.clientes.cc.mapper.TipoIdentificadorCCMapper;
import es.gossan.gosbilling.co.mapper.FormaPagoCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.CanceladoCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.CarteraCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.ConceptosCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.CtasPagosCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.DatosGeneralesCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.IntroCarteraCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.MotivosDevCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.PayLogCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.ReferenciasRemesaCOMapper;
import es.gossan.gosbilling.cobros.co.mapper.RemesaCOMapper;
import es.gossan.gosbilling.comercial.mk.mapper.AgrupacionesDescuentosMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.AgrupacionesMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.ComercialMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.CuadrantesDescuentoMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.GRPServicioBIMapper;
import es.gossan.gosbilling.comercial.mk.mapper.GRPServicioConceptoMapper;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteAgrupacionesMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteCategoriaClienteMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteDominioMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteGRPImpresionMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteIncidenciaMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteRelacionMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.PaqueteServicioMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.PaquetesMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.PlanComisionesMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.RangoComisionesMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.RegCuadranteDescuentoMKMapper;
import es.gossan.gosbilling.comercial.mk.mapper.ServiciosMKMapper;
import es.gossan.gosbilling.direccion.cc.mapper.CallCallesCCMapper;
import es.gossan.gosbilling.direccion.cc.mapper.CallejeroCCMapper;
import es.gossan.gosbilling.direccion.cc.mapper.DireccionCCMapper;
import es.gossan.gosbilling.direccion.cc.mapper.TipoCalleCCMapper;
import es.gossan.gosbilling.direccion.cc.mapper.TipoDireccionCCMapper;
import es.gossan.gosbilling.direccion.ge.mapper.LocalidadGEMapper;
import es.gossan.gosbilling.direccion.ge.mapper.PaisGEMapper;
import es.gossan.gosbilling.direccion.ge.mapper.ProvinciaGEMapper;
import es.gossan.gosbilling.facturas.bi.mapper.AbonadosBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.AbonadosServicioBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.CargosBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.CatImpositivaBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.CiclosBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.ClienteDescuentoTotalBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.ClientesBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.ConceptosBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.DatosGeneralesBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.EmpresaBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.FacturaAbonadoBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.FacturaBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.FacturaConceptoBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.ImpuestoBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.NumSerieBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.NumSerieFormatoBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.PeriodosBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.ViewFacturaBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.ZonaImpositivaBIMapper;
import es.gossan.gosbilling.facturas.bi.mapper.ZonaImpositivaProvinciaBIMapper;
import es.gossan.gosbilling.ge.mapper.BancosGEMapper;
import es.gossan.gosbilling.ge.mapper.CodigoPostalGEMapper;
import es.gossan.gosbilling.ge.mapper.MotivosOperGEMapper;
import es.gossan.gosbilling.ge.mapper.OperacionesLogGEMapper;
import es.gossan.gosbilling.ge.mapper.ProductoGEMapper;
import es.gossan.gosbilling.ge.mapper.TecnologiaAtributoGEMapper;
import es.gossan.gosbilling.ge.mapper.TecnologiaGEMapper;
import es.gossan.gosbilling.ge.mapper.TipoImpresionGEMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasAsignacionesSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasAtributosMastSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasAtributosSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasFirmasSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasPasosSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.IncidenciasSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.PDARertornoSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.PlanIncAsignacionesSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.PlantillaIncidenciaSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.PlantillaSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.ResultadoFinalSPMapper;
import es.gossan.gosbilling.incidencias.sp.mapper.SubIncidenciaSPMapper;
import es.gossan.gosbilling.integration.mq.mapper.ListenerMQMapper;
import es.gossan.gosbilling.integration.mq.mapper.MessageMQMapper;
import es.gossan.gosbilling.integration.mq.mapper.QueueMQMapper;
import es.gossan.gosbilling.llamadas.ra.mapper.AcumuladoRAMapper;
import es.gossan.gosbilling.llamadas.ra.mapper.AnomaliaRAMapper;
import es.gossan.gosbilling.llamadas.ra.mapper.BolsasMinutosRAMapper;
import es.gossan.gosbilling.llamadas.ra.mapper.CDRClaseRAMapper;
import es.gossan.gosbilling.llamadas.ra.mapper.CarrierRAMapper;
import es.gossan.gosbilling.llamadas.ra.mapper.DesFranHorAsocRAMapper;
import es.gossan.gosbilling.llamadas.ra.mapper.LlamadaCableMovilRAMapper;
import es.gossan.gosbilling.llamadas.ra.mapper.LlamadaRAMapper;
import es.gossan.gosbilling.llamadas.ra.mapper.TipLlamadaRAMapper;
import es.gossan.gosbilling.log.cc.mapper.LogCCMapper;
import es.gossan.gosbilling.operaciones.qe.mapper.OperacionesQEMapper;
import es.gossan.gosbilling.param.cc.mapper.AtributosMapper;
import es.gossan.gosbilling.param.cc.mapper.CATClienteMapper;
import es.gossan.gosbilling.param.cc.mapper.GRPImpresionMapper;
import es.gossan.gosbilling.param.gs.mapper.ParamGSMapper;
import es.gossan.gosbilling.param.re.mapper.BKInformesREMapper;
import es.gossan.gosbilling.param.re.mapper.InformesREMapper;
import es.gossan.gosbilling.param.re.mapper.TipoInformeREMapper;
import es.gossan.gosbilling.param.re.reporting.mapper.LogReportingMapper;
import es.gossan.gosbilling.param.sp.mapper.AsignacionesSPMapper;
import es.gossan.gosbilling.param.sp.mapper.AsignacionesUsuariosSPMapper;
import es.gossan.gosbilling.param.sp.mapper.EstadosSPMapper;
import es.gossan.gosbilling.param.sp.mapper.MensajesSPMapper;
import es.gossan.gosbilling.param.sp.mapper.NotificacionesSPMapper;
import es.gossan.gosbilling.param.sp.mapper.PrioridadesSPMapper;
import es.gossan.gosbilling.param.sp.mapper.RelTipoResultadoSPMapper;
import es.gossan.gosbilling.param.sp.mapper.RelTipoTrabajoSPMapper;
import es.gossan.gosbilling.param.sp.mapper.TiposSPMapper;
import es.gossan.gosbilling.param.sp.mapper.TrabajosSPMapper;
import es.gossan.gosbilling.pda.sp.mapper.GeoPositionPDASPMapper;
import es.gossan.gosbilling.provision.pr.mapper.AccionesProgramadasPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.CalixPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.ConceptosAteneaPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.EjecucionesPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.FelixPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.FelixTemplatePRMapper;
import es.gossan.gosbilling.provision.pr.mapper.IPTVPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.Libro340PRMapper;
import es.gossan.gosbilling.provision.pr.mapper.MikrokitConnPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.ProvisionPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.SIILogManualPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.ServicioGolixPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.ServicioMasMovilPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.ServicioMasmovilExternalClientPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.ServicioPTVFijoPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.ServicioPTVFtthPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.ServicioPTVMovilPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.ServiciosAteneaPRMapper;
import es.gossan.gosbilling.provision.pr.mapper.SistemasProvisionPRMapper;
import es.gossan.gosbilling.query.ge.mapper.ActionsGEMapper;
import es.gossan.gosbilling.query.ge.mapper.QueryActionsGEMapper;
import es.gossan.gosbilling.query.ge.mapper.QueryGEMapper;
import es.gossan.gosbilling.query.ge.mapper.QueryProcessGEMapper;
import es.gossan.gosbilling.query.ge.mapper.TipoQueryGEMapper;
import es.gossan.gosbilling.seafile.mapper.ServicioSeafileMapper;
import es.gossan.gosbilling.servicios.usuario.mapper.UsuarioUSMapper;
import es.gossan.gosbilling.simulacion.facturas.bi.mapper.FacturaSimulacionAbonadoBIMapper;
import es.gossan.gosbilling.simulacion.facturas.bi.mapper.FacturaSimulacionBIMapper;
import es.gossan.gosbilling.simulacion.facturas.bi.mapper.FacturaSimulacionConceptoBIMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.AsigImportesRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.BolsasMKRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.ClasTariOperRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.DescuLlamadaMKRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.FracSegundoRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.FranConsumoRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.PTarifDTarifServiciosRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.PatDescuLlamMKRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.PlanTarifRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.RedondeoRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.TipPlanTarifRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.TipValorMKRAMapper;
import es.gossan.gosbilling.tarificacion.ra.mapper.VigenciaImportesRAMapper;
import es.gossan.gosbilling.versiones.mapper.VersionesMapper;

@Configuration
public class SpringJDBCConfig {

    @Autowired
    private ContextApp contextApp;

    public SpringJDBCConfig() {
        System.out.println("------------------ SpringJDBCConfig ------------------");
        for (int i = 0; i < 3; i++)
            System.out.println("------------------");
    }

    /**
     * Conexiones a la bases de datos.
     */
    @Bean(name = "dataSource")
    @Scope("prototype")
    public DataSource getDataSource() {
        return createTXManger().getDataSource();
    }

    /**
     * Genera un DataSourceTransactionManager para gestionar las transacciones con la BD.
     */
    @Bean(name = "txManager")
    @Scope("prototype")
    public DataSourceTransactionManager createTXManger() {
        ConnectionProfileEnum profile = contextApp.getProfile();
        String beanName = Constantes.ContextObjectName.TRANSACTION;

        switch (profile) {
            case DEFAULT:
                beanName += "def";
                break;
            case PERFIL_UNO:
                beanName += "01";
                break;
            case PERFIL_DOS:
                beanName += "02";
                break;
            case PERFIL_TRES:
                beanName += "03";
                break;
            case PERFIL_CUATRO:
                beanName += "04";
                break;
            case PERFIL_CINCO:
                beanName += "05";
                break;
            case PERFIL_SEIS:
                beanName += "06";
                break;
            case PERFIL_SIETE:
                beanName += "07";
                break;
            case PERFIL_OCHO:
                beanName += "08";
                break;
            case PERFIL_NUEVE:
                beanName += "09";
                break;
            case PERFIL_DIEZ:
                beanName += "10";
                break;
            case PERFIL_ONCE:
                beanName += "11";
                break;
            case PERFIL_DOCE:
                beanName += "12";
                break;
            case PERFIL_TRECE:
                beanName += "13";
                break;
            case PERFIL_CATORCE:
                beanName += "14";
                break;
            case PERFIL_QUINCE:
                beanName += "15";
                break;
            default:
                beanName = null;
        }

        if (beanName == null) {
            return null;
        } else {
            WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();
            if (webApplicationContext == null) {
                return null;
            } else {
                return (DataSourceTransactionManager) webApplicationContext.getBean(beanName);
            }
        }
    }

    @Bean(name = "jdbcTemplate")
    @Scope("prototype")
    public JdbcTemplate getJDBCTemplate() {
        DataSourceTransactionManager dataSourceTransactionManager = createTXManger();

        if (dataSourceTransactionManager == null || dataSourceTransactionManager.getDataSource() == null) {
            return null;
        } else {
            return new JdbcTemplate(dataSourceTransactionManager.getDataSource());
        }
    }

    /**
     * Genera un SqlSessionFactory necesaria por MyBatis para operar con la BD.
     */
    private SqlSessionFactory getSSFactoryByProfile() {
        ConnectionProfileEnum profile = contextApp.getProfile();
        String beanName = Constantes.ContextObjectName.MYBATIS_SSFACTORY;

        switch (profile) {
            case DEFAULT:
                break;
            case PERFIL_UNO:
                beanName += "Uno";
                break;
            case PERFIL_DOS:
                beanName += "Dos";
                break;
            case PERFIL_TRES:
                beanName += "Tres";
                break;
            case PERFIL_CUATRO:
                beanName += "Cuatro";
                break;
            case PERFIL_CINCO:
                beanName += "Cinco";
                break;
            case PERFIL_SEIS:
                beanName += "Seis";
                break;
            case PERFIL_SIETE:
                beanName += "Siete";
                break;
            case PERFIL_OCHO:
                beanName += "Ocho";
                break;
            case PERFIL_NUEVE:
                beanName += "Nueve";
                break;
            case PERFIL_DIEZ:
                beanName += "Diez";
                break;
            case PERFIL_ONCE:
                beanName += "Once";
                break;
            case PERFIL_DOCE:
                beanName += "Doce";
                break;
            case PERFIL_TRECE:
                beanName += "Trece";
                break;
            case PERFIL_CATORCE:
                beanName += "Catorce";
                break;
            case PERFIL_QUINCE:
                beanName += "Quince";
                break;
            default:
                beanName = null;
        }

        if (beanName == null) {
            return null;
        } else {
            WebApplicationContext webApplicationContext = ContextLoader.getCurrentWebApplicationContext();
            if (webApplicationContext == null) {
                return null;
            } else {
                return (SqlSessionFactory) webApplicationContext.getBean(beanName);
            }
        }
    }

    private <M> M getMapper(final Class<M> classMapper) {
        SqlSessionTemplate sessionTemplate = new SqlSessionTemplate(getSSFactoryByProfile());
        return sessionTemplate.getMapper(classMapper);
    }

    @Bean(name = "abonadoArticuloCCDAO")
    @SessionScope
    public AbonadoArticuloCCMapper createAbonadoArticuloCCDAO() {
        return getMapper(AbonadoArticuloCCMapper.class);
    }

    @Bean(name = "abonadoAtributoCCDAO")
    @SessionScope
    public AbonadoAtributoCCMapper createAbonadoAtributoCCDAO() {
        return getMapper(AbonadoAtributoCCMapper.class);
    }

    @Bean(name = "abonadosCCDAO")
    @SessionScope
    public AbonadosCCMapper createAbonadosCCDAO() {
        return getMapper(AbonadosCCMapper.class);
    }

    @Bean(name = "abonadoGolixCCDAO")
    @SessionScope
    public AbonadoGolixCCMapper createAbonadoGolixCCDAO() {
        return getMapper(AbonadoGolixCCMapper.class);
    }

    @Bean(name = "abonadoGolixVoipCCDAO")
    @SessionScope
    public AbonadoGolixVoipCCMapper createAbonadoGolixVoipCCDAO() {
        return getMapper(AbonadoGolixVoipCCMapper.class);
    }

    @Bean(name = "abonadoConsumoMinimoCCDAO")
    @SessionScope
    public AbonadoConsumoMinimoCCMapper createAbonadoConsumoMinimoCCDAO() {
        return getMapper(AbonadoConsumoMinimoCCMapper.class);
    }

    @Bean(name = "abonadosDescTarifCCDAO")
    @SessionScope
    public AbonadosDescTarifCCMapper createAbonadosDescTarifCCDAO() {
        return getMapper(AbonadosDescTarifCCMapper.class);
    }

    @Bean(name = "abonadoObsCCDAO")
    @SessionScope
    public AbonadoObsCCMapper createAbonadoObsCCDAO() {
        return getMapper(AbonadoObsCCMapper.class);
    }

    @Bean(name = "abonadoServicioCCDAO")
    @SessionScope
    public AbonadoServicioCCMapper createAbonadoServicioCCDAO() {
        return getMapper(AbonadoServicioCCMapper.class);
    }

    @Bean(name = "penalizacionAbonadoCCDAO")
    @SessionScope
    public PenalizacionAbonadoCCMapper createPenalizacionAbonadoCCDAO() {
        return getMapper(PenalizacionAbonadoCCMapper.class);
    }

    @Bean(name = "penalizacionCCDAO")
    @SessionScope
    public PenalizacionCCMapper createPenalizacionCCDAO() {
        return getMapper(PenalizacionCCMapper.class);
    }

    @Bean(name = "alarmasRADAO")
    @SessionScope
    public AlarmasRAMapper createAlarmasRADAO() {
        return getMapper(AlarmasRAMapper.class);
    }

    @Bean(name = "provisionRADAO")
    @SessionScope
    public ProvisionRAMapper createProvisionRADAO() {
        return getMapper(ProvisionRAMapper.class);
    }

    @Bean(name = "ivAlmacenCCDAO")
    @SessionScope
    public IVAlmacenCCMapper createIVAlmacenCCDAO() {
        return getMapper(IVAlmacenCCMapper.class);
    }

    @Bean(name = "ivArticulosCCDAO")
    @SessionScope
    public IVArticulosCCMapper createIVArticulosCCDAO() {
        return getMapper(IVArticulosCCMapper.class);
    }

    @Bean(name = "ivCATArticulosCCDAO")
    @SessionScope
    public IVCATArticulosCCMapper createIVCATArticulosCCDAO() {
        return getMapper(IVCATArticulosCCMapper.class);
    }

    @Bean(name = "ivCTOAbonadoCCDAO")
    @SessionScope
    public IVCTOAbonadoCCMapper createIVCTOAbonadoCCDAO() {
        return getMapper(IVCTOAbonadoCCMapper.class);
    }

    @Bean(name = "ivCTOCCDAO")
    @SessionScope
    public IVCTOCCMapper createIVCTOCCDAO() {
        return getMapper(IVCTOCCMapper.class);
    }

    @Bean(name = "ivCTOModeloCCDAO")
    @SessionScope
    public IVCTOModeloCCMapper createIVCTOModeloCCDAO() {
        return getMapper(IVCTOModeloCCMapper.class);
    }

    @Bean(name = "ivCTOTipoInstalacionCCDAO")
    @SessionScope
    public IVCTOTipoInstalacionCCMapper createIVCTOTipoInstalacionCCDAO() {
        return getMapper(IVCTOTipoInstalacionCCMapper.class);
    }

    @Bean(name = "ivOrdenesCCDAO")
    @SessionScope
    public IVOrdenesCCMapper createIVOrdenesCCDAO() {
        return getMapper(IVOrdenesCCMapper.class);
    }

    @Bean(name = "ivOrdenListaCCDAO")
    @SessionScope
    public IVOrdenListaCCMapper createIVOrdenListaCCDAO() {
        return getMapper(IVOrdenListaCCMapper.class);
    }

    @Bean(name = "ivProveedorCCDAO")
    @SessionScope
    public IVProveedorCCMapper createIVProveedorCCDAO() {
        return getMapper(IVProveedorCCMapper.class);
    }

    @Bean(name = "ivStocksAtributosCCDAO")
    @SessionScope
    public IVStocksAtributosCCMapper createIVStocksAtributosCCDAO() {
        return getMapper(IVStocksAtributosCCMapper.class);
    }

    @Bean(name = "ivStocksCCDAO")
    @SessionScope
    public IVStocksCCMapper createIVStocksCCDAO() {
        return getMapper(IVStocksCCMapper.class);
    }

    @Bean(name = "conceptosBIDAO")
    @SessionScope
    public ConceptosBIMapper createConceptosBIDAO() {
        return getMapper(ConceptosBIMapper.class);
    }

    @Bean(name = "impuestoBIDAO")
    @SessionScope
    public ImpuestoBIMapper createImpuestoBIDAO() {
        return getMapper(ImpuestoBIMapper.class);
    }

    @Bean(name = "arqueosCODAO")
    @SessionScope
    public ArqueosCOMapper createArqueosCODAO() {
        return getMapper(ArqueosCOMapper.class);
    }

    @Bean(name = "cabecerasCajaCODAO")
    @SessionScope
    public CabecerasCajaCOMapper createCabecerasCajaCODAO() {
        return getMapper(CabecerasCajaCOMapper.class);
    }

    @Bean(name = "cajasCODAO")
    @SessionScope
    public CajasCOMapper createCajasCODAO() {
        return getMapper(CajasCOMapper.class);
    }

    @Bean(name = "cajasUsuariosCODAO")
    @SessionScope
    public CajasUsuariosCOMapper createCajasUsuariosCODAO() {
        return getMapper(CajasUsuariosCOMapper.class);
    }

    @Bean(name = "conceptosCajaCODAO")
    @SessionScope
    public ConceptosCajaCOMapper createConceptosCajaCODAO() {
        return getMapper(ConceptosCajaCOMapper.class);
    }

    @Bean(name = "operacionesCajaCODAO")
    @SessionScope
    public OperacionesCajaCOMapper createOperacionesCajaCODAO() {
        return getMapper(OperacionesCajaCOMapper.class);
    }

    @Bean(name = "accionAsignacionesCLDAO")
    @SessionScope
    public AccionAsignacionesCLMapper createAccionAsignacionesCLDAO() {
        return getMapper(AccionAsignacionesCLMapper.class);
    }

    @Bean(name = "accionCLDAO")
    @SessionScope
    public AccionCLMapper createAccionCLDAO() {
        return getMapper(AccionCLMapper.class);
    }

    @Bean(name = "asistenteAsignacionesCLDAO")
    @SessionScope
    public AsistenteAsignacionesCLMapper createAsistenteAsignacionesCLDAO() {
        return getMapper(AsistenteAsignacionesCLMapper.class);
    }

    @Bean(name = "asistenteCLDAO")
    @SessionScope
    public AsistenteCLMapper createAsistenteCLDAO() {
        return getMapper(AsistenteCLMapper.class);
    }

    @Bean(name = "blackListCLDAO")
    @SessionScope
    public BlackListCLMapper createBlackListCLDAO() {
        return getMapper(BlackListCLMapper.class);
    }

    @Bean(name = "pantallaCLDAO")
    @SessionScope
    public PantallaCLMapper createPantallaCLDAO() {
        return getMapper(PantallaCLMapper.class);
    }

    @Bean(name = "clienteAtributoCCDAO")
    @SessionScope
    public ClienteAtributoCCMapper createClienteAtributoCCDAO() {
        return getMapper(ClienteAtributoCCMapper.class);
    }

    @Bean(name = "clienteBloqueoCCDAO")
    @SessionScope
    public ClienteBloqueoCCMapper createClienteBloqueoCCDAO() {
        return getMapper(ClienteBloqueoCCMapper.class);
    }

    @Bean(name = "clienteFacturasCCDAO")
    @SessionScope
    public ClienteFacturasCCMapper createClienteFacturasCCDAO() {
        return getMapper(ClienteFacturasCCMapper.class);
    }

    @Bean(name = "clienteCCDAO")
    @SessionScope
    public ClienteCCMapper createClienteCCDAO() {
        return getMapper(ClienteCCMapper.class);
    }

    @Bean(name = "direccionClienteCCDAO")
    @SessionScope
    public DireccionClienteCCMapper createDireccionClienteCCDAO() {
        return getMapper(DireccionClienteCCMapper.class);
    }

    @Bean(name = "gestionDocumentalCCDAO")
    @SessionScope
    public GestionDocumentalCCMapper createGestionDocumentalCCDAO() {
        return getMapper(GestionDocumentalCCMapper.class);
    }

    @Bean(name = "indexClienteCCDAO")
    @Scope("prototype")
    public IndexClienteCCMapper createIndexClienteCCDAO() {
        return getMapper(IndexClienteCCMapper.class);
    }

    @Bean(name = "tipoIdentificadorCCDAO")
    @SessionScope
    public TipoIdentificadorCCMapper createTipoIdentificadorCCDAO() {
        return getMapper(TipoIdentificadorCCMapper.class);
    }

    @Bean(name = "canceladoCODAO")
    @SessionScope
    public CanceladoCOMapper createCanceladoCODAO() {
        return getMapper(CanceladoCOMapper.class);
    }

    @Bean(name = "carteraCODAO")
    @SessionScope
    public CarteraCOMapper createCarteraCODAO() {
        return getMapper(CarteraCOMapper.class);
    }

    @Bean(name = "conceptosCODAO")
    @SessionScope
    public ConceptosCOMapper createConceptosCODAO() {
        return getMapper(ConceptosCOMapper.class);
    }

    @Bean(name = "ctasPagosCODAO")
    @SessionScope
    public CtasPagosCOMapper createCtasPagosCODAO() {
        return getMapper(CtasPagosCOMapper.class);
    }

    @Bean(name = "datosGeneralesCODAO")
    @SessionScope
    public DatosGeneralesCOMapper createDatosGeneralesCODAO() {
        return getMapper(DatosGeneralesCOMapper.class);
    }

    @Bean(name = "formaPagoCODAO")
    @SessionScope
    public FormaPagoCOMapper createFormaPagoCODAO() {
        return getMapper(FormaPagoCOMapper.class);
    }

    @Bean(name = "introCarteraCODAO")
    @SessionScope
    public IntroCarteraCOMapper createIntroCarteraCODAO() {
        return getMapper(IntroCarteraCOMapper.class);
    }

    @Bean(name = "motivosDevCODAO")
    @SessionScope
    public MotivosDevCOMapper createMotivosDevCODAO() {
        return getMapper(MotivosDevCOMapper.class);
    }

    @Bean(name = "payLogCODAO")
    @Scope("prototype")
    public PayLogCOMapper createPayLogCODAO() {
        return getMapper(PayLogCOMapper.class);
    }

    @Bean(name = "referenciasRemesaCODAO")
    @SessionScope
    public ReferenciasRemesaCOMapper createReferenciasRemesaCODAO() {
        return getMapper(ReferenciasRemesaCOMapper.class);
    }

    @Bean(name = "remesaCODAO")
    @SessionScope
    public RemesaCOMapper createRemesaCODAO() {
        return getMapper(RemesaCOMapper.class);
    }

    @Bean(name = "agrupacionesDescuentosMKDAO")
    @SessionScope
    public AgrupacionesDescuentosMKMapper createAgrupacionesDescuentosMKDAO() {
        return getMapper(AgrupacionesDescuentosMKMapper.class);
    }

    @Bean(name = "agrupacionesMKDAO")
    @SessionScope
    public AgrupacionesMKMapper createAgrupacionesMKDAO() {
        return getMapper(AgrupacionesMKMapper.class);
    }

    @Bean(name = "comercialMKDAO")
    @SessionScope
    public ComercialMKMapper createComercialMKDAO() {
        return getMapper(ComercialMKMapper.class);
    }

    @Bean(name = "paqueteCategoriaClienteMKDAO")
    @SessionScope
    public PaqueteCategoriaClienteMKMapper createPaqueteCategoriaClienteMKDAO() {
        return getMapper(PaqueteCategoriaClienteMKMapper.class);
    }

    @Bean(name = "paqueteDominioMKDAO")
    @SessionScope
    public PaqueteDominioMKMapper createPaqueteDominioMKDAO() {
        return getMapper(PaqueteDominioMKMapper.class);
    }

    @Bean(name = "paqueteRelacionMKDAO")
    @SessionScope
    public PaqueteRelacionMKMapper createPaqueteRelacionMKDAO() {
        return getMapper(PaqueteRelacionMKMapper.class);
    }

    @Bean(name = "cuadrantesDescuentoMKDAO")
    @SessionScope
    public CuadrantesDescuentoMKMapper createCuadrantesDescuentoMKDAO() {
        return getMapper(CuadrantesDescuentoMKMapper.class);
    }

    @Bean(name = "grpServicioConceptoDAO")
    @SessionScope
    public GRPServicioConceptoMapper createGRPServicioConceptoDAO() {
        return getMapper(GRPServicioConceptoMapper.class);
    }

    @Bean(name = "grpServicioBIDAO")
    @SessionScope
    public GRPServicioBIMapper createGRPServicioBIDAO() {
        return getMapper(GRPServicioBIMapper.class);
    }

    @Bean(name = "paqueteAgrupacionesMKDAO")
    @SessionScope
    public PaqueteAgrupacionesMKMapper createPaqueteAgrupacionesMKDAO() {
        return getMapper(PaqueteAgrupacionesMKMapper.class);
    }

    @Bean(name = "paqueteGRPImpresionMKDAO")
    @SessionScope
    public PaqueteGRPImpresionMKMapper createPaqueteGRPImpresionMKDAO() {
        return getMapper(PaqueteGRPImpresionMKMapper.class);
    }

    @Bean(name = "paqueteIncidenciaMKDAO")
    @SessionScope
    public PaqueteIncidenciaMKMapper createPaqueteIncidenciaMKDAO() {
        return getMapper(PaqueteIncidenciaMKMapper.class);
    }

    @Bean(name = "paquetesMKDAO")
    @SessionScope
    public PaquetesMKMapper createPaquetesMKDAO() {
        return getMapper(PaquetesMKMapper.class);
    }

    @Bean(name = "paqueteServicioMKDAO")
    @SessionScope
    public PaqueteServicioMKMapper createPaqueteServicioMKDAO() {
        return getMapper(PaqueteServicioMKMapper.class);
    }

    @Bean(name = "servicioGolixPRDAO")
    @SessionScope
    public ServicioGolixPRMapper createServicioGolixPRDAO() {
        return getMapper(ServicioGolixPRMapper.class);
    }

    @Bean(name = "planComisionesMKDAO")
    @SessionScope
    public PlanComisionesMKMapper createPlanComisionesMKDAO() {
        return getMapper(PlanComisionesMKMapper.class);
    }

    @Bean(name = "rangoComisionesMKDAO")
    @SessionScope
    public RangoComisionesMKMapper createRangoComisionesMKDAO() {
        return getMapper(RangoComisionesMKMapper.class);
    }

    @Bean(name = "regCuadranteDescuentoMKDAO")
    @SessionScope
    public RegCuadranteDescuentoMKMapper createRegCuadranteDescuentoMKDAO() {
        return getMapper(RegCuadranteDescuentoMKMapper.class);
    }

    @Bean(name = "serviciosMKDAO")
    @SessionScope
    public ServiciosMKMapper createServiciosMKDAO() {
        return getMapper(ServiciosMKMapper.class);
    }

    @Bean(name = "abonadosBIDAO")
    @SessionScope
    public AbonadosBIMapper createAbonadosBIDAO() {
        return getMapper(AbonadosBIMapper.class);
    }

    @Bean(name = "abonadosServicioBIDAO")
    @SessionScope
    public AbonadosServicioBIMapper createAbonadosServicioBIDAO() {
        return getMapper(AbonadosServicioBIMapper.class);
    }

    @Bean(name = "cargosBIDAO")
    @SessionScope
    public CargosBIMapper createCargosBIDAO() {
        return getMapper(CargosBIMapper.class);
    }

    @Bean(name = "catImpositivaBIDAO")
    @SessionScope
    public CatImpositivaBIMapper createCatImpositivaBIDAO() {
        return getMapper(CatImpositivaBIMapper.class);
    }

    @Bean(name = "ciclosBIDAO")
    @SessionScope
    public CiclosBIMapper createCiclosBIDAO() {
        return getMapper(CiclosBIMapper.class);
    }

    @Bean(name = "clientesBIDAO")
    @SessionScope
    public ClientesBIMapper createClientesBIDAO() {
        return getMapper(ClientesBIMapper.class);
    }

    @Bean(name = "clienteDescuentoTotalBIDAO")
    @SessionScope
    public ClienteDescuentoTotalBIMapper createClienteDescuentoTotalBIDAO() {
        return getMapper(ClienteDescuentoTotalBIMapper.class);
    }

    @Bean(name = "datosGeneralesBIDAO")
    @SessionScope
    public DatosGeneralesBIMapper createDatosGeneralesBIDAO() {
        return getMapper(DatosGeneralesBIMapper.class);
    }

    @Bean(name = "facturaAbonadoBIDAO")
    @SessionScope
    public FacturaAbonadoBIMapper createFacturaAbonadoBIDAO() {
        return getMapper(FacturaAbonadoBIMapper.class);
    }

    @Bean(name = "facturaBIDAO")
    @SessionScope
    public FacturaBIMapper createFacturaBIDAO() {
        return getMapper(FacturaBIMapper.class);
    }

    @Bean(name = "numSerieBIDAO")
    @SessionScope
    public NumSerieBIMapper createNumSerieBIDAO() {
        return getMapper(NumSerieBIMapper.class);
    }

    @Bean(name = "numSerieFormatoBIDAO")
    @SessionScope
    public NumSerieFormatoBIMapper createNumSerieFacturacionBIDAO() {
        return getMapper(NumSerieFormatoBIMapper.class);
    }

    @Bean(name = "empresaBIDAO")
    @SessionScope
    public EmpresaBIMapper createEmpresaBIDAO() {
        return getMapper(EmpresaBIMapper.class);
    }

    @Bean(name = "facturaConceptoBIDAO")
    @SessionScope
    public FacturaConceptoBIMapper createFacturaConceptoBIDAO() {
        return getMapper(FacturaConceptoBIMapper.class);
    }

    @Bean(name = "periodosBIDAO")
    @SessionScope
    public PeriodosBIMapper createPeriodosBIDAO() {
        return getMapper(PeriodosBIMapper.class);
    }

    @Bean(name = "viewFacturaBIDAO")
    @SessionScope
    public ViewFacturaBIMapper createViewFacturaBIDAO() {
        return getMapper(ViewFacturaBIMapper.class);
    }

    @Bean(name = "zonaImpositivaBIDAO")
    @SessionScope
    public ZonaImpositivaBIMapper createZonaImpositivaBIDAO() {
        return getMapper(ZonaImpositivaBIMapper.class);
    }

    @Bean(name = "zonaImpositivaProvinciaBIDAO")
    @SessionScope
    public ZonaImpositivaProvinciaBIMapper createZonaImpositivaProvinciaBIDAO() {
        return getMapper(ZonaImpositivaProvinciaBIMapper.class);
    }

    @Bean(name = "bancosGEDAO")
    @SessionScope
    public BancosGEMapper createBancosGEDAO() {
        return getMapper(BancosGEMapper.class);
    }

    @Bean(name = "motivosOperGEDAO")
    @SessionScope
    public MotivosOperGEMapper createMotivosOperGEDAO() {
        return getMapper(MotivosOperGEMapper.class);
    }

    @Bean(name = "operacionesLogGEDAO")
    @SessionScope
    public OperacionesLogGEMapper createOperacionesLogGEDAO() {
        return getMapper(OperacionesLogGEMapper.class);
    }

    @Bean(name = "productoGEDAO")
    @SessionScope
    public ProductoGEMapper createProductoGEDAO() {
        return getMapper(ProductoGEMapper.class);
    }

    @Bean(name = "queryGEDAO")
    @SessionScope
    public QueryGEMapper createQueryGEDAO() {
        return getMapper(QueryGEMapper.class);
    }

    @Bean(name = "queryActionsGEDAO")
    @SessionScope
    public QueryActionsGEMapper createQueryActionsGEDAO() {
        return getMapper(QueryActionsGEMapper.class);
    }

    @Bean(name = "actionsGEDAO")
    @SessionScope
    public ActionsGEMapper createActionsGEDAO() {
        return getMapper(ActionsGEMapper.class);
    }

    @Bean(name = "queryProcessGEDAO")
    @SessionScope
    public QueryProcessGEMapper createQueryProcessGEDAO() {
        return getMapper(QueryProcessGEMapper.class);
    }

    @Bean(name = "tecnologiaAtributoGEDAO")
    @SessionScope
    public TecnologiaAtributoGEMapper createTecnologiaAtributoGEDAO() {
        return getMapper(TecnologiaAtributoGEMapper.class);
    }

    @Bean(name = "tecnologiaGEDAO")
    @SessionScope
    public TecnologiaGEMapper createTecnologiaGEDAO() {
        return getMapper(TecnologiaGEMapper.class);
    }

    @Bean(name = "tipoImpresionGEDAO")
    @SessionScope
    public TipoImpresionGEMapper createTipoImpresionGEDAO() {
        return getMapper(TipoImpresionGEMapper.class);
    }

    @Bean(name = "tipoQueryGEDAO")
    @SessionScope
    public TipoQueryGEMapper createTipoQueryGEDAO() {
        return getMapper(TipoQueryGEMapper.class);
    }

    @Bean(name = "paramGSDAO")
    @SessionScope
    public ParamGSMapper createParamGSDAO() {
        return getMapper(ParamGSMapper.class);
    }

    @Bean(name = "acumuladoRADAO")
    @SessionScope
    public AcumuladoRAMapper createAcumuladoRADAO() {
        return getMapper(AcumuladoRAMapper.class);
    }

    @Bean(name = "anomaliaRADAO")
    @SessionScope
    public AnomaliaRAMapper createAnomaliaRADAO() {
        return getMapper(AnomaliaRAMapper.class);
    }

    @Bean(name = "bolsasMinutosRADAO")
    @SessionScope
    public BolsasMinutosRAMapper createBolsasMinutosRADAO() {
        return getMapper(BolsasMinutosRAMapper.class);
    }

    @Bean(name = "carrierRADAO")
    @SessionScope
    public CarrierRAMapper createCarrierRADAO() {
        return getMapper(CarrierRAMapper.class);
    }

    @Bean(name = "cdrClaseRADAO")
    @SessionScope
    public CDRClaseRAMapper createCDRClaseRADAO() {
        return getMapper(CDRClaseRAMapper.class);
    }

    @Bean(name = "desFranHorAsocRADAO")
    @SessionScope
    public DesFranHorAsocRAMapper createDesFranHorAsocRADAO() {
        return getMapper(DesFranHorAsocRAMapper.class);
    }

    @Bean(name = "llamadaCableMovilRADAO")
    @SessionScope
    public LlamadaCableMovilRAMapper createLlamadaCableMovilRADAO() {
        return getMapper(LlamadaCableMovilRAMapper.class);
    }

    @Bean(name = "llamadaRADAO")
    @SessionScope
    public LlamadaRAMapper createLlamadaRADAO() {
        return getMapper(LlamadaRAMapper.class);
    }

    @Bean(name = "tipLlamadaRADAO")
    @SessionScope
    public TipLlamadaRAMapper createTipLlamadaRADAO() {
        return getMapper(TipLlamadaRAMapper.class);
    }

    @Bean(name = "callCallesCCDAO")
    @SessionScope
    public CallCallesCCMapper createCallCallesCCDAO() {
        return getMapper(CallCallesCCMapper.class);
    }

    @Bean(name = "callejeroCCDAO")
    @SessionScope
    public CallejeroCCMapper createCallejeroCCDAO() {
        return getMapper(CallejeroCCMapper.class);
    }

    @Bean(name = "direccionCCDAO")
    @SessionScope
    public DireccionCCMapper createDireccionCCDAO() {
        return getMapper(DireccionCCMapper.class);
    }

    @Bean(name = "localidadGEDAO")
    @SessionScope
    public LocalidadGEMapper createLocalidadGEDAO() {
        return getMapper(LocalidadGEMapper.class);
    }

    @Bean(name = "paisGEDAO")
    @SessionScope
    public PaisGEMapper createPaisGEDAO() {
        return getMapper(PaisGEMapper.class);
    }

    @Bean(name = "provinciaGEDAO")
    @SessionScope
    public ProvinciaGEMapper createProvinciaGEDAO() {
        return getMapper(ProvinciaGEMapper.class);
    }

    @Bean(name = "tipoCalleCCDAO")
    @SessionScope
    public TipoCalleCCMapper createTipoCalleCCDAO() {
        return getMapper(TipoCalleCCMapper.class);
    }

    @Bean(name = "tipoDireccionCCDAO")
    @SessionScope
    public TipoDireccionCCMapper createTipoDireccionCCDAO() {
        return getMapper(TipoDireccionCCMapper.class);
    }

    @Bean(name = "logCCDAO")
    @SessionScope
    public LogCCMapper createLogCCDAO() {
        return getMapper(LogCCMapper.class);
    }

    @Bean(name = "asignacionesSPDAO")
    @SessionScope
    public AsignacionesSPMapper createAsignacionesSPDAO() {
        return getMapper(AsignacionesSPMapper.class);
    }

    @Bean(name = "asignacionesUsuariosSPDAO")
    @SessionScope
    public AsignacionesUsuariosSPMapper createAsignacionesUsuariosSPDAO() {
        return getMapper(AsignacionesUsuariosSPMapper.class);
    }

    @Bean(name = "atributosCCDAO")
    @SessionScope
    public AtributosMapper createAtributosDAO() {
        return getMapper(AtributosMapper.class);
    }

    @Bean(name = "bkInformesREDAO")
    @SessionScope
    public BKInformesREMapper createBKInformesREDAO() {
        return getMapper(BKInformesREMapper.class);
    }

    @Bean(name = "catClienteDAO")
    @SessionScope
    public CATClienteMapper createCATClienteDAO() {
        return getMapper(CATClienteMapper.class);
    }

    @Bean(name = "estadosSPDAO")
    @SessionScope
    public EstadosSPMapper createEstadosSPDAO() {
        return getMapper(EstadosSPMapper.class);
    }

    @Bean(name = "grpImpresionDAO")
    @SessionScope
    public GRPImpresionMapper createGRPImpresionDAO() {
        return getMapper(GRPImpresionMapper.class);
    }

    @Bean(name = "informesREDAO")
    @SessionScope
    public InformesREMapper createInformesREDAO() {
        return getMapper(InformesREMapper.class);
    }

    @Bean(name = "mensajesSPDAO")
    @SessionScope
    public MensajesSPMapper createMensajesSPDAO() {
        return getMapper(MensajesSPMapper.class);
    }

    @Bean(name = "notificacionesSPDAO")
    @SessionScope
    public NotificacionesSPMapper createNotificacionesSPDAO() {
        return getMapper(NotificacionesSPMapper.class);
    }

    @Bean(name = "prioridadesSPDAO")
    @SessionScope
    public PrioridadesSPMapper createPrioridadesSPDAO() {
        return getMapper(PrioridadesSPMapper.class);
    }

    @Bean(name = "tipoInformeREDAO")
    @SessionScope
    public TipoInformeREMapper createTipoInformeREDAO() {
        return getMapper(TipoInformeREMapper.class);
    }

    @Bean(name = "tiposSPDAO")
    @SessionScope
    public TiposSPMapper createTiposSPDAO() {
        return getMapper(TiposSPMapper.class);
    }

    @Bean(name = "trabajosSPDAO")
    @SessionScope
    public TrabajosSPMapper createTrabajosSPDAO() {
        return getMapper(TrabajosSPMapper.class);
    }

    @Bean(name = "geoPositionPDASPDAO")
    @SessionScope
    public GeoPositionPDASPMapper createGeoPositionPDASPDAO() {
        return getMapper(GeoPositionPDASPMapper.class);
    }

    @Bean(name = "accionesProgramadasPRDAO")
    @SessionScope
    public AccionesProgramadasPRMapper createAccionesProgramadasPRDAO() {
        return getMapper(AccionesProgramadasPRMapper.class);
    }

    @Bean(name = "calixPRDAO")
    @SessionScope
    public CalixPRMapper createCalixPRDAO() {
        return getMapper(CalixPRMapper.class);
    }

    @Bean(name = "felixTemplatePRDAO")
    @SessionScope
    public FelixTemplatePRMapper createFelixTemplatePRDAO() {
        return getMapper(FelixTemplatePRMapper.class);
    }

    @Bean(name = "ejecucionesPRDAO")
    @SessionScope
    public EjecucionesPRMapper createEjecucionesPRDAO() {
        return getMapper(EjecucionesPRMapper.class);
    }

    @Bean(name = "servicioMasMovilPRDAO")
    @SessionScope
    public ServicioMasMovilPRMapper createServicioMasMovilPRDAO() {
        return getMapper(ServicioMasMovilPRMapper.class);
    }

    @Bean(name = "servicioMasmovilExternalClientPRDAO")
    @SessionScope
    public ServicioMasmovilExternalClientPRMapper createServicioMasmovilExternalClientPRDAO() {
        return getMapper(ServicioMasmovilExternalClientPRMapper.class);
    }

    @Bean(name = "servicioPTVMovilPRDAO")
    @SessionScope
    public ServicioPTVMovilPRMapper createServicioPTVMovilPRDAO() {
        return getMapper(ServicioPTVMovilPRMapper.class);
    }

    @Bean(name = "servicioPTVFijoPRDAO")
    @SessionScope
    public ServicioPTVFijoPRMapper createServicioPTVFijoPRDAO() {
        return getMapper(ServicioPTVFijoPRMapper.class);
    }

    @Bean(name = "servicioPTVFtthPRDAO")
    @SessionScope
    public ServicioPTVFtthPRMapper createServicioPTVFtthPRDAO() {
        return getMapper(ServicioPTVFtthPRMapper.class);
    }

    @Bean(name = "iptvPRDAO")
    @SessionScope
    public IPTVPRMapper createIPTVPRDAO() {
        return getMapper(IPTVPRMapper.class);
    }

    @Bean(name = "libro340PRDAO")
    @SessionScope
    public Libro340PRMapper createLibro340PRDAO() {
        return getMapper(Libro340PRMapper.class);
    }

    @Bean(name = "mikrokitConnPRDAO")
    @SessionScope
    public MikrokitConnPRMapper createMikrokitConnPRDAO() {
        return getMapper(MikrokitConnPRMapper.class);
    }

    @Bean(name = "provisionPRDAO")
    @SessionScope
    public ProvisionPRMapper createProvisionPRDAO() {
        return getMapper(ProvisionPRMapper.class);
    }

    @Bean(name = "siiLogManualPRDAO")
    @SessionScope
    public SIILogManualPRMapper createSIILogManualPRDAO() {
        return getMapper(SIILogManualPRMapper.class);
    }

    @Bean(name = "sistemasProvisionPRDAO")
    @SessionScope
    public SistemasProvisionPRMapper createSistemasProvisionPRDAO() {
        return getMapper(SistemasProvisionPRMapper.class);
    }

    @Bean(name = "conceptosAteneaPRDAO")
    @SessionScope
    public ConceptosAteneaPRMapper createConceptosAteneaPRDAO() {
        return getMapper(ConceptosAteneaPRMapper.class);
    }

    @Bean(name = "serviciosAteneaPRDAO")
    @SessionScope
    public ServiciosAteneaPRMapper createServiciosAteneaPRDAO() {
        return getMapper(ServiciosAteneaPRMapper.class);
    }

    @Bean(name = "logReportingDAO")
    @SessionScope
    public LogReportingMapper createLogReportingDAO() {
        return getMapper(LogReportingMapper.class);
    }

    @Bean(name = "servicioSeafileDAO")
    @SessionScope
    public ServicioSeafileMapper createServicioSeafileDAO() {
        return getMapper(ServicioSeafileMapper.class);
    }

    @Bean(name = "facturaSimulacionAbonadoBIDAO")
    @SessionScope
    public FacturaSimulacionAbonadoBIMapper createFacturaSimulacionAbonadoBIDAO() {
        return getMapper(FacturaSimulacionAbonadoBIMapper.class);
    }

    @Bean(name = "facturaSimulacionBIDAO")
    @SessionScope
    public FacturaSimulacionBIMapper createFacturaSimulacionBIDAO() {
        return getMapper(FacturaSimulacionBIMapper.class);
    }

    @Bean(name = "facturaSimulacionConceptoBIDAO")
    @SessionScope
    public FacturaSimulacionConceptoBIMapper createFacturaSimulacionConceptoBIDAO() {
        return getMapper(FacturaSimulacionConceptoBIMapper.class);
    }

    @Bean(name = "incidenciasAsignacionesSPDAO")
    @SessionScope
    public IncidenciasAsignacionesSPMapper createIncidenciasAsignacionesSPDAO() {
        return getMapper(IncidenciasAsignacionesSPMapper.class);
    }

    @Bean(name = "incidenciasAtributosMastSPDAO")
    @SessionScope
    public IncidenciasAtributosMastSPMapper createIncidenciasAtributosMastSPDAO() {
        return getMapper(IncidenciasAtributosMastSPMapper.class);
    }

    @Bean(name = "incidenciasAtributosSPDAO")
    @SessionScope
    public IncidenciasAtributosSPMapper createIncidenciasAtributosSPDAO() {
        return getMapper(IncidenciasAtributosSPMapper.class);
    }

    @Bean(name = "incidenciasFirmasSPDAO")
    @SessionScope
    public IncidenciasFirmasSPMapper createIncidenciasFirmasSPDAO() {
        return getMapper(IncidenciasFirmasSPMapper.class);
    }

    @Bean(name = "incidenciasPasosSPDAO")
    @SessionScope
    public IncidenciasPasosSPMapper createIncidenciasPasosSPDAO() {
        return getMapper(IncidenciasPasosSPMapper.class);
    }

    @Bean(name = "incidenciasSPDAO")
    @SessionScope
    public IncidenciasSPMapper createIncidenciasSPDAO() {
        return getMapper(IncidenciasSPMapper.class);
    }

    @Bean(name = "pdaRertornoSPDAO")
    @SessionScope
    public PDARertornoSPMapper createPDARertornoSPDAO() {
        return getMapper(PDARertornoSPMapper.class);
    }

    @Bean(name = "planIncAsignacionesSPDAO")
    @SessionScope
    public PlanIncAsignacionesSPMapper createPlanIncAsignacionesSPDAO() {
        return getMapper(PlanIncAsignacionesSPMapper.class);
    }

    @Bean(name = "plantillaIncidenciaSPDAO")
    @SessionScope
    public PlantillaIncidenciaSPMapper createPlantillaIncidenciaSPDAO() {
        return getMapper(PlantillaIncidenciaSPMapper.class);
    }

    @Bean(name = "plantillaSPDAO")
    @SessionScope
    public PlantillaSPMapper createPlantillaSPDAO() {
        return getMapper(PlantillaSPMapper.class);
    }

    @Bean(name = "resultadoFinalSPDAO")
    @SessionScope
    public ResultadoFinalSPMapper createResultadoFinalSPDAO() {
        return getMapper(ResultadoFinalSPMapper.class);
    }

    @Bean(name = "subIncidenciaSPDAO")
    @SessionScope
    public SubIncidenciaSPMapper createSubIncidenciaSPDAO() {
        return getMapper(SubIncidenciaSPMapper.class);
    }

    @Bean(name = "asigImportesRADAO")
    @SessionScope
    public AsigImportesRAMapper createAsigImportesRADAO() {
        return getMapper(AsigImportesRAMapper.class);
    }

    @Bean(name = "bolsasMKRADAO")
    @SessionScope
    public BolsasMKRAMapper createBolsasMKRADAO() {
        return getMapper(BolsasMKRAMapper.class);
    }

    @Bean(name = "clasTariOperRADAO")
    @SessionScope
    public ClasTariOperRAMapper createClasTariOperRADAO() {
        return getMapper(ClasTariOperRAMapper.class);
    }

    @Bean(name = "descuLlamadaMKRADAO")
    @SessionScope
    public DescuLlamadaMKRAMapper createDescuLlamadaMKRADAO() {
        return getMapper(DescuLlamadaMKRAMapper.class);
    }

    @Bean(name = "fracSegundoRADAO")
    @SessionScope
    public FracSegundoRAMapper createFracSegundoRADAO() {
        return getMapper(FracSegundoRAMapper.class);
    }

    @Bean(name = "patDescuLlamMKRADAO")
    @SessionScope
    public PatDescuLlamMKRAMapper createPatDescuLlamMKRADAO() {
        return getMapper(PatDescuLlamMKRAMapper.class);
    }

    @Bean(name = "planTarifRADAO")
    @SessionScope
    public PlanTarifRAMapper createPlanTarifRADAO() {
        return getMapper(PlanTarifRAMapper.class);
    }

    @Bean(name = "pTarifDTarifServiciosRADAO")
    @SessionScope
    public PTarifDTarifServiciosRAMapper createPTarifDTarifServiciosRADAO() {
        return getMapper(PTarifDTarifServiciosRAMapper.class);
    }

    @Bean(name = "redondeoRADAO")
    @SessionScope
    public RedondeoRAMapper createRedondeoRADAO() {
        return getMapper(RedondeoRAMapper.class);
    }

    @Bean(name = "tipPlanTarifRADAO")
    @SessionScope
    public TipPlanTarifRAMapper createTipPlanTarifRADAO() {
        return getMapper(TipPlanTarifRAMapper.class);
    }

    @Bean(name = "tipValorMKRADAO")
    @SessionScope
    public TipValorMKRAMapper createTipValorMKRADAO() {
        return getMapper(TipValorMKRAMapper.class);
    }

    @Bean(name = "vigenciaImportesRADAO")
    @SessionScope
    public VigenciaImportesRAMapper createVigenciaImportesRADAO() {
        return getMapper(VigenciaImportesRAMapper.class);
    }

    @Bean(name = "relTipoResultadoSPDAO")
    @SessionScope
    public RelTipoResultadoSPMapper createRelTipoResultadoSPDAO() {
        return getMapper(RelTipoResultadoSPMapper.class);
    }

    @Bean(name = "relTipoTrabajoSPDAO")
    @SessionScope
    public RelTipoTrabajoSPMapper createRelTipoTrabajoSPDAO() {
        return getMapper(RelTipoTrabajoSPMapper.class);
    }

    @Bean(name = "codigoPostalGEDAO")
    @SessionScope
    public CodigoPostalGEMapper createCodigoPostalGEDAO() {
        return getMapper(CodigoPostalGEMapper.class);
    }

    @Bean(name = "felixPRDAO")
    @SessionScope
    public FelixPRMapper createFelixPRDAO() {
        return getMapper(FelixPRMapper.class);
    }

    @Bean(name = "messageMQDAO")
    @SessionScope
    public MessageMQMapper createMessageMQDAO() {
        return getMapper(MessageMQMapper.class);
    }

    @Bean(name = "listenerMQDAO")
    @SessionScope
    public ListenerMQMapper createListenerMQDAO() {
        return getMapper(ListenerMQMapper.class);
    }

    @Bean(name = "queueMQDAO")
    @SessionScope
    public QueueMQMapper createQueueMQDAO() {
        return getMapper(QueueMQMapper.class);
    }

    // ================================
    // Exclusivos gosbilling
    // ================================
    @Bean(name = "franConsumoRADAO")
    @SessionScope
    public FranConsumoRAMapper createFranConsumoRADAO() {
        return getMapper(FranConsumoRAMapper.class);
    }

    @Bean(name = "operacionesQEDAO")
    @SessionScope
    public OperacionesQEMapper createOperacionesQEDAO() {
        return getMapper(OperacionesQEMapper.class);
    }

    @Bean(name = "usuarioUSDAO")
    @SessionScope
    public UsuarioUSMapper createUsuarioUSDAO() {
        return getMapper(UsuarioUSMapper.class);
    }

    @Bean(name = "versionesDAO")
    @SessionScope
    public VersionesMapper createVersionesDAO() {
        return getMapper(VersionesMapper.class);
    }
}
