package es.gossan.gosbilling.lucene.business;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.standard.ClassicAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.Sort;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;
import org.apache.lucene.search.SortedNumericSortField;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.lucene.bean.IncidenciaFieldsLuceneDocument;
import es.gossan.gosbilling.lucene.dto.GosLuceneQueryDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class LuceneIncidenceBusiness implements SearchLuceneIncidence, IndexLuceneIncidenceBusiness, Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -548731251320337753L;
    private static final Logger logger = Logger.getLogger(LuceneIncidenceBusiness.class);
    private static final int MAX_HITS = 200;

    private static final Executor executor = Executors.newSingleThreadExecutor();
    private static boolean indexing = false;

    /*
     * Actualmente podemos monitorizar el proceso de indexación porque el bean tiene un scope de SINGLETON, esto implica que no es posible
     * concurrencia en el proceso de indexación.
     * 
     * Si fuese necesario concurrencia, una forma de atacar el problema sería tal y como lo hace el ProcesoImpresionFactura, utilizando el contexto de
     * la aplicación para almacenar la información necesaria para controlar el proceso.
     * 
     * FacesContext.getCurrentInstance().getExternalContext().getApplicationMap()
     */
    private float indexAllPorcentajeProcesado = 0;
    private Date indexAllFechaInicio = null;
    private Date indexAllFechaFin = null;
    private boolean stopIndexing = false;

    @Override
    public void indexAll() throws BusinessException {

        if (setStartIndexing()) {

            logger.info("Index incidence: Start");

            indexAllFechaInicio = new Date();
            indexAllFechaFin = null;
            stopIndexing = false;

            try {
                Path indexPath = createNewIndexPath();

                if (indexPath != null) {
                    IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness = ContextLoader.getCurrentWebApplicationContext()
                            .getBean(Constantes.ContextObjectName.SP_INCIDENCIAS_PASOS_BUSINESS, IIncidenciasPasosSPBusiness.class);

                    Date maxFecIntroduccion = incidenciasPasosSPBusiness.maxFecIntroduccion();
                    Date minFecIntroduccion = incidenciasPasosSPBusiness.minFecIntroduccion();

                    if (maxFecIntroduccion != null && minFecIntroduccion != null) {
                        indexAllPorcentajeProcesado = 0;

                        int numDiasProcesar = UtilsEnum.instance.numeroDiasEntreDosFechas(minFecIntroduccion, maxFecIntroduccion) + 1;
                        int numDiasProcesados = 0;

                        Calendar fechaProcesar = Calendar.getInstance();
                        fechaProcesar.setTime(maxFecIntroduccion);

                        while (!stopIndexing && fechaProcesar.getTime().compareTo(minFecIntroduccion) >= 0) {
                            logger.info("Index incidence: Processing " + new SimpleDateFormat("dd/MM/yyyy").format(fechaProcesar.getTime()));

                            IncidenciasPasosSPDTO incidenciasPasosFind = new IncidenciasPasosSPDTO();

                            incidenciasPasosFind.setFecIntroduccion(fechaProcesar.getTime());
                            incidenciasPasosFind.setFecHasta(fechaProcesar.getTime());

                            List<IncidenciasPasosSPDTO> listIncidenciasPasosIndexar = incidenciasPasosSPBusiness.find(incidenciasPasosFind);

                            if (listIncidenciasPasosIndexar != null && !listIncidenciasPasosIndexar.isEmpty()) {
                                indexIncidenceList(indexPath, incidenciasPasosSPBusiness, listIncidenciasPasosIndexar);
                            }

                            fechaProcesar.add(Calendar.DAY_OF_MONTH, -1);

                            numDiasProcesados++;

                            indexAllPorcentajeProcesado = (float) numDiasProcesados * 100 / numDiasProcesar;

                            UtilsEnum.instance.sleep(10000);
                        }
                    }
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            } finally {
                setStopIndexing();
            }

            indexAllFechaFin = new Date();

            logger.info("Index incidence: End");
        }
    }

    @Override
    public void indexAllStop() {
        stopIndexing = true;
    }

    private boolean setStartIndexing() {
        synchronized (LuceneIncidenceBusiness.class) {
            if (indexing) {
                return false;
            } else {
                indexing = true;
                return true;
            }
        }
    }

    @Override
    public boolean isIndexing() {
        return indexing;
    }

    private void setStopIndexing() {
        synchronized (LuceneIncidenceBusiness.class) {
            indexing = false;
        }
    }

    private Path createNewIndexPath() {
        Path pathDirectory = pathDirectoryIndex();
        if (pathDirectory != null) {
            File directory = pathDirectory.toFile();
            if (directory.exists()) {
                for (File oldIndice : directory.listFiles()) {
                    oldIndice.delete();
                }
            } else {
                directory.mkdirs();
            }
        }
        return pathDirectory;
    }

    private Path pathDirectoryIndex() {
        try {
            IParamGSBusiness paramGSBusiness = ContextLoader.getCurrentWebApplicationContext().getBean(Constantes.ContextObjectName.GS_PARAM_BUSINESS,
                    IParamGSBusiness.class);
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.LUCENE_INCIDENCIA_URL);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                return Paths.get(param.getValor());
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        return null;
    }

    private void indexIncidenceList(Path pathDirectory, IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness,
            List<IncidenciasPasosSPDTO> listadoIndexar) throws IOException, BusinessException {
        try (Directory indexDirectory = FSDirectory.open(pathDirectory)) {

            try (IndexWriter indexWriter = new IndexWriter(indexDirectory, new IndexWriterConfig(new SimpleAnalyzer()))) {
                int contador = 100;
                for (int i = 0, max = listadoIndexar.size(); i < max; i++) {
                    if (i != 0 && i % 100 == 0) {
                        incidenciasPasosSPBusiness.loadExtraData(listadoIndexar, contador, contador + 100);
                        contador += 100;
                    }
                    indexIncidence(indexWriter, listadoIndexar.get(i));
                }
            }
        }
    }

    private void indexIncidence(IndexWriter indexWriter, IncidenciasPasosSPDTO incidencia) {
        try {
            Document document = LuceneParserIncidence.get.documentFromIncidence(incidencia);
            indexWriter.addDocument(document);
        } catch (Exception e) {
            logger.error("Index incidence: Error al procesar la incidencia " + incidencia.getIncidencia().getId(), e);
        }
    }

    public List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidence) throws RuleException, BusinessException {

        List<IncidenciasPasosSPDTO> resultados = new ArrayList<>();

        Path file = pathDirectoryIndex();

        if (file != null && Files.exists(file) && Files.isDirectory(file)) {
            try {
                try (Directory directory = FSDirectory.open(file); DirectoryReader dr = DirectoryReader.open(directory);) {

                    IndexSearcher searcher = new IndexSearcher(dr);

                    LuceneQuery incidenceQuery = LuceneParserIncidence.get.queryFromIncidence(incidence);

                    // StandardAnalyzer
                    MultiFieldQueryParser queryParser = new MultiFieldQueryParser(
                            // IncidenciaFieldsLuceneDocument.valuesAsString()
                            incidenceQuery.getFields().toArray(new String[] {}), new ClassicAnalyzer());
                    queryParser.setAllowLeadingWildcard(true);

                    Query query = queryParser.parse(incidenceQuery.getQueryString());
                    TopDocs topDocs = searcher.search(query, Integer.MAX_VALUE,
                            new Sort(new SortField(IncidenciaFieldsLuceneDocument.DATE_UPDATE.name(), Type.STRING, true),
                                    new SortedNumericSortField(IncidenciaFieldsLuceneDocument.ID.name(), Type.LONG, true)));

                    ScoreDoc[] hits = topDocs.scoreDocs;
                    for (int i = 0; i < hits.length; i++) {
                        int docId = hits[i].doc;
                        Document d = searcher.doc(docId);
                        resultados.add(LuceneParserIncidence.get.incidenceFromDocument(d));
                    }

                }
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            } catch (ParseException e) {
                logger.error(e.getMessage(), e);
                throw new BusinessException(BusinessErrorCode.ILLEGAL_EXPRESSION.getCode(), e, false);
            }
        } else {
            logger.warn("Cuidado ---- No existe indice ---, sin indice la busqueda no funciona.");
        }
        return resultados;

    }

    @Override
    public List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO queryDTO) throws RuleException, BusinessException {
        return this.search(queryDTO, IncidenciaFieldsLuceneDocument.valuesAsString());
    }

    @Override
    public List<IncidenciasPasosSPDTO> search(GosLuceneQueryDTO queryDTO, String[] fields) throws RuleException, BusinessException {
        List<IncidenciasPasosSPDTO> resultados = new ArrayList<>();

        Path file = pathDirectoryIndex();
        // comprobamos q existe indice
        if (file != null && Files.exists(file) && Files.isDirectory(file)) {
            // comprobamos que se ha informado una query string
            if (queryDTO != null && !StringUtils.isBlank(queryDTO.getQueryString())) {
                try {
                    try (Directory directory = FSDirectory.open(pathDirectoryIndex()); DirectoryReader dr = DirectoryReader.open(directory);) {

                        IndexSearcher searcher = new IndexSearcher(dr);

                        // StandardAnalyzer
                        MultiFieldQueryParser queryParser = new MultiFieldQueryParser(fields, new ClassicAnalyzer());
                        queryParser.setAllowLeadingWildcard(true);

                        Query query = queryParser.parse(queryDTO.getQueryString());

                        TopDocs topDocs = searcher.search(query, MAX_HITS);

                        ScoreDoc[] hits = topDocs.scoreDocs;

                        for (int i = 0; i < hits.length; i++) {
                            int docId = hits[i].doc;
                            Document d = searcher.doc(docId);
                            resultados.add(LuceneParserIncidence.get.incidenceFromDocument(d));
                        }

                    }
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                } catch (ParseException e) {
                    logger.error(e.getMessage(), e);
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_EXPRESSION.getCode(), e, false);
                }
            } else {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.SEARCH_EMPTY_QUERY_STRING));
            }
        } else {
            logger.warn("Cuidado ---- No existe indice ---, sin indice la busqueda no funciona.");
        }
        return resultados;
    }

    @Override
    public void createDocument(IncidenciasPasosSPDTO incidence) {

        Path pathDirectory = pathDirectoryIndex();
        if (pathDirectory != null) {
            try {
                executor.execute(new CreateIncidenceLuceneRunnableImpl(pathDirectory, getEntity(incidence)));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }

    }

    public IncidenciasPasosSPDTO getEntity(IncidenciasPasosSPDTO incidence) throws BusinessException, RuleException {
        IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness = ContextLoader.getCurrentWebApplicationContext()
                .getBean(Constantes.ContextObjectName.SP_INCIDENCIAS_PASOS_BUSINESS, IIncidenciasPasosSPBusiness.class);
        List<IncidenciasPasosSPDTO> list = incidenciasPasosSPBusiness.find(new IncidenciasPasosSPDTO(incidence.getIncidencia().getId()));
        return list.get(0);
    }

    @Override
    public void updateDocument(IncidenciasPasosSPDTO incidence) {

        try {
            Path pathDirectory = pathDirectoryIndex();
            if (pathDirectory != null) {
                executor.execute(new UpdateIncidenceLuceneRunnableImpl(pathDirectory, getEntity(incidence)));
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

    }

    @Override
    public void deleteDocument(IncidenciasPasosSPDTO incidence) {
        Path pathDirectory = pathDirectoryIndex();
        if (pathDirectory != null) {
            executor.execute(new DeleteIncidenceLuceneRunnableImpl(pathDirectory, incidence));
        }
    }

    @Override
    public float getIndexAllPorcentajeProcesado() {
        return indexAllPorcentajeProcesado;
    }

    @Override
    public Date getIndexAllFechaInicio() {
        return indexAllFechaInicio;
    }

    @Override
    public Date getIndexAllFechaFin() {
        return indexAllFechaFin;
    }
}
