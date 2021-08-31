package es.gossan.gosbilling.abonado.cc.business.atenea;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.lucene.business.IGosLuceneBusiness;
import es.gossan.gosbilling.provision.pr.bean.IProvisionStatus;
import es.gossan.gosbilling.provision.pr.bean.ProvisionEnum;

public class RollbackIndexChangeSubscriberAteneaImpl implements RollbackIndexChangeSubscriberAtenea {

    private IProvisionStatus provisionStatus;
    private IGosLuceneBusiness gosLuceneBusiness;

    /*
     * TODO: Rollback Atenea Cambio de cliente: OJO! esto debería pertenecer a la capa de negocio de abonados, pero a su vez estar fuera de la
     * transacción, para ello se plantea para futuro la posibilidad de usar applicationEventPublisher.publishEvent / @TransactionalEventListener(phase
     * = TransactionPhase.AFTER_ROLLBACK)
     */

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void rollbackIndexlucene(long origenCliente, long destinoCliente) {
        if (provisionStatus.isActive(ProvisionEnum.ATENEA)) {
            gosLuceneBusiness.indexarClienteModificado(new ClienteCCDTO(origenCliente));
            gosLuceneBusiness.indexarClienteModificado(new ClienteCCDTO(destinoCliente));
        }
    }

    public void setProvisionStatus(IProvisionStatus provisionStatus) {
        this.provisionStatus = provisionStatus;
    }

    public void setGosLuceneBusiness(IGosLuceneBusiness gosLuceneBusiness) {
        this.gosLuceneBusiness = gosLuceneBusiness;
    }

}
