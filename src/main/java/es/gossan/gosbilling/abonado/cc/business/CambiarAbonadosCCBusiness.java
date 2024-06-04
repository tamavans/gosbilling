package es.gossan.gosbilling.abonado.cc.business;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoConsumoMinimoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoLockStatus;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.abonado.cc.mapper.AbonadosCCMapper;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.business.IAbonadosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.ICargosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.AbonadosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.CiclosBIDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasSPDTO;
import es.gossan.gosbilling.llamadas.ra.business.IAcumuladoRABusiness;
import es.gossan.gosbilling.llamadas.ra.business.ILlamadaRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.AcumuladoRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.lucene.business.IGosLuceneBusiness;

public class CambiarAbonadosCCBusiness implements ICambiarAbonadosCCBusiness {

    private static final long serialVersionUID = -528137222961884035L;

    private static final String ID = "id";
    private static final String CLIENTE = "cliente";

    private AbonadosCCMapper dao;
    private IClienteCCBusiness clienteCCBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private ILlamadaRABusiness llamadaRABusiness;
    private IAbonadosBIBusiness abonadosBIBusiness;
    private IAcumuladoRABusiness acumuladoRABusiness;
    private IIncidenciasSPBusiness incidenciasSPBusiness;
    private IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness;
    private IGosLuceneBusiness gosLuceneBusiness;
    private ILogCCBusiness logCCBusiness;

