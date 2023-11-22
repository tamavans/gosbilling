package es.gossan.gosbilling.integracion.masmovil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import com.squareup.okhttp.logging.HttpLoggingInterceptor;
import com.squareup.okhttp.logging.HttpLoggingInterceptor.Level;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.integracion.masmovil.connector.MasmovilCommunityConnector;
import es.gossan.it.masmovil.client.api.CuentaApi;
import es.gossan.it.masmovil.client.api.QueryUtilApi;
import es.gossan.it.masmovil.client.model.AccountRow;
import es.gossan.it.masmovil.client.model.AccountsResponse;
import es.gossan.it.masmovil.client.model.AssetListRows;
import es.gossan.it.masmovil.client.model.AssetsResponse;
import es.gossan.it.masmovil.client.model.CatalogResponse;
import es.gossan.it.rest.client.ApiException;

public class MasMovilCommunityBusiness implements IMasMovilCommunityBusiness {

    private static final long serialVersionUID = -65008000779484793L;

    private static final Logger LOGGER = LogManager.getLogger(MasMovilCommunityBusiness.class);

    private static final int CONNECTION_TIMEOUT = 60_000 * 15;
    private static final int DEFAULT_ROWS_PER_PAGE = 100;
    private static final int DEFAULT_ACTUAL_PAGE = 1;
    private static final int HTTP_STATUS_CODE_404 = 404;

    private MasmovilCommunityConnector masmovilCommunityConnector;
    private QueryUtilApi queryUtilApi;
    private CuentaApi cuentaApi;

    public void init() {
        try {
            if (masmovilCommunityConnector != null) {

                HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor(new HttpLoggingInterceptor.Logger() {

                    @Override
                    public void log(String message) {
                        if (LOGGER.isInfoEnabled())
                            LOGGER.info(message);
                    }
                });
                httpLoggingInterceptor.setLevel(Level.BODY);

                queryUtilApi.getApiClient().setBasePath(masmovilCommunityConnector.urlContextService());
                queryUtilApi.getApiClient().setDebugging(true);
                queryUtilApi.getApiClient().setConnectTimeout(CONNECTION_TIMEOUT);
                queryUtilApi.getApiClient().setReadTimeout(CONNECTION_TIMEOUT);
                queryUtilApi.getApiClient().setLoggingInterceptor(httpLoggingInterceptor);

                cuentaApi.getApiClient().setBasePath(masmovilCommunityConnector.urlContextService());
                cuentaApi.getApiClient().setDebugging(true);
                cuentaApi.getApiClient().setConnectTimeout(CONNECTION_TIMEOUT);
                cuentaApi.getApiClient().setReadTimeout(CONNECTION_TIMEOUT);
                cuentaApi.getApiClient().setLoggingInterceptor(httpLoggingInterceptor);
            }
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    @Override
    public Optional<CatalogResponse> getCatalogue() throws BusinessException, RuleException {
        try {
            if (masmovilCommunityConnector != null) {
                queryUtilApi.getApiClient().setApiKey(masmovilCommunityConnector.getToken());
                return Optional.of(queryUtilApi.getCatalogue(new BigDecimal(0)));
            } else
                return Optional.empty();
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    @Override
    public List<AssetListRows> getAssetHierarchy(String customerId) throws BusinessException {
        List<AssetListRows> assetListRows = new ArrayList<>();

        try {
            if (masmovilCommunityConnector != null) {
                cuentaApi.getApiClient().setApiKey(masmovilCommunityConnector.getToken());

                int actualPage = DEFAULT_ACTUAL_PAGE;
                int pages = DEFAULT_ACTUAL_PAGE;

                while (actualPage <= pages) {
                    AssetsResponse assetsResponse = cuentaApi.getAssetHierarchy(customerId, new BigDecimal(DEFAULT_ROWS_PER_PAGE),
                            new BigDecimal(actualPage), null, null, null, null);

                    assetListRows.addAll(assetsResponse.getRows());

                    pages = Integer.parseInt(assetsResponse.getPages().get(0));
                    actualPage++;
                }
            }
        } catch (ApiException e) {
            if (e.getCode() != 404) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return assetListRows;
    }

    @Override
    public Optional<AccountRow> findCustomer(ClienteCCDTO cliente) throws BusinessException {
        try {
            if (masmovilCommunityConnector != null) {
                cuentaApi.getApiClient().setApiKey(masmovilCommunityConnector.getToken());

                AccountsResponse accountsResponse = cuentaApi.getAccountList(new BigDecimal(DEFAULT_ROWS_PER_PAGE),
                        new BigDecimal(DEFAULT_ACTUAL_PAGE), cliente.getTxtIndfiscal());

                if (accountsResponse.getRows() != null && !accountsResponse.getRows().isEmpty()) {
                    return Optional.of(accountsResponse.getRows().get(0));
                }
            }

            return Optional.empty();
        } catch (ApiException apiEx) {
            if (apiEx.getCode() != HTTP_STATUS_CODE_404) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), apiEx);
            } else {
                return Optional.empty();
            }
        }
    }

    public void setQueryUtilApi(QueryUtilApi queryUtilApi) {
        this.queryUtilApi = queryUtilApi;
    }

    public void setMasmovilCommunityConnector(MasmovilCommunityConnector masmovilCommunityConnector) {
        this.masmovilCommunityConnector = masmovilCommunityConnector;
    }

    public void setCuentaApi(CuentaApi cuentaApi) {
        this.cuentaApi = cuentaApi;
    }

}
