package es.gossan.core.security.db.bean;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.dto.GosUser;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.user.bean.GroupDTO;
import es.gossan.core.user.bean.UserNodeData;
import es.gossan.core.utils.DigestUtilsEnum;
import es.gossan.core.utils.DigestUtilsEnum.AlgorithmDigest;
import es.gossan.gosbilling.param.cc.business.Constantes;

abstract class GossanUserBaseDetailsManagerImpl extends JdbcUserDetailsManager implements GossanUserDetailsManager {

    private static final long serialVersionUID = 6036548228947503412L;

    private static final String COMODIN_SQL = "%";

    private static final String FIND_FILTER_AUTH_GOSUSER_SQL = "SELECT u.USERNAME, null as GROUP_NAME, a.AUTHORITY, u.ENABLED, u.DATASOURCE, u.personalname, u.AUTH_AZURE_ACTIVE_DIRECTORY FROM users u LEFT JOIN  authorities a ON (u.USERNAME = a.USERNAME) ";
    private static final String FIND_FILTER_GROUP_GOSUSER_SQL = "SELECT u.USERNAME, g.GROUP_NAME, ga.AUTHORITY, u.ENABLED, u.DATASOURCE, u.personalname, u.AUTH_AZURE_ACTIVE_DIRECTORY FROM users u INNER JOIN  GROUP_MEMBERS gm ON (u.USERNAME = gm.USERNAME) INNER JOIN GROUPS g ON (g.ID = gm.GROUP_ID) LEFT JOIN GROUP_AUTHORITIES ga ON (ga.GROUP_ID = gm.GROUP_ID) ";
    private static final String WHERE_FILTER_AUTH_GRP_GOSUSER_SQL = " WHERE  u.USERNAME like ? and u.DATASOURCE like ? ";
    private static final String ADD_FILTER_ENABLE_GOSUSER_SQL = "and u.ENABLED = ? ";

    private static final String DEF_CREATE_GOSUSER_SQL = "insert into users (username, password, enabled, datasource, personalname, AUTH_AZURE_ACTIVE_DIRECTORY) values (?,?,?,?,?,?)";
    private static final String UPDATE_EXTENDS_USER_SQL = "update users set password =?, enabled = ?, datasource = ?, personalname = ?, AUTH_AZURE_ACTIVE_DIRECTORY = ? where username = ?";

    private static final String FIND_ALL_AUTHORITIES = "SELECT DISTINCT AUTHORITY FROM (( SELECT DISTINCT auth.AUTHORITY FROM AUTHORITIES auth ) UNION ( SELECT DISTINCT auth.AUTHORITY FROM GROUP_AUTHORITIES auth )) ORDER BY AUTHORITY";
    private static final String ADD_AUTORIZATION = "INSERT INTO AUTHORITIES (USERNAME,AUTHORITY) VALUES (?,?)";
    private static final String REMOVE_AUTORIZATION = "DELETE FROM AUTHORITIES auth where auth.USERNAME = ? and auth.AUTHORITY = ? ";
    private static final String UPDATE_PERSONAL_USER_USER_SQL = "update users set personalname = ? where username = ?";

    private static final String UPDATE_DOMAINS = "UPDATE DOMAINS SET NAME = ? WHERE ID = ?";
    private static final String DELETE_DOMAINS = "DELETE FROM DOMAINS WHERE ID = ? ";
    private static final String SELECT_DOMAINS = "SELECT ID, NAME FROM DOMAINS ";
    private static final String DEF_USERDOMAINS = "INSERT INTO USERS_DOMAINS (DOMAIN_ID,USERNAME,DF) VALUES (?,?,?)";
    private static final String UPDATE_USERDOMAINS = "UPDATE USERS_DOMAINS SET DF= ? WHERE DOMAIN_ID = ? AND USERNAME = ? ";
    private static final String DELETE_USERDOMAINS = "DELETE FROM USERS_DOMAINS WHERE DOMAIN_ID = ? AND USERNAME = ? ";
    private static final String SELECT_USERDOMAINS = "SELECT DU.DOMAIN_ID,DU.USERNAME,DU.DF, D.NAME FROM USERS_DOMAINS DU INNER JOIN DOMAINS D ON (DU.DOMAIN_ID = D.ID) WHERE DU.USERNAME = ? ";

