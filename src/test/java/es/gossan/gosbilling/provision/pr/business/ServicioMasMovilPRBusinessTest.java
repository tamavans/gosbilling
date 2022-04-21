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
import es.gossan.gosbilling.provision.pr.dto.ServicioMasMovilPRDTO;
import es.gossan.gosbilling.provision.pr.mapper.ServicioMasMovilPRMapper;

@RunWith(MockitoJUnitRunner.class)
public class ServicioMasMovilPRBusinessTest {
    @InjectMocks
    private ServicioMasMovilPRBusiness servicioMasMovilPRBusiness;

    @Mock
    private ServicioMasMovilPRMapper dao;

    // @Mock
    // private IUtilsMessages UtilsMessagesEnum;

    @Test(expected = BusinessException.class)
    public void shouldNotBeMissingParameter() throws BusinessException, RuleException {
        // when
        servicioMasMovilPRBusiness.create(null);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullCodService() throws BusinessException, RuleException {
        // given
        ServicioMasMovilPRDTO servicioMasMovil = new ServicioMasMovilPRDTO(null, "T1", 1);
        // when
        servicioMasMovilPRBusiness.create(servicioMasMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeZeroCodService() throws BusinessException, RuleException {
        // given
        ServicioMasMovilPRDTO servicioMasMovil = new ServicioMasMovilPRDTO(0l, "T1", 1);
        // when
        servicioMasMovilPRBusiness.create(servicioMasMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullRefMasMovil() throws BusinessException, RuleException {
        // given
        ServicioMasMovilPRDTO servicioMasMovil = new ServicioMasMovilPRDTO(1L, null, 1);
        // when
        servicioMasMovilPRBusiness.create(servicioMasMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeEmptyRefMasMovil() throws BusinessException, RuleException {
        // given
        ServicioMasMovilPRDTO servicioMasMovil = new ServicioMasMovilPRDTO(1L, "", 1);
        // when
        servicioMasMovilPRBusiness.create(servicioMasMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotBeNullIndTarifa() throws BusinessException, RuleException {
        // given
        ServicioMasMovilPRDTO servicioMasMovil = new ServicioMasMovilPRDTO(1L, "T1", null);
        // when
        servicioMasMovilPRBusiness.create(servicioMasMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldBeValidIndTarifa() throws BusinessException, RuleException {
        // given
        ServicioMasMovilPRDTO servicioMasMovil = new ServicioMasMovilPRDTO(1L, "T1", 3);
        // when
        servicioMasMovilPRBusiness.create(servicioMasMovil);
    }

    @Test(expected = RuleException.class)
    public void shouldNotCreateDuplicateInput() throws GossanMapperException, SQLException, BusinessException, RuleException {
        // given
        ServicioMasMovilPRDTO servicioMasMovil = new ServicioMasMovilPRDTO(1l, "T1", 1);
        ServicioMasMovilPRDTO servicioMasMovilReturn = new ServicioMasMovilPRDTO(1l, "T1", 1);

        given(dao.find(any(ServicioMasMovilPRDTO.class))).willReturn(Collections.singletonList(servicioMasMovilReturn));

        // when
        servicioMasMovilPRBusiness.create(servicioMasMovil);
    }
}
