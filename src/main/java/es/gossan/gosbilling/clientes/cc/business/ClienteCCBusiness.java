package es.gossan.gosbilling.clientes.cc.business;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.abonado.cc.bean.atenea.GetUpdateCustomerRequest;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.alarmas.ra.business.IAlarmasRABusiness;
import es.gossan.gosbilling.alarmas.ra.dto.AlarmasRADTO;
import es.gossan.gosbilling.almacen.cc.business.IIVStocksAtributosCCBusiness;
import es.gossan.gosbilling.clientes.cc.bean.TipoCliente;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.ClienteCCMapper;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IReferenciasRemesaCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CarteraUpdatePayInfoDTO;
import es.gossan.gosbilling.cobros.co.dto.ReferenciasRemesaCODTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import es.gossan.gosbilling.direccion.cc.business.ITipoCalleCCBusiness;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.facturas.bi.business.IClientesBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IndicadorActuacion;
import es.gossan.gosbilling.facturas.bi.dto.CatImpositivaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.ge.business.IOperacionesLogGEBusiness;
import es.gossan.gosbilling.ge.dto.TipoImpresionGEDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.gosbilling.integration.intranet.business.IUserIntranetBusiness;
import es.gossan.gosbilling.integration.mq.business.IMessageMQBusiness;
import es.gossan.gosbilling.integration.mq.dto.ConstantesMQ;
import es.gossan.gosbilling.integration.mq.dto.MessageMQDTO;
import es.gossan.gosbilling.integration.mq.dto.QueueMQDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.lucene.business.IGosLuceneBusiness;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.cc.dto.CATClienteDTO;
import es.gossan.gosbilling.param.cc.dto.GRPImpresionDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.gosbilling.provision.pr.bean.IProvisionStatus;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;
import es.gossan.gosbilling.validaciones.cc.ContextoValidacion;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;

