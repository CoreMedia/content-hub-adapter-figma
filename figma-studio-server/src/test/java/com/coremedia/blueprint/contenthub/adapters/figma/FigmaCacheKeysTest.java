package com.coremedia.blueprint.contenthub.adapters.figma;

import com.coremedia.cache.Cache;
import com.coremedia.cache.CacheKey;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Reloading a Content Hub folder calls {@link FigmaClient#clearCache()}, which must invalidate the cached
 * API responses and renditions.
 */
class FigmaCacheKeysTest {

  private final Cache cache = new Cache("figma-cache-keys-test");

  @BeforeEach
  void setUp() {
    cache.setCapacity(CacheKey.CACHE_CLASS_DEFAULT, 1000);
  }

  @Test
  void apiResponsesAreCachedUntilCleared() {
    CountingClient client = new CountingClient(cache);

    client.getFile("abc");
    client.getFile("abc");
    assertThat(client.apiCalls.get()).isEqualTo(1);

    client.clearCache();
    client.getFile("abc");
    assertThat(client.apiCalls.get()).isEqualTo(2);
  }

  @Test
  void renditionsAreCachedUntilCleared() {
    CountingClient client = new CountingClient(cache);

    client.getImageUrl("abc", "1:2", "png", 1, List.of());
    client.getImageUrl("abc", "1:2", "png", 1, List.of());
    assertThat(client.renderCalls.get()).isEqualTo(1);

    client.clearCache();
    client.getImageUrl("abc", "1:2", "png", 1, List.of());
    assertThat(client.renderCalls.get()).isEqualTo(2);
  }

  @Test
  void clearingOneTokenKeepsTheResponsesOfAnother() {
    CountingClient client = new CountingClient(cache, "token-a");
    CountingClient other = new CountingClient(cache, "token-b");

    client.getFile("abc");
    other.getFile("abc");
    client.clearCache();
    other.getFile("abc");
    assertThat(other.apiCalls.get()).isEqualTo(1);
  }

  private static final class CountingClient extends FigmaClient {
    final AtomicInteger apiCalls = new AtomicInteger();
    final AtomicInteger renderCalls = new AtomicInteger();

    CountingClient(Cache cache) {
      this(cache, "token");
    }

    CountingClient(Cache cache, String token) {
      super("https://api.figma.invalid", token, Duration.ofHours(1), Duration.ofHours(1), Duration.ofSeconds(1),
              cache);
    }

    @Override
    JsonNode fetchJson(String path) {
      apiCalls.incrementAndGet();
      return JsonNodeFactory.instance.objectNode();
    }

    @Override
    Map<String, String> fetchImageUrls(String fileKey, List<String> ids, String format, double scale) {
      renderCalls.incrementAndGet();
      Map<String, String> urls = new HashMap<>();
      ids.forEach(id -> urls.put(id, "https://images.figma.invalid/" + id));
      return urls;
    }
  }
}
