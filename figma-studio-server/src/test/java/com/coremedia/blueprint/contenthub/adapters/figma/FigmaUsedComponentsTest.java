package com.coremedia.blueprint.contenthub.adapters.figma;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FigmaUsedComponentsTest {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Test
  void usedComponents() throws Exception {
    JsonNode page = objectMapper.readTree("""
            {"type": "CANVAS", "children": [
              {"id": "1:1", "type": "FRAME", "children": [
                {"id": "1:2", "type": "INSTANCE", "name": "Button", "componentId": "9:1",
                 "componentProperties": {"cmType#1:0": {"type": "TEXT", "value": "Button"}}, "children": [
                  {"id": "I1:2;9:2", "type": "INSTANCE", "name": "Icon", "componentId": "9:5",
                   "componentProperties": {"cmType": {"type": "VARIANT", "value": "Icon"}}}]},
                {"id": "1:3", "type": "INSTANCE", "name": "Button", "componentId": "9:1",
                 "componentProperties": {"cmType#1:0": {"type": "TEXT", "value": "Button"}}},
                {"id": "1:4", "type": "INSTANCE", "name": "Hidden", "componentId": "9:3", "visible": false,
                 "componentProperties": {"cmType": {"type": "VARIANT", "value": "Hidden"}}},
                {"id": "1:5", "type": "GROUP", "children": [
                  {"id": "1:6", "type": "INSTANCE", "name": "Teaser", "componentId": "9:4",
                   "componentProperties": {"cmType": {"type": "VARIANT", "value": "Teaser"}}}]},
                {"id": "1:12", "type": "INSTANCE", "name": "No cmType", "componentId": "9:7",
                 "componentProperties": {"Size": {"type": "VARIANT", "value": "L"}}},
                {"id": "1:13", "type": "INSTANCE", "name": "Blank cmType", "componentId": "9:8",
                 "componentProperties": {"cmType": {"type": "TEXT", "value": " "}}},
                {"id": "1:14", "type": "INSTANCE", "name": "Wrapper", "componentId": "9:9", "children": [
                  {"id": "I1:14;9:10", "type": "INSTANCE", "name": "Inner", "componentId": "9:4",
                   "componentProperties": {"cmType": {"type": "VARIANT", "value": "Teaser"}}}]}]},
              {"id": "1:7", "type": "COMPONENT", "name": "Definition only", "children": [
                {"id": "1:9", "type": "INSTANCE", "name": "Nested", "componentId": "9:6"}]},
              {"id": "9:4", "type": "COMPONENT", "name": "Teaser definition"},
              {"id": "1:10", "type": "COMPONENT_SET", "name": "Card", "children": [
                {"id": "1:11", "type": "COMPONENT", "name": "Size=L"}]},
              {"id": "1:8", "type": "RECTANGLE"}]}
            """);
    assertThat(FigmaContentHubAdapter.usedComponents(page))
            .extracting(node -> node.path("id").asText())
            // every visible instance with its own cmType, also of the same component (1:3) or of a definition on
            // the page (1:6 of 9:4); no instances without or with a blank cmType (1:12, 1:13), not even if a nested
            // instance has one (1:14), and no components, component sets or instances within them (1:9)
            .containsExactly("1:2", "1:3", "1:6");
  }
}
