package es.gossan.gosbilling.core.test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.sql.DataSource;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import es.gossan.core.dto.GosUser;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration({ "/META-INF/test-application-config.xml" })
public abstract class BasicTest {

    public static final String COD_DIRECCION = "10000";

    @Autowired(required = true)
    private DataSource def_dataSource;

    private static boolean setup = false;

    @Before
    public void initialize() {
        if (setup) {
            return;
        }
        setup = true;

        inicializaPermisos();
        init();
    }

    protected abstract void init();

    protected DataSource getDSource() {
        return def_dataSource;
    }

    protected void crearDireccion(Connection conn) throws SQLException {
        PreparedStatement preparedStatement = null;
        String insertTableSQL = "";

        // insertTableSQL = " INSERT INTO GE_PAIS " + " (COD_PAIS,TXT_PAIS) VALUES" + " (1,'ESPAÑA')";
        // preparedStatement = conn.prepareStatement(insertTableSQL);
        // preparedStatement.executeUpdate();
        // preparedStatement.close();
        //
        // insertTableSQL = " INSERT INTO GE_PROVINCIA " + " (COD_PAIS, COD_PROVINCIA, TXT_PROVINCIA) VALUES" + " (1,1,'Sevilla')";
        // preparedStatement = conn.prepareStatement(insertTableSQL);
        // preparedStatement.executeUpdate();
        // preparedStatement.close();
        //
        // insertTableSQL = " INSERT INTO GE_LOCALIDAD " + " (COD_PAIS, COD_PROVINCIA, COD_LOCALIDAD, TXT_LOCALIDAD, COD_POSTAL) VALUES"
        // + " (1,1,1,'Sevilla','41000')";
        // preparedStatement = conn.prepareStatement(insertTableSQL);
        // preparedStatement.executeUpdate();
        // preparedStatement.close();
        //
        // insertTableSQL = " INSERT INTO CC_TIPO_DIRECCION "
        // + " (COD_TIPO_DIRECCION,TXT_TIPO_DIRECCION) VALUES"
        // +
        // " (5,'Dirección Proveedor'),(1,'Dirección Personal'),(2,'Dirección Facturación'),(3,'Dirección Correspondencia'),(4,'Dirección
        // Instalación')";
        // preparedStatement = conn.prepareStatement(insertTableSQL);
        // preparedStatement.executeUpdate();
        // preparedStatement.close();
        //
        // insertTableSQL = " INSERT INTO CC_TIPO_CALLE " + " (COD_TIPO_CALLE,TXT_TIPO_CALLE,IND_DEFECTO) VALUES" + " (1,'C/',null)";
        // preparedStatement = conn.prepareStatement(insertTableSQL);
        // preparedStatement.executeUpdate();
        // preparedStatement.close();

        insertTableSQL = " INSERT INTO CC_DIRECCION "
                + " (COD_DIRECCION,COD_TIPO_DIRECCION,COD_TIPO_CALLE,TXT_CALLE,TXT_SOLO_CALLE,COD_LOCALIDAD,COD_PROVINCIA,COD_PAIS,COD_POSTAL,TXT_OBSERVACIONES,COD_UNIDAD,COD_NODO,TXT_ESCALERA,TXT_PLANTA,TXT_PUERTA,TXT_NUMERO,TXT_BLOQUE,TXT_NOM_CALLE,COD_CALLEJERO,TXT_COORDENADAS,TXT_LETRA) VALUES"
                + " (" + COD_DIRECCION
                + ",4,1,'ALANIS DE LA SIERRA  25','ALANIS DE LA SIERRA  25',30542,41,340,41000,null,0,0,0,0,0,0,0,null,null,null,null)";
        preparedStatement = conn.prepareStatement(insertTableSQL);
        preparedStatement.executeUpdate();
        preparedStatement.close();
    }

    /** 
     *  
     */
    @SuppressWarnings("serial")
    private void inicializaPermisos() {
        SecurityContextHolder.getContext().setAuthentication(new Authentication() {

            private GosUser guser = new GosUser("Test", "Test", true, true, true, true, SessionProfileEnum.DEFAULT, "Test",
                    AuthorityUtils.NO_AUTHORITIES);

            private List<GrantedAuthority> auth = null;

            @Override
            public String getName() {
                return "test";
            }

            @Override
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
            }

            @Override
            public boolean isAuthenticated() {
                return true;
            }

            @Override
            public Object getPrincipal() {
                return guser;
            }

            @Override
            public Object getDetails() {
                return guser;
            }

            @Override
            public Object getCredentials() {
                return null;
            }

            @Override
            public Collection<? extends GrantedAuthority> getAuthorities() {

                if (auth == null || auth.isEmpty()) {
                    auth = new ArrayList<GrantedAuthority>();
                    for (GosPermisosEnum p : GosPermisosEnum.values()) {
                        auth.addAll(AuthorityUtils.createAuthorityList(p.name()));
                    }
                }
                return auth;
            }
        });
    }
}
