package es.gossan.gosbilling.provision.pr.business;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.sql.SQLException;
import java.util.Collections;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.mapper.exception.GossanMapperException;
import es.gossan.gosbilling.provision.pr.dto.ServicioMasmovilExternalClientPRDTO;
import es.gossan.gosbilling.provision.pr.dto.ServicioMasmovilExternalClientPackageTypeEnum;
import es.gossan.gosbilling.provision.pr.mapper.ServicioMasmovilExternalClientPRMapper;

@RunWith(MockitoJUnitRunner.class)
public class ServicioMasmovilExternalClientPRBusinessTest {
    @InjectMocks
    private ServicioMasmovilExternalClientPRBusiness servicioMasmovilExternalClientExternalClientPRBusiness;

    @Mock
    private ServicioMasmovilExternalClientPRMapper dao;

    // @Mock
    // private IUtilsMessages UtilsMessagesEnum;

    @Test(expected = BusinessException.class)
    public void shouldNotBeMissingParameter() throws BusinessException, RuleException {
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(null);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodService() throws BusinessException, RuleException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, null, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClientExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodService() throws BusinessException, RuleException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 0l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClientExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodPaquete() throws BusinessException, RuleException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientExternalClient = new ServicioMasmovilExternalClientPRDTO(null, 1l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClientExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodPaquete() throws BusinessException, RuleException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientExternalClient = new ServicioMasmovilExternalClientPRDTO(0l, 1l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClientExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullPackageId() throws BusinessException, RuleException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 1l, null,
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeEmptyPackageId() throws BusinessException, RuleException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 1l, "",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullPackageType() throws BusinessException, RuleException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 1l, null, null);
        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClient);
    }

    @Test(expected = RuleException.class)
    public void shouldNotCreateDuplicateInput() throws GossanMapperException, SQLException, BusinessException, RuleException {
        // given
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClient = new ServicioMasmovilExternalClientPRDTO(1l, 1l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);
        ServicioMasmovilExternalClientPRDTO servicioMasmovilExternalClientReturn = new ServicioMasmovilExternalClientPRDTO(1l, 1l, "P1",
                ServicioMasmovilExternalClientPackageTypeEnum.RECURRENT);

        given(dao.find(any(ServicioMasmovilExternalClientPRDTO.class))).willReturn(Collections.singletonList(servicioMasmovilExternalClientReturn));

        // when
        servicioMasmovilExternalClientExternalClientPRBusiness.create(servicioMasmovilExternalClient);
    }
}
