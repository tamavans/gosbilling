package es.gossan.gosbilling.lucene.business;

import java.util.List;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.lucene.dto.GosLuceneQueryDTO;

public interface SearchLuceneIncidence {

    List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidence) throws RuleException, BusinessException;

    List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO query) throws RuleException, BusinessException;

    List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO query, String[] fields) throws RuleException, BusinessException;

    boolean isActiveSearch();

}
