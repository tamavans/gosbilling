package es.gossan.gosbilling.lucene.business;

import java.nio.file.Path;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.search.Query;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.lucene.bean.IncidenciaFieldsLuceneDocument;

public class DeleteIncidenceLuceneRunnableImpl implements Runnable {
    private static final Logger logger = Logger.getLogger(DeleteIncidenceLuceneRunnableImpl.class);

    private Path pathDirectory;
    private IncidenciasPasosSPDTO incidence;

    public DeleteIncidenceLuceneRunnableImpl(Path pathDirectory, IncidenciasPasosSPDTO incidence) {
        super();
        this.pathDirectory = pathDirectory;
        this.incidence = incidence;
    }

    @Override
    public void run() {
        try (Directory indexDirectory = FSDirectory.open(pathDirectory);
                IndexWriter indexWriter = new IndexWriter(indexDirectory, new IndexWriterConfig(new SimpleAnalyzer()))) {

            MultiFieldQueryParser queryParser = new MultiFieldQueryParser(new String[] { IncidenciaFieldsLuceneDocument.ID.name() },
                    new StandardAnalyzer());
            queryParser.setPhraseSlop(0);
            // queryParser.setLowercaseExpandedTerms(true);
            Query query = queryParser.parse(incidence.getIncidencia().getId().toString());

            indexWriter.deleteDocuments(query);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

    }

}
