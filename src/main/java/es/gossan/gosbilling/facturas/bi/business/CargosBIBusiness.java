package es.gossan.gosbilling.facturas.bi.business;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.almacen.cc.bean.TipoOrdenesEnum;
import es.gossan.gosbilling.almacen.cc.business.IIVOrdenesCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVArticulosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenListaCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVOrdenesCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.CargosBIMapper;
import es.gossan.gosbilling.integration.mq.business.IMessageMQBusiness;
import es.gossan.gosbilling.integration.mq.dto.ConstantesMQ;
import es.gossan.gosbilling.integration.mq.dto.MessageMQDTO;
import es.gossan.gosbilling.integration.mq.dto.QueueMQDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.param.sp.dto.EstadosSPDTO;

public class CargosBIBusiness extends AdapterBasicBusiness<CargosBIDTO, CargosBIMapper> implements ICargosBIBusiness {
    /**
     * serial uid
     */
    private static final long serialVersionUID = -5611199036653450248L;

    private ILogCCBusiness logCCBusiness;
    private IIVOrdenesCCBusiness ivOrdenesCCBusiness;
    private IClientesBIBusiness clientesBIBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IMessageMQBusiness messageMQBusiness;

    @Override
    public void init() {
    }

    @Override
    protected void beforeCreate(CargosBIDTO dto) throws RuleException, BusinessException {
        super.beforeCreate(dto);
        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null) {
            dto.setNomUsuarora(user.getUsername());
        }
        if (dto.getNumFactinterno() == null) {
            dto.setNumFactinterno(0l);
        }

        if (dto.getNumCargo() == null) {
            dto.setNumCargo(1l);
        }

        if (dto.getIndDebe() == null) {
            dto.setIndDebe(1);
        }

        if (dto.getCodModulo() == null) {
            dto.setCodModulo(1l);
        }

        if (dto.getNumUnidades() == null) {
            dto.setNumUnidades(1d);
        }

        if (dto.getIndFacturable() == null) {
            dto.setIndFacturable(1);
        }

        if (dto.getFecCargos() == null) {
            dto.setFecCargos(new Date());
        }

        if (dto.getConcepto() != null && StringUtils.equalsIgnoreCase(dto.getConcepto().getName(), dto.getTxtConcepto())) {
            dto.setTxtConcepto("");
        }

        // el facturador necesita que sea un menos -1.
        if (dto.getCodAbonado() == null || dto.getCodAbonado().longValue() == 0) {
            dto.setCodAbonado(-1l);
        }

        ClientesBIDTO cliente = new ClientesBIDTO(dto.getCodCliente());
        cliente.setCodPeriodo(dto.getPeriodo().getId());
        List<ClientesBIDTO> bcList = clientesBIBusiness.find(cliente);

