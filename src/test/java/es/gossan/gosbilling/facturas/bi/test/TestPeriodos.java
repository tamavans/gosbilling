package es.gossan.gosbilling.facturas.bi.test;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.facturas.bi.business.IPeriodosBIBusiness;
import es.gossan.gosbilling.facturas.bi.dto.PeriodosBIDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestPeriodos {

    @Autowired(required = true)
    private IPeriodosBIBusiness periodosBIBusiness;

    @Test
    public void t40FindAll() {
        List<PeriodosBIDTO> list = null;
        try {
            list = periodosBIBusiness.findAll(null);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);

        }
        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

    @Test
    public void t40Find() {
        List<PeriodosBIDTO> list = null;
        try {
            PeriodosBIDTO dto = new PeriodosBIDTO();
            dto.setCodCiclo(1l);
            list = periodosBIBusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

        Assert.assertNotNull(list);
        Assert.assertFalse(list.isEmpty());
    }

}
