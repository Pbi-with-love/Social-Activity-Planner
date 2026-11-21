package com.socialactivityplanner.community_service;

import java.util.UUID;
import org.springframework.test.util.ReflectionTestUtils;

/** Helpers for building entities in unit tests. */
public final class TestEntities {

  private TestEntities() {}

  /** Sets the id that the database would normally generate. */
  public static <T> T withId(T entity, UUID id) {
    ReflectionTestUtils.setField(entity, "id", id);
    return entity;
  }
}
