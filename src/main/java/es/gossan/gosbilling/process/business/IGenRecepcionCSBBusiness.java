package es.gossan.gosbilling.process.business;

import java.util.List;

import org.primefaces.model.file.UploadedFile;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;

public interface IGenRecepcionCSBBusiness {

    void send(List<UploadedFile> uploadedFiles, ParamsRecepcionCSBDTO params) throws BusinessException, RuleException;

    boolean isSending();

    void stopShipping();

    float getPercentageSent();

    List<GetRecepcionCSBLogDTO> getListRecepcionCSBLog();
}
