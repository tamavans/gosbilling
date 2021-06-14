package es.gossan.gosbilling.comunicacion;

import junit.framework.Assert;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.comunicaciones.business.IComunicacionesBusiness;

/**
 * test para probar rowmapper de mybatis
 * 
 * @author jmsanchezmartagon
 * 
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestComunicaciones {

    @Autowired(required = true)
    private IComunicacionesBusiness comunicacionesBusiness;

    @Test
    public void t01ejecutarProcesoComDevoluciones() {
        try {
            comunicacionesBusiness.generarComunicacionesDevoluciones();
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertFalse(e.getMessage(), true);
        }

    }

}
