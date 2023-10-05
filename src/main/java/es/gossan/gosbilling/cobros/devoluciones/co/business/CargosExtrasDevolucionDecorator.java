package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.business.ICargosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness.Filters;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class CargosExtrasDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = Logger.getLogger(CargosExtrasDevolucionDecorator.class);
    private static final String NUM_FACTURA = "#NUM_FACTURA#";

    private IPeriodosBIBusiness periodosBIBusiness;
    private ICargosBIBusiness cargosBIBusiness;

    private Long codConcepto = null;
    private Double importe = null;
    private boolean recuperarPeridoFactura = false;
    private String descConcepto = null;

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

        if (dto.getCartera() != null && dto.getCartera().getId() != null) {
            PeriodosBIDTO periodo = null;
            if (recuperarPeridoFactura && dto.getCartera().getFactura() != null && dto.getCartera().getFactura().getId() != null) {
                FacturaBIDTO f = facturaBIBusiness.findHeader(dto.getCartera().getFactura());
                if (f != null && f.getCodPeriodo() != null) {
                    periodo = periodosBIBusiness.findById(new PeriodosBIDTO(f.getCodPeriodo()));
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
            cargos.setCodAbonado(-1l);
            cargos.setImpCargo(importe);
            cargos.setIndDebe(1);
            cargos.setCodModulo(1l);
            cargos.setFecCargos(new Date());
            cargos.setConcepto(new ConceptosBIDTO());
            cargos.getConcepto().setId(codConcepto);
            cargos.setNumUnidades(1d);
            cargos.setNumFactinterno(0l); // Si facturado numero interno de la factura, sino pues un 0
            cargos.setIndFacturable(1);

            if (StringUtils.isNotBlank(descConcepto)) {
                cargos.setTxtConcepto(StringUtils.replaceOnce(descConcepto, NUM_FACTURA, dto.getCartera().getFactura().getNumFactura()));
            }

            cargosBIBusiness.create(cargos);
        }
        return null;
    }

    @Override
    protected void cargarParametros(Filters paramFilters) {
        try {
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

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.DEVOLUCION_CARGO_EXTRA_DESC_CONCEPTO, paramFilters);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                descConcepto = StringUtils.trim(param.getValor());
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }
}
