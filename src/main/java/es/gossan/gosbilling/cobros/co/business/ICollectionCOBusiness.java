package es.gossan.gosbilling.cobros.co.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface ICollectionCOBusiness {

    /**
     * Desaplica un pago.
     * 
     * @param dto
     * @return
     * @throws RuleException
     *             , BusinessException
     */
    Integer bfnDesAplicarPago(final CollectionsCODTO dto) throws BusinessException, RuleException;

    Long desaplicarPago(CollectionsCODTO dto, boolean validarBloqueoCliente) throws BusinessException, RuleException;

    /**
     * Refinancia la deuda
     * 
     * @param dto
     * @return
     * @throws RuleException
     *             , BusinessException
     */
    Double refinanciarDeuda(final CollectionsCODTO dto) throws BusinessException, RuleException;

    /**
     * Ajuste interno o pago manual
     * 
     * @param dto
     * @return
     * @throws RuleException
     *             , BusinessException
     */
    Integer vfnPagos(final CollectionsCODTO dto) throws BusinessException, RuleException;

    Integer vfnPagos(CollectionsCODTO dto, boolean checkBloqueo) throws BusinessException, RuleException;

    Integer bfnDesAplicarFactura(CollectionsCODTO dto) throws BusinessException, RuleException;

    Long ingresoACuenta(CollectionsCODTO dtoCO) throws BusinessException;

    Double amortizar(CollectionsCODTO dtoCO) throws BusinessException;
}