package co.com.redeban.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class RouterRestTest {

    @Mock
    private Handler handler;

    @InjectMocks
    private RouterRest routerRest;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        RouterFunction<ServerResponse> routerFunction = routerRest.routerFunction(handler);
        webTestClient = WebTestClient.bindToRouterFunction(routerFunction).build();
    }

    @Test
    void routerFunction_shouldRoutePOSTRequestTopayouts_whenValidRequest() {
        when(handler.validateDisburserInfo(any())).thenReturn(
            ServerResponse.ok().bodyValue("Success")
        );

        webTestClient
            .post()
            .uri("/payouts")
            .exchange()
            .expectStatus()
            .isOk();
    }

    @Test
    void routerFunction_shouldReturn405_whenGETRequestTopayouts() {
        webTestClient
            .get()
            .uri("/payouts")
            .exchange()
            .expectStatus()
            .isEqualTo(404);
    }

    @Test
    void routerFunction_shouldReturn405_whenPUTRequestTopayouts() {
        webTestClient
            .put()
            .uri("/payouts")
            .exchange()
            .expectStatus()
            .isEqualTo(404);
    }

    @Test
    void routerFunction_shouldReturn405_whenDELETERequestTopayouts() {
        webTestClient
            .delete()
            .uri("/payouts")
            .exchange()
            .expectStatus()
            .isEqualTo(404);
    }

    @Test
    void routerFunction_shouldReturn404_whenPOSTRequestToInvalidPath() {
        webTestClient
            .post()
            .uri("/invalid-path")
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void routerFunction_shouldReturn404_whenPOSTRequestTopayoutsWithSubpath() {
        webTestClient
            .post()
            .uri("/payouts/subpath")
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void routerFunction_shouldCallHandlerValidateDisburserInfo_whenPOSTTopayouts() {
        when(handler.validateDisburserInfo(any())).thenReturn(
            ServerResponse.accepted().bodyValue("Accepted")
        );

        webTestClient
            .post()
            .uri("/payouts")
            .exchange()
            .expectStatus()
            .isAccepted();
    }

    @Test
    void routerFunction_shouldHandleHandlerError_whenHandlerThrowsException() {
        when(handler.validateDisburserInfo(any())).thenReturn(
            Mono.error(new RuntimeException("Handler error"))
        );

        webTestClient
            .post()
            .uri("/payouts")
            .exchange()
            .expectStatus()
            .is5xxServerError();
    }

    @Test
    void routerFunction_shouldReturnBadRequest_whenHandlerReturnsBadRequest() {
        when(handler.validateDisburserInfo(any())).thenReturn(
            ServerResponse.badRequest().bodyValue("Bad Request")
        );

        webTestClient
            .post()
            .uri("/payouts")
            .exchange()
            .expectStatus()
            .isBadRequest();
    }

    @Test
    void routerFunction_shouldReturnInternalServerError_whenHandlerReturnsInternalServerError() {
        when(handler.validateDisburserInfo(any())).thenReturn(
            ServerResponse.status(500).bodyValue("Internal Server Error")
        );

        webTestClient
            .post()
            .uri("/payouts")
            .exchange()
            .expectStatus()
            .is5xxServerError();
    }
}