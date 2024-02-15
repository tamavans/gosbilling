// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.

package es.gossan.core.security.microsoft.aad.authservlets;

import java.io.IOException;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.gossan.core.security.microsoft.aad.helpers.AuthHelper;
import es.gossan.core.security.microsoft.aad.helpers.IdentityContextAdapterServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * This class defines the endpoint for processing sign out MSAL Java apps using this sample's paradigm will require this.
 * 
 * Realiza el cierre de sesión en AAD, actualmente no se usa, el cierre de sesión de Spring es suficiente.
 */
@WebServlet(name = "SignOutServlet", urlPatterns = "/microsoft/aad/auth/sign_out")
public class SignOutServlet extends HttpServlet {

    private static final long serialVersionUID = -9009445912215407862L;

    private static Logger logger = Logger.getLogger(SignOutServlet.class.getName());

    @Override
    protected void doGet(final HttpServletRequest req, final HttpServletResponse resp) throws ServletException, IOException {
        try {
            AuthHelper.signOut(new IdentityContextAdapterServlet(req, resp));
        } catch (Exception ex) {
            logger.log(Level.WARNING, "Unable to sign out");
            logger.log(Level.WARNING, ex.getMessage());
            logger.log(Level.FINEST, Arrays.toString(ex.getStackTrace()));
            logger.log(Level.INFO, "Detenemos la ejecución.");
        }
    }
}