package es.gossan.gosbilling.abonado.cc.business.atenea;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoAtributoCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoAtributoCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.integration.atenea.CreateAteneaFactory;
import es.gossan.it.atenea.AteneaDataException;
import es.gossan.it.atenea.AteneaServiceFactory;
import es.gossan.it.atenea.model.ResponseTransaction;
import es.gossan.it.atenea.model.line.update.UpdateLine;

@Transactional(rollbackFor = BusinessInternalException.class)
public class UpdateSubscriberAteneaBusinessImpl implements UpdateSubscriberAteneaBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -2946419067852679550L;

    private IAbonadosCCBusiness abonadosCCBusiness;
    private IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness;
    private RetryCreateLineAteneaBusiness retryCreateLineAteneaBusiness;
    private CreateAteneaFactory createAteneaFactory;

    @Override
    public void update(AbonadosCCDTO subscriber, UpdateLine updatePackageAtenea) throws RuleException, BusinessException {

        Optional<DomainDTO> domain = abonadosCCBusiness.obtenerDominio(new AbonadosCCDTO(subscriber.getId()));

        Optional<AteneaServiceFactory> service = createAteneaFactory.getInstance(domain);

        if (!service.isPresent())
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_CONFIG));

        List<AbonadoAtributoCCDTO> attr = abonadoAtributoCCBusiness.find(new AbonadoAtributoCCDTO(new AbonadosCCDTO(subscriber.getId())));
        if (attr != null) {
            Set<Long> selectedIdAttr = subscriber.getAttributeMap().keySet();
            subscriber.setAtributosEliminar(new ArrayList<AbonadoAtributoCCDTO>());
            for (AbonadoAtributoCCDTO item : attr) {
                if (!selectedIdAttr.contains(item.getAtributo().getId())) {
                    subscriber.getAtributosEliminar().add(item);
                }
            }
        }
        abonadosCCBusiness.modify(subscriber);

        if (subscriber.getFecInstalacion() != null) {
            try {
                ResponseTransaction transaction = service.get().createUpdateLineService().update(updatePackageAtenea);

                if (transaction == null || StringUtils.isBlank(transaction.getTransactionId())) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGES_ATENEA_NOT_AVAILABLE));
                }
            } catch (AteneaDataException e) {
                throw new RuleException(e.getMessage(), e);
            }
        } else {
            retryCreateLineAteneaBusiness.send(subscriber.getCliente().getId(), subscriber.getId());
        }
    }

    public void setAbonadoAtributoCCBusiness(IAbonadoAtributoCCBusiness abonadoAtributoCCBusiness) {
        this.abonadoAtributoCCBusiness = abonadoAtributoCCBusiness;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public void setCreateAteneaFactory(CreateAteneaFactory createAteneaFactory) {
        this.createAteneaFactory = createAteneaFactory;
    }

    public void setRetryCreateLineAteneaBusiness(RetryCreateLineAteneaBusiness retryCreateLineAteneaBusiness) {
        this.retryCreateLineAteneaBusiness = retryCreateLineAteneaBusiness;
    }

}
