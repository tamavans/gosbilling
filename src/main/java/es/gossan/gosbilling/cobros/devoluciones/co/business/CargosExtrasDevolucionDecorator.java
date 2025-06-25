package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.business.IClienteAtributoCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.business.ICargosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.param.cc.dto.AtributosDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness.Filters;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class CargosExtrasDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = Logger.getLogger(CargosExtrasDevolucionDecorator.class);
    private static final String NUM_FACTURA = "#NUM_FACTURA#";

    private IPeriodosBIBusiness periodosBIBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IClienteAtributoCCBusiness clienteAtributoCCBusiness;

    private Filters paramFilters;

    private Long codConcepto = null;
    private Double importe = null;
    private boolean recuperarPeridoFactura = false;
    private boolean aplicarSiClienteEstaActivo = false;

    public void init() {
        try {
            cargarSeriesFacturacionListaNegra(FinalParamGSEnum.GESTIONDEUDA_CARGO_EXTRA_SERIES_FACTURACION_LISTA_NEGRA);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    protected ErroresRecepcionCSBDTO aplicarDevolucionDecorador(DevolucionDTO dto) throws BusinessException, RuleException {

        if (importe == null) {
            ErroresRecepcionCSBDTO error = new ErroresRecepcionCSBDTO();
            error.setNombre(dto.getNombre());
            error.setCodigo(dto.getRefInterna());
            error.setDetalleError(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_CARGO_EXTRA_ERR_IMPORTE));
            logger.error(new StringBuilder("Error al aplicar el cargo Extra: no existe el importe").append(dto.getRefInterna()));
            return error;
        }

        if (codConcepto == null) {
            ErroresRecepcionCSBDTO error = new ErroresRecepcionCSBDTO();
            error.setNombre(dto.getNombre());
            error.setCodigo(dto.getRefInterna());
            error.setDetalleError(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_CARGO_EXTRA_ERR_CONCEPTO));
            logger.error(new StringBuilder("Error al aplicar el cargo Extra: no existe concepto").append(dto.getRefInterna()));
            return error;
        }

        if (dto.getCartera() == null || dto.getCartera().getId() == null)
            return null;

        if (aplicarSiClienteEstaActivo) {
            ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(dto.getCartera().getCodCliente()));

            if (cliente.getFecBaja() != null)
                return null;
        }

        PeriodosBIDTO periodo = null;
        long codAbonado = -1;

        if (dto.getCartera().getFactura() != null && dto.getCartera().getFactura().getId() != null) {
            FacturaBIDTO factura = facturaBIBusiness.findById(dto.getCartera().getFactura());

            if (factura != null) {
                if (recuperarPeridoFactura && factura.getCodPeriodo() != null) {
                    periodo = periodosBIBusiness.findById(new PeriodosBIDTO(factura.getCodPeriodo()));
                }

                codAbonado = findAbonado(factura);
            }
        }

        if (periodo == null) {
            periodo = new PeriodosBIDTO();
            periodo.setCodCliente(dto.getCartera().getCodCliente());
            periodo = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(periodo);
        }

        if (periodo == null) {
            ErroresRecepcionCSBDTO error = new ErroresRecepcionCSBDTO();
            error.setNombre(dto.getNombre());
            error.setCodigo(dto.getRefInterna());
            error.setDetalleError(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_DATA_RECEPCION_CSB_SEPA_CARGO_EXTRA_ERR_PERIODO));
            logger.error(new StringBuilder("Error al aplicar el cargo Extra: no existe periodo").append(dto.getRefInterna()));
            return error;
        }

        CargosBIDTO cargos = new CargosBIDTO();
        cargos.setPeriodo(periodo);
        cargos.setCodCliente(dto.getCartera().getCodCliente());
        cargos.setNumCargo(1l);
        cargos.setCodAbonado(codAbonado);
        cargos.setImpCargo(importe);
        cargos.setIndDebe(1);
        cargos.setCodModulo(1l);
        cargos.setFecCargos(new Date());
        cargos.setConcepto(new ConceptosBIDTO());
        cargos.getConcepto().setId(codConcepto);
        cargos.setNumUnidades(1d);
        cargos.setNumFactinterno(0l); // Si facturado numero interno de la factura, sino pues un 0
        cargos.setIndFacturable(1);

        String descConcepto = getDevolucionCargoExtraDescConcepto(dto.getCartera().getCodCliente());

        if (StringUtils.isNotBlank(descConcepto))
            cargos.setTxtConcepto(StringUtils.replaceOnce(descConcepto, NUM_FACTURA, dto.getCartera().getFactura().getNumFactura()));

        cargosBIBusiness.create(cargos);

        return null;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        try {
            this.paramFilters = paramFilters;

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_IMPORTE, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                importe = Double.parseDouble(StringUtils.replace(param.getValor(), ",", "."));
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_COD_CONCEPTO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                codConcepto = Long.parseLong(StringUtils.trim(param.getValor()));
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_RECUPERAR_PERIODO_FACTURA, paramFilters);
            recuperarPeridoFactura = param != null && !StringUtils.isBlank(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_APLICAR_SI_CLIENTE_ESTA_ACTIVO, paramFilters);
            aplicarSiClienteEstaActivo = param != null && !StringUtils.isBlank(param.getValor());
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    /**
     * Si la factura tiene asociada una cuenta de facturación, es decir, forma parte de una multifacturación, devuelve el código de abonado de algunos
     * de los abonados de la factura para asociarle el cargo extra.
     * 
     * @param factura
     * @return Código de abonado al que se le asociará el cargo extra, -1 si no tiene asociada una cuenta de facturación la factura o no se encuentra
     *         abonados en los conceptos facturados.
     */
    private long findAbonado(FacturaBIDTO factura) {
        long codAbonado = -1;

        /**
         * Los códigos de facturación asociados a la multifacturación comienzan en el 2.
         */
        if (factura.getCodCtaFacturacion() != null && factura.getCodCtaFacturacion() > 1) {

            for (int index = 0; codAbonado == -1 && index < factura.getConceptos().size(); index++) {
                if (factura.getConceptos().get(index).getCodAbonado() != null && factura.getConceptos().get(index).getCodAbonado() > 0) {
                    codAbonado = factura.getConceptos().get(index).getCodAbonado();
                }
            }
        }

        return codAbonado;
    }

    /**
     * Obtiene la descripción del concepto para el cargo extra por devolución a partir del idioma del cliente. <br>
     * <br>
     * Si el cliente no tiene establecido un idioma devuelve el valor por defecto
     */
    private String getDevolucionCargoExtraDescConcepto(Long codCliente) throws BusinessException, RuleException {
        ParamGSDTO param;
        String descConcepto = null;

        // Buscamos el idioma del cliente.
        List<ClienteAtributoCCDTO> listAtributos = clienteAtributoCCBusiness
                .find(new ClienteAtributoCCDTO(new ClienteCCDTO(codCliente), new AtributosDTO(Constantes.ATRIBUTO_LOCALE_CLIENTE)));

        if (!listAtributos.isEmpty()) {
            String locale = listAtributos.get(0).getValue();

            // Si el cliente tiene un idioma, buscamos la descripción del concepto para esa idioma.
            if (StringUtils.isNotBlank(locale)) {
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_DESC_CONCEPTO.getKey() + "_" + locale, paramFilters);

                if (param != null && !StringUtils.isBlank(param.getValor()))
                    descConcepto = StringUtils.trim(param.getValor());
            }
        }

        // Si llegamos a este punto no tenemos la descripción del concepto obtenemos la descripción genérica.
        if (StringUtils.isBlank(descConcepto)) {
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_DESC_CONCEPTO, paramFilters);

            if (param != null && !StringUtils.isBlank(param.getValor()))
                descConcepto = StringUtils.trim(param.getValor());
        }

        return descConcepto;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setClienteAtributoCCBusiness(IClienteAtributoCCBusiness clienteAtributoCCBusiness) {
        this.clienteAtributoCCBusiness = clienteAtributoCCBusiness;
    }
}
