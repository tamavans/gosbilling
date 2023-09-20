package es.gossan.gosbilling.lucene.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.lucene.dto.IndexAllStatusDTO;

public interface ILuceneIncidenceBusiness {

    void indexAll() throws BusinessException, RuleException;

    void createDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void updateDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void deleteDocument(IncidenciasPasosSPDTO incidenciasPasos);

    void indexAllStop();

    IndexAllStatusDTO getIndexAllStatus();

    boolean isActiveLucence();

    List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidence) throws RuleException, BusinessException;

    boolean isActiveSearch();

}
