package es.gossan.gosbilling.facturas.bi.business;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.ClientesBIMapper;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IClientesBIBusiness extends IBasicBusiness<ClientesBIDTO, ClientesBIMapper> {

    /**
     * marca a no facturado el cliente con codigo de periodo y ciclo dentro de la fecha desde.
     * 
     * @param dto
     * @throws BusinessException
     */
    void marcarClienteNoFacturado(ClientesBIDTO dto) throws BusinessException;

    void updateDir(ClientesBIDTO dto) throws BusinessException;

    void bajaCliente(ClientesBIDTO dto) throws BusinessException;

    void duplicarCliente(ClientesBIDTO dto) throws BusinessException;

    void generarPeriodosClienteAltaAbonado(ClientesBIDTO dto) throws BusinessException;

    void generarPeriodosClienteCambioAbonado(ClientesBIDTO dto) throws BusinessException;

    /**
     * comprueba que el cliente dado un periodo haya sido facturado
     * 
     * @param dto
     *            periodo y código de cliente serán datos obligatorios.
     * @return 0 si no facturado o no encontrado, 1 o más si ha sido facturado
     * @throws BusinessException
     */
    Long comprobarClientePeriodoFacturado(ClientesBIDTO dto) throws BusinessException;

    boolean estaFacturadoElPeriodoActual(ClienteCCDTO dto) throws BusinessException;
}