package es.gossan.gosbilling.llamadas;

import java.util.List;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.llamadas.ra.business.IBolsasMinutosRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.BolsasMinutosRADTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestBolsaMinutosRA {

    @Autowired(required = true)
    private IBolsasMinutosRABusiness bolsasMinutosRABusiness;

    @Test
    public void t40Find() {
        List<BolsasMinutosRADTO> list = null;
        try {
            BolsasMinutosRADTO dto = new BolsasMinutosRADTO();
            dto.setCodPeriodo(10511l);
            list = bolsasMinutosRABusiness.find(dto);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

    }
}
