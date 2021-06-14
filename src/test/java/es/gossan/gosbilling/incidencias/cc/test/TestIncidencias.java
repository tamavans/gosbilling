package es.gossan.gosbilling.incidencias.cc.test;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.param.sp.dto.AsignacionesSPDTO;
import es.gossan.gosbilling.param.sp.dto.TrabajosSPDTO;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class TestIncidencias {

    @Autowired(required = true)
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;

    // @Test
    public void t40findAll() {
        List<IncidenciasPasosSPDTO> listado = null;

        try {
            listado = incidenciasPasosSPBusiness.findAll(null);
            Assert.assertNotNull(listado);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    // @Test
    public void t40find() {
        List<IncidenciasPasosSPDTO> listado = null;

        try {
            IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
            listado = incidenciasPasosSPBusiness.find(filtro);
            System.out.println(listado.size());
            Assert.assertNotNull(listado);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    // @Test
    public void t40find4home() {
        List<IncidenciasPasosSPDTO> listado = null;

        try {
            IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
            filtro.setAsignaciones(new ArrayList<AsignacionesSPDTO>());
            filtro.getAsignaciones().add(new AsignacionesSPDTO(1l));
            listado = incidenciasPasosSPBusiness.find4Home(filtro);
            filtro = null;
            System.out.println(listado.size());
            Assert.assertNotNull(listado);
        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    @Test
    public void t40buscarInicidenicasCodTrabajo() {
        List<IncidenciasPasosSPDTO> listado = null;

        try {
            IncidenciasPasosSPDTO filtro = new IncidenciasPasosSPDTO();
            filtro.setTrabajo(new TrabajosSPDTO(19l));
            filtro.setNumdias(14l);
            listado = incidenciasPasosSPBusiness.obtenerIncidenciasPorTrabajo(filtro);
            filtro = null;
            Assert.assertNotNull(listado);

        } catch (Exception e) {
            e.printStackTrace();
            Assert.assertTrue(false);
        }
    }

}