    // Obitene a todos los usuarios activos dels sistema
    private static final String FIND_ALL_USERNAMES = "SELECT u.USERNAME, u.PERSONALNAME, u.DATASOURCE, u.AUTH_AZURE_ACTIVE_DIRECTORY FROM users u WHERE u.ENABLED = 1";

    private static final String FIND_GROUPS_WITH_AUTH_SQL = "SELECT grp.ID, grp.GROUP_NAME, auth.AUTHORITY FROM GROUPS grp LEFT JOIN GROUP_AUTHORITIES auth ON (grp.ID = auth.GROUP_ID) ORDER BY grp.GROUP_NAME, auth.AUTHORITY";
    private static final String DEF_DEL_USER_GROUP_MEMBERS = "delete from GROUP_MEMBERS  where USERNAME = ?";
    private static final String DEF_DEL_USER_AUTHORITIES = "delete from AUTHORITIES  where username = ? ";

    /**
     * Se sobreescrbie el metodo cargar usuario para que devuelva los datos necesarios para la aplicación.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<UserDetails> users = loadUsersByUsername(StringUtils.upperCase(username));

        if (users.isEmpty()) {
            logger.debug("Query returned no results for user '" + username + "'");

            throw new UsernameNotFoundException(messages.getMessage("JdbcDaoImpl.notFound", new Object[] { username }, "Username {0} not found"));
        }

        GosUser user = (GosUser) users.get(0); // contains no GrantedAuthority[]

        Set<GrantedAuthority> dbAuthsSet = new HashSet<>();

        dbAuthsSet.addAll(loadUserAuthorities(user.getUsername()));
        dbAuthsSet.addAll(loadGroupAuthorities(user.getUsername()));

        List<GrantedAuthority> dbAuths = new ArrayList<>(dbAuthsSet);

        addCustomAuthorities(user.getUsername(), dbAuths);

        if (dbAuths.isEmpty()) {
            logger.debug("User '" + username + "' has no authorities and will be treated as 'not found'");

            throw new UsernameNotFoundException(
                    messages.getMessage("JdbcDaoImpl.noAuthority", new Object[] { username }, "User {0} has no GrantedAuthority"));
        }

        String passWord = user.getPassword();

        // Si la autenticación es a través de AAD, utilizamos la contraseña fake para evitar el acceso por la autenticación estándar y poder
        // realizar la autenticación desde el AAD
        if (user.getAuthAzureActiveDirectory()) {
            passWord = Constantes.AzureActiveDirectory.PASS_FAKE;
        }

        GosUser g = new GosUser(user.getUsername(), passWord, user.isEnabled(), user.isAccountNonExpired(), user.isCredentialsNonExpired(),
                user.isAccountNonLocked(), dbAuths);

        g.setSessionProfile(user.getSessionProfile());
        g.setPersonalName(user.getPersonalName());
        g.setAuthAzureActiveDirectory(user.getAuthAzureActiveDirectory());
        g.setDigestPasswd(DigestUtilsEnum.instance.getStringMessageDigest(user.getPassword(), AlgorithmDigest.SHA1));

        try {
            g.setDominios(this.dominiosDeUsuario(g));
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);

            g = new GosUser(user.getUsername(), user.getPassword(), false, false, false, user.isAccountNonLocked(), AuthorityUtils.NO_AUTHORITIES);
            g.setSessionProfile(user.getSessionProfile());
            g.setPersonalName(user.getPersonalName());
        }
        return g;
    }

    /**
     * Sobreescribimos el método que obtiene el usuario para que recupera la información del nombre usuario y datasource.
     */
    @Override
    protected List<UserDetails> loadUsersByUsername(String username) {
        return getJdbcTemplate().query(super.getUsersByUsernameQuery(), new String[] { username }, new RowMapper<UserDetails>() {
            public UserDetails mapRow(ResultSet rs, int rowNum) throws SQLException {

                GosUser gosUser = new GosUser(rs.getString("USERNAME"), rs.getString("PASSWORD"), rs.getBoolean("ENABLED"), true, true, true,
                        AuthorityUtils.NO_AUTHORITIES);

                gosUser.setSessionProfile(SessionProfileEnum.inverse(rs.getString("DATASOURCE")));
                gosUser.setPersonalName(rs.getString("PERSONALNAME"));
                gosUser.setAuthAzureActiveDirectory(rs.getBoolean("AUTH_AZURE_ACTIVE_DIRECTORY"));

                return gosUser;
            }
        });
    }

