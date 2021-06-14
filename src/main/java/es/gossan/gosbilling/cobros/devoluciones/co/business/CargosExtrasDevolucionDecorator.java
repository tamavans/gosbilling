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
import es.gossan.gosbilling.facturas.bi.business.IFacturaBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ErroresRecepcionCSBDTO;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class CargosExtrasDevolucionDecorator extends DevolucionAbstractDecorator {

    private static final Logger logger = Logger.getLogger(CargosExtrasDevolucionDecorator.class);

    private IParamGSBusiness paramGSBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IFacturaBIBusiness facturaBIBusiness;
    private ICargosBIBusiness cargosBIBusiness;

    private Long codConcepto = null;
    private Double importe = null;
    private boolean recuperarPeridoFactura = false;

    public void init() {
        try {
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.IMPPORTE_CARGO_GESTION_DEV_N19);
            if (param != null && !StringUtils.isBlank(param.getValor()))
                importe = Double.parseDouble(StringUtils.replace(param.getValor(), ",", "."));

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COD_CONCEPTO_DEV_N19);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                codConcepto = Long.parseLong(StringUtils.trim(param.getValor()));
            }
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GESTION_DEV_PERIODO_FACTURA);
            recuperarPeridoFactura = param != null && !StringUtils.isBlank(param.getValor());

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
                // throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),"El periodo no puede ser nulo ! para aplciar un cargo extra
                // en la
                // devolucion. CodCliente: "+ String.valueOf(dto.getCartera().getCodCliente()));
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
            cargosBIBusiness.create(cargos);
        }
        return null;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setFacturaBIBusiness(IFacturaBIBusiness facturaBIBusiness) {
        this.facturaBIBusiness = facturaBIBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setCodConcepto(Long codConcepto) {
        this.codConcepto = codConcepto;
    }

    public void setImporte(Double importe) {
        this.importe = importe;
    }

    public void setRecuperarPeridoFactura(boolean recuperarPeridoFactura) {
        this.recuperarPeridoFactura = recuperarPeridoFactura;
    }

}
