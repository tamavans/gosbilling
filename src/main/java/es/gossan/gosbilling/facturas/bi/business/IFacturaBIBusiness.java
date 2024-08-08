package es.gossan.gosbilling.facturas.bi.business;

import java.util.Date;
import java.util.List;

import es.gossan.core.OperationResult;
import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.dto.ClientesBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaConceptoBIDTO;
import es.gossan.gosbilling.facturas.bi.mapper.FacturaBIMapper;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;

/**
 * * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * *
 * 
 * @author jmsanchezmartagon *
 */
public interface IFacturaBIBusiness extends IBasicBusiness<FacturaBIDTO, FacturaBIMapper> {

    Long facturasProcesadas(FacturaBIDTO dto) throws BusinessException;

    void actualizarPorDatosActuales(FacturaBIDTO dto) throws BusinessException;

    OperationResult<FacturaBIDTO> modificarFactura(FacturaBIDTO dto) throws BusinessException, RuleException;

    /**
     * Modifica los datos de la factura pero no conceptos.
     */
    OperationResult<FacturaBIDTO> modificarDatosFactura(FacturaBIDTO dto) throws BusinessException, RuleException;

    Long obtenerTipoDocumento(FacturaBIDTO dto) throws BusinessException;

    void deleteAbono(FacturaBIDTO dto) throws BusinessException, RuleException;

    FacturaBIDTO findHeader(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> obtenerAbonos(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> findSearch(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> obtenerFacturaPorPeriodo(FacturaBIDTO dto) throws BusinessException;

    void actualizarPasoACobros(FacturaBIDTO dto) throws BusinessException;

    void pasoACobros(FacturaBIDTO dto) throws BusinessException;

    FacturaBIDTO obtenerFacturaDelAbono(FacturaBIDTO dto) throws BusinessException;

    boolean validarDescargaFactura(FacturaBIDTO dto) throws BusinessException;

    Long facturasEnCobroPorPeriodo(FacturaBIDTO dto) throws BusinessException;

    Long facturasEnRemesas(FacturaBIDTO dto) throws BusinessException;

    Long facturasCanceladas(FacturaBIDTO dto) throws BusinessException;

    void cambioCliente(FacturaBIDTO factura, ClienteCCDTO cliente) throws BusinessException, RuleException;

    List<FacturaBIDTO> facturasFormatoM340(FacturaBIDTO dto) throws BusinessException;

    void actualizarFacturasFormatoM340(FacturaBIDTO dto) throws BusinessException;

    List<FacturaBIDTO> facturasFormatoSII(FacturaBIDTO dto) throws BusinessException;

    Long totalFacturasFormatoSII(FacturaBIDTO dto) throws BusinessException;

    int actualizarFacturasLibroIva(FacturaBIDTO dto) throws BusinessException;

    boolean comprobarEstadoProceso();

    void arrancarProceso() throws RuleException;

    OperationResult<FacturaBIDTO> crearFactura(ClientesBIDTO cliente, List<FacturaConceptoBIDTO> fconceptos, LogCCBusiness.OPERACION operacion)
            throws BusinessException, RuleException;

    OperationResult<FacturaBIDTO> crearFactura(ClientesBIDTO dto, FacturaBIDTO factura, List<FacturaConceptoBIDTO> fconceptos,
            LogCCBusiness.OPERACION operacion) throws BusinessException, RuleException;

    OperationResult<FacturaBIDTO> crearAbono(FacturaBIDTO factura) throws BusinessException, RuleException;

    void pasoACobrosAbono(FacturaBIDTO dto) throws BusinessException;

    boolean facturacionCiclica(FacturaBIDTO factura, boolean simulacion) throws BusinessException;

    boolean isActiveProcFacturacion();

    boolean isActiveProcCobro();

    FacturaBIDTO totalesFacturas(FacturaBIDTO dto) throws BusinessException;

    void actualizarFechaEnvio(FacturaBIDTO dto) throws RuleException, BusinessException;

    void pasoACobros(FacturaBIDTO dto, Date fechaGeneracion) throws BusinessException;

    boolean facturacionCiclicaMultiProceso(FacturaBIDTO factura, boolean simulacion) throws BusinessException;

    void actualizarB2BrouterInvoiceId(FacturaBIDTO dto) throws RuleException, BusinessException;

}