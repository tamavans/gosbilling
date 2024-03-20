package es.gossan.core.security.db.bean;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;

public class GossanUserDetailsManagerFactory {

    private static final String GROUP_AUTHORITIES_BY_USERNAME_QUERY = "SELECT g.id, g.group_name, ga.authority FROM groups g, group_members gm, group_authorities ga WHERE gm.username = ? AND g.id = ga.group_id AND g.id = gm.group_id ";
    private static final String AUTHORITIES_BY_USERNAME_QUERY = "SELECT ua.USERNAME, ua.AUTHORITY  FROM AUTHORITIES ua WHERE ua.username = ? ";
    private static final String USERS_BY_USERNAME_QUERY = "SELECT username, password, enabled, datasource, personalname, AUTH_AZURE_ACTIVE_DIRECTORY FROM users WHERE username = ? ";
    private static final String ORA_USERS_BY_USERNAME_QUERY = "SELECT username, password, enabled, datasource, personalname, AUTH_AZURE_ACTIVE_DIRECTORY, SYSTEM FROM users WHERE UPPER(username) = ? ";

    private DataSource dataSource;

    public GossanUserDetailsManagerFactory(DataSource dataSource) {
        super();
        this.dataSource = dataSource;
    }

    public GossanUserDetailsManager createUserDetailsManager() {

        if (dataSource instanceof HikariDataSource) {

            return createOracleUserManager();
        } else {

            return createHSQLDBDataSource();
        }

    }

    private GossanUserDetailsManager createOracleUserManager() {
        GossanUserOracleDetailsManagerImpl userManager = new GossanUserOracleDetailsManagerImpl();
        userManager.setDataSource(dataSource);
        userManager.setGroupAuthoritiesByUsernameQuery(GROUP_AUTHORITIES_BY_USERNAME_QUERY);
        userManager.setAuthoritiesByUsernameQuery(AUTHORITIES_BY_USERNAME_QUERY);
        userManager.setUsersByUsernameQuery(ORA_USERS_BY_USERNAME_QUERY);
        return userManager;
    }

    private GossanUserDetailsManager createHSQLDBDataSource() {
        GossanUserHSQLDBDetailsManagerImpl userManager = new GossanUserHSQLDBDetailsManagerImpl();
        userManager.setDataSource(dataSource);
        userManager.setGroupAuthoritiesByUsernameQuery(GROUP_AUTHORITIES_BY_USERNAME_QUERY);
        userManager.setAuthoritiesByUsernameQuery(AUTHORITIES_BY_USERNAME_QUERY);
        userManager.setUsersByUsernameQuery(USERS_BY_USERNAME_QUERY);
        return userManager;
    }

}
