package es.gossan.core.spring.factory;

import es.gossan.gosbilling.lucene.business.ILuceneIncidenceBusiness;

public class LuceneIncidenceBusinessFactory {

    private ILuceneIncidenceBusiness luceneIncidenceBusinessLocal;
    private ILuceneIncidenceBusiness luceneIncidenceBusinessBeGossan;

    public ILuceneIncidenceBusiness business() {
        if (luceneIncidenceBusinessBeGossan.isActiveLucence()) {
            return luceneIncidenceBusinessBeGossan;
        } else {
            return luceneIncidenceBusinessLocal;
        }
    }

    public void setLuceneIncidenceBusinessLocal(ILuceneIncidenceBusiness luceneIncidenceBusinessLocal) {
        this.luceneIncidenceBusinessLocal = luceneIncidenceBusinessLocal;
    }

    public void setLuceneIncidenceBusinessBeGossan(ILuceneIncidenceBusiness luceneIncidenceBusinessBeGossan) {
        this.luceneIncidenceBusinessBeGossan = luceneIncidenceBusinessBeGossan;
    }

}