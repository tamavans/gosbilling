package es.gossan.gosbilling.comunicacion;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.comunicaciones.bean.ProcesoAvanzarIncidenciasAutomatico;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestPocesoAvanzarIncidenciaAutomatico {

    @Autowired(required = true)
    private ProcesoAvanzarIncidenciasAutomatico procesoAvanzarIncidenciasAutomatico;

    @Test
    public void t001RunIt() {
        procesoAvanzarIncidenciasAutomatico.doTaskNow();
    }

}
