package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.facturas.bi.business.ICargosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IConceptosBIBusiness;
import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.CargosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.ConceptosBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;
import es.gossan.gosbilling.ge.dto.ProductoGEDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.provision.pr.business.IConceptosAteneaPRBusiness;
import es.gossan.gosbilling.provision.pr.dto.ConceptoAteneaPRDTO;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.line.services.AdditionalBonus;

public class ContractAdditionalBonusBusinessImpl implements ContractAdditionalBonusBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -7604137925202000757L;

    private CreateAteneaFactory createAteneaFactory;
    private IClienteCCBusiness clienteCCBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IPeriodosBIBusiness periodosBIBusiness;
    private ICargosBIBusiness cargosBIBusiness;
    private IConceptosBIBusiness conceptosBIBusiness;
    private IConceptosAteneaPRBusiness conceptosAteneaPRBusiness;

    @Override
    public void crontract(Long customerId, Long subscriberId, Long[] selectedBonus) throws RuleException, BusinessException {

        Optional<DomainDTO> domain = clienteCCBusiness.obtenerDominio(new ClienteCCDTO(customerId));
        AbonadosCCDTO abonado = abonadosCCBusiness.findById(new AbonadosCCDTO(subscriberId));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        List<ConceptosBIDTO> bonusAvailables = loadBonus();
        PeriodosBIDTO periodoActual = obtenerPeriodoActual(customerId);
        Map<Long, String> mapConceptosAtenea = loadMatchConceptosAtenea();

        List<CargosBIDTO> cargos = new ArrayList<>();
        AdditionalBonus additionalBonus = new AdditionalBonus();

        additionalBonus.setBonus(new ArrayList<>());
        for (Long idBono : selectedBonus) {
            cargos.add(getCargo(customerId, subscriberId, idBono, periodoActual, bonusAvailables));
            if (!mapConceptosAtenea.containsKey(idBono)) {
                for (ConceptosBIDTO concepto : bonusAvailables)
                    if (concepto.getId().equals(idBono))
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_ATENEA_VALIDA_CONCEPTO_NO_CONFIG,
                                concepto.getName()));
            }
            additionalBonus.getBonus().add(Integer.parseInt(mapConceptosAtenea.get(idBono)));
        }

        cargosBIBusiness.createAll(cargos);

        additionalBonus.setMsisdn(abonado.getTxtTerminal());
        try {
            service.get().createServicesLineService().buyAdditinialBonus(additionalBonus);
        } catch (AteneaDataException ex) {
            throw new RuleException(ex.getMessage(), ex);
        }
    }

    private List<ConceptosBIDTO> loadBonus() throws BusinessException, RuleException {
        ConceptosBIDTO filtro = new ConceptosBIDTO();
        filtro.setProducto(new ProductoGEDTO(Constantes.PRODUCTO_ATENEA_MOVIL_BONUS));
        return conceptosBIBusiness.find(filtro);
    }

    private CargosBIDTO getCargo(Long customerId, Long subscriberId, Long idBono, PeriodosBIDTO periodoActual, List<ConceptosBIDTO> bonusAvailables) {

        CargosBIDTO cargo = new CargosBIDTO();
        cargo.setCodAbonado(subscriberId);
        cargo.setCodCliente(customerId);
        cargo.setFecCargos(new Date());
        cargo.setPeriodo(periodoActual);

        for (ConceptosBIDTO bono : bonusAvailables) {
            if (bono.getId().equals(idBono)) {
                cargo.setConcepto(bono);
                cargo.setTxtConcepto(bono.getName());
                cargo.setImpCargo(bono.getImporte());
                cargo.setNumUnidades(1d);
            }
        }

        return cargo;
    }

    private PeriodosBIDTO obtenerPeriodoActual(Long customerId) throws BusinessException, RuleException {
        PeriodosBIDTO periodoActual = null;

        PeriodosBIDTO filtroPeriodoCliente = new PeriodosBIDTO();
        filtroPeriodoCliente.setCodCliente(customerId);
        periodoActual = periodosBIBusiness.obtenerSiguientePeriodoAFacturarCliente(filtroPeriodoCliente);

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

    private Map<Long, String> loadMatchConceptosAtenea() throws BusinessException, RuleException {
        Map<Long, String> mapConceptosAtenea = new HashMap<>();
        List<ConceptoAteneaPRDTO> list = conceptosAteneaPRBusiness.findAll(null);
        if (list != null && !list.isEmpty()) {
            for (ConceptoAteneaPRDTO item : list) {
                mapConceptosAtenea.put(item.getCodConcepto(), item.getCodAtenea());
            }
        }
        return mapConceptosAtenea;
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setPeriodosBIBusiness(IPeriodosBIBusiness periodosBIBusiness) {
        this.periodosBIBusiness = periodosBIBusiness;
    }

    public void setCargosBIBusiness(ICargosBIBusiness cargosBIBusiness) {
        this.cargosBIBusiness = cargosBIBusiness;
    }

    public void setConceptosBIBusiness(IConceptosBIBusiness conceptosBIBusiness) {
        this.conceptosBIBusiness = conceptosBIBusiness;
    }

    public void setConceptosAteneaPRBusiness(IConceptosAteneaPRBusiness conceptosAteneaPRBusiness) {
        this.conceptosAteneaPRBusiness = conceptosAteneaPRBusiness;
    }

}
