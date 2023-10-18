package es.gossan.gosbilling.clientes.cc.business;

import java.io.Serializable;

import org.primefaces.model.file.UploadedFile;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.StreamDTO;
import es.gossan.gosbilling.clientes.cc.bean.ContratoREDTO;

/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. * * @author jmsanchezmartagon * */
public interface IContratoREBusiness extends Serializable {

    void init();

    public StreamDTO imprimeContrato(ContratoREDTO contrato) throws BusinessException, RuleException;

    public StreamDTO firmarContratoDisco(UploadedFile fileUpload, ContratoREDTO contrato) throws BusinessException, RuleException;
}