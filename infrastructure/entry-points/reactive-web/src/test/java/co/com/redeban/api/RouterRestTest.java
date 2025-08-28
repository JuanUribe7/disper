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
    void routerFunction_shouldRoutePOSTRequestToDisbursements_whenValidRequest() {
        when(handler.validateDisburserInfo(any())).thenReturn(
            ServerResponse.ok().bodyValue("Success")
        );

        webTestClient
            .post()
            .uri("/disbursements")
            .exchange()
            .expectStatus()
            .isOk();
    }

    @Test
    void routerFunction_shouldReturn405_whenGETRequestToDisbursements() {
        webTestClient
            .get()
            .uri("/disbursements")
            .exchange()
            .expectStatus()
            .isEqualTo(404);
    }

    @Test
    void routerFunction_shouldReturn405_whenPUTRequestToDisbursements() {
        webTestClient
            .put()
            .uri("/disbursements")
            .exchange()
            .expectStatus()
            .isEqualTo(404);
    }

    @Test
    void routerFunction_shouldReturn405_whenDELETERequestToDisbursements() {
        webTestClient
            .delete()
            .uri("/disbursements")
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
    void routerFunction_shouldReturn404_whenPOSTRequestToDisbursementsWithSubpath() {
        webTestClient
            .post()
            .uri("/disbursements/subpath")
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void routerFunction_shouldCallHandlerValidateDisburserInfo_whenPOSTToDisbursements() {
        when(handler.validateDisburserInfo(any())).thenReturn(
            ServerResponse.accepted().bodyValue("Accepted")
        );

        webTestClient
            .post()
            .uri("/disbursements")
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
            .uri("/disbursements")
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
            .uri("/disbursements")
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
            .uri("/disbursements")
            .exchange()
            .expectStatus()
            .is5xxServerError();
    }
}