package com.pricetracker.service;

import com.pricetracker.dto.request.TrackProductRequest;
import com.pricetracker.dto.response.ProductResponse;
import com.pricetracker.exception.ProductAlreadyTrackedException;
import com.pricetracker.exception.ProductNotFoundException;
import com.pricetracker.mapper.ProductMapper;
import com.pricetracker.model.Platform;
import com.pricetracker.model.ProductStatus;
import com.pricetracker.model.TrackedProduct;
import com.pricetracker.repository.PriceHistoryRepository;
import com.pricetracker.repository.TrackedProductRepository;
import com.pricetracker.scraper.ScrapedProductData;
import com.pricetracker.scraper.ScraperFactory;
import com.pricetracker.scraper.WebScraper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PriceTrackerService.
 */
@ExtendWith(MockitoExtension.class)
class PriceTrackerServiceTest {

    @Mock
    private TrackedProductRepository productRepository;

    @Mock
    private PriceHistoryRepository priceHistoryRepository;

    @Mock
    private ScraperFactory scraperFactory;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private WebScraper webScraper;

    @InjectMocks
    private PriceTrackerService service;

    private UUID productId;
    private TrackedProduct testProduct;
    private ProductResponse testProductResponse;
    private ScrapedProductData scrapedData;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        
        testProduct = TrackedProduct.builder()
                .id(productId)
                .url("https://www.amazon.in/dp/B08N5WRWNW")
                .platform(Platform.AMAZON)
                .name("Test Product")
                .currentPrice(new BigDecimal("999.00"))
                .status(ProductStatus.ACTIVE)
                .build();

        testProductResponse = ProductResponse.builder()
                .id(productId)
                .url("https://www.amazon.in/dp/B08N5WRWNW")
                .platform(Platform.AMAZON)
                .name("Test Product")
                .currentPrice(new BigDecimal("999.00"))
                .status(ProductStatus.ACTIVE)
                .build();

        scrapedData = ScrapedProductData.builder()
                .name("Test Product")
                .price(new BigDecimal("999.00"))
                .imageUrl("https://example.com/image.jpg")
                .inStock(true)
                .build();
    }

    @Nested
    @DisplayName("Track Product Tests")
    class TrackProductTests {

        @Test
        @DisplayName("Should track new product successfully")
        void shouldTrackNewProductSuccessfully() {
            // Given
            TrackProductRequest request = TrackProductRequest.builder()
                    .url("https://www.amazon.in/dp/B08N5WRWNW")
                    .platform(Platform.AMAZON)
                    .targetPrice(new BigDecimal("800.00"))
                    .build();

            when(productRepository.existsByUrl(request.getUrl())).thenReturn(false);
            when(scraperFactory.getScraperForPlatform(Platform.AMAZON)).thenReturn(webScraper);
            when(webScraper.scrape(request.getUrl())).thenReturn(scrapedData);
            when(productRepository.save(any(TrackedProduct.class))).thenReturn(testProduct);
            when(productMapper.toResponse(any(TrackedProduct.class))).thenReturn(testProductResponse);

            // When
            ProductResponse result = service.trackProduct(request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Test Product");
            verify(productRepository).save(any(TrackedProduct.class));
        }

        @Test
        @DisplayName("Should throw exception when product already tracked")
        void shouldThrowExceptionWhenProductAlreadyTracked() {
            // Given
            TrackProductRequest request = TrackProductRequest.builder()
                    .url("https://www.amazon.in/dp/B08N5WRWNW")
                    .platform(Platform.AMAZON)
                    .build();

            when(productRepository.existsByUrl(request.getUrl())).thenReturn(true);

            // When & Then
            assertThatThrownBy(() -> service.trackProduct(request))
                    .isInstanceOf(ProductAlreadyTrackedException.class);
        }
    }

    @Nested
    @DisplayName("Get Product Tests")
    class GetProductTests {

        @Test
        @DisplayName("Should get product by ID successfully")
        void shouldGetProductByIdSuccessfully() {
            // Given
            when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));
            when(productMapper.toResponse(testProduct)).thenReturn(testProductResponse);

            // When
            ProductResponse result = service.getProduct(productId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(productId);
        }

        @Test
        @DisplayName("Should throw exception when product not found")
        void shouldThrowExceptionWhenProductNotFound() {
            // Given
            when(productRepository.findById(productId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> service.getProduct(productId))
                    .isInstanceOf(ProductNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Pause/Resume Tests")
    class PauseResumeTests {

        @Test
        @DisplayName("Should pause tracking successfully")
        void shouldPauseTrackingSuccessfully() {
            // Given
            when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));
            when(productRepository.save(any(TrackedProduct.class))).thenReturn(testProduct);
            when(productMapper.toResponse(any(TrackedProduct.class))).thenReturn(testProductResponse);

            // When
            ProductResponse result = service.pauseTracking(productId);

            // Then
            assertThat(result).isNotNull();
            verify(productRepository).save(any(TrackedProduct.class));
        }

        @Test
        @DisplayName("Should resume tracking successfully")
        void shouldResumeTrackingSuccessfully() {
            // Given
            testProduct.setStatus(ProductStatus.PAUSED);
            when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));
            when(productRepository.save(any(TrackedProduct.class))).thenReturn(testProduct);
            when(productMapper.toResponse(any(TrackedProduct.class))).thenReturn(testProductResponse);

            // When
            ProductResponse result = service.resumeTracking(productId);

            // Then
            assertThat(result).isNotNull();
            verify(productRepository).save(any(TrackedProduct.class));
        }
    }

    @Nested
    @DisplayName("Delete Product Tests")
    class DeleteProductTests {

        @Test
        @DisplayName("Should delete product successfully")
        void shouldDeleteProductSuccessfully() {
            // Given
            when(productRepository.existsById(productId)).thenReturn(true);

            // When
            service.deleteProduct(productId);

            // Then
            verify(productRepository).deleteById(productId);
        }

        @Test
        @DisplayName("Should throw exception when deleting non-existent product")
        void shouldThrowExceptionWhenDeletingNonExistentProduct() {
            // Given
            when(productRepository.existsById(productId)).thenReturn(false);

            // When & Then
            assertThatThrownBy(() -> service.deleteProduct(productId))
                    .isInstanceOf(ProductNotFoundException.class);
        }
    }
}

