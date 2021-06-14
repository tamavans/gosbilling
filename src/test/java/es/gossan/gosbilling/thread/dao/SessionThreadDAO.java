package es.gossan.gosbilling.thread.dao;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.mapper.PaisGEMapper;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public class SessionThreadDAO {
    private static final int MAX = 100;

    @Autowired(required = true)
    private PaisGEMapper paisGEDAO;
    private boolean finp1 = false, finp2 = false;

    // private IPaisGEBusiness paisGEBusiness;

    @Test
    public void accesoMultiple() {
        // paisGEDAO = ((PaisGEBusiness) paisGEBusiness).getDao();
        final PaisGEDTO pais1 = new PaisGEDTO(null, "Hilo1-new", 1);
        final PaisGEDTO pais2 = new PaisGEDTO(null, "Hilo2-new", 2);
        boolean entrentente = false;
        try {
            paisGEDAO.save(pais1);
            paisGEDAO.save(pais2);

            Thread update1 = new Thread() {
                public void run() {
                    for (int i = 0; i < MAX - 1; i++) {
                        try {
                            paisGEDAO.update(pais1);
                            sleep(500);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Assert.assertTrue(false);
                        }
                    }
                    finp1 = true;
                }
            };

            Thread update2 = new Thread() {
                public void run() {
                    for (int i = 0; i < MAX; i++) {
                        try {
                            paisGEDAO.update(pais2);
                            sleep(600);

                        } catch (Exception e) {
                            e.printStackTrace();
                            Assert.assertTrue(false);
                        }

                    }
                    finp2 = true;
                }
            };

            update1.start();
            update2.start();

            while (!(finp1 && finp2)) {
                entrentente = !entrentente;
            }

            PaisGEDTO aux = paisGEDAO.getById(pais1);
            Assert.assertTrue(pais1.getId().equals(aux.getId()));
            Assert.assertTrue(pais1.getName().equals(aux.getName()));
            Assert.assertTrue(pais1.getOrder().equals(aux.getOrder()));

            aux = paisGEDAO.getById(pais2);
            Assert.assertTrue(pais2.getId().equals(aux.getId()));
            Assert.assertTrue(pais2.getName().equals(aux.getName()));
            Assert.assertTrue(pais2.getOrder().equals(aux.getOrder()));

        } catch (Exception ex) {
            ex.printStackTrace();
            Assert.assertTrue(false);
        }
    }

    /**
     * @return the paisGEDAO
     */
    public PaisGEMapper getPaisGEDAO() {
        return paisGEDAO;
    }

    /**
     * @param paisGEDAO
     *            the paisGEDAO to set
     */
    public void setPaisGEDAO(PaisGEMapper paisGEDAO) {
        this.paisGEDAO = paisGEDAO;
    }

}
