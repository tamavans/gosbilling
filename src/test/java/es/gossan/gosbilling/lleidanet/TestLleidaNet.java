package es.gossan.gosbilling.lleidanet;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.matching;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;

import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpHeaders;
import org.junit.Rule;
import org.junit.Test;

import com.github.tomakehurst.wiremock.junit.WireMockRule;

public class TestLleidaNet {

    @Rule
    public WireMockRule wireMockRule = new WireMockRule(8089);

    @Test
    public void exampleTest() {
        stubFor(post(urlEqualTo("/service/insert")).willReturn(
                aResponse().withStatus(200).withHeader(HttpHeaders.CONTENT_TYPE, ContentType.APPLICATION_JSON.toString()).withBody("{}")));

        verify(postRequestedFor(urlMatching("/service/insert")).withRequestBody(matchingJsonPath("$.pk"))
                .withRequestBody(matchingJsonPath("$.telefono"))
                .withHeader(HttpHeaders.CONTENT_TYPE, matching(ContentType.APPLICATION_JSON.toString())));
    }
}
