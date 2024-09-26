package es.gossan.gosbilling.lucene.business;

import java.util.Collections;
import java.util.List;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Method;
import org.apache.log4j.Logger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.utils.CachePool;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosConnectionException;
import es.gossan.core.utils.GosRuleConnectionException;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.integration.be.connector.GossanBEConnector;
import es.gossan.gosbilling.lucene.dto.IndexAllStatusDTO;

public class LuceneIncidenceBusinessBeGossan implements ILuceneIncidenceBusiness {

    private static final Logger logger = Logger.getLogger(LuceneIncidenceBusinessBeGossan.class);

    private static final int CACHE_MAX_TIME_ALIVE_GET_INDEX_ALL_STATUS = 10 * 1000; // 10 segundos
    private static final int CACHE_MAX_TIME_ALIVE_IS_ACTIVE_SEARCH = 30 * 60 * 1000; // 30 minutos
    private static final int CACHE_MAX_TIME_ALIVE_IS_ACTIVE_LUCENE = 30 * 60 * 1000; // 30 minutos
    private static final int DELAY_OPERATE_DOCUMENT = 15 * 1000; // 15 segundos

    private static final String PROBLEMA_DE_CONEXION_CON_BE_GOSSAN = "Problema de conexión con BeGossan";

    private static final String URI_INDEX = "/system/lucene-incidence/index";
    private static final String URI_SEARCH = "/system/lucene-incidence/search";

    private GossanBEConnector gossanBEConnector;
    private ObjectMapper objectMapper;

    public void init() {
        // No hacemos nada
    }

