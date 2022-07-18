package es.gossan.gosbilling.lucene.business;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.apache.lucene.analysis.core.SimpleAnalyzer;
import org.apache.lucene.analysis.standard.ClassicAnalyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.CorruptIndexException;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.apache.lucene.store.LockObtainFailedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.ContextLoader;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoArticuloCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVStocksAtributosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.mapper.IndexClienteCCMapper;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.lucene.bean.GosLuCliente;
import es.gossan.gosbilling.lucene.dto.GosLuceneDataDTO;
import es.gossan.gosbilling.lucene.dto.GosLuceneQueryDTO;
import es.gossan.gosbilling.param.cc.business.Constantes;

public class GosLuceneBusiness implements IGosLuceneBusiness, Serializable {

    private static final String TOKEN_FUZZY = "~";

    /**
     * serial uid
     */
    private static final long serialVersionUID = -548731251320337753L;
    private static final Logger logger = Logger.getLogger(GosLuceneBusiness.class);
    private static final int MAX_HITS = 200;

    private SessionProfileEnum sessionWorking;

    @Override
    public synchronized void indexar() throws BusinessException {
        List<ClienteCCDTO> clientes = null;
        File directorio = null;
        try {
            for (SessionProfileEnum item : SessionProfileEnum.values()) {
                if (item.isActive()) {
                    clientes = getForIndex((IndexClienteCCMapper) obtenerDAO(Constantes.ContextObjectName.CLIENTE_DAO, item));
                    directorio = new File(
                            GosSystemEnum.instance.value(GosSystemEnum.LUCENE_URL_INDEX) + System.getProperty("file.separator") + item.name());

                    if (directorio.exists()) {
                        // borramos el indice existente, vamos a crear uno nuevo.
                        for (File oldIndice : directorio.listFiles()) {
                            oldIndice.delete();
                        }
                    } else {
                        directorio.mkdirs();
                    }
                    indexar(directorio.toPath(), clientes);
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private List<ClienteCCDTO> getForIndex(IndexClienteCCMapper dao) throws BusinessException, RuleException {

        List<ClienteCCDTO> list = null;
        try {
            list = dao.getForIndex(new ClienteCCDTO());
            if (list != null && !list.isEmpty()) {
                for (ClienteCCDTO item : list) {
                    addRelationsInfo(dao, item);
                }
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }

        return list;
    }

    private void addRelationsInfo(IndexClienteCCMapper dao, ClienteCCDTO cliente) throws GossanMapperException, SQLException {
        ClienteCCDTO filterCodCliente = new ClienteCCDTO(cliente.getId());

        cliente.setDirecciones(dao.findToIndex(new DireccionClienteCCDTO(filterCodCliente, null)));

        // recuperamos los atributos.
        IVStocksAtributosCCDTO stockFilter = new IVStocksAtributosCCDTO();
        stockFilter.setCliente(filterCodCliente.getId());
        cliente.setArticulos(dao.findArtiCliAttIndex(stockFilter));

        // abonado txtterminal
        cliente.setAbonados(dao.getAbonadoForIndex(filterCodCliente));

        // referencia, numero de serie
        cliente.setArticulosAbonados(dao.getRefSerieForIndex(filterCodCliente));
    }

    private void indexar(Path indexDir, List<ClienteCCDTO> clientes) throws BusinessException {
        IndexWriterConfig indexWriterConfig = new IndexWriterConfig(new SimpleAnalyzer());
        IndexWriter indexWriter = null;
        Directory d = null;
        try {
            logger.info("Comienza la indexación del sistema");
            d = FSDirectory.open(indexDir);
            indexWriter = new IndexWriter(d, indexWriterConfig);

            int indexedDocumentCount = indexDocsClientes(indexWriter, clientes);

            logger.info("Se han indexado: " + indexedDocumentCount + " registros de clientes");
        } catch (CorruptIndexException e) {
            logger.error(e.getMessage(), e);
        } catch (LockObtainFailedException e) {
            logger.error(e.getMessage(), e);
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        } finally {
            if (indexWriter != null) {
                try {
                    indexWriter.close();
                } catch (IOException e) {
                    logger.error(e);
                }
            }
            if (d != null) {
                try {
                    d.close();
                } catch (IOException e) {
                    logger.error(e);
                }
            }

        }
    }

    private int indexDocsClientes(IndexWriter writer, List<ClienteCCDTO> clientes) throws CorruptIndexException, IOException {
        int i = 0;
        Document document = null;
        if (clientes != null && !clientes.isEmpty()) {
            for (ClienteCCDTO item : clientes) {
                try {
                    document = crearDocumentoCliente(item);
                    writer.addDocument(document);
                } catch (CorruptIndexException e) {
                    throw e;
                } catch (IOException e) {
                    throw e;
                } catch (Exception ex) {
                    // intentamos seguir a pesar del error.
                    logger.error(ex.getMessage(), ex);
                    if (item != null) {
                        logger.error(UtilsEnum.instance.toStringObject(item));
                    }
                    i--; // le restamos el que le suma por q no se escribe registro.
                }
                i++;
            }
        }
        return i;
    }

    public synchronized void indexarCliente(ClienteCCDTO cliente) {
        IndexWriter writer = null;
        try {

            IndexWriterConfig indexWriterConfig = new IndexWriterConfig(new SimpleAnalyzer());
            logger.info("Comienza la indexación del cliente");
            // recupera la dirección del indice e intenta indexar.
            writer = new IndexWriter(FSDirectory.open(Paths.get(GosSystemEnum.instance.value(GosSystemEnum.LUCENE_URL_INDEX)
                    + System.getProperty("file.separator") + JSFUtils.instance.getUser().getSessionProfile().name())), indexWriterConfig);

            IndexClienteCCMapper dao = (IndexClienteCCMapper) ContextLoader.getCurrentWebApplicationContext()
                    .getBean(Constantes.ContextObjectName.CLIENTE_DAO);

            writer.addDocument(crearDocumentoCliente(getCustomer(dao, cliente.getId())));

            logger.info(String.format("Cliente: %s Indexado", String.valueOf(cliente.getId())));

        } catch (CorruptIndexException e) {
            logger.error(e.getMessage(), e);
        } catch (IOException e) {
            logger.error(e.getMessage(), e);
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
    }

    private ClienteCCDTO getCustomer(IndexClienteCCMapper dao, long codCliente) throws BusinessException {
        ClienteCCDTO cliente = null;
        try {
            List<ClienteCCDTO> list = dao.getForIndex(new ClienteCCDTO(codCliente));
            if (list != null && !list.isEmpty()) {
                cliente = list.get(0);
                addRelationsInfo(dao, cliente);
            }
        } catch (GossanMapperException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        } catch (SQLException sql) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), sql);
        }

        return cliente;
    }

    /***
     * Elimina el documento del cliente y lo crea de nuevo.
     * 
     * @param cliente
     */
    public synchronized void indexarClienteModificado(ClienteCCDTO cliente) {
        IndexWriter writer = null;
        if (cliente != null && cliente.getId() != null) {
            try {
                IndexWriterConfig indexWriterConfig = new IndexWriterConfig(new SimpleAnalyzer());
                logger.info("Comienza la indexación del cliente");
                // recupera la dirección del indice e intenta indexar.
                writer = new IndexWriter(FSDirectory.open(Paths.get(GosSystemEnum.instance.value(GosSystemEnum.LUCENE_URL_INDEX)
                        + System.getProperty("file.separator") + JSFUtils.instance.getUser().getSessionProfile().name())), indexWriterConfig);

                MultiFieldQueryParser queryParser = new MultiFieldQueryParser(new String[] { GosLuCliente.COD_CLIENTE.getValue() },
                        new StandardAnalyzer());
                queryParser.setPhraseSlop(0);
                Query query = queryParser.parse(String.valueOf(cliente.getId()));
                writer.deleteDocuments(query);

                IndexClienteCCMapper dao = (IndexClienteCCMapper) ContextLoader.getCurrentWebApplicationContext()
                        .getBean(Constantes.ContextObjectName.CLIENTE_DAO);
                writer.addDocument(crearDocumentoCliente(getCustomer(dao, cliente.getId())));
                dao = null;
                logger.info(String.format("Cliente: %s indexado", String.valueOf(cliente.getId())));
            } catch (CorruptIndexException e) {
                logger.error(e.getMessage(), e);
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            } finally {
                if (writer != null) {
                    try {
                        writer.close();
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
                }
            }
        }
    }

    /**
     * @param item
     * @return
     */
    private Document crearDocumentoCliente(ClienteCCDTO item) {
        Document document;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        document = new Document();

        document.add(new StringField(GosLuCliente.COD_CLIENTE.getValue(), String.valueOf(item.getCodCliente()), Field.Store.YES));

        document.add(
                new TextField(GosLuCliente.NOMBRE.getValue(), StringUtils.isBlank(item.getTxtNombre()) ? "" : item.getTxtNombre(), Field.Store.YES));
        document.add(new TextField(GosLuCliente.PRIMER_APELLIDO.getValue(), StringUtils.isBlank(item.getTxtApellido()) ? "" : item.getTxtApellido(),
                Field.Store.YES));
        document.add(new TextField(GosLuCliente.SEGUNDO_APELLIDO.getValue(),
                StringUtils.isBlank(item.getTxtLastApellido()) ? "" : item.getTxtLastApellido(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.EMAIL.getValue(), StringUtils.isBlank(item.getTxtEmail()) ? "" : item.getTxtEmail().toLowerCase(),
                Field.Store.YES));
        document.add(new StringField(GosLuCliente.DNI.getValue(),
                StringUtils.isBlank(item.getTxtIndfiscal()) ? "" : item.getTxtIndfiscal().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.NIF.getValue(),
                StringUtils.isBlank(item.getTxtIndfiscal()) ? "" : item.getTxtIndfiscal().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.CIF.getValue(),
                StringUtils.isBlank(item.getTxtIndfiscal()) ? "" : item.getTxtIndfiscal().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.FAX.getValue(), StringUtils.isBlank(item.getTxtNumfax()) ? "" : item.getTxtNumfax().toLowerCase(),
                Field.Store.YES));
        document.add(new StringField(GosLuCliente.TELEFONO.getValue(),
                StringUtils.isBlank(item.getTxtNumtelf1()) ? "" : item.getTxtNumtelf1().toLowerCase(), Field.Store.YES));
        document.add(new StringField(GosLuCliente.TELEFONO_SECUNDARIO.getValue(),
                StringUtils.isBlank(item.getTxtNumtelf2()) ? "" : item.getTxtNumtelf2().toLowerCase(), Field.Store.YES));
        document.add(new TextField(GosLuCliente.OBSERVACIONES.getValue(),
                StringUtils.isBlank(item.getTxtObservaciones()) ? "" : item.getTxtObservaciones(), Field.Store.YES));
        document.add(
                new StringField(GosLuCliente.FECHA_ALTA.getValue(), item.getFecAlta() != null ? sdf.format(item.getFecAlta()) : "", Field.Store.YES));
        document.add(
                new StringField(GosLuCliente.FECHA_BAJA.getValue(), item.getFecBaja() != null ? sdf.format(item.getFecBaja()) : "", Field.Store.YES));
        document.add(
                new StringField(GosLuCliente.DOMAIN.getValue(), item.getDomain() != null ? String.valueOf(item.getDomain()) : "", Field.Store.YES));
        document.add(new StringField(GosLuCliente.COD_CLIENTE_PADRE.getValue(),
                item.getCodClienteP() != null ? String.valueOf(item.getCodClienteP()) : "", Field.Store.YES));

        if (item.getDirecciones() != null && !item.getDirecciones().isEmpty()) {
            for (DireccionClienteCCDTO dircli : item.getDirecciones()) {
                if (dircli.getDireccion().getTipoDireccion().getId() == TipoDireccionEnum.INSTALACION.getValor()) {
                    document.add(new TextField(GosLuCliente.CALLE.getValue(),
                            !StringUtils.isBlank(dircli.getDireccion().getTxtFormatoCalle()) ? dircli.getDireccion().getTxtFormatoCalle() : "",
                            Field.Store.YES));
                    document.add(new StringField(GosLuCliente.COD_POSTAL.getValue(),
                            StringUtils.isBlank(dircli.getDireccion().getCodPostal()) ? "" : dircli.getDireccion().getCodPostal(), Field.Store.YES));
                }
            }
        }

        if (item.getArticulos() != null && !item.getArticulos().isEmpty()) {
            for (IVStocksAtributosCCDTO ele : item.getArticulos()) {
                document.add(new TextField(GosLuCliente.ARTICULOS.getValue(), StringUtils.isBlank(ele.getTxtAtributo()) ? "" : ele.getTxtAtributo(),
                        Field.Store.YES));
            }
        }

        if (item.getAbonados() != null && !item.getAbonados().isEmpty()) {
            for (AbonadosCCDTO ele : item.getAbonados()) {
                document.add(new StringField(GosLuCliente.TERMINAL.getValue(),
                        StringUtils.isBlank(ele.getTxtTerminal()) ? "" : ele.getTxtTerminal().toLowerCase(), Field.Store.YES));
            }
        }

        if (item.getArticulosAbonados() != null && !item.getArticulosAbonados().isEmpty()) {
            for (AbonadoArticuloCCDTO ele : item.getArticulosAbonados()) {
                if (ele != null) { // el listado puede ser null debido al mapping, solo pasará si num_serie y ref_aticulos es null
                    document.add(new StringField(GosLuCliente.NUM_SERIE.getValue(),
                            StringUtils.isBlank(ele.getNumSerie()) ? "" : ele.getNumSerie().toLowerCase(), Field.Store.YES));

                    document.add(new StringField(GosLuCliente.REF_ARTICULO.getValue(),
                            StringUtils.isBlank(ele.getRefArticulo()) ? "" : ele.getRefArticulo().toLowerCase(), Field.Store.YES));
                }
            }
        }
        // document.add(new Field(GosLuDocumentEnum.class.getSimpleName(), GosLuDocumentEnum.CLIENTE.name(), Field.Store.YES,
        // Field.Index.NOT_ANALYZED));
        return document;
    }

    @Override
    public List<GosLuceneDataDTO> search(GosLuceneQueryDTO queryDTO) throws RuleException, BusinessException {
        return this.search(queryDTO, GosLuCliente.toArray());
    }

    @Override
    public List<GosLuceneDataDTO> search(GosLuceneQueryDTO queryDTO, String[] fields) throws RuleException, BusinessException {
        Path file = Paths.get(GosSystemEnum.instance.value(GosSystemEnum.LUCENE_URL_INDEX) + System.getProperty("file.separator")
                + JSFUtils.instance.getUser().getSessionProfile().name());

        List<GosLuceneDataDTO> resultados = new ArrayList<GosLuceneDataDTO>();

        // comprobamos q existe indice
        if (Files.exists(file) && Files.isDirectory(file)) {
            // comprobamos que se ha informado una query string
            if (queryDTO != null && !StringUtils.isBlank(queryDTO.getQueryString())) {
                try {
                    Directory directory = FSDirectory.open(file);
                    DirectoryReader dr = DirectoryReader.open(directory);
                    IndexSearcher searcher = new IndexSearcher(dr);
                    // IndexSearcher searcher = new IndexSearcher(IndexReader.open(directory));
                    // Busqueda de campos clientes
                    // MultiFieldQueryParser queryParser = new MultiFieldQueryParser(Version.LUCENE_41, GosLuCliente.toArray(), new SpanishAnalyzer(
                    // Version.LUCENE_41));

                    // StandardAnalyzer
                    MultiFieldQueryParser queryParser = new MultiFieldQueryParser(fields, new ClassicAnalyzer());
                    queryParser.setAllowLeadingWildcard(true);

                    int limit = MAX_HITS;

                    if (queryDTO.getQueryLimit() != null) {
                        limit = queryDTO.getQueryLimit();
                    }

                    // FuzzyQuery

                    // queryParser.setPhraseSlop(0);
                    // queryParser.setLowercaseExpandedTerms(true);
                    Query query = queryParser.parse(queryDTO.getQueryString());

                    TopDocs topDocs = searcher.search(query, limit);

                    ScoreDoc[] hits = topDocs.scoreDocs;

                    logger.debug(hits.length + " Record(s) Found");
                    if (hits.length == 0) {
                        logger.debug("fuzzy search active!");
                        String[] token = queryDTO.getQueryString().split(" ");
                        String queryString = "";
                        if (token != null && token.length > 0) {
                            for (String item : token) {
                                queryString += " " + item + TOKEN_FUZZY;
                            }
                            query = queryParser.parse(queryString);

                            topDocs = searcher.search(query, limit);
                            hits = topDocs.scoreDocs;
                            logger.debug(hits.length + " Record(s) Found");
                        }
                    }

                    for (int i = 0; i < hits.length; i++) {
                        int docId = hits[i].doc;
                        Document d = searcher.doc(docId);
                        // if (StringUtils.equalsIgnoreCase(GosLuDocumentEnum.CLIENTE.name(), d.get(GosLuDocumentEnum.class.getSimpleName()))) {
                        resultados.add(new GosLuceneDataDTO(parserDocument2Cliente(d)));
                        // }
                    }

                    dr.close();
                    directory.close();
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

    private ClienteCCDTO parserDocument2Cliente(Document documento) {
        ClienteCCDTO cliente = new ClienteCCDTO();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String value = "";

        try {
            value = documento.get(GosLuCliente.COD_CLIENTE.getValue());
            cliente.setCodCliente(StringUtils.isBlank(value) ? null : Long.parseLong(value));
        } catch (NumberFormatException nfe) {
            logger.error(nfe);
        }

        value = documento.get(GosLuCliente.CIF.getValue());
        cliente.setTxtIndfiscal(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.EMAIL.getValue());
        cliente.setTxtEmail(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.FAX.getValue());
        cliente.setTxtNumfax(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.TELEFONO.getValue());
        cliente.setTxtNumtelf1(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.TELEFONO_SECUNDARIO.getValue());
        cliente.setTxtNumtelf2(StringUtils.isBlank(value) ? null : value);
        try {
            value = documento.get(GosLuCliente.FECHA_ALTA.getValue());
            cliente.setFecAlta(StringUtils.isBlank(value) ? null : sdf.parse(value));
        } catch (Throwable e) {
            logger.error(e.getMessage(), e);
        }
        try {
            value = documento.get(GosLuCliente.FECHA_BAJA.getValue());
            cliente.setFecBaja(StringUtils.isBlank(value) ? null : sdf.parse(value));
        } catch (java.text.ParseException e) {
            logger.error(e.getMessage(), e);
        }

        value = documento.get(GosLuCliente.NOMBRE.getValue());
        cliente.setTxtNombre(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.OBSERVACIONES.getValue());
        cliente.setTxtObservaciones(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.PRIMER_APELLIDO.getValue());
        cliente.setTxtApellido(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.SEGUNDO_APELLIDO.getValue());
        cliente.setTxtLastApellido(StringUtils.isBlank(value) ? null : value);

        value = documento.get(GosLuCliente.DOMAIN.getValue());
        try {
            cliente.setDomain(StringUtils.isBlank(value) ? null : Long.parseLong(value));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            cliente.setDomain(null);
        }

        value = documento.get(GosLuCliente.COD_CLIENTE_PADRE.getValue());
        try {
            cliente.setCodClienteP(StringUtils.isBlank(value) ? null : Long.parseLong(value));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            cliente.setDomain(null);
        }

        value = documento.get(GosLuCliente.CALLE.getValue());
        if (!StringUtils.isBlank(value)) {
            cliente.setDireccion(new DireccionCCDTO());
            cliente.getDireccion().setTxtFormatoCalle(value);
            value = documento.get(GosLuCliente.COD_POSTAL.getValue());
            if (!StringUtils.isBlank(value)) {
                cliente.getDireccion().setCodPostal(value);
            }
        }

        return cliente;
    }

    private Object obtenerDAO(String name, SessionProfileEnum session) {
        // establecer la session de trabajo.
        falseLogin(session);
        // recuperar el dao
        return ContextLoader.getCurrentWebApplicationContext().getBean(name);
    }

    private void falseLogin(SessionProfileEnum session) {
        SecurityContextHolder.getContext().setAuthentication(createFakeAutentication(session));
    }

    private Authentication createFakeAutentication(SessionProfileEnum session) {
        sessionWorking = session;
        return new Authentication() {

            /**
             * serialuid
             */
            private static final long serialVersionUID = -2589278339584450775L;

            private Object o = new GosUser("system", "", true, false, true, false, GosLuceneBusiness.this.sessionWorking.name().toLowerCase(),
                    "system", AuthorityUtils.NO_AUTHORITIES);;

            @Override
            public String getName() {
                return "system";
            }

            @Override
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
            }

            @Override
            public boolean isAuthenticated() {
                return true;
            }

            @Override
            public Object getPrincipal() {
                return o;
            }

            @Override
            public Object getDetails() {
                return null;
            }

            @Override
            public Object getCredentials() {
                return AuthorityUtils.NO_AUTHORITIES;
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {
                return null;
            }
        };
    }

}
