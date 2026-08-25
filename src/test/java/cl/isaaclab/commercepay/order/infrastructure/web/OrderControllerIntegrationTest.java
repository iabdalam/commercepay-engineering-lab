package cl.isaaclab.commercepay.order.infrastructure.web;

import cl.isaaclab.commercepay.product.infrastructure.persistence.ProductEntity;
import cl.isaaclab.commercepay.product.infrastructure.persistence.SpringDataProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
@Transactional
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpringDataProductRepository productRepository;

    @Test
    void shouldCreateOrder() throws Exception {
        UUID productId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        productRepository.save(
                new ProductEntity(
                        productId,
                        "Mechanical Keyboard",
                        new BigDecimal("25000")
                )
        );

        String requestBody = """
                {
                  "customerId": "%s",
                  "items": [
                    {
                      "productId": "%s",
                      "quantity": 2
                    }
                  ]
                }
                """.formatted(customerId, productId);

        mockMvc.perform(
                        post("/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.totalAmount").value(50000))
                .andExpect(jsonPath("$.items[0].productId").value(productId.toString()))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].unitPrice").value(25000))
                .andExpect(jsonPath("$.items[0].subtotal").value(50000));
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        String requestBody = """
            {
              "customerId": "%s",
              "items": [
                {
                  "productId": "%s",
                  "quantity": 2
                }
              ]
            }
            """.formatted(customerId, productId);

        mockMvc.perform(
                        post("/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Product not found: " + productId))
                .andExpect(jsonPath("$.path").value("/orders"));
    }

    @Test
    void shouldReturnBadRequestWhenQuantityIsInvalid() throws Exception {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        String requestBody = """
            {
              "customerId": "%s",
              "items": [
                {
                  "productId": "%s",
                  "quantity": 0
                }
              ]
            }
            """.formatted(customerId, productId);

        mockMvc.perform(
                        post("/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/orders"));
    }

    @Test
    void shouldGetExistingOrder() throws Exception {
        UUID productId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        productRepository.save(
                new ProductEntity(
                        productId,
                        "Mechanical Keyboard",
                        new BigDecimal("25000")
                )
        );

        String requestBody = """
            {
              "customerId": "%s",
              "items": [
                {
                  "productId": "%s",
                  "quantity": 2
                }
              ]
            }
            """.formatted(customerId, productId);

        String response = mockMvc.perform(
                        post("/orders")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode json = objectMapper.readTree(response);

        String orderId = json.get("id").asText();

        mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId))
                .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.totalAmount").value(50000));
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {
        UUID orderId = UUID.randomUUID();

        mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Order not found: " + orderId))
                .andExpect(jsonPath("$.path")
                        .value("/orders/" + orderId));
    }
}