public class ClienteCCBusiness extends AdapterBasicBusiness<ClienteCCDTO, ClienteCCMapper> implements IClienteCCBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = 7362407214554325098L;
    private static final Logger logger = Logger.getLogger(ClienteCCBusiness.class);

    private IDireccionClienteCCBusiness direccionClienteCCBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;
    private ILogCCBusiness logCCBusiness;
    private IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private ContextoValidacion contextoValidacion;
    private ITipoCalleCCBusiness tipoCalleCCBusiness;
    private IOperacionesLogGEBusiness operacionesLogGEBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness;
    private IAlarmasRABusiness alarmasRABusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private IUserIntranetBusiness userIntranetBusiness;
    private CreateAteneaFactory createAteneaFactory;
    private IProvisionStatus provisionStatus;

    private IGosLuceneBusiness gosLuceneBusiness; // operacionesLogGEBusiness
    private IMessageMQBusiness messageMQBusiness;

    // Creo estas variables para saber si en el After Modify tengo que eliminar y/o crear el usuario en la Intranet
    // Estas variables tomarán valor en Before Modify
    private String userIntranetOld = null;
    private String userIntranetNew = null;

    public void init() {
    }

    private void createMessage(ClienteCCDTO dto, Long queue) throws BusinessException, RuleException {

        if (dto.getDomain() != null) {
            messageMQBusiness.create(new MessageMQDTO(String.format("{\"%s\": %d, \"%s\": %d}", ConstantesMQ.AttributesJSON.COD_CLIENTE, dto.getId(),
                    ConstantesMQ.AttributesJSON.DOMAIN, dto.getDomain()), new QueueMQDTO(queue)));
        } else {
            messageMQBusiness.create(
                    new MessageMQDTO(String.format("{\"%s\": %d}", ConstantesMQ.AttributesJSON.COD_CLIENTE, dto.getId()), new QueueMQDTO(queue)));
        }
    }

    @Override
    protected void securityCreate(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityCreate(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ALTA_CLIENTE)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityModify(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityModify(dto);

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_CLIENTE)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityDelete(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityDelete(dto);
        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ELIMINAR_CLIENTE)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void securityFindId(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.securityFindId(dto);
        GosUser user = JSFUtils.instance.getUser();
        if (user.getDominios() != null && !user.getDominios().isEmpty() && dto != null && !GosPermisosEnum.estaEnElDominio(dto.getDomain())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }
    }

    @Override
    protected void beforeCreate(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        if (dto.getCodSec() == null || dto.getCodSec().longValue() == 0) {
            if (Boolean.TRUE.equals(dto.getModoCodigoCliente())) {
                if (dto.getId() == null || dto.getId().longValue() < 0) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_COD_OBLIGATORIO));
                }
            } else {
                ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CC_CLIENTE_SECUENCE);

                if (param == null || StringUtils.isBlank(param.getValor())) {
                    try {
                        dto.setId(getDao().nextId());
                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                    }
                } else {
                    try {
                        dto.setId(getDao().secuenceId());
                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                    }
                }
            }
            dto.setCodSec(1l);
            dto.setCodTipcliente(0l);
            dto.setFecAlta(new Date());
            dto.setFecDesde(new Date());
            // TODO: Pendiente de ver la implicación real de dichos campos.
            dto.setIndActuacion(0);// no se utiliza, da igual el valor
            dto.setIndAlta(0);

            if (dto.getDomain() != null) {
                if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)) {
                    GosUser user = JSFUtils.instance.getUser();
                    boolean encontrado = false;
                    for (DomainDTO d : user.getDominios()) {
                        if (d.getId().equals(dto.getDomain())) {
                            encontrado = true;
                            break;
                        }
                    }
                    if (!encontrado) {
                        throw new RuleException(
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_DOMINIO_OBLIGATORIO));
                    }
                }
            } else {
                GosUser user = JSFUtils.instance.getUser();
                if (user.getDominios() != null && !user.getDominios().isEmpty()) {
                    dto.setDomain(user.getDominios().get(0).getId());
                    for (DomainDTO d : user.getDominios()) {
                        if (d.getDf() != null && d.getDf().intValue() == 1) {
                            dto.setDomain(d.getId());
                            break;
                        }
                    }
                } else {
                    dto.setDomain(null);
                }
            }

        }

        if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() > 0
                && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            dto.setTxtNumformatopago(StringUtils.upperCase(StringUtils.replace(dto.getTxtNumformatopago(), "-", "")));
        }

        contextoValidacion.obtenerValidadorCliente().validar(dto);

        dto.setTxtEmail(StringUtils.lowerCase(StringUtils.trim(dto.getTxtEmail())));

        dto.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        dto.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        dto.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        dto.setTxtIndfiscal(StringUtils.upperCase(StringUtils.trim(dto.getTxtIndfiscal())));
        dto.setCodPassTokenSave(System.currentTimeMillis());

        // Valido si el usuario web es válido para la intranet
        if (userIntranetBusiness.isActive() && StringUtils.isNoneBlank(dto.getTxtUsuarioWeb())
                && userIntranetBusiness.find(dto.getTxtUsuarioWeb()) != null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
        }
    }

    @Override
    protected void afterCreate(ClienteCCDTO dto, ClienteCCDTO created) throws RuleException, BusinessException {

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()) {
                    dto.setDireccion(item.getDireccion());
                }
                item.setCliente(created);
                direccionClienteCCBusiness.create(item);
            }
        }

        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (ClienteAtributoCCDTO atrib : dto.getAtributos()) {
                atrib.setCliente(dto);
                clienteAtributoCCBusiness.persistir(atrib);
            }
        }

        if (dto.getCodClienteP() != null) {
            ClienteCCDTO cliente = new ClienteCCDTO();
            cliente.setCodClienteP(dto.getCodClienteP());
            cliente.setCodTipcliente(TipoCliente.CON_HIJOS.getValue());
            try {
                getDao().updateSubnivel(cliente);
            } catch (GossanMapperException e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (SQLException sql) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
            }
        }

        createBICliente(dto);

        if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.GRANOLLERS)
                || StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.ESTABANELL)) {
            if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() > 0) {
                ReferenciasRemesaCODTO rrco = new ReferenciasRemesaCODTO();
                rrco.setCodCliente(dto.getId());
                rrco.setTxtCtaAct(dto.getTxtNumformatopago());
                referenciasRemesaCOBusiness.create(rrco);
            }
        }

        if (dto.getAlarmas() != null) {
            for (AlarmasRADTO a : dto.getAlarmas()) {
                a.setCliente(dto);
                alarmasRABusiness.create(a);
            }
        }

        LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
        logDTO.setClase(ClienteCCBusiness.class);
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.CREAR.name());
        logCCBusiness.create(logDTO);

        gosLuceneBusiness.indexarCliente(dto);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ALTA_CLIENTE);

        createMessage(dto, ConstantesMQ.Queues.CREAR_CLIENTE);

        // Realizo aquí la gestion con la Intranet para evitar una inconsistencia de datos por rollback
        if (userIntranetBusiness.isActive() && StringUtils.isNoneBlank(created.getTxtUsuarioWeb())) {
            userIntranetBusiness.create(created.getTxtUsuarioWeb());
        }
    }

    private void createBICliente(ClienteCCDTO dto) throws BusinessException, RuleException {
        // cliente
        ClientesBIDTO bicliente = toBIDTO(dto);
        try {
            List<PeriodosBIDTO> list = null;
            list = getDao().obtenerPeriodoCliente(dto);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }

            clientesBIBusiness.create(bicliente);

            GregorianCalendar gc = new GregorianCalendar();
            gc.setTime(dto.getFecDesde());
            gc.add(GregorianCalendar.MONTH, +1);

            ClienteCCDTO filtro = new ClienteCCDTO();
            filtro.setCodCliente(dto.getCodCliente());
            filtro.setFecDesde(gc.getTime());
            filtro.setFecHasta(null);

            filtro.setCiclo(new CiclosBIDTO(dto.getCiclo().getId()));

            list = getDao().obtenerPeriodoCliente(filtro);
            if (list != null && !list.isEmpty()) {
                PeriodosBIDTO p = list.get(0);
                bicliente.setCodPeriodo(p.getId());
                bicliente.setFecHasta(p.getFecHasta());
                bicliente.setFecDesde(p.getFecDesde());
            }
            clientesBIBusiness.create(bicliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public ClientesBIDTO toBIDTO(final ClienteCCDTO dto) throws BusinessException, RuleException {
        Long vNumDiasVenc;

        ClientesBIDTO cliBI = new ClientesBIDTO();
        cliBI.setCodCliente(dto.getId());
        cliBI.setAgrupacion(dto.getAgrupacion());
        cliBI.setCatCliente(dto.getCatCliente());
        cliBI.setCatImpositiva(dto.getCatImpositiva());
        cliBI.setCodClienteP(dto.getCodClienteP());
        cliBI.setCodTipcliente(dto.getCodTipcliente());
        cliBI.setNumSerie(dto.getNumSerie());

        cliBI.setCiclo(dto.getCiclo());

        cliBI.setGrpImpresion(dto.getGrpImpresion());
        cliBI.setTipoImpresion(dto.getTipoImpresion());

        cliBI.setFormapago(dto.getFormapago());
        cliBI.setTxtNumformatopago(dto.getTxtNumformatopago());
        cliBI.setIndActuacion(IndicadorActuacion.ALTA_CLIENTE.getValue());
        cliBI.setIndAlta(StringUtils.isBlank(dto.getTxtTitular()) ? 0 : 2);
        cliBI.setIndFacturable(dto.getIndFacturable());
        cliBI.setIndFacturado(0l);

        if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLIENTE_NUM_DIASVENC_LIBRE) != null) {
            try {
                vNumDiasVenc = Long.parseLong(dto.getNumDiasvenc());
            } catch (java.lang.NumberFormatException e) {
                vNumDiasVenc = 1l;
            }

            if (vNumDiasVenc < 0) {
                vNumDiasVenc = -1l;
            } else if (vNumDiasVenc == 0) {
                vNumDiasVenc = 1l;
            }

            cliBI.setNumDiasvenc(vNumDiasVenc);
        } else {
            if (StringUtils.equalsIgnoreCase(dto.getNumDiasvenc(), "-1")) {
                cliBI.setNumDiasvenc(-1l);
            } else {
                cliBI.setNumDiasvenc(1l);
            }
        }

        cliBI.setCodPostal(dto.getDireccion().getCodPostal());
        cliBI.setLocalidad(dto.getDireccion().getLocalidad());
        // ojo tipo calle no tiene xq venir actualizadooo buscar en bbdd y listo.
        dto.getDireccion().setTipoCalle(tipoCalleCCBusiness.findById(dto.getDireccion().getTipoCalle()));
        cliBI.setTxtCalle(StringUtils.trim(DireccionCCConverter.generarCalle(dto.getDireccion())));

        cliBI.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        cliBI.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        cliBI.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        cliBI.setTxtIndfiscal(StringUtils.trim(dto.getTxtIndfiscal()));

        return cliBI;
    }

    @Override
    protected void beforeModify(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        ClienteCCDTO clienteOld = null;
        try {
            clienteOld = new ClienteCCDTO();
            clienteOld.setId(dto.getId());
            clienteOld = getDao().getById(clienteOld);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

        if (!UtilsEnum.instance.equalsObject(clienteOld.getDomain(), dto.getDomain())
                && !GosPermisosEnum.tienePermiso(GosPermisosEnum.ASIGNAR_DOMINIOS_CLIENTES)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        contextoValidacion.obtenerValidadorCliente().validar(dto);
        if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() > 0
                && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            dto.setTxtNumformatopago(StringUtils.upperCase(StringUtils.replace(dto.getTxtNumformatopago(), "-", "")));
        }

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()) {
                    dto.setDireccion(item.getDireccion());
                }
            }
        }

        dto.setTxtNombre(StringUtils.trim(dto.getTxtNombre()));
        dto.setTxtApellido(StringUtils.trim(dto.getTxtApellido()));
        dto.setTxtLastApellido(StringUtils.trim(dto.getTxtLastApellido()));
        dto.setTxtIndfiscal(StringUtils.upperCase(StringUtils.trim(dto.getTxtIndfiscal())));
        dto.setCodPassTokenSave(System.currentTimeMillis());

        /*
         * Si hay cargos pendiente de cobro asociado al cliente actualizamoos el txtNumformaPago de cartega con el txtNumformaPago del cliente
         */
        if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() > 0
                && clienteOld.getFormapago() != null && clienteOld.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() > 0
                && StringUtils.isNoneBlank(dto.getTxtNumformatopago()) && StringUtils.isNotBlank(clienteOld.getTxtNumformatopago())
                && (dto.getFormapago().getId() != clienteOld.getFormapago().getId()
                        || !dto.getTxtNumformatopago().equalsIgnoreCase(clienteOld.getTxtNumformatopago()))) {
            CarteraCODTO cartera = null;

            cartera = new CarteraCODTO();
            cartera.setCodCliente(clienteOld.getId());
            cartera.setIndFormapago(clienteOld.getFormapago().getId());
            cartera.setTxtNumformatopago(clienteOld.getTxtNumformatopago());

            carteraCOBusiness.changeFormaPago(new CarteraUpdatePayInfoDTO(cartera, dto.getFormapago()));
            carteraCOBusiness.changeIBAN(new CarteraUpdatePayInfoDTO(cartera, dto.getTxtNumformatopago()));
        }

        // Valido si el usuario web es válido para la intranet
        if (userIntranetBusiness.isActive() && !StringUtils.equals(clienteOld.getTxtUsuarioWeb(), dto.getTxtUsuarioWeb())) {

            if (StringUtils.isNotBlank(dto.getTxtUsuarioWeb()) && userIntranetBusiness.find(dto.getTxtUsuarioWeb()) != null) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_USU_WEB_UNICO));
            }

            if (StringUtils.isNotBlank(clienteOld.getTxtUsuarioWeb())) {
                this.userIntranetOld = clienteOld.getTxtUsuarioWeb();
            }

            if (StringUtils.isNotBlank(dto.getTxtUsuarioWeb())) {
                this.userIntranetNew = dto.getTxtUsuarioWeb();
            }
        }
    }

    @Override
    protected ClienteCCDTO doModify(ClienteCCDTO dto) throws BusinessInternalException {
        ClienteCCDTO clienteOld = null;
        try {
            clienteOld = new ClienteCCDTO();
            clienteOld.setId(dto.getId());
            clienteOld = getDao().getById(clienteOld);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

        dto.setUpdated(Boolean.FALSE);

        if (clienteOld.getFecBaja() != null) {
            if (!clienteOld.equals(dto)) {
                super.doModify(dto);
                clientesBIBusiness.modify(toBIDTO(dto));
            }
        } else {
            if (!clienteOld.equals(dto)) {
                clienteOld.setFecHasta(new Date());
                super.doModify(clienteOld);
                dto.setFecDesde(new Date());
                dto.setFecHasta(null);
                dto.setCodSec(null);
                dto = super.doCreate(dto);

                // ojo con las fechas
                clientesBIBusiness.modify(toBIDTO(dto));

                dto.setUpdated(Boolean.TRUE);
            } else {
                clientesBIBusiness.updateDir(toBIDTO(dto));
            }
        }
        return dto;
    }

    @Override
    protected void afterModify(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);

        if (dto.getDirecciones() != null && !dto.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO item : dto.getDirecciones()) {
                if (item.getDireccion().getId() == null || item.getDireccion().getId().longValue() == 0l) {
                    item.setCliente(dto);
                    direccionClienteCCBusiness.create(item);
                } else {
                    if (item.isBorrar()) {
                        if (item.getDireccion() == null || item.getDireccion().getTipoDireccion() == null
                                || item.getDireccion().getTipoDireccion().getId() == null
                                || item.getDireccion().getTipoDireccion().getId().longValue() == 0l) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                                    new Exception("Faltan datos de la dirección para poder eliminar el registro."));
                        } else {
                            if (item.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor()) {
                                throw new RuleException(
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTES_CC_DIR_ERASABLE));
                            } else {
                                direccionClienteCCBusiness.delete(item);
                            }
                        }
                    } else {
                        direccionClienteCCBusiness.modify(item);
                    }
                }
            }
        }

        ClienteAtributoCCDTO filtro = new ClienteAtributoCCDTO();
        filtro.setCliente(dto);
        ClienteAtributoCCDTO aux = null;
        List<ClienteAtributoCCDTO> atribOrig = clienteAtributoCCBusiness.obtenerAtributosCliente(filtro);
        if (dto.getAtributos() != null && !dto.getAtributos().isEmpty()) {
            for (ClienteAtributoCCDTO atrib : dto.getAtributos()) {

                // comprobamos que no se genere registros historicos inutiles.
                if (atrib.getAtributo().getHistorico() != null && atrib.getAtributo().getHistorico().equals(1) && atribOrig != null
                        && !atribOrig.isEmpty()) {
                    aux = null;
                    for (ClienteAtributoCCDTO item : atribOrig) {
                        if (item.getAtributo().getId().equals(atrib.getAtributo().getId())) {
                            aux = item;
                            break;
                        }
                    }

                    // Si ya existe en bbdd sólo modificamos si han cambiado sus valores.
                    if (aux != null) {
                        if (!StringUtils.equals(aux.getName(), atrib.getName())
                                || (aux.getFecValor() != null && !aux.getFecValor().equals(atrib.getFecValor()))
                                || aux.getFecValor() == null && atrib.getFecValor() != null) {
                            atrib.setCliente(dto);
                            clienteAtributoCCBusiness.persistir(atrib);
                        }
                    } else {
                        atrib.setCliente(dto);
                        clienteAtributoCCBusiness.persistir(atrib);
                    }
                } else {
                    atrib.setCliente(dto);
                    clienteAtributoCCBusiness.persistir(atrib);
                }
            }
        }

        cambiociclocliente(dto);

        if (StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.GRANOLLERS)
                || StringUtils.equalsIgnoreCase(GosSystemEnum.instance.value(GosSystemEnum.CLIENTE_ID), Constantes.ClienteId.ESTABANELL)) {
            if (dto.getFormapago() != null && dto.getFormapago().getCodN19() != null && dto.getFormapago().getCodN19() > 0) {
                ReferenciasRemesaCODTO rrco = new ReferenciasRemesaCODTO();
                rrco.setCodCliente(dto.getId());
                rrco = referenciasRemesaCOBusiness.findById(rrco);
                if (rrco == null) {
                    rrco = new ReferenciasRemesaCODTO();
                    rrco.setCodCliente(dto.getId());

                    rrco.setTxtCtaAct(dto.getTxtNumformatopago());
                    referenciasRemesaCOBusiness.create(rrco);
                } else {
                    if (!StringUtils.equalsIgnoreCase(dto.getTxtNumformatopago().trim(), rrco.getTxtCtaAct().trim())) {
                        rrco.setTxtCtaAct(dto.getTxtNumformatopago());
                        referenciasRemesaCOBusiness.actualizarCuenta(rrco);
                    }
                }
            }
        }

        if (dto.getAtributosEliminar() != null && !dto.getAtributosEliminar().isEmpty()) {
            for (ClienteAtributoCCDTO c : dto.getAtributosEliminar()) {
                clienteAtributoCCBusiness.delete(c);
            }
        }

        if (Boolean.TRUE.equals(dto.getUpdated()) && provisionStatus.isActive(ProvisionEnum.ATENEA) && esClienteAtenea(dto)
                && estanModificadosDatosAtenea(dto)) {

            comprobarAbobadosAteneaSinInstalar(dto);

            try {
                Optional<AteneaServiceFactory> ateneafactory = createAteneaFactory.getInstance(Optional.of(new DomainDTO(dto.getDomain())));
                if (!ateneafactory.isPresent())
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));
                ateneafactory.get().createCustomerService().updateCustomer(GetUpdateCustomerRequest.from.customer(dto));
            } catch (AteneaDataException adex) {
                throw new RuleException(adex.getMessage());
            }
        }

        LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
        logDTO.setClase(ClienteCCBusiness.class);
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR.name());
        logCCBusiness.create(logDTO);

        gosLuceneBusiness.indexarClienteModificado(dto);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.EDITAR_CLIENTE);

        createMessage(dto, ConstantesMQ.Queues.EDITAR_CLIENTE);

        // Creo, modifico o elimino el usuario en la intranet, lo hago en este punto para evitar inconsistencia de datos por rollback
        if (userIntranetBusiness.isActive()) {
            if (StringUtils.isNotBlank(this.userIntranetOld) && StringUtils.isNotBlank(this.userIntranetNew)) {
                userIntranetBusiness.modidfy(this.userIntranetOld, this.userIntranetNew);
            } else {
                if (StringUtils.isNotBlank(this.userIntranetOld)) {
                    userIntranetBusiness.delete(this.userIntranetOld);
                }

                if (StringUtils.isNotBlank(this.userIntranetNew)) {
                    userIntranetBusiness.create(this.userIntranetNew);
                }
            }
        }
    }

    private boolean estanModificadosDatosAtenea(ClienteCCDTO dto) throws BusinessException {
        try {
            ClienteCCDTO entity = getDao().versionAnteriorCliente(new ClienteCCDTO(dto.getId()));
            return !StringUtils.equals(dto.getTxtNombre(), entity.getTxtNombre()) //
                    || !StringUtils.equals(dto.getTxtApellido(), entity.getTxtApellido()) //
                    || !StringUtils.equals(dto.getTxtLastApellido(), entity.getTxtLastApellido()) //
                    || !StringUtils.equals(dto.getTxtIndfiscal(), entity.getTxtIndfiscal()) //
                    || !UtilsEnum.instance.equalsBASICDTO(dto.getNacionalidad(), entity.getNacionalidad()) //
                    || !UtilsEnum.instance.equalsBASICDTO(dto.getTipoIdentificador(), entity.getTipoIdentificador()); //
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

    }

    public boolean esClienteAtenea(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos del cliente");
        }

        try {
            return getDao().tieneAbonadosAtenea(new ClienteCCDTO(dto.getId())) > 0;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    private void comprobarAbobadosAteneaSinInstalar(ClienteCCDTO dto) throws BusinessException, RuleException {

        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos del cliente");
        }

        List<String> listTxtTerminal = null;
        try {
            listTxtTerminal = getDao().tieneAbonadosAteneaSinInstalar(new ClienteCCDTO(dto.getId()));
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        if (listTxtTerminal != null && !listTxtTerminal.isEmpty()) {
            StringBuilder sbuild = new StringBuilder();
            for (String terminal : listTxtTerminal) {
                sbuild.append(",").append(terminal);
            }
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_EDITAR_CLIENTE_ATENEA_ABONADO_SIN_INSTALAR,
                    sbuild.substring(1)));
        }
    }

    @Override
    protected void afterFindById(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.afterFindById(dto);
        List<DireccionClienteCCDTO> list = null;

        if (direccionClienteCCBusiness != null) {
            DireccionClienteCCDTO filtro = new DireccionClienteCCDTO();
            filtro.setCliente(dto);
            list = direccionClienteCCBusiness.find(filtro);

            dto.setDirecciones(list);
        }
    }

    @Override
    protected void afterFind(List<ClienteCCDTO> dto) throws RuleException, BusinessException {
        super.afterFind(dto);
        // DireccionClienteCCDTO filtro = null;

        // if (dto != null && !dto.isEmpty()) {
        //
        // for (ClienteCCDTO cliente : dto) {
        // filtro = new DireccionClienteCCDTO();
        // filtro.setCliente(cliente);
        // cliente.setDirecciones(direccionClienteCCBusiness.find(filtro));
        // }
        //
        // }
    }

    @Override
    protected void beforeFindById(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.beforeFindById(dto);

    }

    @Override
    protected ClienteCCDTO beforeFind(ClienteCCDTO dto) throws RuleException, BusinessException {
        GosUser gu = JSFUtils.instance.getUser();
        if (gu.getDominios() != null) {
            dto.setListadoDominio(gu.getDominios());
        }

        return dto;
    }

    @Override
    protected void afterDelete(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);

        LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
        logDTO.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR.name());
        logDTO.setClase(ClienteCCBusiness.class);
        logCCBusiness.create(logDTO);

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.ELIMINAR_CLIENTE);

        // Elimino el usuario de la intranet, lo hago en este punto para evitar inconsistencia de datos por rollback
        if (userIntranetBusiness.isActive() && StringUtils.isNotBlank(dto.getTxtUsuarioWeb())) {
            userIntranetBusiness.delete(dto.getTxtUsuarioWeb());
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerCodPassToken(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && dto.getId() != null) {
            try {
                dto.setListadoDominio(JSFUtils.instance.getUser().getDominios());
                return getDao().obtenerCodPassToken(dto);
            } catch (Exception e) {
                throw new BusinessException(e.getMessage(), e);
            }
        }
        return null;
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long siguienteCliente(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            ClienteCCDTO clienteTemp = new ClienteCCDTO();

            BeanUtils.copyProperties(clienteTemp, dto);

            clienteTemp.setListadoDominio(JSFUtils.instance.getUser().getDominios());

            return getDao().siguienteCliente(clienteTemp);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long anteriorCliente(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan Parámetros");
        }
        try {
            ClienteCCDTO clienteTemp = new ClienteCCDTO();

            BeanUtils.copyProperties(clienteTemp, dto);

            clienteTemp.setListadoDominio(JSFUtils.instance.getUser().getDominios());

            return getDao().anteriorCliente(clienteTemp);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> obtenerHistoricoCliente(ClienteCCDTO dto) throws BusinessException {
        List<ClienteCCDTO> list = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            list = getDao().obtenerHistoricoCliente(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> obtenerJerarquiaTotal(ClienteCCDTO dto) throws BusinessException {
        List<ClienteCCDTO> padres = null;
        List<ClienteCCDTO> hijos = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            padres = getDao().obtenerPadres(dto);
            hijos = getDao().obtenerHijos(dto);
            if (hijos != null && !hijos.isEmpty()) {
                hijos.remove(0); // borramos el primer nodo que será el propio nodo seleccionado, ya lo tenemos en padres
                if (padres != null) {
                    padres.addAll(hijos);
                } else {
                    padres = hijos;
                }
                hijos = null;
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
        return padres;
    }

    @Override
    public List<ClienteCCDTO> obtenerHijos(ClienteCCDTO dto) throws BusinessException {
        List<ClienteCCDTO> hijos = null;
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            hijos = getDao().obtenerHijos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex.getMessage());
        }
        return hijos;
    }

    @Override
    protected void beforeDelete(ClienteCCDTO dto) throws RuleException, BusinessException {
        super.beforeDelete(dto);
        if (dto.getId() == null || dto.getId().intValue() < 0) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        Long total = 1l;
        try {
            total = getDao().comprobarLlamadasAntesDeBorrar(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        if (total != null && total.longValue() > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_ELIMINAR_CLIENTE_LLAMADAS));
        }
        // limpiamos de bbdd todas las relaciones
        try {
            getDao().deleteIncidenciasPasos(dto);
            getDao().deleteIncidencias(dto);

            getDao().deleteBIAbonadoServicio(dto);
            getDao().deleteBIAbonado(dto);
            getDao().deleteCargos(dto);
            getDao().deleteAbonos(dto);
            getDao().deleteClientesDelegados(dto);
            getDao().deleteClientesDescuentos(dto);
            getDao().deleteFactura(dto);
            getDao().deleteFacturaSimulacion(dto);

            getDao().deleteBIClientes(dto);
            // getDao().deleteOperaciones(dto);
            getDao().deleteAbonadoArticulo(dto);
            getDao().deleteAbonadoOBS(dto);
            getDao().deleteAbonadoServicio(dto);
            getDao().deleteAbonadoDescTarif(dto);
            getDao().deleteAbonadoConsumoMinimo(dto);
            getDao().updateStocksAtributos4Del(dto);
            getDao().deleteAbonado(dto);

            getDao().deleteDireccion(dto);
            getDao().deleteDireccionCliente(dto);
            getDao().deleteClienteAtributo(dto);

            getDao().deleteCartera(dto);
            getDao().deleteCancelado(dto);
            getDao().deleteIntroCartera(dto);

            // getDao().deleteQEOperaciones(dto);

            getDao().deleteOrdenLista(dto);
            getDao().deleteOrdenes(dto);

            getDao().deleteRefRemesa(dto);

        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void bajaLogicaCliente(ClienteCCDTO dto) throws BusinessException, RuleException {

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.BAJA_CLIENTE)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {

            dto.setFecBaja(UtilsEnum.instance.limpiarFecha(new Date()));
            dto.setFecHasta(UtilsEnum.instance.limpiarFecha(new Date()));
            dto.setCodPassTokenSave(System.currentTimeMillis());
            if (dto.getCodClienteP() != null) {
                getDao().updatePadreBajaLogica(dto);
            }
            getDao().updateBajaLogica(dto);

            LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
            logDTO.setClase(ClienteCCBusiness.class);
            logDTO.setTxtOperacion(LogCCBusiness.OPERACION.BAJA_LOGICA.name());
            logCCBusiness.create(logDTO);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.BAJA_CLIENTE);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void rehabilitarClienteEnBaja(ClienteCCDTO dto) throws BusinessException, RuleException {

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.REHABILITAR_CLIENTE)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto == null || dto.getCodCliente() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

        try {
            if (dto.getCodClienteP() != null) {
                getDao().updatePadreRehabilitar(dto);
            }

            dto.setFecBaja(null);
            dto.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));
            dto.setFecHasta(null);
            dto.setCodSec(dto.getCodSec() + 1); // el insert ya lo calcula, actualizamos el objeto para que esté sinc con la bbdd.

            FormaPagoCODTO fpago = formaPagoCOBusiness.findById(dto.getFormapago());
            if (!StringUtils.isBlank(dto.getTxtNumformatopago())) {
                if (fpago != null && fpago.getCodN19() != null && fpago.getCodN19() > 0) {
                    String ccc = StringUtils.replace(StringUtils.replace(dto.getTxtNumformatopago(), " ", ""), "-", "");

                    if (ValidateCCCIBAN.instance.validarCCCC(ccc)) {
                        dto.setTxtNumformatopago(ValidateCCCIBAN.instance.getIBAN(ccc));
                    }
                }
            }

            getDao().save(dto);
            clientesBIBusiness.modify(toBIDTO(dto));

            LogCCDTO logDTO = LogCCBusiness.getClienteASLogCCBusiness(dto);
            logDTO.setClase(ClienteCCBusiness.class);
            logDTO.setTxtOperacion(LogCCBusiness.OPERACION.REHABILITAR.name());
            logCCBusiness.create(logDTO);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        operacionesLogGEBusiness.addOperacion(IOperacionesLogGEBusiness.USERTASK.REHABILITAR_CLIENTE);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> threadFind(ClienteCCDTO dto) throws BusinessException {
        if (dto == null)
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode(), "Faltan parametros");
        try {
            return this.doFind(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Boolean nombreUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || StringUtils.isBlank(dto.getTxtNombre()) || StringUtils.isBlank(dto.getTxtApellido())
                || StringUtils.isBlank(dto.getTxtLastApellido())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            Long count = getDao().nombreUnico(dto);
            return count != null && count.longValue() > 0;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    public void validarCodigo(ClienteCCDTO dto) throws RuleException, BusinessException {
        if (dto == null || dto.getId() == null || dto.getId().longValue() <= 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_CLIENTE_COD_NO_VALIDO));
        }

        // 1 comprobar que no supera el código máximo de cliente, de
        // Long max = null;
        // try {
        // max = getDao().nextId();
        // } catch (Exception e) {
        // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "No se puede obtener el siguiente id del cliente");
        // }
        //
        // if (dto.getId().longValue() >= max.longValue()) {
        // throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_CLIENTE_COD_NO_VALIDO));
        // }
        // max = null;

        // 2 comprobar que no esta en uso
        Integer total = null;
        try {
            total = getDao().existe(dto);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Error al comprobar si existe el cliente");
        }
        if (total != null && total > 0) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EDITAR_CLIENTE_COD_EN_USO));
        }

    }

    private void cambiociclocliente(ClienteCCDTO cliente) throws BusinessException {
        try {
            // ClientesBIDTO clientebi = new ClientesBIDTO(cliente.getId());
            // clientebi = clientesBIBusiness.findById(clientebi);
            //
            // if (clientebi.getCiclo() != null && clientebi.getCiclo().getId() != null
            // && !clientebi.getCiclo().getId().equals(cliente.getCiclo().getId())) {
            //
            if (cliente.isCicloModificado()) {
                getDao().updateCambioCicloCCAbonado(cliente);
                getDao().updateCambioCicloBIAbonado(cliente);
                getDao().updateCambioCicloRAAcumulado(cliente);
                getDao().updateCambioCicloRALlamada(cliente);
                getDao().updateCambioCicloBICargos(cliente);
                getDao().updateCambioCicloCCCliente(cliente);
                getDao().updateCambioCicloBICliente(cliente);
                getDao().updateCambioCicloRAAlarmas(cliente);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarNombreUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNombre())) {
            try {
                return getDao().buscarNombreUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarTelefono1Unico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNumtelf1())) {
            try {
                return getDao().buscarTelefono1Unico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarTelefono2Unico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNumtelf2())) {
            try {
                return getDao().buscarTelefono2Unico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarDNIUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtIndfiscal())) {
            try {
                return getDao().buscarDNIUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarCCCUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtNumformatopago())) {
            try {
                return getDao().buscarCCCUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<Long> buscarMAILUnico(ClienteCCDTO dto) throws BusinessException {
        if (dto != null && !StringUtils.isBlank(dto.getTxtEmail())) {
            try {
                return getDao().buscarMAILUnico(dto);
            } catch (Exception ex) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
            }
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void eliminarReferenciasSEPA(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().eliminarReferenciasSEPA(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> obtenerClientesHijos(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getCodClienteP() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            return getDao().obtenerClientesHijos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public boolean perteneceAUnaJerarquia(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetro");
        }
        try {
            Long count = getDao().perteneceAUnaJerarquia(cliente);
            return count != null && count.longValue() > 0;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void deshacerJerarquia(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetro");
        }
        try {
            getDao().deshacerJerarquiaNodo(cliente);
            getDao().deshacerJerarquiaHijos(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> existeClientePotencial(ClienteCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
        try {
            return getDao().existeClientePotencial(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<ClienteCCDTO> existeDireccionClientePotencial(ClienteCCDTO dto) throws BusinessException {
        if (dto == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan datos");
        }
        try {
            return getDao().existeDireccionClientePotencial(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void altaClientePotencial(ClienteCCDTO dto) throws BusinessException, RuleException {
        List<ClienteAtributoCCDTO> vClienteAtributos;

        ParamGSDTO param = null;
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_CLIENTE);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setCatCliente(new CATClienteDTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_GRP_IMPRESION);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setGrpImpresion(new GRPImpresionDTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_FORMA_PAGO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setFormapago(new FormaPagoCODTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_IMPOSTIVA);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setCatImpositiva(new CatImpositivaBIDTO(Long.parseLong(param.getValor())));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CAT_IMPRESION);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setTipoImpresion(new TipoImpresionGEDTO(Long.parseLong(param.getValor()), null));
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CLI_POT_CICLO);
        if (param != null && !StringUtils.isBlank(param.getValor())) {
            dto.setCiclo(new CiclosBIDTO(Long.parseLong(param.getValor())));
        }

        dto.setCodTipcliente(TipoCliente.SIN_HIJOS.getValue());
        dto.setNumDiasvenc("1");
        dto.setFecAlta(new Date());
        dto.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));

        dto.setIndFacturable(1);

        dto.setDirecciones(new ArrayList<DireccionClienteCCDTO>());
        dto.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.FACTURACION.getValor(), null));
        dto.getDirecciones().add(new DireccionClienteCCDTO(dto, dto.getDireccion()));
        dto.setDireccion(UtilsEnum.instance.clone(dto.getDireccion()));
        dto.getDireccion().setId(null);
        dto.getDireccion().setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.INSTALACION.getValor(), null));
        dto.getDirecciones().add(new DireccionClienteCCDTO(dto, dto.getDireccion()));
        dto.setCodSec(null);
        /*
         * Establezco el atríbuto para indicar que es un cliente potencial
         */
        vClienteAtributos = new ArrayList<ClienteAtributoCCDTO>();
        vClienteAtributos
                .add(new ClienteAtributoCCDTO(dto.getCodCliente(), dto.getCodSec(), Constantes.ATRIBUTO_CLIENTE_POTENCIAL, (long) 1, "Si", null));
        vClienteAtributos
                .add(new ClienteAtributoCCDTO(dto.getCodCliente(), dto.getCodSec(), Constantes.ATRIBUTO_COMERCIAL_CLIENTE, (long) 1, "", null));

        dto.setAtributos(vClienteAtributos);

        create(dto);

        // if (dto.getAbonados() != null && !dto.getAbonados().isEmpty()) {
        // for (AbonadosCCDTO item : dto.getAbonados()) {
        // item.setTxtTerminal(item.getPaquete().getAgrupaciones() + "." + String.valueOf(dto.getId()));
        // item.setFecDesde(UtilsEnum.instance.limpiarFecha(new Date()));
        // item.setCliente(dto);
        // item.setDireccion(dto.getDireccion());
        // abonadosCCBusiness.create(item);
        // }
        // }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public ClienteCCDTO clienteBasicoPorID(ClienteCCDTO dto) throws BusinessException {
        if (dto == null || dto.getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        try {

            return getDao().clienteBasicoPorID(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Boolean clienteConPaqueteSeleccionado(ClienteCCDTO dto) throws BusinessException {
        Long count = null;
        if (dto == null || dto.getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        try {

            count = getDao().clienteConPaqueteSeleccionado(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
        return count != null && count.longValue() > 0;
    }

    @Deprecated
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public String obtenerLocale(ClienteCCDTO cliente) {
        Locale locale = findLocale(cliente, null);

        return locale == null ? "" : "_" + locale.toString();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Locale findLocale(ClienteCCDTO cliente) {
        return findLocale(cliente, null);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Locale findLocale(ClienteCCDTO cliente, Locale localeDefault) {
        try {
            ParamGSDTO vParam = null;
            String[] vLanguageCountry = null;
            ClienteAtributoCCDTO vClienteAtributo = null;
            List<ClienteAtributoCCDTO> vClienteAtributos = null;

            if (cliente != null) {
                vClienteAtributo = new ClienteAtributoCCDTO();
                vClienteAtributo.setCliente(cliente);
                vClienteAtributo.setAtributo(new AtributosDTO(Constantes.ATRIBUTO_LOCALE_CLIENTE));
                vClienteAtributos = clienteAtributoCCBusiness.find(vClienteAtributo);

                if (vClienteAtributos != null && !vClienteAtributos.isEmpty()) {
                    vLanguageCountry = StringUtils.split(vClienteAtributos.get(0).getValue(), "_");
                } else {
                    vParam = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LOCALE_FECHA_EFMAIL);

                    if (vParam != null && !StringUtils.isBlank(vParam.getValor())) {
                        vLanguageCountry = StringUtils.split(vParam.getValor(), "_");
                    }
                }
            }

            if (vLanguageCountry != null && vLanguageCountry.length == 2) {
                return new Locale(vLanguageCountry[0], vLanguageCountry[1]);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        return localeDefault;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public List<AbonadosCCDTO> obtenerAbonadosPaquetesBuscador(ClienteCCDTO cliente) throws BusinessException {
        List<AbonadosCCDTO> abonados = new ArrayList<>();
        try {
            List<String> paquetes = getDao().obtenerAbonadosPaquetesBuscador(cliente);
            if (paquetes != null) {
                AbonadosCCDTO ab = null;
                for (String p : paquetes) {
                    ab = new AbonadosCCDTO();
                    ab.setPaquete(new PaquetesMKDTO());
                    ab.getPaquete().setName(p);
                    abonados.add(ab);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return abonados;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public ClienteCCDTO obtenerClienteMail(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null)
            return null;
        try {
            return getDao().obtenerClienteMail(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerCategoriaImpostiva(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null)
            return null;
        try {
            return getDao().obtenerCategoriaImpostiva(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long obtenerZonaImpostiva(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null)
            return null;
        try {
            return getDao().obtenerZonaImpostiva(cliente);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public boolean esClientePotencial(ClienteCCDTO cliente) throws BusinessException, RuleException {

        if (cliente == null || cliente.getId() == null)
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "id"));

        List<ClienteAtributoCCDTO> atributos = clienteAtributoCCBusiness
                .find(new ClienteAtributoCCDTO(cliente, new AtributosDTO(Constantes.ATRIBUTO_CLIENTE_POTENCIAL)));

        if (atributos != null && !atributos.isEmpty()) {

            ClienteAtributoCCDTO atributoClientePotencial = atributos.get(0);

            for (String afirmacion : Constantes.Values.CONFIRMACION_POSITIVA) {
                if (StringUtils.equalsIgnoreCase(afirmacion, atributoClientePotencial.getName()))
                    return true;
            }
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Optional<DomainDTO> obtenerDominio(ClienteCCDTO cliente) throws BusinessException {
        if (cliente == null || cliente.getId() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parámetro");
        }
        try {
            Long domainId = getDao().obtenerDominio(cliente);
            if (domainId != null) {
                DomainDTO domain = new DomainDTO();
                domain.setId(domainId);
                return Optional.of(domain);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
        return Optional.empty();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long minCliente() throws BusinessException {
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();

            cliente.setListadoDominio(JSFUtils.instance.getUser().getDominios());

            return getDao().minCliente(cliente);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long maxCliente() throws BusinessException {
        try {
            ClienteCCDTO cliente = new ClienteCCDTO();

            cliente.setListadoDominio(JSFUtils.instance.getUser().getDominios());

            return getDao().maxCliente(cliente);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    /**
     * @return the direccionClienteCCBusiness
     */
    public IDireccionClienteCCBusiness getDireccionClienteCCBusiness() {
        return direccionClienteCCBusiness;
    }

    /**
     * @param direccionClienteCCBusiness
     *            the direccionClienteCCBusiness to set
     */
    public void setDireccionClienteCCBusiness(IDireccionClienteCCBusiness direccionClienteCCBusiness) {
        this.direccionClienteCCBusiness = direccionClienteCCBusiness;
    }

    /**
     * @return the clienteAtributoCCBusiness
     */
    public IClienteAtributoCCBusiness getClienteAtributoCCBusiness() {
        return clienteAtributoCCBusiness;
    }

    /**
     * @param clienteAtributoCCBusiness
     *            the clienteAtributoCCBusiness to set
     */
    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }

    /**
     * @return the logCCBusiness
     */
    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    /**
     * @param logCCBusiness
     *            the logCCBusiness to set
     */
    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    /**
     * @return the ivStocksAtributosCCBusiness
     */
    public IIVStocksAtributosCCBusiness getIvStocksAtributosCCBusiness() {
        return ivStocksAtributosCCBusiness;
    }

    /**
     * @param ivStocksAtributosCCBusiness
     *            the ivStocksAtributosCCBusiness to set
     */
    public void setIvStocksAtributosCCBusiness(IIVStocksAtributosCCBusiness ivStocksAtributosCCBusiness) {
        this.ivStocksAtributosCCBusiness = ivStocksAtributosCCBusiness;
    }

    /**
     * @return the gosLuceneBusiness
     */
    public IGosLuceneBusiness getGosLuceneBusiness() {
        return gosLuceneBusiness;
    }

    /**
     * @param gosLuceneBusiness
     *            the gosLuceneBusiness to set
     */
    public void setGosLuceneBusiness(IGosLuceneBusiness gosLuceneBusiness) {
        this.gosLuceneBusiness = gosLuceneBusiness;
    }

    /**
     * @return the contextoValidacion
     */
    public ContextoValidacion getContextoValidacion() {
        return contextoValidacion;
    }

    /**
     * @param contextoValidacion
     *            the contextoValidacion to set
     */
    public void setContextoValidacion(ContextoValidacion contextoValidacion) {
        this.contextoValidacion = contextoValidacion;
    }

    /**
     * @return the clientesBIBusiness
     */
    public IClientesBIBusiness getClientesBIBusiness() {
        return clientesBIBusiness;
    }

    /**
     * @param clientesBIBusiness
     *            the clientesBIBusiness to set
     */
    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    /**
     * @return the tipoCalleCCBusiness
     */
    public ITipoCalleCCBusiness getTipoCalleCCBusiness() {
        return tipoCalleCCBusiness;
    }

    /**
     * @param tipoCalleCCBusiness
     *            the tipoCalleCCBusiness to set
     */
    public void setTipoCalleCCBusiness(ITipoCalleCCBusiness tipoCalleCCBusiness) {
        this.tipoCalleCCBusiness = tipoCalleCCBusiness;
    }

    /**
     * @return the operacionesLogGEBusiness
     */
    public IOperacionesLogGEBusiness getOperacionesLogGEBusiness() {
        return operacionesLogGEBusiness;
    }

    /**
     * @param operacionesLogGEBusiness
     *            the operacionesLogGEBusiness to set
     */
    public void setOperacionesLogGEBusiness(IOperacionesLogGEBusiness operacionesLogGEBusiness) {
        this.operacionesLogGEBusiness = operacionesLogGEBusiness;
    }

    /**
     * @return the paramGSBusiness
     */
    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    /**
     * @param paramGSBusiness
     *            the paramGSBusiness to set
     */
    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the referenciasRemesaCOBusiness
     */
    public final IReferenciasRemesaCOBusiness getReferenciasRemesaCOBusiness() {
        return referenciasRemesaCOBusiness;
    }

    /**
     * @param referenciasRemesaCOBusiness
     *            the referenciasRemesaCOBusiness to set
     */
    public final void setReferenciasRemesaCOBusiness(IReferenciasRemesaCOBusiness referenciasRemesaCOBusiness) {
        this.referenciasRemesaCOBusiness = referenciasRemesaCOBusiness;
    }

    public IAlarmasRABusiness getAlarmasRABusiness() {
        return alarmasRABusiness;
    }

    public void setAlarmasRABusiness(IAlarmasRABusiness alarmasRABusiness) {
        this.alarmasRABusiness = alarmasRABusiness;
    }

    public IFormaPagoCOBusiness getFormaPagoCOBusiness() {
        return formaPagoCOBusiness;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }

    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public IUserIntranetBusiness getUserIntranetBusiness() {
        return userIntranetBusiness;
    }

    public void setUserIntranetBusiness(IUserIntranetBusiness userIntranetBusiness) {
        this.userIntranetBusiness = userIntranetBusiness;
    }

    public IMessageMQBusiness getMessageMQBusiness() {
        return messageMQBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setProvisionStatus(IProvisionStatus provisionStatus) {
        this.provisionStatus = provisionStatus;
    }

}
