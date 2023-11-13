package es.gossan.gosbilling.llamadas;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.llamadas.ra.dto.BolsasMinutosRADTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestBolsaMinutosRA {

    @Test
    public void t40Find() {
        try {
            BolsasMinutosRADTO dto = new BolsasMinutosRADTO();
            dto.setCodPeriodo(10511l);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(e.getMessage(), false);
        }

    }
}