    @Override
    public void indexAll() throws BusinessException, RuleException {
        if (gossanBEConnector == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, PROBLEMA_DE_CONEXION_CON_BE_GOSSAN);
        }

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_INDEX).append("/all");

                    ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, gossanBEConnector.headerWithToken(), url.toString(), null,
                            null);

                    HTTPUtils.client.validateResponse(response);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }).start();
    }

    @Override
    public List<IncidenciasPasosSPDTO> search(IncidenciasPasosSPDTO incidenciasPasos) throws RuleException, BusinessException {
        if (incidenciasPasos == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "DTO"));
        }

        if (gossanBEConnector == null) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, PROBLEMA_DE_CONEXION_CON_BE_GOSSAN);
        }

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_SEARCH).append("/");

            ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, gossanBEConnector.headerWithToken(), url.toString(),
                    objectMapper.writeValueAsString(incidenciasPasos), ContentType.APPLICATION_JSON);

            HTTPUtils.client.validateResponse(response);

            return HTTPUtils.client.readResponseOtherEntity(response, objectMapper, new TypeReference<List<IncidenciasPasosSPDTO>>() {
            });
        } catch (GosConnectionException | JsonProcessingException e) {
            logger.error(e.getMessage(), e);
        } catch (GosRuleConnectionException e) {
            throw new RuleException(e.getMessage(), e);
        }

        return Collections.emptyList();
    }

    /*
     * Dado que la operación de indexado se realiza en el API, será necesario esperar que Gosbilling confirme la transacción
     */
    @Override
    public void createDocument(IncidenciasPasosSPDTO incidenciasPasos) {
        if (gossanBEConnector == null) {
            return;
        }

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    UtilsEnum.instance.sleep(DELAY_OPERATE_DOCUMENT);

                    StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_INDEX).append("/")
                            .append(incidenciasPasos.getIncidencia().getId());

                    ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, gossanBEConnector.headerWithToken(), url.toString(), null,
                            ContentType.APPLICATION_JSON);

                    HTTPUtils.client.validateResponse(response);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }).start();
    }

    /*
     * Dado que la operación de indexado se realiza en el API, será necesario esperar que Gosbilling confirme la transacción
     */
    @Override
    public void updateDocument(IncidenciasPasosSPDTO incidenciasPasos) {
        if (gossanBEConnector == null) {
            return;
        }

        new Thread(new Runnable() {

            @Override
            public void run() {
                try {
                    UtilsEnum.instance.sleep(DELAY_OPERATE_DOCUMENT);

                    StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_INDEX).append("/")
                            .append(incidenciasPasos.getIncidencia().getId());

                    ClassicHttpResponse response = HTTPUtils.client.send(Method.PUT, gossanBEConnector.headerWithToken(), url.toString(), null,
                            ContentType.APPLICATION_JSON);

                    HTTPUtils.client.validateResponse(response);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }).start();
    }

    @Override
    public void deleteDocument(long codIncidence) {
        if (gossanBEConnector == null) {
            return;
        }

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_INDEX).append("/").append(codIncidence);

            ClassicHttpResponse response = HTTPUtils.client.send(Method.DELETE, gossanBEConnector.headerWithToken(), url.toString(), null,
                    ContentType.APPLICATION_JSON);

            HTTPUtils.client.validateResponse(response);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    @Override
    public void indexAllStop() {
        if (gossanBEConnector == null) {
            return;
        }

        try {
            StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_INDEX).append("/all/stop");

            ClassicHttpResponse response = HTTPUtils.client.send(Method.POST, gossanBEConnector.headerWithToken(), url.toString(), null,
                    ContentType.APPLICATION_JSON);

            HTTPUtils.client.validateResponse(response);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    /*
     * Establecemos una caché para eviter un exceso de llamadas al API
     */
    @Override
    public boolean isActiveSearch() {
        if (gossanBEConnector == null) {
            return false;
        }

        Boolean isActiveSearch = (Boolean) CachePool.service.getResource(LuceneIncidenceBusinessBeGossan.class.getName(), "isActiveSearch");

        if (isActiveSearch == null) {

            isActiveSearch = false;

            try {
                StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_SEARCH).append("/isActiveSearch");

                ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, gossanBEConnector.headerWithToken(), url.toString(), null, null);

                HTTPUtils.client.validateResponse(response);

                isActiveSearch = HTTPUtils.client.readResponseOtherEntity(response, objectMapper, new TypeReference<Boolean>() {
                });
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }

            CachePool.service.addResource(LuceneIncidenceBusinessBeGossan.class.getName(), "isActiveSearch", isActiveSearch,
                    CACHE_MAX_TIME_ALIVE_IS_ACTIVE_SEARCH);
        }

        return isActiveSearch;
    }

    @Override
    public IndexAllStatusDTO getIndexAllStatus() {
        if (gossanBEConnector == null) {
            return new IndexAllStatusDTO();
        }

        IndexAllStatusDTO indexAllStatusDTO = (IndexAllStatusDTO) CachePool.service.getResource(LuceneIncidenceBusinessBeGossan.class.getName(),
                "getIndexAllStatus");

        if (indexAllStatusDTO == null) {

            indexAllStatusDTO = new IndexAllStatusDTO();

            try {
                StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_INDEX).append("/all/status");

                ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, gossanBEConnector.headerWithToken(), url.toString(), null, null);

                HTTPUtils.client.validateResponse(response);

                indexAllStatusDTO = HTTPUtils.client.readResponseOtherEntity(response, objectMapper, new TypeReference<IndexAllStatusDTO>() {
                });
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }

            CachePool.service.addResource(LuceneIncidenceBusinessBeGossan.class.getName(), "getIndexAllStatus", indexAllStatusDTO,
                    CACHE_MAX_TIME_ALIVE_GET_INDEX_ALL_STATUS);
        }

        return indexAllStatusDTO;
    }

    /*
     * Establecemos una caché para eviter un exceso de llamadas al API
     */
    @Override
    public boolean isActiveLucene() {
        if (gossanBEConnector == null) {
            return false;
        }

        Boolean isActiveLucene = (Boolean) CachePool.service.getResource(LuceneIncidenceBusinessBeGossan.class.getName(), "isActiveLucene");

        if (isActiveLucene == null) {

            isActiveLucene = false;

            try {
                StringBuilder url = new StringBuilder().append(gossanBEConnector.urlService()).append(URI_INDEX).append("/isActiveLucene");

                ClassicHttpResponse response = HTTPUtils.client.send(Method.GET, gossanBEConnector.headerWithToken(), url.toString(), null, null);

                HTTPUtils.client.validateResponse(response);

                isActiveLucene = HTTPUtils.client.readResponseOtherEntity(response, objectMapper, new TypeReference<Boolean>() {
                });
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }

            CachePool.service.addResource(LuceneIncidenceBusinessBeGossan.class.getName(), "isActiveLucene", isActiveLucene,
                    CACHE_MAX_TIME_ALIVE_IS_ACTIVE_LUCENE);
        }

        return isActiveLucene;
    }

    public void setGossanBEConnector(GossanBEConnector gossanBEConnector) {
        this.gossanBEConnector = gossanBEConnector;
    }

    public void setObjectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
}
