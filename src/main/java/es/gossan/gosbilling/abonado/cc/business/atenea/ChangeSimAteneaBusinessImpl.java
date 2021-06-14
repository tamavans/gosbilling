package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.facturas.bi.business.ICargosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.line.services.ChangeSim;

@Transactional(rollbackFor = BusinessInternalException.class)
public class ChangeSimAteneaBusinessImpl implements ChangeSimAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -5048893446284876146L;

    private CreateAteneaFactory createAteneaFactory;

    private IAbonadosCCBusiness abonadosCCBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IParamGSBusiness paramGSBusiness;

    @Override
    public void changeSIM(Long subscriberId, String newIccid, boolean charge) throws RuleException, BusinessException {

        AbonadosCCDTO subscriber = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriberId));

        if (charge) {
            addCharges(subscriber);
        }
        ateneaChangeSIM(subscriber, newIccid, charge);
    }

    private void ateneaChangeSIM(AbonadosCCDTO subscriber, String newIccid, boolean charge) throws RuleException, BusinessException {
        Optional<DomainDTO> domain = abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        try {
            ChangeSim newSim = new ChangeSim();
            newSim.setMsisdn(subscriber.getTxtTerminal());
            newSim.setIccid(newIccid);
            newSim.setAdditionalCharge(charge);
            service.get().createServicesLineService().changeSim(newSim);
        } catch (AteneaDataException e) {
            throw new RuleException(e.getMessage(), e);
        }
    }

    private void addCharges(AbonadosCCDTO subscriber) throws RuleException, BusinessException {

        CargosBIDTO cargo = new CargosBIDTO();
        cargo.setCodAbonado(subscriber.getId());
        cargo.setCodCliente(subscriber.getCliente().getId());
        cargo.setFecCargos(new Date());
        cargo.setPeriodo(obtenerPeriodoActual(subscriber.getCliente().getId()));

        Optional<ConceptosBIDTO> conceptoCambioSIM = obtenerConceptoCargo();
        if (!conceptoCambioSIM.isPresent())
            throw new RuleException(
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_VALIDA_CHARGE_CONCEPT_NOT_AVAILABLE));

        cargo.setConcepto(conceptoCambioSIM.get());
        cargo.setTxtConcepto(conceptoCambioSIM.get().getName());
        cargo.setImpCargo(conceptoCambioSIM.get().getImporte());
        cargo.setNumUnidades(1d);

        cargosBIBusiness.create(cargo);
    }

    private Optional<ConceptosBIDTO> obtenerConceptoCargo() throws BusinessException, RuleException {

        ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.COD_CONCEPTO_ATENEA_CAMBIO_SIM);

        if (param != null && StringUtils.isNotBlank(param.getValor())) {
            ConceptosBIDTO concepto = new ConceptosBIDTO(Long.parseLong(param.getValor()));
            concepto = conceptosBIBusiness.findById(concepto);
            if (concepto != null)
                return Optional.of(concepto);
        }

        return Optional.empty();
    }

    private PeriodosBIDTO obtenerPeriodoActual(Long customerId) throws BusinessException, RuleException {
        PeriodosBIDTO filtroPeriodoCliente = new PeriodosBIDTO();
        filtroPeriodoCliente.setCodCliente(customerId);
        PeriodosBIDTO periodoActual = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(filtroPeriodoCliente);
        if (periodoActual == null) {

            PeriodosBIDTO primerPeridoNoFacturado = new PeriodosBIDTO();
            primerPeridoNoFacturado.setFecDesde(new Date());
            primerPeridoNoFacturado.setIndFacturado(0);
            List<PeriodosBIDTO> resultados = periodosBIBusiness.find(primerPeridoNoFacturado);
            if (resultados != null && !resultados.isEmpty()) {
                periodoActual = resultados.get(0);
            }
        }
        return periodoActual;
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

}
