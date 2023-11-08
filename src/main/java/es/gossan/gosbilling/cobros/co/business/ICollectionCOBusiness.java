package es.gossan.gosbilling.cobros.co.business;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;

public interface ICollectionCOBusiness {

    Integer bfnDesAplicarPago(final CollectionsCODTO dto) throws BusinessException, RuleException;

    Long desaplicarPago(CollectionsCODTO dto, boolean validarBloqueoCliente) throws BusinessException, RuleException;

    Double refinanciarDeuda(final CollectionsCODTO dto) throws BusinessException, RuleException;

    /**
     * @param dto
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>[CheckBloqueaoCliente]</li>
     *            <li>codIntroCartera</li>
     *            <li>codProceso --> CodigoProcesoPagoEnum</li>
     *            <li>fecCargo</li>
     *            <li>importe</li>
     *            <li>[importeAdicional]</li>
     *            <li>[txtObservaciones]</li>
     *            <li>[txtObservacionesImporteAdicional]</li>
     *            <li>[realizaPago]</li>
     *            </ul>
     * @return Identificador de IntroCartera generado
     */
    Long vfnPagos(final CollectionsCODTO dto) throws BusinessException, RuleException;

    /**
     * @param dto
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>[CheckBloqueaoCliente]</li>
     *            <li>codIntroCartera</li>
     *            <li>codProceso --> CodigoProcesoPagoEnum</li>
     *            <li>fecCargo</li>
     *            <li>importe</li>
     *            <li>[importeAdicional]</li>
     *            <li>[txtObservaciones]</li>
     *            <li>[txtObservacionesImporteAdicional]</li>
     *            <li>[realizaPago]</li>
     *            </ul>
     * @param checkBloqueo
     *            Verifica si el cliente está en bloqueo
     * @return Identificador de IntroCartera generado
     */
    Long vfnPagos(CollectionsCODTO dto, boolean checkBloqueo) throws BusinessException, RuleException;

    Integer bfnDesAplicarFactura(CollectionsCODTO dto) throws BusinessException, RuleException;

    /**
     * @param dto
     *            Propiedades utilizada:
     *            <ul>
     *            <li>codCliente</li>
     *            <li>codFormaPago</li>
     *            <li>codProceso</li>
     *            <li>[codProcesoSubtipo]</li>
     *            <li>importe</li>
     *            <li>[titular]</li>
     *            <li>[txtFormaPago]</li>
     *            <li>[txtObservaciones]</li>
     *            </ul>
     * @return Identificador de cartera generado
     */
    Long ingresoACuenta(CollectionsCODTO dto) throws BusinessException, RuleException;

    Double amortizar(CollectionsCODTO dto) throws BusinessException;
}