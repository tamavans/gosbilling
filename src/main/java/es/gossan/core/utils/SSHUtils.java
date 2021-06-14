package es.gossan.core.utils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;

public enum SSHUtils {
    instance;
    private static final Logger logger = Logger.getLogger(SSHUtils.class);
    private static final byte[] SALTO_LINEA = "\n".getBytes();

    public int createConexionSSH(String sComando, String user, String passwd, String server, int port, OutputStream stdout) {
        int error = -1;

        if (!StringUtils.isBlank(user) && !StringUtils.isBlank(passwd) && !StringUtils.isBlank(server)) {
            Session session = null;
            ChannelExec channel = null;
            try {

                logger.info("u/p: " + user + "@" + server + ":" + String.valueOf(port));

                JSch ssh = new JSch();
                session = ssh.getSession(user, server, port);
                session.setPassword(passwd);
                session.setConfig("StrictHostKeyChecking", "no");
                session.connect();

                channel = (ChannelExec) session.openChannel("exec");

                logger.info("console.remote ...");
                InputStream consoleRemote = channel.getInputStream();
                InputStream consoleError = channel.getErrStream();

                logger.info("#S>" + sComando);
                channel.setCommand(sComando);
                channel.connect();

                BufferedReader reader = new BufferedReader(new InputStreamReader(consoleRemote));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    logger.info(String.format("console.out: %s", line));
                    if (stdout != null) {
                        stdout.write(line.getBytes());
                        stdout.write(SALTO_LINEA);
                    }
                }

                // error log
                reader = new BufferedReader(new InputStreamReader(consoleError));
                while ((line = reader.readLine()) != null) {
                    logger.info(String.format("console.err: %s", line));
                }

                error = 0;
            } catch (Throwable th) {
                logger.error(th.getMessage(), th);
            } finally {

                if (channel != null) {
                    channel.disconnect();
                    logger.info("console.close");
                }
                if (session != null) {
                    session.disconnect();
                    logger.info("session.close");
                }

            }
        }
        return error;
    }

}
