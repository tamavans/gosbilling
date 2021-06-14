package es.gossan.google.api;

import java.io.File;
import java.io.IOException;
import java.util.Collections;

import org.junit.Test;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.CalendarList;
import com.google.api.services.calendar.model.CalendarListEntry;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.Events;

public class CalendarAccess {

    /**
     * Be sure to specify the name of your application. If the application name is {@code null} or blank, the application will log a warning.
     * Suggested format is "MyCompany-ProductName/1.0".
     */
    private static final String APPLICATION_NAME = "GOSSAN-Gosbilling/2.0";// gosbillingcalendar";

    /** E-mail address of the service account. */
    private static final String SERVICE_ACCOUNT_EMAIL = "1005833464746-hev9ni6uteue1oaocvots1nga9sbs71j@developer.gserviceaccount.com";

    // "1005833464746-hev9ni6uteue1oaocvots1nga9sbs71j@developer.gserviceaccount.com ";

    @Test
    public void acceso() {
        Calendar calservice;
        JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();
        HttpTransport httpTransport;

        try {
            try {
                httpTransport = GoogleNetHttpTransport.newTrustedTransport();

                // service account credential (uncomment setServiceAccountUser for domain-wide delegation)
                GoogleCredential credential = new GoogleCredential.Builder().setTransport(httpTransport).setJsonFactory(JSON_FACTORY)
                        .setServiceAccountId(SERVICE_ACCOUNT_EMAIL).setServiceAccountScopes(Collections.singleton(CalendarScopes.CALENDAR))
                        .setServiceAccountPrivateKeyFromP12File(new File("C:/resources/google-api/key.p12")).build();

                // set up global Plus instance
                calservice = new Calendar.Builder(httpTransport, JSON_FACTORY, credential).setApplicationName(APPLICATION_NAME).build();
                // run commands
                getActivity(calservice);
                // success!
                return;
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
        System.exit(1);
    }

    /** Get an activity for which we already know the ID. */
    private static void getActivity(Calendar calservice) throws IOException {
        // addCalendar(calservice);
        CalendarList feed = calservice.calendarList().list().execute();

        display(feed);

        display(calservice.calendars().get("jmsanchez.gossan@gmail.com").execute());
    }

    private static com.google.api.services.calendar.model.Calendar addCalendar(Calendar calservice) throws IOException {
        com.google.api.services.calendar.model.Calendar entry = new com.google.api.services.calendar.model.Calendar();
        entry.setSummary("Calendar for Billing");
        com.google.api.services.calendar.model.Calendar result = calservice.calendars().insert(entry).execute();
        display(result);
        return result;
    }

    static void display(com.google.api.services.calendar.model.Calendar entry) {
        System.out.println("ID: " + entry.getId());
        System.out.println("Summary: " + entry.getSummary());
        if (entry.getDescription() != null) {
            System.out.println("Description: " + entry.getDescription());
        }
    }

    static void display(CalendarList feed) {
        if (feed.getItems() != null) {
            for (CalendarListEntry entry : feed.getItems()) {
                System.out.println();
                System.out.println("-----------------------------------------------");
                display(entry);
            }
        }
    }

    static void display(Events feed) {
        if (feed.getItems() != null) {
            for (Event entry : feed.getItems()) {
                System.out.println();
                System.out.println("-----------------------------------------------");
                display(entry);
            }
        }
    }

    static void display(CalendarListEntry entry) {
        System.out.println("ID: " + entry.getId());
        System.out.println("Summary: " + entry.getSummary());
        if (entry.getDescription() != null) {
            System.out.println("Description: " + entry.getDescription());
        }
    }

    static void display(Event event) {
        if (event.getStart() != null) {
            System.out.println("Start Time: " + event.getStart());
        }
        if (event.getEnd() != null) {
            System.out.println("End Time: " + event.getEnd());
        }
    }
}
