package es.gossan.gosbilling.llamadas;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.llamadas.ra.business.IAcumuladoRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.AcumuladoRADTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestAcumuladoRA {

    @Autowired(required = true)
    private IAcumuladoRABusiness acumuladoRABusiness;

    @Test
    public void t40Find() {
        List<AcumuladoRADTO> list = null;
        try {
            AcumuladoRADTO dto = new AcumuladoRADTO();
            dto.setCodPeriodo(10511l);
            list = acumuladoRABusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }
}
