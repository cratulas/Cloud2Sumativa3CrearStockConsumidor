package com.inventario.stock.consumer.create;

import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class StockCreateConsumerFunction {

  private static final ObjectMapper MAPPER = new ObjectMapper();
  private static final DaoStockConsumer DAO = new DaoStockConsumer();

  @FunctionName("stock-create-function-consumer")
  public void run(
      @EventGridTrigger(name = "event") String eventJson,
      final ExecutionContext context) {

    try {
      JsonNode root = MAPPER.readTree(eventJson);
      if (root.isArray()) {
        for (JsonNode evt : root) {
          processOne(evt, context);
        }
      } else {
        processOne(root, context);
      }
    } catch (Exception e) {
      context.getLogger().severe("Error procesando EventGrid: " + e.getMessage());
    }
  }

  private void processOne(JsonNode evt, ExecutionContext context) {
    try {
      String eventType = evt.path("eventType").asText(null);
      JsonNode data = evt.path("data");

      if (eventType == null || data.isMissingNode()) {
        context.getLogger().warning("Evento inválido, sin eventType o data: " + evt.toString());
        return;
      }

      if (!"com.inventario.stock.create.request".equals(eventType)) {
        context.getLogger().info("Ignorado eventType=" + eventType);
        return;
      }

      long productoId = data.path("productoId").asLong(-1);
      long bodegaId   = data.path("bodegaId").asLong(-1);
      int stock    = data.path("stock").asInt(-1);

      if (productoId <= 0 || bodegaId <= 0 || stock <= 0) {
        context.getLogger().warning("Payload inválido: " + data.toString());
        return;
      }

      DAO.upsertCreate(productoId, bodegaId, stock);
      context.getLogger().info(String.format(
        "OK MERGE: productoId=%d, bodegaId=%d, +%d unidades",
        productoId, bodegaId, stock));

    } catch (Exception e) {
      context.getLogger().severe("Error en processOne: " + e.getMessage());
    }
  }
}
