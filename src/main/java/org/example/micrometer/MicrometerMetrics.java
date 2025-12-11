package org.example.micrometer;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import org.example.MetricsSPI;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.LongAdder;

public class MicrometerMetrics implements MetricsSPI {

  private final MeterRegistry registry;
  private final ConcurrentMap<Tags, LongAdder> longAdders = new ConcurrentHashMap<>();

  public MicrometerMetrics(MeterRegistry registry) {
    this.registry = registry;
  }

  private LongAdder getLongAdderFor(Tags tags) {
    if (longAdders.containsKey(tags)) {
      return longAdders.get(tags);
    }
    LongAdder longAdder = new LongAdder();
    Gauge registeredGauge = Gauge.builder("messagePending", longAdder, LongAdder::doubleValue)
      .description("Number of active messages")
      .tags(tags)
      .register(registry);
    Tags registeredTags = (Tags) registeredGauge.getId().getTagsAsIterable();
    return longAdders.computeIfAbsent(registeredTags, k -> longAdder);
  }

  @Override
  public void messageReceived(String address) {
    getLongAdderFor(Tags.of("address", address)).increment();
  }

  @Override
  public void messageProcessed(String address) {
    getLongAdderFor(Tags.of("address", address)).decrement();
  }
}