    @Override
    public void cambiarAbonadoCliente(AbonadosCCDTO dto) throws BusinessException, RuleException {

        validarDatosObligatorios(dto);

        Optional<AbonadosCCDTO> optionalDtoOriginal = getOriginalSubscriber(dto.getId());

        if (!optionalDtoOriginal.isPresent())
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));

        AbonadosCCDTO dtoOriginal = optionalDtoOriginal.get();

        if (dtoOriginal.getCodAbonadoPadre() != null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CHANGE_CUSTOMER_SUBSCRIBER_REQUIRED_FATHER));
        }

        // Verificamos si el abonado está bloqueado
        if (dtoOriginal.getLockStatus() != null && dtoOriginal.getLockStatus().equals(AbonadoLockStatus.MIGRATING.ordinal())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADO_ESTADO_BLOQUEADO));
        }

        ClienteCCDTO clienteDestino = clienteCCBusiness.clienteBasicoPorID(new ClienteCCDTO(dto.getCliente().getId()));

        if (clienteDestino == null) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));
        }

        cambiarAbonadoClienteConHijos(dtoOriginal, dtoOriginal.getCliente().getId(), dto.getCliente().getId(), clienteDestino.getCiclo().getId());

        gosLuceneBusiness.indexarClienteModificado(new ClienteCCDTO(dtoOriginal.getCliente().getId()));
        gosLuceneBusiness.indexarClienteModificado(new ClienteCCDTO(dto.getCliente().getId()));
    }

    /**
     * @param dtoOriginal
     *            <ul>
     *            <li>id</li>
     *            <li>fecInstalacion</li>
     *            <li>[cliente]</li>
     *            <li>[codSec]</li>
     *            </ul>
     * @param codClienteOrigen
     * @param codClienteDestino
     * @param codCiclo
     */
    private void cambiarAbonadoClienteConHijos(AbonadosCCDTO dtoOriginal, long codClienteOrigen, long codClienteDestino, long codCiclo)
            throws BusinessException, RuleException {

        if (dtoOriginal.getFecInstalacion() != null) {
            AbonadosBIDTO cambioAbonadoBI = new AbonadosBIDTO(dtoOriginal.getId());

            cambioAbonadoBI.setCodCliente(codClienteDestino);
            cambioAbonadoBI.setCodCiclo(codCiclo);
            cambioAbonadoBI.setFecDesde(dtoOriginal.getFecInstalacion());

            abonadosBIBusiness.cambiarAbonadoCliente(cambioAbonadoBI);
        }

        CargosBIDTO cargos = new CargosBIDTO();
        cargos.setCodAbonado(dtoOriginal.getId());
        cargos.setCodCliente(codClienteDestino);
        cargosBIBusiness.cambiarAbonadoCliente(cargos);

        try {
            AbonadosCCDTO cambioAbonadoCC = new AbonadosCCDTO(dtoOriginal.getId());

            cambioAbonadoCC.setCliente(new ClienteCCDTO(codClienteDestino));
            cambioAbonadoCC.setCiclo(new CiclosBIDTO(codCiclo));

            dao.cambiarAbonadoCliente(cambioAbonadoCC);

            // vemos si usa la dirección del cliente
            Long total = dao.consultaDireccionAbonado(new AbonadosCCDTO(dtoOriginal.getId()));
            if (total != null && total.longValue() > 0) {
                // usa la direcciondel cliente --> actualizar con la dirección del cliente del cambio
                dao.acutalizarDireccionCambioCliente(cambioAbonadoCC);
            }
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

        // las llamadas antes xq filtramos por los registros que moveremos de ra acumulado.
        LlamadaRADTO llamada = new LlamadaRADTO();
        llamada.setCodAbonado(dtoOriginal.getId());
        llamada.setCodCliente(codClienteDestino);
        llamadaRABusiness.cambiarAbonadoCliente(llamada);

        AcumuladoRADTO acum = new AcumuladoRADTO();
        acum.setCodAbonado(dtoOriginal.getId());
        acum.setCodCliente(codClienteDestino);
        acumuladoRABusiness.cambiarAbonadoCliente(acum);

        IncidenciasSPDTO incidencia = new IncidenciasSPDTO();
        incidencia.setAbonado(new AbonadosCCDTO(dtoOriginal.getId()));
        incidencia.setCliente(new ClienteCCDTO(codClienteDestino));
        incidenciasSPBusiness.cambiarAbonadoCliente(incidencia);

        AbonadoConsumoMinimoCCDTO consumoMinimo = new AbonadoConsumoMinimoCCDTO();
        consumoMinimo.setCodAbonado(dtoOriginal.getId());
        consumoMinimo.setCodCliente(codClienteDestino);
        abonadoConsumoMinimoCCBusiness.cambiarAbonadoCliente(consumoMinimo);

        LogCCDTO entrada = LogCCBusiness.getAbonadoASLogCCBusiness(dtoOriginal);
        entrada.setTxtOperacion(LogCCBusiness.OPERACION.CAMBIAR_ABONADO_CLIENTE.name());
        entrada.setTxtDetalle("Cliente viejo:" + codClienteOrigen + " -> Cliente Nuevo: " + codClienteDestino);
        entrada.setClase(AbonadosCCBusiness.class);
        try {
            logCCBusiness.create(entrada);
        } catch (RuleException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        changeChilds(dtoOriginal, codClienteOrigen, codClienteDestino, codCiclo);
    }

    private void validarDatosObligatorios(AbonadosCCDTO dto) throws BusinessException {
        if (dto == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS));

        if (dto.getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, ID));

        if (dto.getCliente() == null || dto.getCliente().getId() == null)
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, CLIENTE + "." + ID));
    }

    private Optional<AbonadosCCDTO> getOriginalSubscriber(Long subscriberId) throws BusinessException {
        AbonadosCCDTO getOriginal = new AbonadosCCDTO(subscriberId);
        getOriginal.setCliente(new ClienteCCDTO());

        GosUserDTO user = JSFUtils.instance.getUser();
        if (user.getDominios() != null && !user.getDominios().isEmpty()) {
            getOriginal.getCliente().setListadoDominio(user.getDominios());
        }

        try {
            return Optional.ofNullable(dao.getById(getOriginal));
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    /**
     * @param dtoOriginal
     *            <ul>
     *            <li>id</li>
     *            </ul>
     * @param codClienteOrigen
     * @param codClienteDestino
     * @param codCiclo
     */
    private void changeChilds(AbonadosCCDTO dtoOriginal, long codClienteOrigen, long codClienteDestino, long codCiclo)
            throws BusinessException, RuleException {
        try {
            List<AbonadosCCDTO> childs = dao.getChilds(new AbonadosCCDTO(dtoOriginal.getId()));
            if (childs != null && !childs.isEmpty()) {
                for (AbonadosCCDTO item : childs) {
                    cambiarAbonadoClienteConHijos(item, codClienteOrigen, codClienteDestino, codCiclo);
                }
            }
        } catch (SQLException | GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public void cambiarAbonadoCliente(List<AbonadosCCDTO> listDto) throws BusinessException, RuleException {
        if (listDto != null && !listDto.isEmpty()) {
            boolean abonadoBloqueado = false;
            StringBuilder lockedSuscribersList = new StringBuilder();

            // Verificamos si algún abonado está bloqueado
            for (AbonadosCCDTO dto : listDto) {

                Optional<AbonadosCCDTO> optionalDtoOriginal = getOriginalSubscriber(dto.getId());

                if (!optionalDtoOriginal.isPresent())
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_RECURSO_NO_ENCONTRADO));

                AbonadosCCDTO dtoOriginal = optionalDtoOriginal.get();

                if (dtoOriginal.getLockStatus() != null && dtoOriginal.getLockStatus().equals(AbonadoLockStatus.MIGRATING.ordinal())) {
                    abonadoBloqueado = true;
                    lockedSuscribersList.append(dto.getId() + ",");
                }
            }

            if (abonadoBloqueado) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ABONADOS_ESTADO_BLOQUEADO,
                        lockedSuscribersList.toString().substring(0, lockedSuscribersList.length() - 1)));
            } else {
                for (AbonadosCCDTO dto : listDto) {
                    cambiarAbonadoCliente(dto);
                }
            }
        }
    }

    public void setDao(AbonadosCCMapper dao) {
        this.dao = dao;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setLlamadaRABusiness(ILlamadaRABusiness llamadaRABusiness) {
        this.llamadaRABusiness = llamadaRABusiness;
    }

    public void setAbonadosBIBusiness(IAbonadosBIBusiness abonadosBIBusiness) {
        this.abonadosBIBusiness = abonadosBIBusiness;
    }

    public void setAcumuladoRABusiness(IAcumuladoRABusiness acumuladoRABusiness) {
        this.acumuladoRABusiness = acumuladoRABusiness;
    }

    public void setIncidenciasSPBusiness(IIncidenciasSPBusiness incidenciasSPBusiness) {
        this.incidenciasSPBusiness = incidenciasSPBusiness;
    }

    public void setGosLuceneBusiness(IGosLuceneBusiness gosLuceneBusiness) {
        this.gosLuceneBusiness = gosLuceneBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setAbonadoConsumoMinimoCCBusiness(IAbonadoConsumoMinimoCCBusiness abonadoConsumoMinimoCCBusiness) {
        this.abonadoConsumoMinimoCCBusiness = abonadoConsumoMinimoCCBusiness;
    }
}