        if (bcList != null && !bcList.isEmpty()) {
            cliente = bcList.get(0);
            if (cliente.getIndFacturado() != null && cliente.getIndFacturado().intValue() > 0) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CARGOS_EXTRA_VAL_PERIODO_FACTURADO,
                        dto.getConcepto().getName(), dto.getPeriodo().toString()));
            }
        } else {
            // duplicara para este periodo si no existe siempre que la fecha sea anterior a la fecha actual
            cliente = clientesBIBusiness.findById(new ClientesBIDTO(dto.getCodCliente()));
            if (cliente != null) {
                List<PeriodosBIDTO> listPeriodos = periodosBIBusiness
                        .find(new PeriodosBIDTO(dto.getPeriodo().getId()).setCodCicloObject(cliente.getCiclo().getId()));
                if (listPeriodos != null && !listPeriodos.isEmpty()) {
                    PeriodosBIDTO periodo = listPeriodos.get(0);
                    if (UtilsEnum.instance.compararFechas(periodo.getFecDesde(), new Date()) <= 0) {
                        cliente = new ClientesBIDTO(dto.getCodCliente()).setCodPeriodoObject(dto.getPeriodo().getId());
                        cliente.setCiclo(new CiclosBIDTO(periodo.getCodCiclo()));
                        cliente.setFecDesde(periodo.getFecDesde());
                        cliente.setFecHasta(periodo.getFecHasta());
                        cliente.setCodPeriodo(periodo.getId());
                        clientesBIBusiness.duplicarCliente(cliente);
                    }

                }
            }

        }

    }

    @Override
    protected void afterCreate(CargosBIDTO dto, CargosBIDTO created) throws RuleException, BusinessException {
        super.afterCreate(dto, created);
        LogCCDTO item = new LogCCDTO();
        item.setCodAbonado(dto.getCodAbonado() != null ? String.valueOf(dto.getCodAbonado()) : null);
        item.setCodCliente(dto.getCodCliente() != null ? String.valueOf(dto.getCodCliente()) : null);
        item.setTxtOperacion(LogCCBusiness.OPERACION.CREAR.name());
        item.setClase(CargosBIBusiness.class);
        item.setDescription(" c:" + String.valueOf(dto.getCodCliente()) + " nej:" + String.valueOf(dto.getId()));
        logCCBusiness.create(item);

        if (dto.getConcepto() != null && StringUtils.isBlank(dto.getTxtConcepto())) {
            dto.setTxtConcepto(dto.getConcepto().getName());
        }

        if (dto.getCodArticulo() != null && dto.getCodAlmacen() != null) {
            IVOrdenesCCDTO orden = new IVOrdenesCCDTO(null,
                    "Generada Automáticamente ~ CE " + new SimpleDateFormat(Constantes.DateFormat.SHORT_PLUS_TIME).format(new Date()));
            orden.setCodOrigen(dto.getCodAlmacen());
            orden.setCodDestino(dto.getCodCliente());
            orden.setIndOrden(TipoOrdenesEnum.ALMACEN_CLIENTE.getValue());
            orden.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            orden.setFecFin(new Date());
            orden.setFecOrden(new Date());
            orden.setArticulos(new ArrayList<IVOrdenListaCCDTO>());

            IVOrdenListaCCDTO linea = new IVOrdenListaCCDTO();
            orden.getArticulos().add(linea);

            linea.setArticulo(new IVArticulosCCDTO(dto.getCodArticulo(), null));
            linea.getArticulo().setNumAtributos(0l);
            linea.setCerrado(true);
            linea.setCodSeq(1l);
            linea.setFacturado(true);
            linea.setEstado(orden.getEstado());
            linea.setFecCierre(new Date());
            linea.setFecFin(new Date());
            linea.setImpCoste(dto.getImpCargo());
            linea.setNumUnidades(dto.getNumUnidades());
            linea.setOrden(orden);

            ivOrdenesCCBusiness.create(orden);
        }

        createMessage(dto, ConstantesMQ.Queues.CREAR_CARGO_EXTRA);
    }

    @Override
    protected void beforeModify(CargosBIDTO dto) throws RuleException, BusinessException {
        super.beforeModify(dto);

        if (dto.getConcepto() != null && StringUtils.equalsIgnoreCase(dto.getConcepto().getName(), dto.getTxtConcepto())) {
            dto.setTxtConcepto("");
        }
    }

    @Override
    protected void afterModify(CargosBIDTO dto) throws RuleException, BusinessException {
        super.afterModify(dto);
        LogCCDTO item = new LogCCDTO();
        item.setCodAbonado(dto.getCodAbonado() != null ? String.valueOf(dto.getCodAbonado()) : null);
        item.setCodCliente(dto.getCodCliente() != null ? String.valueOf(dto.getCodCliente()) : null);
        item.setTxtOperacion(LogCCBusiness.OPERACION.MODIFICAR.name());
        item.setClase(CargosBIBusiness.class);
        item.setDescription(" c:" + String.valueOf(dto.getCodCliente()) + " nej:" + String.valueOf(dto.getId()));
        logCCBusiness.create(item);

        if (dto.getConcepto() != null && StringUtils.isBlank(dto.getTxtConcepto())) {
            dto.setTxtConcepto(dto.getConcepto().getName());
        }

        createMessage(dto, ConstantesMQ.Queues.EDITAR_CARGO_EXTRA);
    }

    @Override
    protected void afterDelete(CargosBIDTO dto) throws RuleException, BusinessException {
        super.afterDelete(dto);
        LogCCDTO item = new LogCCDTO();
        item.setCodAbonado(dto.getCodAbonado() != null ? String.valueOf(dto.getCodAbonado()) : null);
        item.setCodCliente(dto.getCodCliente() != null ? String.valueOf(dto.getCodCliente()) : null);
        item.setTxtOperacion(LogCCBusiness.OPERACION.ELIMINAR.name());
        item.setClase(CargosBIBusiness.class);
        item.setDescription(" c:" + String.valueOf(dto.getCodCliente()) + " nej:" + String.valueOf(dto.getId()));
        logCCBusiness.create(item);

        if (dto.getCodArticulo() != null && dto.getCodAlmacen() != null) {
            IVOrdenesCCDTO orden = new IVOrdenesCCDTO(null,
                    "Generada Automáticamente ~ CE " + new SimpleDateFormat(Constantes.DateFormat.SHORT_PLUS_TIME).format(new Date()));
            orden.setCodDestino(dto.getCodAlmacen());
            orden.setCodOrigen(dto.getCodCliente());
            orden.setIndOrden(TipoOrdenesEnum.CLIENTE_ALMACEN.getValue());
            orden.setEstado(new EstadosSPDTO(EstadosSPEnum.FINAL.getValue()));
            orden.setFecFin(new Date());
            orden.setFecOrden(new Date());
            orden.setArticulos(new ArrayList<IVOrdenListaCCDTO>());

            IVOrdenListaCCDTO linea = new IVOrdenListaCCDTO();
            orden.getArticulos().add(linea);

            linea.setArticulo(new IVArticulosCCDTO(dto.getCodArticulo(), null));
            linea.getArticulo().setNumAtributos(0l);
            linea.setCerrado(true);
            linea.setCodSeq(1l);
            linea.setFacturado(true);
            linea.setEstado(orden.getEstado());
            linea.setFecCierre(new Date());
            linea.setFecFin(new Date());
            linea.setImpCoste(dto.getImpCargo());
            linea.setNumUnidades(dto.getNumUnidades());
            linea.setOrden(orden);

            ivOrdenesCCBusiness.create(orden);
        }

        createMessage(dto, ConstantesMQ.Queues.ELIMINAR_CARGO_EXTRA);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void rehabilitarAbonadoCargos(CargosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().rehabilitarAbonadoCargos(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void cambiarAbonadoCliente(CargosBIDTO dto) throws BusinessException {
        if (dto == null || dto.getCodCliente() == null || dto.getCodAbonado() == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }
        try {
            getDao().cambiarAbonadoCliente(dto);
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void createAll(List<CargosBIDTO> cargos) throws RuleException, BusinessException {
        if (cargos != null && !cargos.isEmpty()) {
            for (CargosBIDTO dto : cargos) {
                create(dto);
            }
        }
    }

    private void createMessage(CargosBIDTO dto, Long queue) throws BusinessException, RuleException {
        try {
            messageMQBusiness.create(new MessageMQDTO(getBodyMessage(dto), new QueueMQDTO(queue)));
        } catch (JsonProcessingException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private String getBodyMessage(CargosBIDTO dto) throws JsonProcessingException {
        // Se decice meter el DTO completo ya que en los mensajes para el borrado son necesarios, ya que cuando MQ vaya a tratar el mensaje no
        // existirá
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(Include.NON_NULL);
        return mapper.writeValueAsString(dto);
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
     * @return the ivOrdenesCCBusiness
     */
    public final IIVOrdenesCCBusiness getIvOrdenesCCBusiness() {
        return ivOrdenesCCBusiness;
    }

    /**
     * @param ivOrdenesCCBusiness
     *            the ivOrdenesCCBusiness to set
     */
    public final void setIvOrdenesCCBusiness(IIVOrdenesCCBusiness ivOrdenesCCBusiness) {
        this.ivOrdenesCCBusiness = ivOrdenesCCBusiness;
    }

    public IClientesBIBusiness getClientesBIBusiness() {
        return clientesBIBusiness;
    }

    public void setClientesBIBusiness(IClientesBIBusiness clientesBIBusiness) {
        this.clientesBIBusiness = clientesBIBusiness;
    }

    public IPeriodosBIBusiness getPeriodosBIBusiness() {
        return periodosBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public IMessageMQBusiness getMessageMQBusiness() {
        return messageMQBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

}