    public GosUser findUserByUserName(String username) {
        List<UserDetails> users = loadUsersByUsername(username);
        GosUser user = null;

        if (users.isEmpty()) {
            logger.debug("Query returned no results for user '" + username + "'");

            throw new UsernameNotFoundException(messages.getMessage("JdbcDaoImpl.notFound", new Object[] { username }, "Username {0} not found"));
        }

        user = (GosUser) users.get(0); // contains no GrantedAuthority[]

        Set<GrantedAuthority> dbAuthsSet = new HashSet<>();

        dbAuthsSet.addAll(loadUserAuthorities(user.getUsername()));
        dbAuthsSet.addAll(loadGroupAuthorities(user.getUsername()));
        List<GrantedAuthority> dbAuths = new ArrayList<>(dbAuthsSet);

        GosUser gosUser = new GosUser(user.getUsername(), user.getPassword(), user.isEnabled(), user.isAccountNonExpired(),
                user.isCredentialsNonExpired(), user.isAccountNonLocked(), dbAuths);

        gosUser.setSessionProfile(user.getSessionProfile());
        gosUser.setPersonalName(user.getPersonalName());
        gosUser.setAuthAzureActiveDirectory(user.getAuthAzureActiveDirectory());

        return gosUser;
    }

    @Override
    public void createUser(final UserDetails user) throws DataAccessException {

        if (user instanceof GosUser) {

            if (validateUser((GosUser) user)) {
                getJdbcTemplate().update(DEF_CREATE_GOSUSER_SQL, new PreparedStatementSetter() {
                    public void setValues(PreparedStatement ps) throws SQLException {
                        GosUser gosUser = null;
                        gosUser = (GosUser) user;
                        ps.setString(1, StringUtils.upperCase(gosUser.getUsername()));
                        ps.setString(2, gosUser.getPassword());
                        ps.setBoolean(3, gosUser.isEnabled());
                        ps.setString(4, StringUtils.upperCase(gosUser.getSessionProfile().name()));
                        ps.setString(5, gosUser.getPersonalName());
                        ps.setBoolean(6, gosUser.getAuthAzureActiveDirectory());
                    }

                });

                insertUserAuthorities(user);
            } else {
                throw new DataIntegrityViolationException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        new Exception("No se han informado los valores obligatorios para dar de alta un usuario " + this.getClass().getName()));
            }
        } else {
            super.createUser(user);
        }
    }

    private void insertUserAuthorities(UserDetails user) {
        for (GrantedAuthority auth : user.getAuthorities()) {
            getJdbcTemplate().update(DEF_INSERT_AUTHORITY_SQL, user.getUsername(), StringUtils.upperCase(auth.getAuthority()));
        }
    }

    private boolean validateUser(GosUser user) {
        return (user != null && !StringUtils.isBlank(user.getPassword()) && !StringUtils.isBlank(user.getUsername())
                && user.getSessionProfile() != null && !StringUtils.isBlank(user.getPersonalName()));
    }

    public void updateExtendsUser(final GosUser user) {
        getJdbcTemplate().update(UPDATE_EXTENDS_USER_SQL, new PreparedStatementSetter() {
            public void setValues(PreparedStatement ps) throws SQLException {
                ps.setString(1, user.getPassword());
                ps.setBoolean(2, user.isEnabled());
                ps.setString(3, StringUtils.upperCase(user.getSessionProfile().name()));
                ps.setString(4, user.getPersonalName());
                ps.setBoolean(5, user.getAuthAzureActiveDirectory());
                ps.setString(6, user.getUsername());
            }
        });
    }

    public void actualizarDominio(final DomainDTO domain) {
        getJdbcTemplate().update(UPDATE_DOMAINS, domain.getName(), domain.getId());
    }

    public void eliminarDomino(final DomainDTO d) {
        getJdbcTemplate().update(DELETE_DOMAINS, d.getId());
    }

    public List<DomainDTO> obtenerDominios() {
        return getJdbcTemplate().query(SELECT_DOMAINS, new RowMapper<DomainDTO>() {
            @Override
            public DomainDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                DomainDTO dto = new DomainDTO();
                dto.setId(rs.getLong("ID"));
                dto.setName(rs.getString("NAME"));
                return dto;
            }
        });
    }

    public void anadirDominios(final GosUser usuario) {
        if (usuario != null && usuario.getDominios() != null && !usuario.getDominios().isEmpty()) {
            for (DomainDTO d : usuario.getDominios()) {
                getJdbcTemplate().update(DEF_USERDOMAINS, d.getId(), usuario.getUsername(), (d.getDf() != null && d.getDf().intValue() == 1) ? 1 : 0);
            }
        }
    }

    public void marcarDominioPorDefecto(final DomainDTO d, final GosUser usuario) {
        getJdbcTemplate().update(UPDATE_USERDOMAINS, (d.getDf() != null && d.getDf().intValue() == 1) ? 1 : 0, d.getId(), usuario.getUsername());
    }

    public void eliminarDominoUsuario(final DomainDTO d, final GosUser usuario) {
        getJdbcTemplate().update(DELETE_USERDOMAINS, d.getId(), usuario.getUsername());
    }

    public List<DomainDTO> dominiosDeUsuario(GosUser user) {
        return getJdbcTemplate().query(SELECT_USERDOMAINS, new Object[] { user.getUsername() }, new RowMapper<DomainDTO>() {
            @Override
            public DomainDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                DomainDTO dto = new DomainDTO();
                dto.setId(rs.getLong("DOMAIN_ID"));
                dto.setDf(rs.getInt("DF"));
                if (rs.wasNull()) {
                    dto.setDf(null);
                }
                dto.setName(rs.getString("NAME"));
                return dto;
            }
        });
    }

    /**
     * Busca a los usuarios que cumplen con las condiciones de filtrado. Si los valores son vacíos devuelven todos los registros.
     * 
     * @param filtro
     *            filtra por nombre, activo y punto de acceso.
     * @return listado de usuarios con grupos y autorizaciones.
     */
    public List<UserNodeData> findUser(UserNodeData filtro) {

        // Nota: hay que doblar los parmámetros al usar un unión con las mismas entradas. Por tanto como tenemos dos filtros para el caso de no
        // informar el valor activo introducimos 4 valores uno por cada ? y en el otro caso 6.
        Object[] params = filtro.getEnable() == null
                ? new Object[] { StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL : COMODIN_SQL + StringUtils.upperCase(filtro.getAccess()) + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL
                                : COMODIN_SQL + StringUtils.upperCase(filtro.getAccess()) + COMODIN_SQL }

                : new Object[] { StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL : COMODIN_SQL + StringUtils.upperCase(filtro.getAccess()) + COMODIN_SQL,
                        filtro.getEnable(), StringUtils.isBlank(filtro.getName()) ? COMODIN_SQL : COMODIN_SQL + filtro.getName() + COMODIN_SQL,
                        StringUtils.isBlank(filtro.getAccess()) ? COMODIN_SQL : COMODIN_SQL + StringUtils.upperCase(filtro.getAccess()) + COMODIN_SQL,
                        filtro.getEnable() };

        logger.debug("Filtro Enabled: " + filtro.getEnable());
        if (logger.isDebugEnabled()) {
            String values = "";
            for (int i = 0; i < params.length; i++) {
                values += String.valueOf(params[i]) + ", ";
            }
            logger.debug("Filtros:  [" + values.substring(0, values.length() - 2) + "]");
        }
        // Ha sido necesario usar un unición para devolver en una única consulta todos las autorizaciones del usuario.
        String where = filtro.getEnable() == null ? WHERE_FILTER_AUTH_GRP_GOSUSER_SQL
                : WHERE_FILTER_AUTH_GRP_GOSUSER_SQL + ADD_FILTER_ENABLE_GOSUSER_SQL;
        String query = "(" + FIND_FILTER_AUTH_GOSUSER_SQL + where + " ) UNION ( " + FIND_FILTER_GROUP_GOSUSER_SQL + where
                + " ) ORDER BY USERNAME, GROUP_NAME desc, AUTHORITY";

        return getJdbcTemplate().query(query, params, new RowMapper<UserNodeData>() {
            public UserNodeData mapRow(ResultSet rs, int rowNum) throws SQLException {
                return new UserNodeData(StringUtils.upperCase(rs.getString(1)), //
                        StringUtils.upperCase(rs.getString(2)), //
                        StringUtils.upperCase(rs.getString(3)), //
                        rs.getBoolean(4), //
                        StringUtils.upperCase(rs.getString(5)), //
                        rs.getString(6), //
                        rs.getBoolean(7));
            }

        });
    }

    /**
     * Devuelve el listado de usuarios
     * 
     * @param filtro
     *            filtra por nombre, activo y punto de acceso.
     * @return listado de usuarios con grupos y autorizaciones.
     */
    public List<GosUser> findAllUserNames() {

        return getJdbcTemplate().query(FIND_ALL_USERNAMES, new Object[] {}, new RowMapper<GosUser>() {
            public GosUser mapRow(ResultSet rs, int rowNum) throws SQLException {
                GosUser g = new GosUser(rs.getString(1), "", AuthorityUtils.NO_AUTHORITIES);
                g.setPersonalName(rs.getString(2));
                g.setSessionProfile(SessionProfileEnum.inverse(rs.getString(3)));
                g.setAuthAzureActiveDirectory(rs.getBoolean(4));
                return g;
            }

        });
    }

    /**
     * Devuelve el listado de autorizaciones disponibles en bbdd.
     * 
     * @return listado de autorizaciones.
     */
    public List<String> findAllAuthorization() {
        return getJdbcTemplate().query(FIND_ALL_AUTHORITIES, new Object[] {}, new RowMapper<String>() {
            public String mapRow(ResultSet rs, int rowNum) throws SQLException {
                return rs.getString(1);
            }
        });
    }

    /**
     * Añade una autorización al usuario
     * 
     * @param username
     *            usuario objeto.
     * @param authority
     *            autorización.
     */
    public void addAutorization(String username, String authority) {
        getJdbcTemplate().update(ADD_AUTORIZATION, username, authority);
    }

    /**
     * Borra una autorizacion del usuario indicado.
     * 
     * @param username
     *            usuario
     * @param authority
     *            autorización a borrar.
     */
    public void removeUserFromAutorization(String username, String authority) {
        getJdbcTemplate().update(REMOVE_AUTORIZATION, username, authority);
    }

    /**
     * Actualiza nobmre y apellidos del usuario.
     * 
     * @param username
     *            usuario
     * @param name
     *            nombre y apellidos del usuario.
     */
    public void updatePersonalNameFormUser(String username, String name) {
        getJdbcTemplate().update(UPDATE_PERSONAL_USER_USER_SQL, name, username);
    }

    /**
     * Devuelve un registro por cada autorización de cada grupo.
     * 
     * @return listado de autorizacioens y grupos.
     */
    public List<GroupDTO> findAllGroupsWithAuthorization() {
        return getJdbcTemplate().query(FIND_GROUPS_WITH_AUTH_SQL, new Object[] {}, new RowMapper<GroupDTO>() {
            public GroupDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                return new GroupDTO(rs.getLong(1), StringUtils.upperCase(rs.getString(2)), StringUtils.upperCase(rs.getString(3)));
            }
        });
    }

    @Override
    public void deleteUser(String username) {
        getJdbcTemplate().update(DEF_DEL_USER_GROUP_MEMBERS, username);
        getJdbcTemplate().update(DEF_DEL_USER_AUTHORITIES, username);
        super.deleteUser(username);
    }
}
