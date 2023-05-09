package es.gossan.gosbilling.lucene.business;

import java.util.Date;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;

public interface IndexLuceneIncidenceBusiness {

    void indexAll() throws BusinessException;

    void createDocument(IncidenciasPasosSPDTO incidence);

    void updateDocument(IncidenciasPasosSPDTO incidence);

    void deleteDocument(IncidenciasPasosSPDTO incidence);

    float getIndexAllPorcentajeProcesado();

    Date getIndexAllFechaInicio();

    Date getIndexAllFechaFin();

    void indexAllStop();

    boolean isIndexing();

}
